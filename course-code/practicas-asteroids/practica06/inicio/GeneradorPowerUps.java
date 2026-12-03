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
            double x = 120.0 + ((contador * 137) % 560);
            double y = 100.0 + ((contador * 97) % 400);
            PowerUp item = switch (contador % 3) {
                case 0 -> new EstrellaVida(x, y, spriteEstrella);
                case 1 -> new CajaAmetralladora(x, y, spriteArmaEspecial);
                default -> new EscudoExtra(x, y, spriteEstrella);
            };
            buzon.depositar(item);
            contador++;
        }
    }
}