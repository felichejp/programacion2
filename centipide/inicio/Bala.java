package inicio;

import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

/** Proyectil del jugador, siempre ascendente y con radio de una décima del normal. */
public final class Bala extends EntidadMovil {
    private final GameImage sprite;

    public Bala(double x, double y, GameImage sprite) {
        super(x, y, Configuraciones.Bala.RADIO);
        this.sprite = sprite;
    }

    public boolean fueraDePantalla() { return y() + radio() < 0.0; }

    @Override
    public void update() {
        desplazar(0.0, -Configuraciones.Bala.VELOCIDAD);
    }

    @Override
    public void draw(GameCanvas canvas) {
        dibujarCentrada(canvas, sprite);
    }
}
