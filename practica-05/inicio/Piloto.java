package inicio;

import java.util.Locale;
import java.util.Objects;

/**
 * Representa a un piloto identificado de forma única por su callsign normalizado en mayúsculas.
 */
public final class Piloto {

    private final String callsign;
    private final String nombre;

    public Piloto(String callsign, String nombre) {
        if (callsign == null || callsign.isBlank()) {
            throw new IllegalArgumentException("El indicativo (callsign) es obligatorio.");
        }
        this.callsign = callsign.trim().toUpperCase(Locale.ROOT);
        this.nombre = nombre == null ? "" : nombre.trim();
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
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Piloto otro = (Piloto) obj;
        return Objects.equals(callsign, otro.callsign);
    }

    @Override
    public int hashCode() {
        return callsign.hashCode();
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", callsign, nombre);
    }
}
