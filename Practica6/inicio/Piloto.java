package practicas.Practica6.inicio;

import java.util.Locale;
import java.util.Objects;

public final class Piloto {

    private final String callsign;
    private final String nombre;

    public Piloto(String callsign, String nombre) {
        if (callsign == null || callsign.isBlank()) {
            throw new IllegalArgumentException("El callsign no puede estar vacío.");
        }
        this.callsign = callsign.trim().toUpperCase(Locale.ROOT);
        this.nombre = Objects.requireNonNullElse(nombre, "").trim();
    }

    public String callsign() {
        return callsign;
    }

    public String nombre() {
        return nombre;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Piloto otro)) {
            return false;
        }
        return callsign.equals(otro.callsign);
    }

    @Override
    public int hashCode() {
        return callsign.hashCode();
    }

    @Override
    public String toString() {
        return callsign + " (" + nombre + ")";
    }
}