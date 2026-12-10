package inicio;

import java.nio.file.Files;
import java.nio.file.Path;

public final class InitTestSpaceInvaders {

    @FunctionalInterface
    private interface PasoConExcepcion {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        System.out.println("=== Tablero INIT-TEST (inicio) - Space Invaders (36 pruebas) ===");
        int verdes = 0;
        int total = 36;

    

        if (ejecutarPaso("Paso 01: Estado inicial RUNNING, puntaje 0, oleada 1 y 3 vidas", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            if (sim.getStatus() != GameStatus.RUNNING
                    || sim.getScore() != 0
                    || sim.getWave() != 1
                    || sim.getLives() != 3) {
                throw new AssertionError("Estado inicial inesperado: status=" + sim.getStatus()
                        + ", score=" + sim.getScore() + ", wave=" + sim.getWave() + ", lives=" + sim.getLives());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 02: Dimensiones del mundo y jugador dentro de límites válidos", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            if (sim.getPlayerWidth() != 800 || sim.getPlayerHeight() != 600) {
                throw new AssertionError("Dimensiones esperadas 800x600");
            }
            if (sim.getPlayerWidth() <= 0 || sim.getPlayerHeight() <= 0
                    || sim.getPlayerX() < 0 || sim.getPlayerX() + sim.getPlayerWidth() > 800
                    || sim.getPlayerY() < 0 || sim.getPlayerY() + sim.getPlayerHeight() > 600) {
                throw new AssertionError("Jugador fuera de los límites del mundo");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 03: Formación inicial de 32 invasores vivos y proyectiles vacíos", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            if (sim.getInvaders().size() != 32 || sim.aliveInvadersCount() != 32) {
                throw new AssertionError("Se esperaban 32 invasores vivos, obtenidos: " + sim.aliveInvadersCount());
            }
            if (!sim.getProjectiles().isEmpty()) {
                throw new AssertionError("No debe haber proyectiles al iniciar");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 04: Dirección inicial de invasores es derecha (+1) y offset inicial 0", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            if (sim.getInvaderDirection() != 1 || Math.abs(sim.getBackgroundOffsetY()) > 1e-6) {
                throw new AssertionError("Dirección inicial o backgroundOffsetY incorrectos");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 05: Delta time cero o negativo no altera el estado del juego", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            double xAntes = sim.getInvaders().get(0).x;
            double pxAntes = sim.getPlayerX();
            sim.update(0.0, false, true, true);
            sim.update(-0.5, true, false, false);
            if (Math.abs(sim.getInvaders().get(0).x - xAntes) > 1e-6
                    || Math.abs(sim.getPlayerX() - pxAntes) > 1e-6
                    || !sim.getProjectiles().isEmpty()) {
                throw new AssertionError("dt <= 0 no debe avanzar simulación ni generar disparos");
            }
        })) {
            verdes++;
        }


