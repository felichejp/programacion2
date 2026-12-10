package inicio;

import gamelab.core.GameObject;

public abstract class Entidad implements GameObject {
    private double x;
    private double y;
    private double velocidadX;
    private double velocidadY;
    private double radio;

    protected Entidad(double x, double y, double velocidadX, double velocidadY, double radio) {
        this.radio = radio;

        this.x = Math.max(this.radio,Math.min(x, Config.WIDTH-this.radio));
        this.y = Math.max(this.radio,Math.min(y, Config.HEIGHT-this.radio));
        this.velocidadX = velocidadX;
        this.velocidadY = velocidadY;
    }

    protected Entidad(double x, double y, double radio) {
        this(x,y,Config.VELOCIDAD_DEFAULD,Config.VELOCIDAD_DEFAULD, radio);
    }
    protected Entidad(double x, double y) {
        this(x,y,Config.VELOCIDAD_DEFAULD,Config.VELOCIDAD_DEFAULD, Config.RADIO_DEFAULD);
    }

    public double getRadio() {
        return this.radio;
    }

    public double getX(){
        return this.x;
    }
    public double getY(){
        return this.y;
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getVelocidadX() {
        return this.velocidadX;
    }

    public double getVelocidadY() {
        return this.velocidadY;
    }

    public void setVelocidadX(int value) {
        this.velocidadX = value;
    }

    public void setVelocidadY(int value) {
        this.velocidadY = value;
    }

    public void movX(double direccion) {
    this.x += this.velocidadX * direccion;
}

public void movY(double direccion) {
    this.y += this.velocidadY * direccion;
}

    public final void desplazar(double dx, double dy) {
        this.x += dx;
        this.y += dy;
    }

    public final boolean dentroPantalla() {
        if (this.x < this.radio || this.x > Config.WIDTH- this.radio || this.y < this.radio || this.y > Config.HEIGHT - this.radio) {
            return false;
        }
        return true;
    }
}
