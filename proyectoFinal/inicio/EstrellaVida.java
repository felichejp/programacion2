package inicio;

import gamelab.graphics.Color;
import gamelab.graphics.GameImage;

/**
 * Mejora que otorga +1 vida al jugador.
 */
public final class EstrellaVida extends PowerUp {

    public static final double RADIO = 12.0;

    public EstrellaVida(double x, double y, GameImage sprite) {
        super(x, y, RADIO, sprite);
    }

    @Override
    protected Color colorRespaldo() {
        return Color.GREEN;
    }

    @Override
    public void aplicarA(NaveJugador nave) {
        nave.ganarVida();
    }
}
