package terminado;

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
        // Se pasa un Locale explícito para que miles y decimales no dependan del idioma del sistema operativo
        Locale localeEfectivo = (locale != null) ? locale : Locale.US;
        return String.format(
                localeEfectivo,
                "PILOTO %s | PUNTOS %,d | PRECISION %.1f%%",
                callsign,
                puntos,
                precisionPorcentaje);
    }
}
