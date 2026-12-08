package soulknight;

import gamelab.geometry.Circle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

public final class OrbeBotin {

    public static final double RADIO_ORBE = 8.0;
    private static final double RAPIDEZ_IMAN = 5.4;

    private static final Color COLOR_ORO = new Color(255, 210, 55);
    private static final Color COLOR_ENERGIA = new Color(75, 195, 255);
    private static final Color COLOR_VIDA = new Color(245, 75, 95);

    private final TipoBotin tipo;
    private double x;
    private double y;
    private boolean recolectado;
    private double faseFlotacion;

    public OrbeBotin(TipoBotin tipo, double x, double y) {
        this.tipo = (tipo != null) ? tipo : TipoBotin.ORO;
        this.x = x;
        this.y = y;
        this.recolectado = false;
        this.faseFlotacion = (x + y) * 0.05;
    }

    public void update(Caballero caballero) {
        if (recolectado) {
            return;
        }
        faseFlotacion += 0.16;

        if (caballero == null || !caballero.estaVivo()) {
            return;
        }
        double dx = caballero.x() - x;
        double dy = caballero.y() - y;
        double dist = Math.hypot(dx, dy);

        if (dist <= ConstantesJuego.RADIO_IMAN_BOTIN && dist > 1e-9) {
            double paso = Math.min(dist, RAPIDEZ_IMAN);
            x += (dx / dist) * paso;
            y += (dy / dist) * paso;
        }
    }

    public boolean recolectado() {
        return recolectado;
    }

    public void marcarRecolectado() {
        this.recolectado = true;
    }

    public TipoBotin tipo() {
        return tipo;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public Circle circulo() {
        return new Circle(x, y, RADIO_ORBE);
    }

    public void draw(GameCanvas canvas, SpritesJuego sprites) {
        if (recolectado || canvas == null) {
            return;
        }

        double offsetY = Math.sin(faseFlotacion) * 2.5;
        Color colorTipo = switch (tipo) {
            case ORO -> COLOR_ORO;
            case ENERGIA -> COLOR_ENERGIA;
            case POCION_VIDA -> COLOR_VIDA;
        };

        canvas.setColor(colorTipo);
        canvas.drawCircle(x, y + offsetY, RADIO_ORBE + 2.0);

        GameImage sprite = (sprites != null) ? sprites.orbe() : null;
        if (sprite != null && tipo == TipoBotin.ENERGIA) {
            canvas.drawImage(sprite, x - sprite.width() / 2.0, y - sprite.height() / 2.0 + offsetY);
        } else {
            canvas.setColor(colorTipo);
            canvas.fillCircle(x, y + offsetY, RADIO_ORBE - 1.0);
            canvas.setColor(Color.WHITE);
            canvas.fillCircle(x - 2.0, y - 2.0 + offsetY, 2.0);
        }
    }
}
