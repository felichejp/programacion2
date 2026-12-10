package inicio;

import gamelab.geometry.Rectangle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

/**
 * Enemigo en bloque estilo Breakout capaz de recibir múltiples impactos y
 * disparar hacia abajo.
 */
public final class Enemigo extends EntidadMovil {

    private final TipoEnemigo tipo;
    private final GameImage sprite;
    private int vidaActual;

    public Enemigo(double x, double y, TipoEnemigo tipo) {
        this(x, y, tipo, null);
    }

    public Enemigo(double x, double y, TipoEnemigo tipo, GameImage sprite) {
        super(x, y);
        this.tipo = tipo;
        this.sprite = sprite;
        this.vidaActual = tipo.vidaMaxima();
    }

    public TipoEnemigo tipo() {
        return tipo;
    }

    public int vidaActual() {
        return vidaActual;
    }

    public double ancho() {
        return tipo.ancho();
    }

    public double alto() {
        return tipo.alto();
    }

    public Rectangle rectangulo() {
        return new Rectangle(x() - ancho() / 2.0, y() - alto() / 2.0, ancho(), alto());
    }

    /**
     * Aplica daño y devuelve {@code true} si el enemigo fue destruido.
     */
    public boolean recibirDano(int cantidad) {
        vidaActual = Math.max(0, vidaActual - Math.max(1, cantidad));
        return vidaActual == 0;
    }

    public Disparo crearDisparo(double rapidez, GameImage spriteDisparo) {
        return new Disparo(
                x(),
                y() + alto() / 2.0 + Disparo.RADIO_NORMAL,
                0.0,
                Math.abs(rapidez),
                Disparo.RADIO_NORMAL,
                1,
                false,
                spriteDisparo);
    }

    public Disparo crearDisparoDirigido(
            double rapidez,
            double objetivoX,
            double objetivoY,
            GameImage spriteDisparo) {
        double salidaY = y() + alto() / 2.0 + Disparo.RADIO_NORMAL;
        double dx = objetivoX - x();
        double dy = Math.max(40.0, objetivoY - salidaY);
        double distancia = Math.hypot(dx, dy);
        double vx = (dx / distancia) * Math.abs(rapidez);
        vx = Math.max(-2.8, Math.min(2.8, vx));
        double vy = Math.sqrt(Math.max(4.0, rapidez * rapidez - vx * vx));
        return new Disparo(
                x(),
                salidaY,
                vx,
                vy,
                Disparo.RADIO_NORMAL,
                1,
                false,
                spriteDisparo);
    }

    @Override
    public void update() {
        avanzarSegunVelocidad();
    }

    @Override
    public void draw(GameCanvas canvas) {
        Rectangle r = rectangulo();
        if (sprite != null) {
            canvas.drawImage(sprite, r.x(), r.y(), r.width(), r.height());
        } else {
            canvas.setColor(tipo.color());
            canvas.fillRectangle(r.x(), r.y(), r.width(), r.height());
            canvas.setColor(Color.WHITE);
            canvas.drawRectangle(r.x(), r.y(), r.width(), r.height());
        }

        if (tipo.vidaMaxima() > 1) {
            double proporcion = (double) vidaActual / tipo.vidaMaxima();
            canvas.setColor(Color.BLACK);
            canvas.fillRectangle(r.x() + 6, r.y() + r.height() - 6, r.width() - 12, 3);
            canvas.setColor(Color.WHITE);
            canvas.fillRectangle(r.x() + 6, r.y() + r.height() - 6, (r.width() - 12) * proporcion, 3);
        }
    }
}