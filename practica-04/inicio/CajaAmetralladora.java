package inicio;

import gamelab.graphics.GameImage;

/**
 * Suministro de arma pesada que concede disparos automáticos de mayor radio.
 */
public final class CajaAmetralladora extends PowerUp {

    public static final double RADIO = 14.0;
    public static final int MUNICION_OTORGADA = 100;
    public static final int ESPERA_REAPARICION_FRAMES = 20 * 60;
    public static final int DURACION_REAPARICION_FRAMES = 5 * 60;

    public CajaAmetralladora(double x, double y, GameImage sprite) {
        super(x, y, RADIO, sprite);
    }

    public CajaAmetralladora(double x, double y, GameImage sprite, int duracionFrames) {
        super(x, y, RADIO, sprite, duracionFrames);
    }

    /**
     * Controla el temporizador de reaparición: cuando la nave no tiene munición especial ni
     * existe otra caja activa en escena, cuenta hasta ESPERA_REAPARICION_FRAMES y genera una nueva.
     */
    public static int actualizarReaparicion(
            int framesSinAmetralladora,
            Nave nave,
            ContenedorPowerUps<PowerUp> contenedor,
            double x,
            double y,
            GameImage sprite) {
        boolean hayCajaActiva = contenedor.activos().stream()
                .anyMatch(CajaAmetralladora.class::isInstance);
        if (nave.tieneAmetralladora() || hayCajaActiva) {
            return 0;
        }
        int acumulado = framesSinAmetralladora + 1;
        if (acumulado < ESPERA_REAPARICION_FRAMES) {
            return acumulado;
        }
        contenedor.agregar(new CajaAmetralladora(x, y, sprite, DURACION_REAPARICION_FRAMES));
        return 0;
    }

    @Override
    public void aplicarA(Nave nave) {
        nave.equiparAmetralladora(MUNICION_OTORGADA);
    }
}
