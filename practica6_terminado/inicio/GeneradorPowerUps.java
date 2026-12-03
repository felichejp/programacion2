package practica6_terminado.inicio;

import gamelab.graphics.GameImage;

/**
 * Hilo productor que genera periódicamente EstrellaVida y CajaAmetralladora en BuzonEspacial.
 */
public final class GeneradorPowerUps implements Runnable {

    private final BuzonEspacial buzon;
    private final GameImage spriteEstrella;
    private final GameImage spriteArmaEspecial;
    private final long intervaloMs;
    private volatile boolean activo = true;
    private int contador;
    private volatile Thread hilo;

    public GeneradorPowerUps(BuzonEspacial buzon, GameImage spriteEstrella,
                             GameImage spriteArmaEspecial, long intervaloMs) {
        this.buzon = buzon;
        this.spriteEstrella = spriteEstrella;
        this.spriteArmaEspecial = spriteArmaEspecial;
        this.intervaloMs = intervaloMs;
    }

    public void detener() {
        this.activo = false;
        Thread hiloActual = hilo;
        if (hiloActual != null) {
            hiloActual.interrupt();
        }
    }

    @Override
    public void run() {
        hilo = Thread.currentThread();
        while (activo) {
            try {
                Thread.sleep(intervaloMs);
            } catch (InterruptedException e) {
                activo = false;
                Thread.currentThread().interrupt();
                break;
            }
            if (!activo) {
                break;
            }

            double x = Math.random() * EntidadMovil.ANCHO;
            double y = Math.random() * EntidadMovil.ALTO;
            PowerUp generado = contador++ % 2 == 0
                    ? new EstrellaVida(x, y, spriteEstrella)
                    : new CajaAmetralladora(x, y, spriteArmaEspecial);
            buzon.depositar(generado);
        }
    }
}