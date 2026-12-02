package inicio;

import gamelab.graphics.GameImage;

/**
 * Suministro de arma pesada configurable que equipa la ametralladora en la nave.
 */
public final class CajaAmetralladora extends PowerUp {

    public static final double RADIO = 14.0;
    public static final int MUNICION_OTORGADA = 100;
    public static final int ESPERA_REAPARICION_FRAMES = 20 * 60;
    public static final int DURACION_REAPARICION_FRAMES = 5 * 60;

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

    /**
     * Gestiona el contador de reaparición cuando el jugador agota la munición especial
     * y no existe ninguna otra caja activa en el escenario.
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
        nave.equiparAmetralladora(municionOtorgada);
    }
}
