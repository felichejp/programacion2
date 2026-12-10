package inicio;

import gamelab.geometry.Circle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

/**
 * Proyectil con Movimiento Rectilíneo Uniforme (del jugador hacia arriba o de
 * un enemigo hacia abajo).
 */
public final class Disparo extends EntidadMovil {

    public static final double RAPIDEZ_JUGADOR = 9.0;
    public static final double RAPIDEZ_ENEMIGO_BASE = 4.2;
    public static final double RADIO_NORMAL = 4.0;
    public static final double RADIO_ESPECIAL = 7.5;

    private final double radio;
    private final int dano;
    private final boolean esDelJugador;
    private final GameImage sprite;

    public Disparo(
            double x,
            double y,
            double vx,
            double vy,
            double radio,
            int dano,
            boolean esDelJugador,
            GameImage sprite) {
        super(x, y, vx, vy);
        this.radio = radio;
        this.dano = Math.max(1, dano);
        this.esDelJugador = esDelJugador;
        this.sprite = sprite;
    }

    public double radio() {
        return radio;
    }

    public int dano() {
        return dano;
    }

    public boolean esDelJugador() {
        return esDelJugador;
    }

    public Circle circulo() {
        return new Circle(x(), y(), radio);
    }

    public boolean debeDesaparecer() {
        return fueraDePantalla(radio);
    }

    @Override
    public void update() {
        avanzarSegunVelocidad();
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (sprite != null) {
            double angulo = esDelJugador ? 0.0 : 180.0;
            canvas.drawImageRotated(sprite, x(), y(), angulo);
        } else {
            canvas.setColor(esDelJugador ? Color.YELLOW : Color.RED);
            canvas.fillCircle(x(), y(), radio);
        }
    }
}
