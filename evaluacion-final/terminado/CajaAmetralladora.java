package terminado;

import gamelab.graphics.GameImage;

/**
 * Caja de arma especial que otorga la ametralladora con 100 disparos grandes a alta cadencia.
 */
public final class CajaAmetralladora extends PowerUp {

    public static final double RADIO = 14.0;
    public static final int MUNICION_OTORGADA = 100;
    public static final int ESPERA_REAPARICION_FRAMES = 20 * 60; // 20 segundos a 60 FPS
    public static final int DURACION_REAPARICION_FRAMES = 5 * 60; // 5 segundos a 60 FPS

    private final int municionOtorgada;

    public CajaAmetralladora(double x, double y, GameImage sprite) {
        this(x, y, sprite, DURACION_EN_PANTALLA, MUNICION_OTORGADA);
    }

    public CajaAmetralladora(double x, double y, GameImage sprite, int duracionFrames) {
        this(x, y, sprite, duracionFrames, MUNICION_OTORGADA);
    }

    public CajaAmetralladora(double x, double y, GameImage sprite, int duracionFrames, int municionOtorgada) {
        super(x, y, RADIO, sprite, duracionFrames);
        this.municionOtorgada = Math.max(1, municionOtorgada);
    }

    public static int actualizarReaparicion(
            int framesSinAmetralladora,
            Nave nave,
            ContenedorPowerUps<PowerUp> contenedor,
            double x,
            double y,
            GameImage sprite) {
        if (nave.tieneAmetralladora()) {
            return 0;
        }
        for (PowerUp item : contenedor.activos()) {
            if (item instanceof CajaAmetralladora) {
                return 0;
            }
        }
        int nuevoContador = framesSinAmetralladora + 1;
        if (nuevoContador >= ESPERA_REAPARICION_FRAMES) {
            contenedor.agregar(new CajaAmetralladora(x, y, sprite, DURACION_REAPARICION_FRAMES));
            return 0;
        }
        return nuevoContador;
    }

    @Override
    public void aplicarA(Nave nave) {
        nave.equiparAmetralladora(municionOtorgada);
    }
}
