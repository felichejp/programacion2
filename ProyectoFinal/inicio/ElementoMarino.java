package inicio;

import gamelab.geometry.Circle;
import gamelab.geometry.Rectangle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

/**
 * Cualquier elemento que se desplaza bajo el mar: Pez, Basura o Peligro.
 *
 * <p>Su tamaño visual en pantalla es proporcional a {@link #radio()} manteniendo el aspecto real
 * del PNG, y su {@link #cajaColision()} se ajusta a la silueta dibujada.
 */
public abstract class ElementoMarino extends EntidadMovil {

    private static final double FACTOR_VISUAL = 2.6;
    private static final double FACTOR_CAJA = 0.78;

    private final double radio;
    private final GameImage sprite;
    private boolean enganchado;

    protected ElementoMarino(double x, double y, double velocidadX, double radio, GameImage sprite) {
        super(x, y, velocidadX, 0.0);
        if (radio <= 0.0) {
            throw new IllegalArgumentException("El radio debe ser positivo.");
        }
        this.radio = radio;
        this.sprite = sprite;
    }

    public abstract String nombre();

    protected abstract Color colorRespaldo();

    public final double radio() {
        return radio;
    }

    public final Circle circulo() {
        return circulo(radio);
    }

    /** Ancho real con el que se dibuja en pantalla. */
    public final double anchoVisual() {
        if (sprite == null) {
            return radio * 2.0;
        }
        double escala = (radio * FACTOR_VISUAL) / Math.max(sprite.width(), sprite.height());
        return sprite.width() * escala;
    }

    /** Alto real con el que se dibuja en pantalla. */
    public final double altoVisual() {
        if (sprite == null) {
            return radio * 2.0;
        }
        double escala = (radio * FACTOR_VISUAL) / Math.max(sprite.width(), sprite.height());
        return sprite.height() * escala;
    }

    /** Rectángulo de colisión ajustado a las proporciones reales del sprite. */
    public final Rectangle cajaColision() {
        if (sprite == null) {
            return new Rectangle(x() - radio, y() - radio, radio * 2.0, radio * 2.0);
        }
        double w = anchoVisual() * FACTOR_CAJA;
        double h = altoVisual() * FACTOR_CAJA;
        return new Rectangle(x() - w / 2.0, y() - h / 2.0, w, h);
    }

    public final boolean estaEnganchado() {
        return enganchado;
    }

    public final void engancharse() {
        enganchado = true;
    }

    public final boolean haSalido() {
        if (enganchado) {
            return false;
        }
        double margen = anchoVisual() / 2.0;
        return miraDerecha() ? (x() - margen > ANCHO) : (x() + margen < 0.0);
    }

    public final boolean miraDerecha() {
        return velocidadX() >= 0.0;
    }

    @Override
    public void update() {
        if (!enganchado) {
            avanzarSegunVelocidad();
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (sprite == null) {
            canvas.setColor(colorRespaldo());
            canvas.fillCircle(x(), y(), radio);
            return;
        }
        double ancho = anchoVisual();
        double alto = altoVisual();
        double izquierda = x() - ancho / 2.0;
        double arriba = y() - alto / 2.0;
        if (miraDerecha()) {
            canvas.drawImage(sprite, izquierda, arriba, ancho, alto);
        } else {
            canvas.drawImage(sprite, izquierda + ancho, arriba, -ancho, alto);
        }
    }
}
