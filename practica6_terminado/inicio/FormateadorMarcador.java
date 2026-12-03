package practica6_terminado.inicio;

import java.util.Locale;

/**
 * Formateador de estadísticas del HUD y marcador dependiente de Locale (Sesión 24).
 */
public final class FormateadorMarcador {

    private FormateadorMarcador() {
    }

    public static String formatearResumen(
            Locale locale,
            String callsign,
            int puntos,
            double precisionPorcentaje) {
        Locale localeEfectivo = locale == null ? Locale.US : locale;
        return String.format(
                localeEfectivo,
                "PILOTO %s | PUNTOS %,d | PRECISION %.1f%%",
                callsign,
                puntos,
                precisionPorcentaje);
    }
}