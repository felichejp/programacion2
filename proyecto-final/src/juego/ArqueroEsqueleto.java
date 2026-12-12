package juego;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.List;

public final class ArqueroEsqueleto extends Enemigo {

    private final GameImage sprite;
    private int cooldownDisparo = 70;

    public ArqueroEsqueleto(double x, double y, GameImage sprite) {
        super(x, y, 17.0, ConfigJuego.VIDA_ARQUERO, 180);
        this.sprite = sprite;
    }

    @Override
    public void actuar(Jugador jugador, List<Proyectil> proyectiles) {
        double dx = jugador.getX() - x;
        double dy = jugador.getY() - y;
        double distancia = Math.hypot(dx, dy);
        double angulo = Math.atan2(dy, dx);

        if (distancia > 260) {
            x += Math.cos(angulo) * 1.4;
            y += Math.sin(angulo) * 1.4;
        } else if (distancia < 150) {
            x -= Math.cos(angulo) * 1.4;
            y -= Math.sin(angulo) * 1.4;
        }

        x = Math.max(55, Math.min(ConfigJuego.ANCHO - 55, x));
        y = Math.max(75, Math.min(ConfigJuego.ALTO - 55, y));

        if (--cooldownDisparo <= 0) {
            proyectiles.add(new Proyectil(x, y, angulo, 5.4, 15, false));
            cooldownDisparo = 85;
        }
    }

    @Override
    protected void dibujarCuerpo(GameCanvas canvas) {
        if (sprite != null) {
            canvas.drawImage(sprite, x - radio - 5, y - radio - 10, radio * 2 + 10, radio * 2 + 16);
        } else {
            canvas.setColor(new Color(225, 220, 195));
            canvas.fillRectangle(x - 13, y - 13, 26, 26);
            canvas.setColor(new Color(180, 40, 40));
            canvas.fillCircle(x - 5, y - 3, 3);
            canvas.fillCircle(x + 5, y - 3, 3);
        }
    }
}
