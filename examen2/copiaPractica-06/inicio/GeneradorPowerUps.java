package inicio;

import gamelab.graphics.GameImage;
import java.util.concurrent.ThreadLocalRandom;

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
        ThreadLocalRandom rng = ThreadLocalRandom.current();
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
            double x = rng.nextDouble(60.0, EntidadMovil.ANCHO - 60.0);
            double y = rng.nextDouble(60.0, EntidadMovil.ALTO - 60.0);
            PowerUp generado = (contador % 2 == 0)
                    ? new EstrellaVida(x, y, spriteEstrella)
                    : new CajaAmetralladora(x, y, spriteArmaEspecial);
            contador++;
            buzon.depositar(generado);
        }
    }
}