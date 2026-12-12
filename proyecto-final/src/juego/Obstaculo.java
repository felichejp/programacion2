package juego;

import gamelab.core.GameObject;
import gamelab.geometry.Circle;
import gamelab.geometry.Collision;
import gamelab.geometry.Rectangle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;

/** Pilar o muro interno de la sala que bloquea movimiento y proyectiles. */
public final class Obstaculo implements GameObject {

    private final double x;
    private final double y;
    private final double ancho;
    private final double alto;

    public Obstaculo(double x, double y, double ancho, double alto) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
    }

    public Rectangle bounds() {
        return new Rectangle(x, y, ancho, alto);
    }

    public boolean colisionaCon(Circle circulo) {
        return Collision.overlaps(circulo, bounds());
    }

    @Override
    public void update() {}

    @Override
    public void draw(GameCanvas canvas) {
        // Sombra proyectada
        canvas.setColor(new Color(18, 20, 28));
        canvas.fillRectangle(x + 5, y + 6, ancho, alto);

        // Bloque principal
        canvas.setColor(new Color(62, 68, 88));
        canvas.fillRectangle(x, y, ancho, alto);

        // Cara superior iluminada
        canvas.setColor(new Color(88, 96, 122));
        canvas.fillRectangle(x + 3, y + 3, ancho - 6, alto - 10);

        // Borde definido
        canvas.setColor(new Color(130, 140, 175));
        canvas.drawRectangle(x, y, ancho, alto);
    }
}
