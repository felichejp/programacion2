package juego;

/**
 * Hilo 1 (Runnable): controla de forma independiente el movimiento continuo del fondo.
 * Cada 'intervaloMs' milisegundos avanza el desplazamiento del fondo en EstadoJuego
 * usando metodos synchronized y se detiene de forma segura con detener().
 */
public final class HiloFondo implements Runnable {

    private final EstadoJuego estado;
    private final long intervaloMs;
    // volatile asegura que todos los hilos vean inmediatamente cuando activo cambia a false.
    private volatile boolean activo = true;

    public HiloFondo(EstadoJuego estado, long intervaloMs) {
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
            estado.avanzarFondo();
            try {
                Thread.sleep(intervaloMs);
            } catch (InterruptedException ex) {
                // Restaura la interrupcion y sale limpiamente del ciclo.
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /** Detiene cooperativamente el hilo del fondo. */
    public void detener() {
        activo = false;
    }
}
