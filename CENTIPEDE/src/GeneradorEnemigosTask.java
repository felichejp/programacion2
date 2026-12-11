import java.util.concurrent.ThreadLocalRandom;

/**
 * Hilo productor en segundo plano encargado de programar la aparición periódica
 * de enemigos secundarios (Pulga, Araña y Escorpión) sin bloquear el ciclo de 60 FPS.
 */
public final class GeneradorEnemigosTask implements Runnable {
    private final BuzonEventos buzon;
    private final PlayField playField;
    private final long intervaloMs;

    // Banderas volatile para garantizar visibilidad inmediata entre hilos sin bloqueos pesados
    private volatile boolean activo = true;
    private volatile boolean pausado = false;
    private int ciclo;

    public GeneradorEnemigosTask(BuzonEventos buzon, PlayField playField, long intervaloMs) {
        this.buzon = buzon;
        this.playField = playField;
        this.intervaloMs = Math.max(5L, intervaloMs);
    }

    /** Pausa o reanuda la emisión de eventos (ej. durante menús, pausas o muertes). */
    public void setPausado(boolean pausado) {
        this.pausado = pausado;
    }

    /** Finaliza limpiamente el bucle del hilo al cerrar la aplicación. */
    public void detener() {
        this.activo = false;
    }

    @Override
    public void run() {
        while (activo) {
            try {
                Thread.sleep(intervaloMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            // Evita acumular eventos desfasados mientras el juego no está en estado PLAYING
            if (!activo || pausado) {
                continue;
            }

            ciclo++;
            ThreadLocalRandom rnd = ThreadLocalRandom.current();

            // 1. Pulga: cae si hay pocos hongos en la zona del jugador O periódicamente cada 3 ciclos
            boolean pocosHongos = (playField != null && playField.countMushroomsInPlayerZone() < 5 && ciclo % 2 == 0);
            boolean caidaPeriodica = (ciclo % 3 == 0);
            if (pocosHongos || caidaPeriodica) {
                int col = rnd.nextInt(1, GameConstants.COLS - 1);
                buzon.depositar(new BuzonEventos.EventoJuego(
                        BuzonEventos.TipoEvento.SPAWN_FLEA, col, 0, "Flea"));
            }

            // 2. Araña y Escorpión alternados:
            //    El escorpión aparece a partir de HUD_ROWS + 7 para no envenenar la salida superior del ciempiés
            int dirX = rnd.nextBoolean() ? 1 : -1;
            if (ciclo % 2 == 0) {
                buzon.depositar(new BuzonEventos.EventoJuego(
                        BuzonEventos.TipoEvento.SPAWN_SPIDER, dirX, 0, "Spider"));
            } else {
                int minScorpionRow = GameConstants.HUD_ROWS + 7;
                int maxScorpionRow = Math.max(minScorpionRow + 1, GameConstants.PLAYER_ZONE_START_ROW - 3);
                int row = rnd.nextInt(minScorpionRow, maxScorpionRow);
                buzon.depositar(new BuzonEventos.EventoJuego(
                        BuzonEventos.TipoEvento.SPAWN_SCORPION, row, dirX, "Scorpion"));
            }
        }
    }
}