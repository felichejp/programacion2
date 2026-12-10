package inicio;

import java.util.List;
import java.util.Objects;

import gamelab.core.GameObject;
import gamelab.geometry.Circle;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

public abstract class EntidadMovil implements GameObject {
    public static final double DIAMETRO = Configuraciones.Entidad.DIAMETRO;

    protected final List<Guzano> nodosCuerpo;
    protected final List<Hongo> hongos;
    private double x;
    private double y;
    private final double radio;

    protected EntidadMovil(double x, double y, double radio) {
        this(x, y, radio, List.of(), List.of());
    }

    protected EntidadMovil(double x, double y, double radio, List<Guzano> nodosCuerpo, List<Hongo> hongos) {
        this.x = x;
        this.y = y;
        this.radio = radio;
        this.nodosCuerpo = Objects.requireNonNull(nodosCuerpo, "La lista de gusanos no puede ser nula.");
        this.hongos = Objects.requireNonNull(hongos, "La lista de hongos no puede ser nula.");
    }

    public final double x() { return x; }
    public final double y() { return y; }
    public final double radio() { return radio; }
    public final Circle circulo() { return new Circle(x, y, radio); }

    public final void fijarPosicion(double nuevoX, double nuevoY) {
        x = nuevoX;
        y = nuevoY;
    }

    protected final void desplazar(double dx, double dy) {
        x += dx;
        y += dy;
    }

    protected final void dibujarCentrada(GameCanvas canvas, GameImage sprite) {
        canvas.drawImage(sprite, x - radio, y - radio, radio * 2.0, radio * 2.0);
    }

    protected double limitar(double valor, double minimo, double maximo) {
        return Math.max(minimo, Math.min(maximo, valor));
    }

    @Override
    public abstract void update();

    @Override
    public abstract void draw(GameCanvas canvas);
}
