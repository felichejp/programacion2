package practicas.Practica6.inicio;

import gamelab.graphics.GameImage;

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

            if (contador % 2 == 0) {
                buzon.depositar(new EstrellaVida(contador, contador, spriteEstrella));
            } else {
                buzon.depositar(new CajaAmetralladora(contador, contador, spriteArmaEspecial));
            }
            contador++;
        }
    }
}