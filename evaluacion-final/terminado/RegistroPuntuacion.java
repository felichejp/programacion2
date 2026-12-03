package terminado;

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
            (a, b) -> {
                int cmp = Integer.compare(b.asteroidesDestruidos(), a.asteroidesDestruidos());
                return cmp != 0 ? cmp : a.compareTo(b);
            };

    /**
     * Comparator por eficiencia:
     * 1. Mayor a menor puntosPorAsteroide().
     * 2. En caso de empate, mayor a menor puntos.
     * 3. Si persiste el empate, callsign en orden alfabético ascendente (A-Z).
     */
    public static final Comparator<RegistroPuntuacion> POR_EFICIENCIA =
            (a, b) -> {
                int cmpEficiencia = Double.compare(b.puntosPorAsteroide(), a.puntosPorAsteroide());
                if (cmpEficiencia != 0) {
                    return cmpEficiencia;
                }
                int cmpPuntos = Integer.compare(b.puntos(), a.puntos());
                if (cmpPuntos != 0) {
                    return cmpPuntos;
                }
                return a.callsign().compareTo(b.callsign());
            };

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

    /** Devuelve los puntos promedio obtenidos por asteroide destruido. */
    public double puntosPorAsteroide() {
        return (double) puntos / Math.max(1, asteroidesDestruidos);
    }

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
