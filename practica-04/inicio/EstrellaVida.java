package inicio;

import gamelab.graphics.GameImage;

/**
 * Ítem recolectable que suma una vida adicional al recogerlo.
 */
public final class EstrellaVida extends PowerUp {

    public static final double RADIO = 12.0;

    public EstrellaVida(double x, double y, GameImage sprite) {
        super(x, y, RADIO, sprite);
    }

    @Override
    public void aplicarA(Nave nave) {
        nave.ganarVida();
    }
}
