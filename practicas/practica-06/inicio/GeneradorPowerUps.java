package inicio;

import gamelab.graphics.GameImage;
import java.util.Random;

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
    private final Random random = new Random();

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
        contador = 0;
        while (activo) {
            double x = random.nextFloat() *EntidadMovil.ALTO;
            double y = random.nextFloat() * EntidadMovil.ANCHO;
            PowerUp p = (contador % 2 == 0)
                    ? new EstrellaVida(x, y, spriteEstrella)
                    : new CajaAmetralladora(x, y, spriteArmaEspecial);
            buzon.depositar(p);
            contador++;
            try {
                Thread.sleep(intervaloMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}