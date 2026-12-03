package inicio;

import gamelab.graphics.GameImage;

/** Power-up que otorga escudo temporal a la nave. */
public final class EscudoExtra extends PowerUp {

    public static final double RADIO = 14.0;
    public static final int DURACION_ESCUDO_OTORGADO = 300; // 5 s a 60 FPS

    public EscudoExtra(double x, double y, GameImage sprite) {
        super(x, y, RADIO, sprite);
    }

    @Override
    public void aplicarA(Nave nave) {
        nave.activarEscudo(DURACION_ESCUDO_OTORGADO);
    }
}