package juego;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.List;

public final class JefeReySlime extends Enemigo {

    private final GameImage sprite;
    private int cooldownAtaque = 55;

    public JefeReySlime(double x, double y, GameImage sprite) {
        super(x, y, 38.0, ConfigJuego.VIDA_JEFE, 1000);
        this.sprite = sprite;
    }

    @Override
    public void actuar(Jugador jugador, List<Proyectil> proyectiles) {
        boolean modoFuria = vida <= (vidaMaxima / 2);
        double velocidad = modoFuria ? 2.2 : 1.3;
        double anguloJugador = Math.atan2(jugador.getY() - y, jugador.getX() - x);

        x += Math.cos(anguloJugador) * velocidad;
        y += Math.sin(anguloJugador) * velocidad;

        if (--cooldownAtaque <= 0) {
            int balas = modoFuria ? 8 : 5;
            for (int i = 0; i < balas; i++) {
                double angulo = anguloJugador + (i - balas / 2.0) * 0.25;
                proyectiles.add(new Proyectil(x, y, angulo, modoFuria ? 6.2 : 4.8, 20, false));
            }
            cooldownAtaque = modoFuria ? 45 : 70;
        }
    }

    @Override
    protected void dibujarCuerpo(GameCanvas canvas) {
        if (sprite != null) {
            canvas.drawImage(sprite, x - radio - 12, y - radio - 12, radio * 2 + 24, radio * 2 + 24);
        } else {
            boolean modoFuria = vida <= (vidaMaxima / 2);
            canvas.setColor(modoFuria ? new Color(210, 40, 110) : new Color(145, 50, 210));
            canvas.fillCircle(x, y, radio);
            canvas.setColor(Color.YELLOW);
            canvas.fillRectangle(x - 18, y - radio - 4, 36, 8);
        }
    }
}
