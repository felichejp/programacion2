package inicio;

import java.util.Comparator;
import java.util.Locale;
import java.util.Objects;

/**
 * Registro inmutable de puntuación con orden natural por puntos descendentes.
 */
public final class RegistroPuntuacion implements Comparable<RegistroPuntuacion> {

    public static final Comparator<RegistroPuntuacion> POR_CALLSIGN =
            Comparator.comparing(RegistroPuntuacion::callsign)
                    .thenComparing(Comparator.comparingInt(RegistroPuntuacion::puntos).reversed());

    public static final Comparator<RegistroPuntuacion> POR_ENEMIGOS_ELIMINADOS =
            Comparator.comparingInt(RegistroPuntuacion::enemigosEliminados).reversed()
                    .thenComparing(Comparator.naturalOrder());

    private final String callsign;
    private final int puntos;
    private final int enemigosEliminados;

    public RegistroPuntuacion(String callsign, int puntos, int enemigosEliminados) {
        if (callsign == null || callsign.isBlank()) {
            throw new IllegalArgumentException("El callsign no puede estar vacío.");
        }
        if (puntos < 0 || enemigosEliminados < 0) {
            throw new IllegalArgumentException("Puntos y enemigos eliminados no pueden ser negativos.");
        }
        this.callsign = callsign.trim().toUpperCase(Locale.ROOT);
        this.puntos = puntos;
        this.enemigosEliminados = enemigosEliminados;
    }

    public String callsign() {
        return callsign;
    }

    public int puntos() {
        return puntos;
    }

    public int enemigosEliminados() {
        return enemigosEliminados;
    }

    @Override
    public int compareTo(RegistroPuntuacion otro) {
        int cmpPuntos = Integer.compare(otro.puntos, this.puntos);
        if (cmpPuntos != 0) {
            return cmpPuntos;
        }
        int cmpEnemigos = Integer.compare(otro.enemigosEliminados, this.enemigosEliminados);
        if (cmpEnemigos != 0) {
            return cmpEnemigos;
        }
        return this.callsign.compareTo(otro.callsign);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof RegistroPuntuacion otro)) {
            return false;
        }
        return puntos == otro.puntos
                && enemigosEliminados == otro.enemigosEliminados
                && callsign.equals(otro.callsign);
    }

    @Override
    public int hashCode() {
        return Objects.hash(callsign, puntos, enemigosEliminados);
    }

    @Override
    public String toString() {
        return String.format("%s - %d pts (%d enemigos)", callsign, puntos, enemigosEliminados);
    }
}
