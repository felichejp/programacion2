package juegozombies;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

public final class Zombie extends EntidadMovil {

    public static final double RADIO = 16.0;
    public static final int PUNTOS_POR_BAJA = 25;

    private final double rapidez;
    private final GameImage sprite;
    private double anguloGrados;

    public Zombie(double x, double y, double rapidez, GameImage sprite) {
        super(x, y, 0.0, 0.0);
        this.rapidez = Math.max(0.5, rapidez);
        this.sprite = sprite;
    }

    public double radio() {
        return RADIO;
    }

    public double rapidez() {
        return rapidez;
    }

    public double anguloGrados() {
        return anguloGrados;
    }

    public void perseguirYAvanzar(double objetivoX, double objetivoY) {
        double dx = objetivoX - x();
        double dy = objetivoY - y();
        double dist = Math.hypot(dx, dy);
        if (dist > 0.0001) {
            double ux = dx / dist;
            double uy = dy / dist;
            fijarVelocidad(ux * rapidez, uy * rapidez);
            anguloGrados = Math.toDegrees(Math.atan2(uy, ux));
        }
        avanzar();
    }

    public void update() {
        avanzar();
    }

    public void draw(GameCanvas canvas) {
        if (sprite != null) {
            canvas.drawImageRotated(sprite, x(), y(), anguloGrados);
        } else {
            canvas.setColor(new Color(90, 190, 90));
            canvas.fillCircle(x(), y(), RADIO);
        }
    }
}