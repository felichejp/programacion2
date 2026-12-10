package inicio;

import gamelab.geometry.Circle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

/**
 * Mejora recolectable que desciende verticalmente para que la nave horizontal la atrape.
 */
public abstract class PowerUp extends EntidadMovil {

    public static final int DURACION_EN_PANTALLA = 600;
    public static final double RAPIDEZ_CAIDA_DEFECTO = 3.4;

    private final double radio;
    private final GameImage sprite;
    private int framesRestantes;
    private double anguloGiro;

    protected PowerUp(double x, double y, double radio, GameImage sprite) {
        this(x, y, RAPIDEZ_CAIDA_DEFECTO, radio, sprite, DURACION_EN_PANTALLA);
    }

    protected PowerUp(
            double x,
            double y,
            double velocidadCaida,
            double radio,
            GameImage sprite,
            int duracionFrames) {
        super(x, y, 0.0, velocidadCaida);
        this.radio = radio;
        this.sprite = sprite;
        this.framesRestantes = duracionFrames;
    }

    public final double radio() {
        return radio;
    }

    public final Circle circulo() {
        return new Circle(x(), y(), radio);
    }

    public final boolean expirado() {
        return framesRestantes <= 0 || y() - radio > ALTO;
    }

    /** Aplica la mejora sobre la nave del jugador. */
    public abstract void aplicarA(NaveJugador nave);

    protected Color colorRespaldo() {
        return Color.YELLOW;
    }

    @Override
    public void update() {
        avanzarSegunVelocidad();
        if (x() - radio < 0.0) {
            fijarPosicion(radio, y());
            fijarVelocidad(Math.abs(velocidadX()), velocidadY());
        } else if (x() + radio > ANCHO) {
            fijarPosicion(ANCHO - radio, y());
            fijarVelocidad(-Math.abs(velocidadX()), velocidadY());
        }
        if (framesRestantes > 0) {
            framesRestantes--;
        }
        anguloGiro = (anguloGiro + 1.2) % 360.0;
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (sprite != null) {
            canvas.drawImageRotated(sprite, x(), y(), anguloGiro);
        } else {
            canvas.setColor(colorRespaldo());
            canvas.fillCircle(x(), y(), radio);
        }
    }
}
