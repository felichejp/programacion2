package soulknight;

import gamelab.geometry.Circle;
import gamelab.geometry.Collision;
import gamelab.geometry.Rectangle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.List;

public final class Proyectil {

    private static final Color COLOR_NUCLEO_JUGADOR = new Color(90, 240, 255);
    private static final Color COLOR_HALO_JUGADOR = new Color(255, 220, 90);
    private static final Color COLOR_NUCLEO_ENEMIGO = new Color(255, 80, 110);
    private static final Color COLOR_HALO_ENEMIGO = new Color(165, 60, 220);

    private double x;
    private double y;
    private final double vx;
    private final double vy;
    private final double radio;
    private final int dano;
    private final boolean delJugador;
    private final GameImage sprite;
    private boolean activo;

    public Proyectil(
            double x,
            double y,
            double vx,
            double vy,
            double radio,
            int dano,
            boolean delJugador,
            GameImage sprite) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.radio = Math.max(2.0, radio);
        this.dano = Math.max(1, dano);
        this.delJugador = delJugador;
        this.sprite = sprite;
        this.activo = true;
    }

    public void update(List<Rectangle> muros) {
        if (!activo) {
            return;
        }
        x += vx;
        y += vy;

        if (x < -radio
                || x > ConstantesJuego.ANCHO_PANTALLA + radio
                || y < -radio
                || y > ConstantesJuego.ALTO_PANTALLA + radio) {
            activo = false;
            return;
        }

        if (muros != null) {
            Circle hitbox = circulo();
            for (Rectangle muro : muros) {
                if (muro != null && Collision.overlaps(hitbox, muro)) {
                    activo = false;
                    return;
                }
            }
        }
    }

    public boolean activo() {
        return activo;
    }

    public void desactivar() {
        this.activo = false;
    }

    public boolean delJugador() {
        return delJugador;
    }

    public int dano() {
        return dano;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double vx() {
        return vx;
    }

    public double vy() {
        return vy;
    }

    public double radio() {
        return radio;
    }

    public Circle circulo() {
        return new Circle(x, y, radio);
    }

    public void draw(GameCanvas canvas) {
        if (!activo || canvas == null) {
            return;
        }

        Color halo = delJugador ? COLOR_HALO_JUGADOR : COLOR_HALO_ENEMIGO;
        Color nucleo = delJugador ? COLOR_NUCLEO_JUGADOR : COLOR_NUCLEO_ENEMIGO;

        canvas.setColor(halo);
        canvas.drawLine(x, y, x - vx * 1.4, y - vy * 1.4);

        if (sprite != null && radio <= 6.5) {
            double anguloGrados = Math.toDegrees(Math.atan2(vy, vx));
            canvas.drawImageRotated(sprite, x, y, anguloGrados);
        } else {
            canvas.setColor(halo);
            canvas.fillCircle(x, y, radio + 1.5);
            canvas.setColor(nucleo);
            canvas.fillCircle(x, y, Math.max(2.0, radio - 1.5));
            canvas.setColor(Color.WHITE);
            canvas.fillCircle(x, y, Math.max(1.0, radio * 0.35));
        }
    }
}
