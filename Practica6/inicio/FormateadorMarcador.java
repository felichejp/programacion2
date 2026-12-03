package practicas.Practica6.inicio;


import java.util.Locale;

public final class FormateadorMarcador {

    private FormateadorMarcador() {
    }

    public static String formatearResumen(
            Locale locale,
            String callsign,
            int puntos,
            double precisionPorcentaje) {
        return String.format(
            locale,
            "PILOTO %s | PUNTOS %,d | PRECISION %.1f%%",
            callsign,
            puntos,
            precisionPorcentaje);
    }
}
