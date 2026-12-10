package inicio;

import gamelab.graphics.Color;
import gamelab.graphics.GameImage;

/**
 * Mejora que activa un escudo protector temporal sobre la nave.
 */
public final class MejoraEscudo extends PowerUp {

    public static final double RADIO = 13.0;
    public static final int DURACION_ESCUDO_FRAMES = 240; // 4 segundos a 60 FPS

    public MejoraEscudo(double x, double y, GameImage sprite) {
        super(x, y, RADIO, sprite);
    }

    @Override
    protected Color colorRespaldo() {
        return new Color(0, 220, 255);
    }

    @Override
    public void aplicarA(NaveJugador nave) {
        nave.activarEscudo(DURACION_ESCUDO_FRAMES);
    }
}
