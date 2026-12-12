package juego;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

public final class Cofre extends Entidad {

    private final GameImage sprite;
    private boolean abierto = false;

    public Cofre(double x, double y, GameImage sprite) {
        super(x, y, 18.0, 1);
        this.sprite = sprite;
    }

    public void abrir(Jugador jugador) {
        if (!abierto) {
            abierto = true;
            jugador.curar(35);
            jugador.desbloquearSiguienteArma();
        }
    }

    public boolean estaAbierto() { return abierto; }

    @Override
    public void update() {}

    @Override
    public void draw(GameCanvas canvas) {
        if (sprite != null) {
            canvas.drawImage(sprite, x - 22, y - 20, 44, 38);
        } else {
            canvas.setColor(abierto ? new Color(110, 80, 50) : new Color(215, 160, 40));
            canvas.fillRectangle(x - 16, y - 12, 32, 24);
            canvas.setColor(Color.WHITE);
            canvas.drawRectangle(x - 16, y - 12, 32, 24);
        }
    }
}
