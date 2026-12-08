package soulknight;

import gamelab.geometry.Rectangle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.Optional;

public final class Cofre {

    public static final double ANCHO_COFRE = 34.0;
    public static final double ALTO_COFRE = 28.0;
    public static final double RADIO_INTERACCION = 56.0;

    private static final Color COLOR_MADERA = new Color(135, 80, 40);
    private static final Color COLOR_MADERA_OSCURA = new Color(80, 46, 24);
    private static final Color COLOR_BORDE_ORO = new Color(235, 190, 65);
    private static final Color COLOR_AURA_CERRADO = new Color(120, 225, 255);

    private final double x;
    private final double y;
    private final TipoArma armaContenido;
    private boolean abierto;

    public Cofre(double x, double y, TipoArma armaContenido, boolean abierto) {
        this.x = x;
        this.y = y;
        this.armaContenido = (armaContenido != null) ? armaContenido : TipoArma.RIFLE_ASALTO;
        this.abierto = abierto;
    }

    public Cofre(double x, double y, TipoArma armaContenido) {
        this(x, y, armaContenido, false);
    }

    public Optional<TipoArma> abrir() {
        if (abierto) {
            return Optional.empty();
        }
        abierto = true;
        return Optional.of(armaContenido);
    }

    public boolean abierto() {
        return abierto;
    }

    public TipoArma armaContenido() {
        return armaContenido;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public Rectangle rectangulo() {
        return new Rectangle(x - ANCHO_COFRE / 2.0, y - ALTO_COFRE / 2.0, ANCHO_COFRE, ALTO_COFRE);
    }

    public boolean cercaDe(Caballero c) {
        if (c == null || !c.estaVivo()) {
            return false;
        }
        return Math.hypot(c.x() - x, c.y() - y) <= RADIO_INTERACCION;
    }

    public void draw(GameCanvas canvas, SpritesJuego sprites) {
        if (canvas == null) {
            return;
        }

        if (!abierto) {
            canvas.setColor(COLOR_AURA_CERRADO);
            canvas.drawCircle(x, y, 24.0);
        }

        GameImage sprite = (sprites != null) ? sprites.cofre() : null;
        if (sprite != null && !abierto) {
            canvas.drawImage(sprite, x - sprite.width() / 2.0, y - sprite.height() / 2.0);
            return;
        }

        double rx = x - ANCHO_COFRE / 2.0;
        double ry = y - ALTO_COFRE / 2.0;
        canvas.setColor(abierto ? COLOR_MADERA_OSCURA : COLOR_MADERA);
        canvas.fillRectangle(rx, ry, ANCHO_COFRE, ALTO_COFRE);
        canvas.setColor(COLOR_BORDE_ORO);
        canvas.drawRectangle(rx, ry, ANCHO_COFRE, ALTO_COFRE);
        if (!abierto) {
            canvas.fillRectangle(x - 3.0, y - 3.0, 6.0, 7.0);
        }
    }
}
