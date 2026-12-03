package practicas.Practica6.inicio;

import gamelab.geometry.Circle;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

public final class Disparo extends EntidadMovil {

    public static final double RAPIDEZ_ESTANDAR = 9.0;
    public static final double RADIO_NORMAL = 4.0;

    private final double radio;
    private final double anguloGrados;
    private final GameImage sprite;

    public Disparo(double x, double y, double vx, double vy, double radio, GameImage sprite) {
        super(x, y, vx, vy);
        this.radio = radio;
        this.anguloGrados = FisicaEspacial.anguloDeVector(vx, vy);
        this.sprite = sprite;
    }

    public double radio() {
        return radio;
    }

    public double anguloGrados() {
        return anguloGrados;
    }

    public Circle circulo() {
        return new Circle(x(), y(), radio);
    }

    public boolean debeDesaparecer() {
        return x() + radio < 0.0
                || x() - radio > 800.0
                || y() + radio < 0.0
                || y() - radio > 600.0;
    }

    @Override
    public void update() {
        avanzarSegunVelocidad();
    }

    @Override
    public void draw(GameCanvas canvas) {
        canvas.drawImageRotated(sprite, x(), y(), anguloGrados);
    }
}