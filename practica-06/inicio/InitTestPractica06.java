package inicio;

import gamelab.graphics.GameImage;
import gamelab.resources.Images;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Verificador TDD (sin stack trace) para la Práctica 6
 * (Locale, Expresiones Regulares, Hilos Runnable y Monitor synchronized).
 *
 * <p>Cada paso incluye una guía descriptiva de qué debes comprobar. Reemplaza las
 * condiciones placeholder {@code 1 == 1} por tus propias validaciones y casos de prueba
 * adicionales hasta llevar los 5 pasos de [ROJO] a [VERDE].
 */
public final class InitTestPractica06 {

    @FunctionalInterface
    private interface PasoConExcepcion {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        System.out.println("=== Tablero INIT-TEST (inicio) - Práctica 6 ===");
        int verdes = 0;
        int total = 6;

        // --- Parte A: Locale y Expresiones Regulares (Sesión 24) ---

        if (ejecutarPaso("Paso 1: ValidadorPiloto.esCallsignValido (^[A-Z]{3}-\\d{2}$)", () -> {
            /*
             * Qué debes validar (puedes agregar tus propios casos de prueba):
             * - Acepta indicativos con 3 letras mayúsculas, guion y 2 dígitos (ej. "FOX-07", "ACE-99").
             * - Rechaza minúsculas ("fox-07"), longitud incorrecta ("FO-07", "FOXX-07"),
             *   texto extra o inyecciones ("FOX-7;DROP"), cadenas vacías y null.
             */
            if ( !ValidadorPiloto.esCallsignValido("FOX-07") || ValidadorPiloto.esCallsignValido("fox-07") || ValidadorPiloto.esCallsignValido("FO-07") || ValidadorPiloto.esCallsignValido("FOXX-07") || ValidadorPiloto.esCallsignValido("FOX-7;DROP") || ValidadorPiloto.esCallsignValido("FOX07") || ValidadorPiloto.esCallsignValido("") || ValidadorPiloto.esCallsignValido(null) ) {
                throw new AssertionError("esCallsignValido('FOX-07') debe ser true y formatos inválidos false");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 2: ValidadorPiloto.parsearLineaSegura con grupos de captura", () -> {
            /*
             * Qué debes validar (puedes probar más líneas válidas o malformadas):
             * - Al parsear una línea con espacios opcionales alrededor de ';' como "HAL-99 ; 12500 ; 42",
             *   debe devolver un RegistroPuntuacion no nulo con:
             *     callsign == "HAL-99", puntos == 12500 y asteroidesDestruidos == 42.
             * - Opcional: verifica con try/catch que una línea inválida (o null) lance IllegalArgumentException.
             */
            RegistroPuntuacion reg = ValidadorPiloto.parsearLineaSegura("HAL-99 ; 12500 ; 42");
            if (reg == null || !reg.callsign().equals("HAL-99") || reg.puntos() != 12500 || reg.asteroidesDestruidos() != 42) {
                throw new AssertionError("1 Grupos de captura regex fallaron al parsear 'HAL-99 ; 12500 ; 42' | obtenido: " + reg);
            }
            if (!rechazaLineaInvalida("HAL-99 ;  ; 42")
                    || !rechazaLineaInvalida("HAL-99 ; 12500 ; ")
                    || !rechazaLineaInvalida(" ; 12500 ; 42")
                    || !rechazaLineaInvalida("")
                    || !rechazaLineaInvalida(null)) {
                throw new AssertionError("parsearLineaSegura debe rechazar líneas inválidas y null");
            }
            
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 3: FormateadorMarcador.formatearResumen con Locale", () -> {
            /*
             * Qué debes validar (puedes probar distintos Locale y valores numéricos):
             * - Con Locale.US, "HAL-99", 12500 y 87.5, el texto devuelto debe incluir el callsign,
             *   el separador de miles ("12,500") y la precisión con un decimal ("87.5%").
             * - Opcional: prueba también pasando locale = null (debe usar Locale.US por defecto)
             *   o compara el formato con otro Locale como Locale.GERMANY.
             */
            String us = FormateadorMarcador.formatearResumen(Locale.US, "HAL-99", 12500, 87.5);
                if (us == null || !us.contains("HAL-99") || !us.contains("12,500") || !us.contains("87.5%")) {
                throw new AssertionError("Formato Locale.US inesperado | obtenido: '" + us + "'");
            }
        })) {
            verdes++;
        }

        // --- Parte B: Hilos (Runnable) y Sincronización (synchronized) (Sesiones 25 y 26) ---

        GameImage imgEstrella = Images.load("/sprites/estrella.png");
        GameImage imgArma = Images.load("/sprites/arma-especial.png");

        if (ejecutarPaso("Paso 4: BuzonEspacial.depositar y extraerPendientes (1000 items en 4 hilos)", () -> {
            /*
             * Prueba de concurrencia (4 hilos × 250 depósitos = 1000 ítems):
             * - Verifica que no se pierda ningún PowerUp por condición de carrera:
             *   buzon.totalDepositados() y la cantidad consumida deben ser exactamente hilos * itemsPorHilo (1000).
             * - Verifica que tras llamar extraerPendientes(), una segunda extracción devuelva una lista vacía.
             * - Opcional: verifica que buzon.depositar(null) lance IllegalArgumentException.
             */
            BuzonEspacial buzon = new BuzonEspacial();
            int hilos = 4;
            int itemsPorHilo = 250;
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

            int esperados = hilos * itemsPorHilo;
            if (buzon.totalDepositados() != esperados || consumidos != esperados) {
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
            /*
             * Prueba del hilo productor periódico:
             * - GeneradorPowerUps corre en un Thread cada 10 ms durante ~55 ms y luego se detiene con detener().
             * - Verifica que haya depositado al menos un PowerUp en buzon2.
             * - Opcional: verifica también que el hilo haya terminado limpiamente (!hiloGen.isAlive())
             *   o que genere instancias de EstrellaVida y CajaAmetralladora alternadamente.
             */
            BuzonEspacial buzon2 = new BuzonEspacial();
            GeneradorPowerUps generador = new GeneradorPowerUps(buzon2, imgEstrella, imgArma, 10L);
            Thread hiloGen = new Thread(generador);
            hiloGen.start();
            Thread.sleep(80L);
            generador.detener();
            hiloGen.join(500L);
            List<PowerUp> generados = buzon2.extraerPendientes();
            if (generados.isEmpty() || hiloGen.isAlive()) {
                throw new AssertionError("GeneradorPowerUps debía depositar al menos un PowerUp | generados=" + generados.size());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 6: verificar topOrdenadosPor y buscarPorCallsign", () -> {
            TablaRanking ranking = new TablaRanking();
            ranking.registrar(new RegistroPuntuacion("FOX-07", 1000, 10));
            ranking.registrar(new RegistroPuntuacion("HAL-99", 1500, 15));
            ranking.registrar(new RegistroPuntuacion("ACE-01", 2000, 100));

            List<RegistroPuntuacion> top = ranking.top(10);
            List<RegistroPuntuacion> topCallsign = ranking.topOrdenadoPor(RegistroPuntuacion.POR_EFICIENCIA, 2);
            if (topCallsign.size() != 2 || !topCallsign.get(0).callsign().equals("HAL-99") || !topCallsign.get(1).callsign().equals("FOX-07")) {
                throw new AssertionError("topOrdenadosPor(POR_EFICIENCIA, 2) no devuelve el orden esperado | obtenido: " + topCallsign);
            }
            List<RegistroPuntuacion> top2 = ranking.top(10);
            if (top2.size() != top.size()) {
                throw new AssertionError("top(10) no devuelve el número correcto de registros | obtenido: " + ranking.top(10).size());
            }
            else if (!top.get(0).callsign().equals("ACE-01") || !top.get(1).callsign().equals("HAL-99") || !top.get(2).callsign().equals("FOX-07")) {
                throw new AssertionError("top(10) no devuelve el orden esperado | obtenido: " + top );
            }

            int index = ranking.buscarPorCallsign("HAL-99");
            if (index != 2) {
                throw new AssertionError("buscarPorCallsign('HAL-99') no devuelve el índice correcto | obtenido: " + index);
            }
            index = ranking.buscarPorCallsign("ace-01");
            if (index != 0) {
                throw new AssertionError("buscarPorCallsign('ace-01') no devuelve el índice correcto | obtenido: " + index);
            }
            index = ranking.buscarPorCallsign("non-00");
            if (index >= 0) {
                throw new AssertionError("buscarPorCallsign('non-00') debería devolver un índice negativo | obtenido: " + index);
            }

        })) {
            verdes++;
        }

        System.out.println("----------------------------------------");
        System.out.println("Resumen TDD: " + verdes + "/" + total + " pasos en VERDE.");
        if (verdes == total) {
            System.out.println("PASS: Práctica 6 verificada.");
        } else {
            System.out.println("Siguiente acción: resuelve el primer paso marcado en [ROJO] y vuelve a ejecutar.");
            System.exit(1);
        }
    }

    private static boolean rechazaLineaInvalida(String linea) {
        try {
            ValidadorPiloto.parsearLineaSegura(linea);
            return false;
        } catch (IllegalArgumentException esperado) {
            return true;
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