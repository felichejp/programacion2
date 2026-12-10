package juegozombies;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;

/**
 * Objeto especial recolectable en la calle: otorga vida extra o munición de ráfaga.
 */
public final class ObjetoEspecial {

    public enum Tipo {
        BOTIQUIN,
        MUNICION_RAFAGA
    }

    public static final double RADIO = 12.0;
    private static final Color COLOR_BOTIQUIN = new Color(60, 230, 120);
    private static final Color COLOR_MUNICION = new Color(255, 175, 40);

    private final double x;
    private final double y;
    private final Tipo tipo;
    private int framesRestantes;

    public ObjetoEspecial(double x, double y, Tipo tipo, int duracionFrames) {
        this.x = x;
        this.y = y;
        this.tipo = tipo;
        this.framesRestantes = Math.max(1, duracionFrames);
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public Tipo tipo() {
        return tipo;
    }

    public boolean expirado() {
        return framesRestantes <= 0;
    }

    public void update() {
        if (framesRestantes > 0) {
            framesRestantes--;
        }
    }

    public void aplicarA(Jugador jugador) {
        if (tipo == Tipo.BOTIQUIN) {
            jugador.ganarVida(1);
        } else if (tipo == Tipo.MUNICION_RAFAGA) {
            jugador.agregarRafaga(15);
        }
    }

    public void draw(GameCanvas canvas) {
        canvas.setColor(tipo == Tipo.BOTIQUIN ? COLOR_BOTIQUIN : COLOR_MUNICION);
        canvas.fillCircle(x, y, RADIO);
        canvas.setColor(Color.WHITE);
        canvas.drawCircle(x, y, RADIO);
        canvas.drawText(tipo == Tipo.BOTIQUIN ? "+" : "R", x - 4, y + 4, 12);
    }
}