package practica6_terminado.inicio;

import java.util.Comparator;
import java.util.Objects;

/**
 * Registro inmutable de puntuación (Sesión 20: Comparable y Comparator).
 */
public final class RegistroPuntuacion implements Comparable<RegistroPuntuacion> {

    public static final Comparator<RegistroPuntuacion> POR_CALLSIGN =
            Comparator.comparing(RegistroPuntuacion::callsign)
                    .thenComparing(Comparator.comparingInt(RegistroPuntuacion::puntos).reversed());

    public static final Comparator<RegistroPuntuacion> POR_ASTEROIDES_DESTRUIDOS =
            Comparator.comparingInt(RegistroPuntuacion::asteroidesDestruidos).reversed()
                    .thenComparing(Comparator.naturalOrder());

    private final String callsign;
    private final int puntos;
    private final int asteroidesDestruidos;

    public RegistroPuntuacion(String callsign, int puntos, int asteroidesDestruidos) {
        if (!ValidadorPiloto.esCallsignValido(callsign)) {
            throw new IllegalArgumentException("El callsign tiene un formato inválido.");
        }
        if (puntos < 0 || asteroidesDestruidos < 0) {
            throw new IllegalArgumentException("La puntuación y los asteroides no pueden ser negativos.");
        }
        this.callsign = callsign;
        this.puntos = puntos;
        this.asteroidesDestruidos = asteroidesDestruidos;
    }

    public String callsign() {
        return callsign;
    }

    public int puntos() {
        return puntos;
    }

    public int asteroidesDestruidos() {
        return asteroidesDestruidos;
    }

    @Override
    public int compareTo(RegistroPuntuacion otro) {
        Objects.requireNonNull(otro, "El registro a comparar no puede ser nulo.");
        int porPuntos = Integer.compare(otro.puntos, puntos);
        if (porPuntos != 0) {
            return porPuntos;
        }
        int porAsteroides = Integer.compare(otro.asteroidesDestruidos, asteroidesDestruidos);
        return porAsteroides != 0 ? porAsteroides : callsign.compareTo(otro.callsign);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof RegistroPuntuacion)) {
            return false;
        }
        RegistroPuntuacion otro = (RegistroPuntuacion) obj;
        return puntos == otro.puntos
                && asteroidesDestruidos == otro.asteroidesDestruidos
                && callsign.equals(otro.callsign);
    }

    @Override
    public int hashCode() {
        return Objects.hash(callsign, puntos, asteroidesDestruidos);
    }

    @Override
    public String toString() {
        return String.format("%s - %d pts (%d asteroides)", callsign, puntos, asteroidesDestruidos);
    }
}