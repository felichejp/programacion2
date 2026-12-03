package inicio;

import gamelab.graphics.GameImage;

public final class EscudoExtra extends PowerUp {

    public static final double RADIO = 14.0;
    public static final int DURACION_ESCUDO_OTORGADO = 300; 

    public EscudoExtra(double x, double y, GameImage sprite) {
        super(x, y, RADIO, sprite);
    }

    public EscudoExtra(double x, double y, GameImage sprite, int duracionFrames) {
        super(x, y, RADIO, sprite, duracionFrames);
    }

    @Override
    public void aplicarA(Nave nave) {
        nave.activarEscudo(DURACION_ESCUDO_OTORGADO);
    }
}
