package boton.modelo;

import gamelab.geometry.Circle;

/**
 * Base común para las entidades circulares del escenario 800 x 600.
 */
public abstract class Entidad {

    public static final double ANCHO_PANTALLA = 800.0;
    public static final double ALTO_PANTALLA = 600.0;

    private double x;
    private double y;
    private final double radio;

    protected Entidad(double x, double y, double radio) {
        if (radio <= 0.0) {
            throw new IllegalArgumentException("El radio debe ser mayor que cero: " + radio);
        }
        this.x = x;
        this.y = y;
        this.radio = radio;
    }

    public final double x() {
        return x;
    }

    public final double y() {
        return y;
    }

    public final double radio() {
        return radio;
    }

    public final void fijarPosicion(double nuevaX, double nuevaY) {
        this.x = nuevaX;
        this.y = nuevaY;
    }

    public final void desplazar(double dx, double dy) {
        this.x += dx;
        this.y += dy;
    }

    public final Circle circulo() {
        return new Circle(x, y, radio);
    }
}
