package inicio;

import java.util.Comparator;
import java.util.Locale;

/**
 * Registro inmutable con el resultado de una partida.
 * Su orden natural prioriza mayor puntaje y desempata alfabéticamente por callsign.
 */
public record RegistroPuntuacion(
        String callsign,
        int puntos,
        int asteroidesDestruidos
) implements Comparable<RegistroPuntuacion> {

    /** Criterio alternativo de ordenamiento alfabético ascendente por indicativo. */
    public static final Comparator<RegistroPuntuacion> POR_CALLSIGN =
            Comparator.comparing(RegistroPuntuacion::callsign)
                    .thenComparing(Comparator.naturalOrder());

    /** Criterio alternativo que prioriza mayor número de asteroides destruidos. */
    public static final Comparator<RegistroPuntuacion> POR_ASTEROIDES_DESTRUIDOS =
            Comparator.comparingInt(RegistroPuntuacion::asteroidesDestruidos)
                    .reversed()
                    .thenComparing(Comparator.naturalOrder());

    private static final Comparator<RegistroPuntuacion> ORDEN_NATURAL =
            Comparator.comparingInt(RegistroPuntuacion::puntos)
                    .reversed()
                    .thenComparing(RegistroPuntuacion::callsign);

    public RegistroPuntuacion {
        if (callsign == null || callsign.isBlank()) {
            throw new IllegalArgumentException("El indicativo no puede quedar vacío.");
        }
        if (puntos < 0) {
            throw new IllegalArgumentException("El puntaje no puede ser negativo: " + puntos);
        }
        if (asteroidesDestruidos < 0) {
            throw new IllegalArgumentException(
                    "El conteo de asteroides destruidos no puede ser negativo: " + asteroidesDestruidos);
        }
        callsign = callsign.trim().toUpperCase(Locale.ROOT);
    }

    @Override
    public int compareTo(RegistroPuntuacion otro) {
        return ORDEN_NATURAL.compare(this, otro);
    }

    /** Serializa el registro como línea CSV simple. */
    public String aLineaCsv() {
        return String.format("%s,%d,%d", callsign, puntos, asteroidesDestruidos);
    }
}
