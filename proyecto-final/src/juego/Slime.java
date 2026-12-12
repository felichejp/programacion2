package juego;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.List;

public final class Slime extends Enemigo {

    private final GameImage sprite;
    private final double velocidad;

    public Slime(double x, double y, GameImage sprite) {
        super(x, y, 16.0, ConfigJuego.VIDA_SLIME, 100);
        this.sprite = sprite;
        this.velocidad = 2.1 + Math.random() * 0.6;
    }

    @Override
    public void actuar(Jugador jugador, List<Proyectil> proyectiles) {
        double angulo = Math.atan2(jugador.getY() - y, jugador.getX() - x);
        x += Math.cos(angulo) * velocidad;
        y += Math.sin(angulo) * velocidad;
    }

    @Override
    protected void dibujarCuerpo(GameCanvas canvas) {
        if (sprite != null) {
            canvas.drawImage(sprite, x - radio - 4, y - radio - 4, radio * 2 + 8, radio * 2 + 8);
        } else {
            canvas.setColor(new Color(65, 210, 95));
            canvas.fillCircle(x, y, radio);
            canvas.setColor(Color.BLACK);
            canvas.fillCircle(x - 5, y - 3, 2.5);
            canvas.fillCircle(x + 5, y - 3, 2.5);
        }
    }
}
