package inicio;

import java.util.Locale;

/**
 * Formateador del marcador HUD dependiente de Locale.
 */
public final class FormateadorMarcador {

    private FormateadorMarcador() {
    }

    public static String formatearResumen(
            Locale locale,
            String callsign,
            int puntos,
            double precisionPorcentaje) {
        Locale loc = (locale != null) ? locale : Locale.US;
        String piloto = (callsign != null && !callsign.isBlank()) ? callsign : "---";
        return String.format(loc, "PILOTO %s | PUNTOS %,d | PRECISION %.1f%%",
                piloto, puntos, precisionPorcentaje);
    }
}
