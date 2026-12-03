package inicio;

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

    /**
     * Paso 4: Si la nave no tiene ametralladora ni hay otra caja activa en el contenedor,
     * incrementa framesSinAmetralladora; al llegar a ESPERA_REAPARICION_FRAMES (1200 frames = 20 s)
     * agrega una nueva CajaAmetralladora con DURACION_REAPARICION_FRAMES (300 frames = 5 s) y retorna 0.
     */
    public static int actualizarReaparicion(
            int framesSinAmetralladora,
            Nave nave,
            ContenedorPowerUps<PowerUp> contenedor,
            double x,
            double y,
            GameImage sprite) {
        return actualizarReaparicion(
                framesSinAmetralladora, nave, contenedor, x, y, sprite, MUNICION_OTORGADA);
    }

    public static int actualizarReaparicion(
            int framesSinAmetralladora,
            Nave nave,
            ContenedorPowerUps<PowerUp> contenedor,
            double x,
            double y,
            GameImage sprite,
            int municionOtorgada) {
        if (nave.tieneAmetralladora()) {
            return 0;
        }
        for (PowerUp item : contenedor.activos()) {
            if (item instanceof CajaAmetralladora) {
                return 0;
            }
        }
        int siguiente = framesSinAmetralladora + 1;
        if (siguiente >= ESPERA_REAPARICION_FRAMES) {
            contenedor.agregar(new CajaAmetralladora(
                    x, y, sprite, DURACION_REAPARICION_FRAMES, municionOtorgada));
            return 0;
        }
        return siguiente;
    }

    @Override
    public void aplicarA(Nave nave) {
        nave.equiparAmetralladora(municionOtorgada);
    }
}