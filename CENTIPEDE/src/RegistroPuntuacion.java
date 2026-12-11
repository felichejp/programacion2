import java.util.Comparator;
import java.util.Locale;
import java.util.Objects;

/**
 * Modelo de un récord histórico de puntuación.
 * Implementa Comparable para ordenamiento natural descendente por puntos y
 * provee Comparators alternativos por nivel alcanzado y enemigos eliminados.
 */
public final class RegistroPuntuacion implements Comparable<RegistroPuntuacion> {

    /** Comparador secundario: ordena de mayor a menor nivel alcanzado (desempata por puntos). */
    public static final Comparator<RegistroPuntuacion> POR_NIVEL =
            Comparator.comparingInt(RegistroPuntuacion::nivelAlcanzado).reversed()
                    .thenComparing(Comparator.naturalOrder());

    /** Comparador secundario: ordena de mayor a menor cantidad de bajas. */
    public static final Comparator<RegistroPuntuacion> POR_ENEMIGOS =
            Comparator.comparingInt(RegistroPuntuacion::enemigosEliminados).reversed()
                    .thenComparing(Comparator.naturalOrder());

    private final String callsign;
    private final int puntos;
    private final int nivelAlcanzado;
    private final int enemigosEliminados;

    public RegistroPuntuacion(String callsign, int puntos, int nivelAlcanzado, int enemigosEliminados) {
        if (callsign == null || callsign.isBlank()) {
            throw new IllegalArgumentException("El callsign no puede ser nulo ni vacío.");
        }
        if (puntos < 0 || nivelAlcanzado < 1 || enemigosEliminados < 0) {
            throw new IllegalArgumentException("Valores numéricos fuera de rango.");
        }
        this.callsign = callsign.trim().toUpperCase(Locale.ROOT);
        this.puntos = puntos;
        this.nivelAlcanzado = nivelAlcanzado;
        this.enemigosEliminados = enemigosEliminados;
    }

    public String callsign() { return callsign; }
    public int puntos() { return puntos; }
    public int nivelAlcanzado() { return nivelAlcanzado; }
    public int enemigosEliminados() { return enemigosEliminados; }

    /** Orden natural: mayor puntaje primero; en caso de empate, orden alfabético por iniciales. */
    @Override
    public int compareTo(RegistroPuntuacion otro) {
        Objects.requireNonNull(otro, "El registro a comparar no puede ser nulo.");
        int cmp = Integer.compare(otro.puntos, this.puntos);
        if (cmp != 0) return cmp;
        return this.callsign.compareTo(otro.callsign);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RegistroPuntuacion that)) return false;
        return puntos == that.puntos && nivelAlcanzado == that.nivelAlcanzado
                && enemigosEliminados == that.enemigosEliminados && callsign.equals(that.callsign);
    }

    @Override
    public int hashCode() {
        return Objects.hash(callsign, puntos, nivelAlcanzado, enemigosEliminados);
    }

    @Override
    public String toString() {
        return String.format("%s - %d pts (Nv.%d | %d bajas)", callsign, puntos, nivelAlcanzado, enemigosEliminados);
    }
}