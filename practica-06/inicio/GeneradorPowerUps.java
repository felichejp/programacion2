package inicio;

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

    public GeneradorPowerUps(BuzonEspacial buzon, GameImage spriteEstrella,
                             GameImage spriteArmaEspecial, long intervaloMs) {
        this.buzon = buzon;
        this.spriteEstrella = spriteEstrella;
        this.spriteArmaEspecial = spriteArmaEspecial;
        this.intervaloMs = intervaloMs;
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

            PowerUp powerUp = (contador++ % 2 == 0)
                    ? new EstrellaVida(200.0, 200.0, spriteEstrella)
                    : new CajaAmetralladora(300.0, 300.0, spriteArmaEspecial);
            buzon.depositar(powerUp);
        }
    }
}