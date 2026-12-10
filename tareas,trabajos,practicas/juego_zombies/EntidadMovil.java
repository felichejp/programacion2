package juegozombies;

/**
  Clase base para entidades con posición, velocidad y movimiento constante en la arena 2D.
 **/

public abstract class EntidadMovil{
    public static final int ANCHO = 800;
    public static final int ALTO = 600;

    private double x;
    private double y;    
    private double vx;
    private double vy;
    protected EntidadMovil( double x, double y, double vx, double vy) {
        this.x = x ;
        this.y = y;
        this.vx = vx;
        this.vy = vy;   

    }
public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double vx() {
        return vx;
    }

    public double vy() {
        return vy;
    }

    public void fijarPosicion(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void fijarVelocidad(double vx, double vy) {
        this.vx = vx;
        this.vy = vy;
    }

    /** Avanza la posición según su velocidad actual (movimiento constante por frame). */
    public void avanzar() {
        x += vx;
        y += vy;
    }

    /** Mantiene la entidad dentro de los límites visibles considerando su radio. */
    public void limitarEnPantalla(double radio) {
        if (x < radio) {
            x = radio;
        } else if (x > ANCHO - radio) {
            x = ANCHO - radio;
        }
        if (y < radio) {
            y = radio;
        } else if (y > ALTO - radio) {
            y = ALTO - radio;
        }
    }

    /** Distancia euclidiana entre el centro de esta entidad y otro punto (ox, oy). */
    public double distanciaA(double ox, double oy) {
        return Math.hypot(x - ox, y - oy);
    }
}