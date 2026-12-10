package inicio;

import gamelab.graphics.Color;
import gamelab.graphics.GameImage;

/**
 * Mejora que equipa la ametralladora automática con munición especial.
 */
public final class CajaAmetralladora extends PowerUp {

    public static final double RADIO = 14.0;
    public static final int MUNICION_DEFECTO = 100;

    private final int municionOtorgada;

    public CajaAmetralladora(double x, double y, GameImage sprite) {
        this(x, y, sprite, MUNICION_DEFECTO);
    }

    public CajaAmetralladora(double x, double y, GameImage sprite, int municionOtorgada) {
        super(x, y, RADIO, sprite);
        this.municionOtorgada = Math.max(1, municionOtorgada);
    }

    @Override
    protected Color colorRespaldo() {
        return Color.YELLOW;
    }

    @Override
    public void aplicarA(NaveJugador nave) {
        nave.equiparAmetralladora(municionOtorgada);
    }
}
