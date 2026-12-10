package juegozombies;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

/**
 * Proyectil disparado por el jugador con movimiento rectilíneo uniforme.
 */
public final class Bala extends EntidadMovil {

    public static final double RADIO = 5.0;
    public static final double RAPIDEZ = 9.0;

    private final GameImage sprite;

    public Bala(double x, double y, double anguloGrados, GameImage sprite) {
        super(
                x,
                y,
                Math.cos(Math.toRadians(anguloGrados)) * RAPIDEZ,
                Math.sin(Math.toRadians(anguloGrados)) * RAPIDEZ);
        this.sprite = sprite;
    }

    public double radio() {
        return RADIO;
    }

    public void update() {
        avanzar();
    }

    public boolean fueraDePantalla() {
        return x() < -RADIO || x() > ANCHO + RADIO || y() < -RADIO || y() > ALTO + RADIO;
    }

    public void draw(GameCanvas canvas) {
        if (sprite != null) {
            if (sprite instanceof SpriteEscalado escalado && escalado.original() != null) {
                canvas.drawImage(
                        escalado.original(),
                        x() - escalado.width() / 2.0,
                        y() - escalado.height() / 2.0,
                        escalado.width(),
                        escalado.height());
            } else {
                canvas.fillCircle(x(), y(), RADIO);
            }
        } else {
            canvas.setColor(Color.YELLOW);
            canvas.fillCircle(x(), y(), RADIO);
        }
    }
}