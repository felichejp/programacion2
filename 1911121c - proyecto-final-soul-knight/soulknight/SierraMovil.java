package soulknight;

import gamelab.geometry.Circle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

public final class SierraMovil {

    public static final double RADIO_SIERRA = 16.0;

    private static final Color COLOR_RIEL = new Color(42, 46, 62);
    private static final Color COLOR_ACERO = new Color(185, 195, 210);
    private static final Color COLOR_DIENTES = new Color(235, 240, 250);
    private static final Color COLOR_EJE = new Color(220, 65, 80);

    private final double x1;
    private final double y1;
    private final double x2;
    private final double y2;
    private double xActual;
    private double yActual;
    private boolean haciaExtremo2;
    private final double rapidez;
    private double anguloGrados;

    public SierraMovil(
            double x1,
            double y1,
            double x2,
            double y2,
            double xActual,
            double yActual,
            boolean haciaExtremo2,
            double rapidez) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.xActual = xActual;
        this.yActual = yActual;
        this.haciaExtremo2 = haciaExtremo2;
        this.rapidez = Math.max(0.1, rapidez);
        this.anguloGrados = 0.0;
    }

    public SierraMovil(double x1, double y1, double x2, double y2, double rapidez) {
        this(x1, y1, x2, y2, x1, y1, true, rapidez);
    }

    public void update() {
        anguloGrados = (anguloGrados + 14.0) % 360.0;

        double destinoX = haciaExtremo2 ? x2 : x1;
        double destinoY = haciaExtremo2 ? y2 : y1;
        double dx = destinoX - xActual;
        double dy = destinoY - yActual;
        double dist = Math.hypot(dx, dy);

        if (dist <= rapidez || dist <= 1e-9) {
            xActual = destinoX;
            yActual = destinoY;
            haciaExtremo2 = !haciaExtremo2;
            return;
        }

        xActual += (dx / dist) * rapidez;
        yActual += (dy / dist) * rapidez;
    }

    public double x() {
        return xActual;
    }

    public double y() {
        return yActual;
    }

    public double x1() {
        return x1;
    }

    public double y1() {
        return y1;
    }

    public double x2() {
        return x2;
    }

    public double y2() {
        return y2;
    }

    public boolean haciaExtremo2() {
        return haciaExtremo2;
    }

    public double rapidez() {
        return rapidez;
    }

    public Circle circulo() {
        return new Circle(xActual, yActual, RADIO_SIERRA);
    }

    public void draw(GameCanvas canvas, SpritesJuego sprites) {
        if (canvas == null) {
            return;
        }

        canvas.setColor(COLOR_RIEL);
        canvas.drawLine(x1, y1, x2, y2);
        canvas.fillCircle(x1, y1, 4.0);
        canvas.fillCircle(x2, y2, 4.0);

        GameImage sprite = (sprites != null) ? sprites.sierra() : null;
        if (sprite != null) {
            canvas.drawImageRotated(sprite, xActual, yActual, anguloGrados);
        } else {
            canvas.setColor(COLOR_DIENTES);
            for (int i = 0; i < 8; i++) {
                double rad = Math.toRadians(anguloGrados + i * 45.0);
                canvas.drawLine(
                        xActual,
                        yActual,
                        xActual + Math.cos(rad) * (RADIO_SIERRA + 2.0),
                        yActual + Math.sin(rad) * (RADIO_SIERRA + 2.0));
            }
            canvas.setColor(COLOR_ACERO);
            canvas.fillCircle(xActual, yActual, RADIO_SIERRA - 2.0);
            canvas.setColor(COLOR_EJE);
            canvas.fillCircle(xActual, yActual, 4.5);
        }
    }
}
