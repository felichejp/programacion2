package inicio;

import gamelab.graphics.GameImage;
import gamelab.resources.Images;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Verificador TDD (sin stack trace) para la Práctica 6
 * (Locale, Expresiones Regulares, Hilos Runnable y Monitor synchronized).
 *
 * <p>Cada paso incluye una guía descriptiva de qué debes comprobar. Reemplaza las
 * condiciones placeholder {@code 1 == 1} por tus propias validaciones y casos de prueba
 * adicionales hasta llevar los 6 pasos de [ROJO] a [VERDE].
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
            if (!ValidadorPiloto.esCallsignValido("FOX-07")
                    || !ValidadorPiloto.esCallsignValido("ACE-99")
                    || ValidadorPiloto.esCallsignValido("fox-07")
                    || ValidadorPiloto.esCallsignValido("FO-07")
                    || ValidadorPiloto.esCallsignValido("FOXX-07")
                    || ValidadorPiloto.esCallsignValido("FOX-7;DROP")
                    || ValidadorPiloto.esCallsignValido("")
                    || ValidadorPiloto.esCallsignValido(null)) {
                throw new AssertionError("esCallsignValido('FOX-07') debe ser true y formatos inválidos false");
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
            boolean lanzoInvalida = false;
            try {
                ValidadorPiloto.parsearLineaSegura("linea-invalida");
            } catch (IllegalArgumentException e) {
                lanzoInvalida = true;
            }
            if (!lanzoInvalida) {
                throw new AssertionError("parsearLineaSegura debía lanzar IllegalArgumentException con línea inválida");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 3: FormateadorMarcador.formatearResumen con Locale", () -> {
            String us = FormateadorMarcador.formatearResumen(Locale.US, "HAL-99", 12500, 87.5);
            if (us == null || !us.contains("HAL-99") || !us.contains("12,500") || !us.contains("87.5%")) {
                throw new AssertionError("Formato Locale.US inesperado | obtenido: '" + us + "'");
            }
            String porDefecto = FormateadorMarcador.formatearResumen(null, "HAL-99", 12500, 87.5);
            if (!us.equals(porDefecto)) {
                throw new AssertionError("locale == null debía usar Locale.US por defecto | obtenido: '" + porDefecto + "'");
            }
        })) {
            verdes++;
        }

        // --- Parte B: Hilos (Runnable) y Sincronización (synchronized) (Sesiones 25 y 26) ---

        GameImage imgEstrella = Images.load("/sprites/estrella.png");
        GameImage imgArma = Images.load("/sprites/arma-especial.png");

        if (ejecutarPaso("Paso 4: BuzonEspacial.depositar y extraerPendientes (1000 items en 4 hilos)", () -> {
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

            int consumidos = 0;
            for (Thread t : productores) {
                t.join();
            }
            consumidos += buzon.extraerPendientes().size();

            if (buzon.totalDepositados() != 1000 || consumidos != 1000) {
                throw new AssertionError("Esperados 1000 depositados y 1000 consumidos | depositados="
                        + buzon.totalDepositados() + ", consumidos=" + consumidos);
            }
            if (!buzon.extraerPendientes().isEmpty()) {
                throw new AssertionError("El buzón debía quedar vacío tras extraerPendientes()");
            }
            boolean lanzoNulo = false;
            try {
                buzon.depositar(null);
            } catch (IllegalArgumentException e) {
                lanzoNulo = true;
            }
            if (!lanzoNulo) {
                throw new AssertionError("depositar(null) debía lanzar IllegalArgumentException");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 5: GeneradorPowerUps (Runnable) y parada cooperativa detener()", () -> {
            BuzonEspacial buzon2 = new BuzonEspacial();
            GeneradorPowerUps generador = new GeneradorPowerUps(buzon2, imgEstrella, imgArma, 10L);
            Thread hiloGen = new Thread(generador);
            hiloGen.start();
            Thread.sleep(55L);
            generador.detener();
            hiloGen.join(500L);
            List<PowerUp> generados = buzon2.extraerPendientes();
            if (generados.isEmpty() || hiloGen.isAlive()) {
                throw new AssertionError("GeneradorPowerUps debía depositar al menos un PowerUp y detenerse | generados="
                        + generados.size() + ", alive=" + hiloGen.isAlive());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 6: BuzonEspacial con capacidad acotada y descartes seguros", () -> {
            for (int capacidadInvalida : new int[]{0, -1}) {
                boolean lanzoInvalida = false;
                try {
                    new BuzonEspacial(capacidadInvalida);
                } catch (IllegalArgumentException e) {
                    lanzoInvalida = true;
                }
                if (!lanzoInvalida) {
                    throw new AssertionError("La capacidad " + capacidadInvalida
                            + " debía lanzar IllegalArgumentException");
                }
            }

            BuzonEspacial buzon = new BuzonEspacial(5);
            int hilos = 4;
            int itemsPorHilo = 250;
            AtomicInteger resultadosRechazados = new AtomicInteger();
            List<Thread> productores = new ArrayList<>();
            for (int h = 0; h < hilos; h++) {
                Thread t = new Thread(() -> {
                    for (int i = 0; i < itemsPorHilo; i++) {
                        PowerUp p = (i % 2 == 0)
                                ? new EstrellaVida(200.0, 200.0, imgEstrella)
                                : new CajaAmetralladora(300.0, 300.0, imgArma);
                        if (!buzon.depositar(p)) {
                            resultadosRechazados.incrementAndGet();
                        }
                    }
                });
                productores.add(t);
                t.start();
            }

            for (Thread t : productores) {
                t.join();
            }

            if (buzon.totalDepositados() != 5
                    || buzon.totalDescartados() != 995
                    || buzon.totalDepositados() + buzon.totalDescartados() != 1000
                    || resultadosRechazados.get() != 995) {
                throw new AssertionError("Esperados 5 depositados y 995 descartados | depositados="
                        + buzon.totalDepositados() + ", descartados=" + buzon.totalDescartados()
                        + ", resultados rechazados=" + resultadosRechazados.get());
            }

            if (buzon.extraerPendientes().size() != 5) {
                throw new AssertionError("Se esperaban 5 power-ups pendientes antes de drenar");
            }
            PowerUp nuevo = new EstrellaVida(200.0, 200.0, imgEstrella);
            if (!buzon.depositar(nuevo)) {
                throw new AssertionError("El buzón debía aceptar depósitos tras drenar los pendientes");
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