        if (ejecutarPaso("Paso 06: Fondo avanza constantemente hacia abajo (+65 px/s)", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            sim.update(1.0, false, false, false);
            if (Math.abs(sim.getBackgroundOffsetY() - 65.0) > 1e-6) {
                throw new AssertionError("Offset esperado 65.0, obtenido: " + sim.getBackgroundOffsetY());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 07: Fondo hace wrap limpio al superar la altura del mundo", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            sim.update(10.0, false, false, false); // 650 % 600 = 50
            if (Math.abs(sim.getBackgroundOffsetY() - 50.0) > 1e-6) {
                throw new AssertionError("Offset esperado 50.0 tras wrap, obtenido: " + sim.getBackgroundOffsetY());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 08: Invasores avanzan horizontalmente a velocidad constante", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            double x0 = sim.getInvaders().get(0).x;
            sim.update(0.5, false, false, false);
            if (Math.abs(sim.getInvaders().get(0).x - (x0 + 35.0)) > 1e-6) {
                throw new AssertionError("Avance horizontal de invasores incorrecto");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 09: Invasores invierten dirección y bajan al tocar borde derecho", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            double yInicial = sim.getInvaders().get(0).y;
            for (int i = 0; i < 60; i++) {
                sim.update(0.1, false, false, false);
            }
            if (sim.getInvaderDirection() != -1 || sim.getInvaders().get(0).y <= yInicial) {
                throw new AssertionError("No rebotó a -1 ni descendió en Y");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 10: Jugador se mueve a la izquierda y a la derecha con entradas", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            double xInicial = sim.getPlayerX();
            sim.update(0.2, true, false, false);
            double xIzq = sim.getPlayerX();
            if (xIzq >= xInicial) {
                throw new AssertionError("No se movió a la izquierda");
            }
            sim.update(0.4, false, true, false);
            if (sim.getPlayerX() <= xIzq) {
                throw new AssertionError("No se movió a la derecha");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 11: Jugador no rebasa borde izquierdo (0.0) ni borde derecho", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            sim.update(10.0, true, false, false);
            if (Math.abs(sim.getPlayerX() - 0.0) > 1e-6) {
                throw new AssertionError("Superó borde izquierdo: " + sim.getPlayerX());
            }
            sim.update(20.0, false, true, false);
            double maxX = 800.0 - sim.getPlayerWidth();
            if (Math.abs(sim.getPlayerX() - maxX) > 1e-6) {
                throw new AssertionError("Superó borde derecho: " + sim.getPlayerX());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 12: Entradas izquierda y derecha simultáneas se cancelan", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            double xAntes = sim.getPlayerX();
            sim.update(0.5, true, true, false);
            if (Math.abs(sim.getPlayerX() - xAntes) > 1e-6) {
                throw new AssertionError("Izquierda + derecha simultáneas no deben desplazar al jugador");
            }
        })) {
            verdes++;
        }



        if (ejecutarPaso("Paso 13: Disparo del jugador crea proyectil aliado centrado arriba", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            sim.update(0.016, false, false, true);
            if (sim.getProjectiles().size() != 1 || !sim.getProjectiles().get(0).fromPlayer) {
                throw new AssertionError("No se creó proyectil del jugador");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 14: Proyectil del jugador sube y desaparece al salir por arriba", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            sim.update(0.016, false, false, true);
            double y1 = sim.getProjectiles().get(0).y;
            sim.update(0.1, false, false, false);
            if (sim.getProjectiles().get(0).y >= y1) {
                throw new AssertionError("Proyectil aliado no subió");
            }
            sim.update(5.0, false, false, false);
            if (!sim.getProjectiles().isEmpty()) {
                throw new AssertionError("Proyectil aliado fuera de pantalla no fue eliminado");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 15: Cooldown de disparo impide disparos continuos en ticks seguidos", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            sim.update(0.016, false, false, true);
            sim.update(0.016, false, false, true);
            if (sim.getProjectiles().size() != 1) {
                throw new AssertionError("Esperado 1 proyectil por cooldown, obtenidos: " + sim.getProjectiles().size());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 16: Tras esperar el cooldown, el jugador puede volver a disparar", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            sim.update(0.016, false, false, true);
            sim.update(0.5, false, false, false);
            sim.update(0.016, false, false, true);
            if (sim.getProjectiles().size() < 2) {
                throw new AssertionError("No permitió segundo disparo tras el cooldown");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 17: Impacto de proyectil aliado elimina invasor y suma puntos", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            SpaceInvadersSimulation.Invader inv = sim.getInvaders().get(0);
            sim.getProjectiles().add(new SpaceInvadersSimulation.Projectile(
                    inv.x + 4, inv.y + inv.height + 8, 5, 14, -460.0, true
            ));
            sim.update(0.05, false, false, false);
            if (inv.alive || sim.getScore() != inv.points) {
                throw new AssertionError("Invasor no eliminado o puntos no sumados: score=" + sim.getScore());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 18: Proyectil aliado se consume al impactar un invasor", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            SpaceInvadersSimulation.Invader inv = sim.getInvaders().get(0);
            sim.getProjectiles().add(new SpaceInvadersSimulation.Projectile(
                    inv.x + 4, inv.y + inv.height + 8, 5, 14, -460.0, true
            ));
            sim.update(0.05, false, false, false);
            if (!sim.getProjectiles().isEmpty()) {
                throw new AssertionError("El proyectil debía consumirse tras impactar");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 19: Proyectil enemigo que impacta al jugador resta 1 vida", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            sim.getProjectiles().add(new SpaceInvadersSimulation.Projectile(
                    sim.getPlayerX() + 10, sim.getPlayerY() - 5, 5, 12, 240.0, false
            ));
            sim.update(0.05, false, false, false);
            if (sim.getLives() != 2 || sim.getStatus() != GameStatus.RUNNING) {
                throw new AssertionError("Esperadas 2 vidas y RUNNING, obtenido: vidas=" + sim.getLives());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 20: Tres impactos enemigos llevan al jugador a 0 vidas y GAME_OVER", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            for (int i = 0; i < 3; i++) {
                sim.getProjectiles().add(new SpaceInvadersSimulation.Projectile(
                        sim.getPlayerX() + 10, sim.getPlayerY() - 5, 5, 12, 240.0, false
                ));
                sim.update(0.05, false, false, false);
            }
            if (sim.getLives() != 0 || sim.getStatus() != GameStatus.GAME_OVER) {
                throw new AssertionError("Esperado GAME_OVER con 0 vidas, obtenido: " + sim.getStatus());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 21: Eliminar todos los invasores avanza a la siguiente oleada", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            for (SpaceInvadersSimulation.Invader inv : sim.getInvaders()) {
                inv.alive = false;
            }
            sim.update(0.016, false, false, false);
            if (sim.getWave() != 2 || sim.aliveInvadersCount() != 32) {
                throw new AssertionError("No avanzó a oleada 2 con 32 invasores");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 22: resetNewGame restaura puntaje, oleada, vidas y estado RUNNING", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            sim.update(1.0, false, true, true);
            sim.getProjectiles().add(new SpaceInvadersSimulation.Projectile(
                    sim.getPlayerX() + 10, sim.getPlayerY() - 5, 5, 12, 240.0, false
            ));
            sim.update(0.05, false, false, false);
            sim.resetNewGame();
            if (sim.getStatus() != GameStatus.RUNNING
                    || sim.getScore() != 0
                    || sim.getWave() != 1
                    || sim.getLives() != 3
                    || !sim.getProjectiles().isEmpty()) {
                throw new AssertionError("resetNewGame no dejó el juego limpio");
            }
        })) {
            verdes++;
        }


        if (ejecutarPaso("Paso 23: togglePause cambia de RUNNING a PAUSED", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            sim.togglePause();
            if (sim.getStatus() != GameStatus.PAUSED) {
                throw new AssertionError("Esperado PAUSED, obtenido: " + sim.getStatus());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 24: En PAUSED no avanza el jugador ni los invasores", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            sim.togglePause();
            double px = sim.getPlayerX();
            double ix = sim.getInvaders().get(0).x;
            sim.update(1.0, false, true, false);
            if (Math.abs(sim.getPlayerX() - px) > 1e-6 || Math.abs(sim.getInvaders().get(0).x - ix) > 1e-6) {
                throw new AssertionError("Jugador o invasores se movieron estando en PAUSED");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 25: En PAUSED no avanza el fondo ni se generan disparos", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            sim.togglePause();
            double bg = sim.getBackgroundOffsetY();
            sim.update(1.0, false, false, true);
            if (Math.abs(sim.getBackgroundOffsetY() - bg) > 1e-6 || !sim.getProjectiles().isEmpty()) {
                throw new AssertionError("Fondo avanzó o se disparó estando en PAUSED");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 26: Segundo togglePause reanuda a RUNNING y continúa el movimiento", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            sim.togglePause();
            double ix = sim.getInvaders().get(0).x;
            sim.togglePause();
            if (sim.getStatus() != GameStatus.RUNNING) {
                throw new AssertionError("No volvió a RUNNING");
            }
            sim.update(0.5, false, false, false);
            if (Math.abs(sim.getInvaders().get(0).x - (ix + 35.0)) > 1e-6) {
                throw new AssertionError("No reanudó el movimiento correctamente");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 27: togglePause no saca del estado GAME_OVER", () -> {
            SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
            for (int i = 0; i < 3; i++) {
                sim.getProjectiles().add(new SpaceInvadersSimulation.Projectile(
                        sim.getPlayerX() + 10, sim.getPlayerY() - 5, 5, 12, 240.0, false
                ));
                sim.update(0.05, false, false, false);
            }
            sim.togglePause();
            if (sim.getStatus() != GameStatus.GAME_OVER) {
                throw new AssertionError("GAME_OVER cambió a " + sim.getStatus());
            }
        })) {
            verdes++;
        }

        // --- Parte E: Persistencia en archivo (28 - 36) ---

        if (ejecutarPaso("Paso 28: Guardar y cargar preserva estado PAUSED, puntaje y vidas", () -> {
            Path file = Files.createTempFile("si-p28-", ".dat");
            try {
                GameStateRepository repo = new FileGameStateRepository(file);
                SpaceInvadersSimulation orig = new SpaceInvadersSimulation(800, 600);
                orig.update(0.3, false, true, true);
                orig.togglePause();
                orig.saveTo(repo);

                SpaceInvadersSimulation dest = new SpaceInvadersSimulation(800, 600);
                if (!dest.loadFrom(repo) || dest.getStatus() != GameStatus.PAUSED
                        || dest.getScore() != orig.getScore() || dest.getLives() != orig.getLives()) {
                    throw new AssertionError("No se preservaron estado, puntaje o vidas");
                }
            } finally {
                Files.deleteIfExists(file);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 29: Guardar y cargar preserva posición del jugador y dirección de invasores", () -> {
            Path file = Files.createTempFile("si-p29-", ".dat");
            try {
                GameStateRepository repo = new FileGameStateRepository(file);
                SpaceInvadersSimulation orig = new SpaceInvadersSimulation(800, 600);
                orig.update(0.5, false, true, false);
                orig.saveTo(repo);

                SpaceInvadersSimulation dest = new SpaceInvadersSimulation(800, 600);
                dest.loadFrom(repo);
                if (Math.abs(dest.getPlayerX() - orig.getPlayerX()) > 1e-6
                        || dest.getInvaderDirection() != orig.getInvaderDirection()) {
                    throw new AssertionError("Posición del jugador o dirección no coinciden");
                }
            } finally {
                Files.deleteIfExists(file);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 30: Guardar y cargar preserva proyectiles y offset de fondo", () -> {
            Path file = Files.createTempFile("si-p30-", ".dat");
            try {
                GameStateRepository repo = new FileGameStateRepository(file);
                SpaceInvadersSimulation orig = new SpaceInvadersSimulation(800, 600);
                orig.update(0.4, false, false, true);
                orig.saveTo(repo);

                SpaceInvadersSimulation dest = new SpaceInvadersSimulation(800, 600);
                dest.loadFrom(repo);
                if (dest.getProjectiles().size() != orig.getProjectiles().size()
                        || Math.abs(dest.getBackgroundOffsetY() - orig.getBackgroundOffsetY()) > 1e-6) {
                    throw new AssertionError("Proyectiles u offset de fondo no coinciden");
                }
            } finally {
                Files.deleteIfExists(file);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 31: Guardar nuevamente sobrescribe el archivo con estado actualizado", () -> {
            Path file = Files.createTempFile("si-p31-", ".dat");
            try {
                GameStateRepository repo = new FileGameStateRepository(file);
                SpaceInvadersSimulation orig = new SpaceInvadersSimulation(800, 600);
                orig.update(0.2, false, true, false);
                orig.saveTo(repo);

                orig.update(0.6, false, true, false);
                orig.saveTo(repo);

                SpaceInvadersSimulation dest = new SpaceInvadersSimulation(800, 600);
                dest.loadFrom(repo);
                if (Math.abs(dest.getPlayerX() - orig.getPlayerX()) > 1e-6) {
                    throw new AssertionError("No sobrescribió el estado anterior");
                }
            } finally {
                Files.deleteIfExists(file);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 32: Cargar desde archivo inexistente devuelve false sin fallar", () -> {
            Path dir = Files.createTempDirectory("si-p32-");
            Path inexistente = dir.resolve("sin_guardar.dat");
            try {
                GameStateRepository repo = new FileGameStateRepository(inexistente);
                SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
                if (sim.loadFrom(repo)) {
                    throw new AssertionError("Debía devolver false cuando no existe el archivo");
                }
            } finally {
                Files.deleteIfExists(dir);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 33: Cargar archivo corrupto o truncado devuelve false sin fallar", () -> {
            Path corrupto = Files.createTempFile("si-p33-", ".dat");
            try {
                Files.writeString(corrupto, "ENCABEZADO_INVALIDO\nSCORE=NO_NUMERO\n");
                GameStateRepository repo = new FileGameStateRepository(corrupto);
                SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
                if (sim.loadFrom(repo)) {
                    throw new AssertionError("Debía devolver false ante archivo corrupto");
                }
            } finally {
                Files.deleteIfExists(corrupto);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 34: Cargar archivo vacío devuelve false sin fallar", () -> {
            Path vacio = Files.createTempFile("si-p34-", ".dat");
            try {
                GameStateRepository repo = new FileGameStateRepository(vacio);
                SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
                if (sim.loadFrom(repo)) {
                    throw new AssertionError("Debía devolver false ante archivo vacío");
                }
            } finally {
                Files.deleteIfExists(vacio);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 35: delete() elimina el archivo de guardado existente", () -> {
            Path file = Files.createTempFile("si-p35-", ".dat");
            try {
                GameStateRepository repo = new FileGameStateRepository(file);
                SpaceInvadersSimulation sim = new SpaceInvadersSimulation(800, 600);
                sim.saveTo(repo);
                repo.delete();
                if (Files.exists(file)) {
                    throw new AssertionError("El archivo de guardado no fue eliminado");
                }
            } finally {
                Files.deleteIfExists(file);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 36: delete() en ruta inexistente no lanza excepción", () -> {
            Path dir = Files.createTempDirectory("si-p36-");
            Path inexistente = dir.resolve("ya_borrado.dat");
            try {
                GameStateRepository repo = new FileGameStateRepository(inexistente);
                repo.delete();
            } finally {
                Files.deleteIfExists(dir);
            }
        })) {
            verdes++;
        }

        System.out.println("----------------------------------------");
        System.out.println("Resumen TDD: " + verdes + "/" + total + " pasos en VERDE.");
        if (verdes == total) {
            System.out.println("PASS: Space Invaders verificado (36/36).");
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