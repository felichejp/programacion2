package autopista;

import gamelab.core.GameObject;
import gamelab.geometry.Rectangle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

/**
 * Obstáculo de tráfico (carro enemigo o cono) que desciende con movimiento constante.
 */
public final class ObstaculoTrafico implements GameObject {

    private double x;
    private double y;
    private double velocidad;
    private final TipoObstaculo tipo;
    private final GameImage sprite;

    public ObstaculoTrafico(double x, double y, double velocidad, TipoObstaculo tipo, GameImage sprite) {
        this.x = x;
        this.y = y;
        this.velocidad = Math.max(0.5, velocidad);
        this.tipo = (tipo == null) ? TipoObstaculo.CARRO_ENEMIGO : tipo;
        this.sprite = sprite;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double velocidad() {
        return velocidad;
    }

    public TipoObstaculo tipo() {
        return tipo;
    }

    /** Devuelve el rectángulo de colisión con márgenes ajustados al sprite. */
    public Rectangle hitbox() {
        return new Rectangle(
                x + tipo.margenHitboxX(),
                y + tipo.margenHitboxY(),
                tipo.ancho() - 2.0 * tipo.margenHitboxX(),
                tipo.alto() - 2.0 * tipo.margenHitboxY());
    }

    public boolean fueraDePantalla(double altoPantalla) {
        return y > altoPantalla;
    }

    /** Recoloca el obstáculo justo encima de la pantalla al terminar su recorrido. */
    public void reposicionarArriba(double nuevoX, double nuevaVelocidad) {
        this.x = nuevoX;
        this.y = -tipo.alto();
        this.velocidad = Math.max(0.5, nuevaVelocidad);
    }

    @Override
    public void update() {
        // Movimiento constante vertical hacia abajo en cada frame
        y += velocidad;
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (sprite != null) {
            canvas.drawImage(sprite, x, y, tipo.ancho(), tipo.alto());
        } else {
            canvas.setColor(tipo == TipoObstaculo.CARRO_ENEMIGO ? Color.RED : Color.YELLOW);
            canvas.fillRectangle(x, y, tipo.ancho(), tipo.alto());
        }
    }
}
