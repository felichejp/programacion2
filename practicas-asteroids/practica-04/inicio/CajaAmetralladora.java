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

    public CajaAmetralladora(double x, double y, GameImage sprite) {
        super(x, y, RADIO, sprite);
    }

    public CajaAmetralladora(double x, double y, GameImage sprite, int duracionFrames) {
        super(x, y, RADIO, sprite, duracionFrames);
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
        if (nave == null || contenedor == null) {
            throw new IllegalArgumentException("La nave y el contenedor no pueden ser nulos.");
        }

        // Mientras tenga el arma equipada o exista ya una caja en el espacio, el conteo permanece en cero
        if (nave.tieneAmetralladora() || hayCajaActiva(contenedor)) {
            return 0;
        }

        int nuevoContador = framesSinAmetralladora + 1;
        if (nuevoContador >= ESPERA_REAPARICION_FRAMES) {
            contenedor.agregar(new CajaAmetralladora(x, y, sprite, DURACION_REAPARICION_FRAMES));
            return 0;
        }
        return nuevoContador;
    }

    private static boolean hayCajaActiva(ContenedorPowerUps<PowerUp> contenedor) {
        for (PowerUp item : contenedor.activos()) {
            if (item instanceof CajaAmetralladora) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void aplicarA(Nave nave) {
        nave.equiparAmetralladora(MUNICION_OTORGADA);
    }
}
