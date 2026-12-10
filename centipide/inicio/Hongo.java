package inicio;

import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

public final class Hongo extends EntidadMovil {
    private final GameImage sprite;

    public Hongo(double x, double y, GameImage sprite) {
        super(x, y, Configuraciones.Entidad.RADIO);
        this.sprite = sprite;
    }

    @Override
    public void update() { }

    @Override
    public void draw(GameCanvas canvas) {
        dibujarCentrada(canvas, sprite);
    }
}
