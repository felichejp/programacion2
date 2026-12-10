package inicio;

import java.util.Locale;
import java.util.Objects;

/**
 * Resultado de una partida: nombre, tiempo sobrevivido y peces descubiertos.
 * Se ordena de mejor a peor: más peces descubiertos, luego más tiempo, luego nombre.
 */
public final class RegistroPesca implements Comparable<RegistroPesca> {

    public static final int MAX_NOMBRE = 10;

    private final String nombre;
    private final double segundos;
    private final int pecesVistos;

    public RegistroPesca(String nombre, double segundos, int pecesVistos) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede ser nulo ni vacío.");
        }
        if (segundos < 0 || pecesVistos < 0) {
            throw new IllegalArgumentException("El tiempo y los peces vistos no pueden ser negativos.");
        }
        String limpio = nombre.trim().toUpperCase(Locale.ROOT);
        this.nombre = limpio.length() > MAX_NOMBRE ? limpio.substring(0, MAX_NOMBRE) : limpio;
        this.segundos = segundos;
        this.pecesVistos = pecesVistos;
    }

    public String nombre() {
        return nombre;
    }

    public double segundos() {
        return segundos;
    }

    public int pecesVistos() {
        return pecesVistos;
    }

    @Override
    public int compareTo(RegistroPesca otro) {
        int porPeces = Integer.compare(otro.pecesVistos, pecesVistos);
        if (porPeces != 0) {
            return porPeces;
        }
        int porTiempo = Double.compare(otro.segundos, segundos);
        if (porTiempo != 0) {
            return porTiempo;
        }
        return nombre.compareTo(otro.nombre);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof RegistroPesca otro)) {
            return false;
        }
        return pecesVistos == otro.pecesVistos
                && Double.compare(segundos, otro.segundos) == 0
                && nombre.equals(otro.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre, segundos, pecesVistos);
    }

    @Override
    public String toString() {
        return String.format("%s - %s - %d peces", nombre, RankingPesca.formatearTiempo(segundos), pecesVistos);
    }
}
