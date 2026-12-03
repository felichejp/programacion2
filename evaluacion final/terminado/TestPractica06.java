package terminado;

import gamelab.graphics.GameImage;
import gamelab.resources.Images;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Verificador TDD para la Evaluación Final Integradora (Práctica 6 + Persistencia CSV validada).
 */
public final class TestPractica06 {

    @FunctionalInterface
    private interface PasoConExcepcion {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        System.out.println("=== Tablero TEST - Práctica 6 (Evaluación Final) ===");
        int verdes = 0;
        int total = 6;

        // --- Parte A: Locale y Expresiones Regulares (Sesión 24) ---

        if (ejecutarPaso("Paso 1: ValidadorPiloto.esCallsignValido (^[A-Z]{3}-\\d{2}$)", () -> {
            if (!ValidadorPiloto.esCallsignValido("FOX-07")
                    || !ValidadorPiloto.esCallsignValido("ACE-99")
                    || !ValidadorPiloto.esCallsignValido("JUG-01")) {
                throw new AssertionError("Debía aceptar indicativos válidos como 'FOX-07', 'ACE-99' y 'JUG-01'");
            }
            String[] invalidos = {
                null, "", "   ", "fox-07", "FO-07", "FOXX-07",
                "FOX-7", "FOX-007", "FOX_07", "FOX-07;DROP", "basura FOX-07 fin"
            };
            for (String inv : invalidos) {
                if (ValidadorPiloto.esCallsignValido(inv)) {
                    throw new AssertionError("Debía rechazar el indicativo inválido: '" + inv + "'");
                }
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 2: ValidadorPiloto.parsearLineaSegura con grupos de captura", () -> {
            RegistroPuntuacion reg = ValidadorPiloto.parsearLineaSegura("HAL-99 ; 12500 ; 42");
            if (reg == null
                    || !"HAL-99".equals(reg.callsign())
                    || reg.puntos() != 12500
                    || reg.asteroidesDestruidos() != 42) {
                throw new AssertionError("Grupos de captura regex fallaron al parsear 'HAL-99 ; 12500 ; 42' | obtenido: " + reg);
            }
            RegistroPuntuacion compacto = ValidadorPiloto.parsearLineaSegura("  FOX-07;350;7  ");
            if (compacto == null
                    || !"FOX-07".equals(compacto.callsign())
                    || compacto.puntos() != 350
                    || compacto.asteroidesDestruidos() != 7) {
                throw new AssertionError("Falló al parsear línea compacta con espacios exteriores | obtenido: " + compacto);
            }

            String[] lineasInvalidas = {
                null, "", "hal-99 ; 12500 ; 42", "HAL-99 ; abc ; 42", "HAL-99 ; -5 ; 42", "HAL-99 ; 12500"
            };
            for (String mala : lineasInvalidas) {
                try {
                    ValidadorPiloto.parsearLineaSegura(mala);
                    throw new AssertionError("Debía lanzar IllegalArgumentException para línea inválida: " + mala);
                } catch (IllegalArgumentException esperado) {
                    // Comportamiento esperado
                }
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 3: FormateadorMarcador.formatearResumen con Locale", () -> {
            String esperadoUs = "PILOTO HAL-99 | PUNTOS 12,500 | PRECISION 87.5%";
            String us = FormateadorMarcador.formatearResumen(Locale.US, "HAL-99", 12500, 87.5);
            if (!esperadoUs.equals(us)) {
                throw new AssertionError("Formato Locale.US inesperado | esperado: '" + esperadoUs + "', obtenido: '" + us + "'");
            }
            String porDefecto = FormateadorMarcador.formatearResumen(null, "HAL-99", 12500, 87.5);
            if (!esperadoUs.equals(porDefecto)) {
                throw new AssertionError("Con locale=null debía usar Locale.US por defecto | obtenido: '" + porDefecto + "'");
            }
            String de = FormateadorMarcador.formatearResumen(Locale.GERMANY, "HAL-99", 12500, 87.5);
            String esperadoDe = "PILOTO HAL-99 | PUNTOS 12.500 | PRECISION 87,5%";
            if (!esperadoDe.equals(de)) {
                throw new AssertionError("Formato Locale.GERMANY inesperado | esperado: '" + esperadoDe + "', obtenido: '" + de + "'");
            }
        })) {
            verdes++;
        }

        // --- Parte B: Hilos (Runnable) y Sincronización (synchronized) (Sesiones 25 y 26) ---

        GameImage imgEstrella = Images.load("/sprites/estrella.png");
        GameImage imgArma = Images.load("/sprites/arma-especial.png");

        if (ejecutarPaso("Paso 4: BuzonEspacial.depositar y extraerPendientes (1000 items en 4 hilos)", () -> {
            BuzonEspacial buzon = new BuzonEspacial();
            try {
                buzon.depositar(null);
                throw new AssertionError("depositar(null) debía lanzar IllegalArgumentException");
            } catch (IllegalArgumentException esperado) {
                // Comportamiento esperado
            }

            int hilos = 4;
            int itemsPorHilo = 250;
            int totalEsperado = hilos * itemsPorHilo;
            List<Thread> productores = new ArrayList<>();
            for (int h = 0; h < hilos; h++) {
                Thread t = new Thread(() -> {
                    for (int i = 0; i < itemsPorHilo; i++) {
                        PowerUp p = (i % 2 == 0)
                                ? new EstrellaVida(200.0, 200.0, imgEstrella)
                                : new CajaAmetralladora(300.0, 300.0, imgArma);
                        buzon.depositar(p);
                    }
                });
                productores.add(t);
                t.start();
            }

            for (Thread t : productores) {
                t.join();
            }
            List<PowerUp> extraidos = buzon.extraerPendientes();
            int consumidos = extraidos.size();

            if (buzon.totalDepositados() != totalEsperado || consumidos != totalEsperado) {
                throw new AssertionError("Esperados 1000 depositados y 1000 consumidos | depositados="
                        + buzon.totalDepositados() + ", consumidos=" + consumidos);
            }
            if (!buzon.extraerPendientes().isEmpty()) {
                throw new AssertionError("El buzón debía quedar vacío tras extraerPendientes()");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 5: GeneradorPowerUps (Runnable) y parada cooperativa detener()", () -> {
            BuzonEspacial buzon2 = new BuzonEspacial();
            GeneradorPowerUps generador = new GeneradorPowerUps(buzon2, imgEstrella, imgArma, 10L);
            Thread hiloGen = new Thread(generador, "test-generador-powerups");
            hiloGen.start();
            Thread.sleep(55L);
            generador.detener();
            hiloGen.join(500L);

            List<PowerUp> generados = buzon2.extraerPendientes();
            if (generados.isEmpty()) {
                throw new AssertionError("GeneradorPowerUps debía depositar al menos un PowerUp | generados=" + generados.size());
            }
            if (hiloGen.isAlive()) {
                throw new AssertionError("El hilo GeneradorPowerUps debía terminar limpiamente tras detener()");
            }
            if (generados.size() >= 2) {
                if (!(generados.get(0) instanceof EstrellaVida)
                        || !(generados.get(1) instanceof CajaAmetralladora)) {
                    throw new AssertionError("GeneradorPowerUps debía alternar entre EstrellaVida y CajaAmetralladora");
                }
            }
        })) {
            verdes++;
        }

        // --- Parte C: Persistencia CSV validada con Regex (Evaluación Final) ---

        if (ejecutarPaso("Paso 6: RepositorioRankingArchivo valida Regex AAA-99, omite inválidas y persiste CSV", () -> {
            Path tempCsv = Files.createTempFile("evaluacion-ranking-", ".csv");
            try {
                String contenido = String.join("\n",
                        RepositorioRankingArchivo.CABECERA,
                        "MAV-01,1250,22",
                        "ACE-02,840,14",
                        "INVALIDO,999,10",
                        "FOX-07,NaN,5");
                Files.writeString(tempCsv, contenido);

                RepositorioRankingArchivo repo = new RepositorioRankingArchivo();
                TablaRanking cargado = repo.cargar(tempCsv);

                if (repo.lineasInvalidasOmitidas() != 2) {
                    throw new AssertionError("Se esperaban 2 líneas inválidas omitidas | obtenido: "
                            + repo.lineasInvalidasOmitidas());
                }

                List<RegistroPuntuacion> registros = cargado.top(10);
                if (registros.size() != 2
                        || !registros.get(0).equals(new RegistroPuntuacion("MAV-01", 1250, 22))
                        || !registros.get(1).equals(new RegistroPuntuacion("ACE-02", 840, 14))) {
                    throw new AssertionError("Registros cargados inesperados: " + registros);
                }

                repo.guardar(tempCsv, cargado);
                TablaRanking recargado = repo.cargar(tempCsv);
                List<RegistroPuntuacion> despues = recargado.top(10);
                if (repo.lineasInvalidasOmitidas() != 0 || !despues.equals(registros)) {
                    throw new AssertionError("Tras guardar y recargar no se conservaron intactos los datos: " + despues);
                }
            } finally {
                Files.deleteIfExists(tempCsv);
            }
        })) {
            verdes++;
        }

        System.out.println("----------------------------------------");
        System.out.println("Resumen TDD: " + verdes + "/" + total + " pasos en VERDE.");
        if (verdes == total) {
            System.out.println("PASS: Evaluación Final verificada.");
        } else {
            System.out.println("Siguiente acción: resuelve el primer paso marcado en [ROJO] y vuelve a ejecutar.");
            System.exit(1);
        }
    }

    private static boolean ejecutarPaso(String titulo, PasoConExcepcion prueba) {
        try {
            prueba.run();
            System.out.println("[VERDE] " + titulo);
            return true;
        } catch (Throwable e) {
            System.out.println("[ROJO]  " + titulo);
            System.out.println("        -> " + e.getMessage());
            return false;
        }
    }
}
