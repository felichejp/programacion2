package juego;

import gamelab.core.GameObject;
import gamelab.geometry.Circle;
import gamelab.geometry.Collision;

public abstract class Entidad implements GameObject {

    protected double x;
    protected double y;
    protected double radio;
    protected int vida;
    protected int vidaMaxima;

    protected Entidad(double x, double y, double radio, int vidaMaxima) {
        this.x = x;
        this.y = y;
        this.radio = radio;
        this.vidaMaxima = vidaMaxima;
        this.vida = vidaMaxima;
    }

    public Circle hitbox() {
        return new Circle(x, y, radio);
    }

    public boolean colisionaCon(Entidad otra) {
        return Collision.overlaps(this.hitbox(), otra.hitbox());
    }

    public boolean estaViva() {
        return vida > 0;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getRadio() { return radio; }
    public int getVida() { return vida; }
    public int getVidaMaxima() { return vidaMaxima; }
}
