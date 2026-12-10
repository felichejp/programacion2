package inicio;



import java.util.Locale;
import java.util.Objects;

/**
 * Identidad de un piloto por su indicativo (callsign) normalizado (Sesión 17: equals y hashCode).
 */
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

    /**
     * Devuelve el indicativo del piloto.
     *
     * @return el indicativo del piloto.
     */
    public String callsign() {
        return callsign;
    }

    public String nombre() {
        return nombre;
    }
//aqui esta el punto numero 1 de la explicacion, que es el equals y hashcode, que se implementa en la clase piloto, para que dos pilotos sean iguales si tienen el mismo callsign, y el hashcode se genera a partir del callsign.
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Piloto other)) {
            return false;
        }
        return Objects.equals(this.callsign, other.callsign);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(callsign);
    }

    @Override
    public String toString() {
        return callsign + " (" + nombre + ")";
    }
}
