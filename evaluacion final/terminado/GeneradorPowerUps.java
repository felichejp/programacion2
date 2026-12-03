package terminado;

import gamelab.graphics.GameImage;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Hilo productor que genera periódicamente EstrellaVida y CajaAmetralladora en BuzonEspacial.
 */
public final class GeneradorPowerUps implements Runnable {

    private static final double MARGEN_BORDE = 80.0;

    private final BuzonEspacial buzon;
    private final GameImage spriteEstrella;
    private final GameImage spriteArmaEspecial;
    private final long intervaloMs;
    private volatile boolean activo = true;
    private int contador;

    public GeneradorPowerUps(BuzonEspacial buzon, GameImage spriteEstrella,
                             GameImage spriteArmaEspecial, long intervaloMs) {
        if (buzon == null) {
            throw new IllegalArgumentException("El buzón espacial no puede ser nulo.");
        }
        if (intervaloMs <= 0L) {
            throw new IllegalArgumentException("El intervalo en milisegundos debe ser positivo: " + intervaloMs);
        }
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
                // Restaura el estado de interrupción del hilo antes de salir ordenadamente
                Thread.currentThread().interrupt();
                break;
            }
            if (!activo) {
                break;
            }
            buzon.depositar(crearSiguientePowerUp());
            contador++;
        }
    }

    /** Alterna entre EstrellaVida (pares) y CajaAmetralladora (impares) en una posición segura. */
    private PowerUp crearSiguientePowerUp() {
        double x = MARGEN_BORDE
                + ThreadLocalRandom.current().nextDouble(EntidadMovil.ANCHO - 2.0 * MARGEN_BORDE);
        double y = MARGEN_BORDE
                + ThreadLocalRandom.current().nextDouble(EntidadMovil.ALTO - 2.0 * MARGEN_BORDE);
        return (contador % 2 == 0)
                ? new EstrellaVida(x, y, spriteEstrella)
                : new CajaAmetralladora(x, y, spriteArmaEspecial);
    }
}
