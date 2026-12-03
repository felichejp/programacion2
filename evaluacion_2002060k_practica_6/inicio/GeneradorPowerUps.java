package inicio;

import gamelab.graphics.GameImage;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Tarea {@link Runnable} que produce alternadamente estrellas de vida y cajas de ametralladora
 * en intervalos regulares hasta recibir una señal cooperativa de detención.
 */
public final class GeneradorPowerUps implements Runnable {

    private static final double MARGEN_BORDE = 80.0;

    private final BuzonEspacial buzon;
    private final GameImage spriteEstrella;
    private final GameImage spriteArmaEspecial;
    private final long intervaloMs;
    private volatile boolean activo = true;
    private int turno;

    public GeneradorPowerUps(
            BuzonEspacial buzon,
            GameImage spriteEstrella,
            GameImage spriteArmaEspecial,
            long intervaloMs) {
        this.buzon = buzon;
        this.spriteEstrella = spriteEstrella;
        this.spriteArmaEspecial = spriteArmaEspecial;
        this.intervaloMs = intervaloMs;
    }

    /** Solicita el término ordenado del ciclo productor. */
    public void detener() {
        this.activo = false;
    }

    @Override
    public void run() {
        while (activo) {
            if (!esperarIntervalo() || !activo) {
                break;
            }
            PowerUp generado = crearSiguientePowerUp();
            buzon.depositar(generado);
            turno++;
        }
    }

    private boolean esperarIntervalo() {
        try {
            Thread.sleep(intervaloMs);
            return true;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private PowerUp crearSiguientePowerUp() {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        double posX = rng.nextDouble(MARGEN_BORDE, EntidadMovil.ANCHO - MARGEN_BORDE);
        double posY = rng.nextDouble(MARGEN_BORDE, EntidadMovil.ALTO - MARGEN_BORDE);
        return (turno % 2 == 0)
                ? new EstrellaVida(posX, posY, spriteEstrella)
                : new CajaAmetralladora(posX, posY, spriteArmaEspecial);
    }
}
