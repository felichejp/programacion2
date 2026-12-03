package inicio;

import gamelab.graphics.GameImage;
import java.util.Objects;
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
        this.buzon = Objects.requireNonNull(buzon, "El buzón no puede ser nulo");
        this.spriteEstrella = Objects.requireNonNull(spriteEstrella, "El sprite de estrella no puede ser nulo");
        this.spriteArmaEspecial = Objects.requireNonNull(spriteArmaEspecial, "El sprite de arma no puede ser nulo");
        if (intervaloMs <= 0) {
            throw new IllegalArgumentException("El intervalo debe ser mayor que cero");
        }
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
                return;
            }

            if (!activo) {
                return;
            }

            double x = ThreadLocalRandom.current().nextDouble(800.0);
            double y = ThreadLocalRandom.current().nextDouble(600.0);
            PowerUp powerUp;
            if (contador % 2 == 0) {
                powerUp = new EstrellaVida(x, y, spriteEstrella);
            } else {
                powerUp = new CajaAmetralladora(x, y, spriteArmaEspecial);
            }
            buzon.depositar(powerUp);
            contador++;
        }
    }
}