package practicas.Practica6.inicio;

import gamelab.graphics.GameImage;
import gamelab.resources.Images;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class InitTestPractica06 {

    @FunctionalInterface
    private interface PasoConExcepcion {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        System.out.println("=== Tablero INIT-TEST (inicio) - Práctica 6 ===");
        int verdes = 0;
        int total = 6;

        // Paso 1: Validación de Callsign
        if (ejecutarPaso("Paso 1: ValidadorPiloto.esCallsignValido (^[A-Z]{3}-\\d{2}$)", () -> {
            boolean valido = ValidadorPiloto.esCallsignValido("FOX-07");
            boolean invalido1 = ValidadorPiloto.esCallsignValido("fox-07");
            boolean invalido2 = ValidadorPiloto.esCallsignValido("FOX07");
            boolean invalido3 = ValidadorPiloto.esCallsignValido(null);

            if (!valido || invalido1 || invalido2 || invalido3) {
                throw new AssertionError("esCallsignValido('FOX-07') debe ser true y formatos inválidos false");
            }
        })) {
            verdes++;
        }

        // Paso 2: Parseo de línea con grupos de captura
 if (ejecutarPaso("Paso 2: ValidadorPiloto.parsearLineaSegura con grupos de captura", () -> {
    var reg = ValidadorPiloto.parsearLineaSegura("HAL-99 ; 12500 ; 42");
    if (reg == null
            || !"HAL-99".equals(reg.callsign())
            || reg.puntos() != 12500
            || reg.asteroidesDestruidos() != 42) {
        throw new AssertionError("Grupos de captura regex fallaron al parsear 'HAL-99 ; 12500 ; 42' | obtenido: " + reg);
    }
})) {
    verdes++;
}
        // Paso 3: Formateo con Locale.US
        if (ejecutarPaso("Paso 3: FormateadorMarcador.formatearResumen con Locale", () -> {
            String us = FormateadorMarcador.formatearResumen(Locale.US, "HAL-99", 12500, 87.5);
            if (us == null 
                    || !us.contains("HAL-99") 
                    || !us.contains("12,500") 
                    || !us.contains("87.5")) {
                throw new AssertionError("Formato Locale.US inesperado | obtenido: '" + us + "'");
            }
        })) {
            verdes++;
        }

        GameImage imgEstrella = Images.load("/sprites/estrella.png");
        GameImage imgArma = Images.load("/sprites/arma-especial.png");

        // Paso 4: Concurrencia en BuzonEspacial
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

            for (Thread t : productores) {
                t.join();
            }
            
            int consumidos = buzon.extraerPendientes().size();

            if (consumidos != 1000 || buzon.totalDescartados() != 0) {
                throw new AssertionError("Esperados 1000 consumidos y 0 descartados | descartados="
                        + buzon.totalDescartados() + ", consumidos=" + consumidos);
            }
        })) {
            verdes++;
        }

        // Paso 5: GeneradorPowerUps y parada cooperativa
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
                throw new AssertionError("GeneradorPowerUps debía depositar al menos un PowerUp y detenerse | generados=" + generados.size());
            }
        })) {
            verdes++;
        }

        // Paso 6: Estrés y límite de capacidad en BuzonEspacial
        if (ejecutarPaso("Paso 6: Estrés de BuzonEspacial con capacidad limitada (5)", () -> {
            paso6EstresBuzon(imgEstrella);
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

    private static void paso6EstresBuzon(GameImage imgEstrella) throws InterruptedException {
        BuzonEspacial buzon = new BuzonEspacial(5);
        int numHilos = 4;
        int intentosPorHilo = 250;
        Thread[] hilos = new Thread[numHilos];

        for (int i = 0; i < numHilos; i++) {
            final int idHilo = i;
            hilos[i] = new Thread(() -> {
                for (int j = 0; j < intentosPorHilo; j++) {
                    PowerUp item = new EstrellaVida(200.0 + idHilo, 200.0 + j, imgEstrella);
                    buzon.depositar(item);
                }
            });
            hilos[i].start();
        }

        for (Thread h : hilos) {
            h.join();
        }

        if (buzon.totalDescartados() != 995) {
            throw new AssertionError("Se esperaban 995 descartados, pero hubo: " + buzon.totalDescartados());
        }

        List<PowerUp> extraidos = buzon.extraerPendientes();
        if (extraidos.size() != 5) {
            throw new AssertionError("Se esperaban 5 pendientes extraídos, pero hubo: " + extraidos.size());
        }

        boolean reAceptado = buzon.depositar(new EstrellaVida(299.0, 200.0, imgEstrella));
        if (!reAceptado) {
            throw new AssertionError("Tras drenar, el buzón debería aceptar nuevos depósitos");
        }
    }
}