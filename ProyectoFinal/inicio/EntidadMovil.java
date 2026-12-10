package inicio;

import gamelab.core.GameObject;
import gamelab.geometry.Circle;

/**
 * Base de toda entidad con posición y velocidad constante (barca, anzuelo, peces, etc.).
 * Guarda la posición del CENTRO (x, y) y la velocidad (velocidadX, velocidadY).
 */
public abstract class EntidadMovil implements GameObject {

    public static final double ANCHO = 800.0;
    public static final double ALTO = 600.0;
    /** Coordenada Y de la superficie del agua (alineada con los fondos PNG). */
    public static final double LINEA_AGUA = 245.0;

    private double x;
    private double y;
    private double velocidadX;
    private double velocidadY;

    protected EntidadMovil(double x, double y, double velocidadX, double velocidadY) {
        this.x = x;
        this.y = y;
        this.velocidadX = velocidadX;
        this.velocidadY = velocidadY;
    }

    protected EntidadMovil(double x, double y) {
        this(x, y, 0.0, 0.0);
    }

    public final double x() {
        return x;
    }

    public final double y() {
        return y;
    }

    public final double velocidadX() {
        return velocidadX;
    }

    public final double velocidadY() {
        return velocidadY;
    }

    public final void fijarPosicion(double nuevoX, double nuevoY) {
        this.x = nuevoX;
        this.y = nuevoY;
    }

    public final void fijarVelocidad(double vx, double vy) {
        this.velocidadX = vx;
        this.velocidadY = vy;
    }

    protected final void avanzarSegunVelocidad() {
        this.x += velocidadX;
        this.y += velocidadY;
    }

    /** Círculo de colisión centrado en la entidad. */
    public final Circle circulo(double radio) {
        return new Circle(x, y, radio);
    }

    /** Indica si la entidad salió por completo de la pantalla en horizontal. */
    protected final boolean fueraHorizontal(double radio) {
        return x + radio < 0.0 || x - radio > ANCHO;
    }
}
