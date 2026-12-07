package boton.hilos;

import boton.modelo.Entidad;

/**
 * Hilo 1 (Runnable): desplaza continuamente el offset horizontal del fondo mientras no esté pausado.
 */
public final class AnimadorFondo implements Runnable {

    private final double velocidadScroll;
    private final long intervaloMs;
    private double offsetX;
    private volatile boolean enMovimiento = true;
    private volatile boolean activo = true;

    public AnimadorFondo(double velocidadScroll, long intervaloMs) {
        if (velocidadScroll <= 0.0 || intervaloMs <= 0L) {
            throw new IllegalArgumentException("Velocidad e intervalo deben ser positivos.");
        }
        this.velocidadScroll = velocidadScroll;
        this.intervaloMs = intervaloMs;
    }

    public synchronized double offsetX() {
        return offsetX;
    }

    public synchronized void fijarOffsetX(double nuevoOffset) {
        this.offsetX = ((nuevoOffset % Entidad.ANCHO_PANTALLA) + Entidad.ANCHO_PANTALLA)
                % Entidad.ANCHO_PANTALLA;
    }

    public synchronized void avanzarPaso() {
        offsetX = (offsetX + velocidadScroll) % Entidad.ANCHO_PANTALLA;
    }

    public void fijarEnMovimiento(boolean enMovimiento) {
        this.enMovimiento = enMovimiento;
    }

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
            if (!activo) {
                break;
            }
            if (enMovimiento) {
                avanzarPaso();
            }
        }
    }
}
