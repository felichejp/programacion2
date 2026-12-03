package inicio;

import java.util.Comparator;
import java.util.Locale;

/**
 * Ficha inmutable de puntuación de un piloto (Sesión 20: Comparable y Comparator).
 *
 * <p>Orden natural ({@link #compareTo}): mayor puntaje primero y, en caso de empate,
 * orden alfabético ascendente por {@code callsign}.
 */
public record RegistroPuntuacion(
        String callsign,
        int puntos,
        int asteroidesDestruidos
) implements Comparable<RegistroPuntuacion> {

    /** Comparator alternativo: orden alfabético ascendente por callsign (desempate por orden natural). */
    public static final Comparator<RegistroPuntuacion> POR_CALLSIGN =
            Comparator.comparing(RegistroPuntuacion::callsign)
                    .thenComparing(Comparator.naturalOrder());

    /** Comparator alternativo: mayor cantidad de asteroides destruidos primero (desempate por orden natural). */
    public static final Comparator<RegistroPuntuacion> POR_ASTEROIDES_DESTRUIDOS =
            Comparator.comparingInt(RegistroPuntuacion::asteroidesDestruidos)
                    .reversed()
                    .thenComparing(Comparator.naturalOrder());

    public RegistroPuntuacion {
        if (callsign == null || callsign.isBlank()) {
            throw new IllegalArgumentException("El callsign no puede estar vacío.");
        }
        if (puntos < 0) {
            throw new IllegalArgumentException("Los puntos no pueden ser negativos: " + puntos);
        }
        if (asteroidesDestruidos < 0) {
            throw new IllegalArgumentException(
                    "Los asteroides destruidos no pueden ser negativos: " + asteroidesDestruidos);
        }
        callsign = callsign.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Paso 1: Orden natural del torneo:
     * 1. Mayor puntaje primero (Integer.compare evita desbordamientos al restar).
     * 2. En caso de empate, callsign ascendente de A a Z.
     */
    @Override
    public int compareTo(RegistroPuntuacion otro) {
        int cmpPuntos = Integer.compare(otro.puntos, this.puntos);
        if (cmpPuntos != 0) {
            return cmpPuntos;
        }
        return this.callsign.compareTo(otro.callsign);
    }

    public String aLineaCsv() {
        return callsign + "," + puntos + "," + asteroidesDestruidos;
    }
}
