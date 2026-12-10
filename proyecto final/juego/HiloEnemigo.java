package juego;

/**
 * Hilo 2 (Runnable): controla de forma independiente la pelota enemiga roja.
 * Cada 'intervaloMs' milisegundos actualiza su posicion, rebote y aceleracion por puntaje
 * en EstadoJuego (sincronizado) y termina limpiamente al llamar detener().
 */
public final class HiloEnemigo implements Runnable {

    private final EstadoJuego estado;
    private final long intervaloMs;
    // volatile permite detener el ciclo desde otro hilo de forma cooperativa.
    private volatile boolean activo = true;

    public HiloEnemigo(EstadoJuego estado, long intervaloMs) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado del juego no puede ser null");
        }
        if (intervaloMs <= 0) {
            throw new IllegalArgumentException("El intervalo debe ser mayor a 0 ms");
        }
        this.estado = estado;
        this.intervaloMs = intervaloMs;
    }

    @Override
    public void run() {
        while (activo && !Thread.currentThread().isInterrupted()) {
            estado.avanzarEnemigo();
            try {
                Thread.sleep(intervaloMs);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /** Detiene cooperativamente el hilo de la pelota enemiga. */
    public void detener() {
        activo = false;
    }
}
