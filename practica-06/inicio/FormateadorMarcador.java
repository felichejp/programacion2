package inicio;

import java.util.Locale;
import java.util.Objects;

/**
 * Formatea textos del HUD respetando las convenciones numéricas del {@link Locale} indicado.
 */
public final class FormateadorMarcador {

    private FormateadorMarcador() {
    }

    /**
     * Genera la cadena resumen del piloto con separador de miles y porcentaje de precisión
     * adaptados a {@code locale} (usa {@link Locale#US} si se recibe {@code null}).
     */
    public static String formatearResumen(
            Locale locale,
            String callsign,
            int puntos,
            double precisionPorcentaje) {
        Locale configuracionRegional = Objects.requireNonNullElse(locale, Locale.US);
        return String.format(
                configuracionRegional,
                "PILOTO %s | PUNTOS %,d | PRECISION %.1f%%",
                callsign,
                puntos,
                precisionPorcentaje);
    }
}
