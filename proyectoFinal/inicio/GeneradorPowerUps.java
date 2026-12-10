package inicio;

import gamelab.graphics.GameImage;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Hilo productor que genera periódicamente mejoras descendentes en BuzonEspacial.
 */
public final class GeneradorPowerUps implements Runnable {

    private final BuzonEspacial buzon;
    private final GameImage spriteEstrella;
    private final GameImage spriteArmaEspecial;
    private final long intervaloMs;
    private final int municionAmetralladora;
    private volatile boolean activo = true;
    private int contador;

    public GeneradorPowerUps(
            BuzonEspacial buzon,
            GameImage spriteEstrella,
            GameImage spriteArmaEspecial,
            long intervaloMs,
            int municionAmetralladora) {
        this.buzon = buzon;
        this.spriteEstrella = spriteEstrella;
        this.spriteArmaEspecial = spriteArmaEspecial;
        this.intervaloMs = intervaloMs;
        this.municionAmetralladora = Math.max(1, municionAmetralladora);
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
            double y = 45.0;
            PowerUp generado;
            if (contador % 6 == 5) {
                generado = new EstrellaVida(x, y, spriteEstrella);
            } else if (contador % 3 == 1) {
                generado = new CajaAmetralladora(x, y, spriteArmaEspecial, municionAmetralladora);
            } else {
                generado = new MejoraEscudo(x, y, null);
            }
            generado.fijarVelocidad(rng.nextDouble(-1.5, 1.5), PowerUp.RAPIDEZ_CAIDA_DEFECTO);
            contador++;
            buzon.depositar(generado);
        }
    }
}
