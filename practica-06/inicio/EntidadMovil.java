package inicio;

import gamelab.core.GameObject;

/**
 * Clase base abstracta para los objetos con posición y velocidad dentro del tablero 2D.
 * Las coordenadas (x, y) representan siempre el centro geométrico de la entidad.
 */
public abstract class EntidadMovil implements GameObject {

    public static final double ANCHO = 800.0;
    public static final double ALTO = 600.0;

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

    public final void desplazar(double dx, double dy) {
        this.x += dx;
        this.y += dy;
    }

    /** Integra un paso de movimiento (dt = 1 frame) sumando la velocidad actual a la posición. */
    protected final void avanzarSegunVelocidad() {
        desplazar(velocidadX, velocidadY);
    }

    /**
     * Aplica espacio toroidal en ambos ejes: cuando el objeto rebasa por completo
     * un extremo de la ventana, reaparece en el lado opuesto.
     */
    public final void envolverEnPantalla(double radio) {
        this.x = envolverEje(this.x, radio, ANCHO);
        this.y = envolverEje(this.y, radio, ALTO);
    }

    private static double envolverEje(double coord, double radio, double limite) {
        if (coord + radio < 0.0) {
            return limite;
        }
        if (coord - radio > limite) {
            return 0.0;
        }
        return coord;
    }

    /** Indica si la entidad salió totalmente de los márgenes visibles considerando su radio. */
    protected final boolean fueraDePantalla(double radio) {
        boolean fueraHorizontal = (x + radio < 0.0) || (x - radio > ANCHO);
        boolean fueraVertical = (y + radio < 0.0) || (y - radio > ALTO);
        return fueraHorizontal || fueraVertical;
    }
}
