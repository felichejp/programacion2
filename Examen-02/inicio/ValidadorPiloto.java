package inicio;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validación y extracción con expresiones regulares precompiladas (Sesión 24).
 */
public final class ValidadorPiloto {

    private static final Pattern PATRON_CALLSIGN =
            Pattern.compile("^[A-Z]{3}-\\d{2}$");

    private static final Pattern PATRON_LINEA =
            Pattern.compile("^([A-Z]{3}-\\d{2})\\s*;\\s*(\\d+)\\s*;\\s*(\\d+)$");

    private ValidadorPiloto() {
    }

    public static boolean esCallsignValido(String texto) {
        return texto != null && PATRON_CALLSIGN.matcher(texto).matches();
    }

    public static RegistroPuntuacion parsearLineaSegura(String linea) {
        if (linea == null) {
            throw new IllegalArgumentException("La línea no puede ser nula.");
        }
        Matcher m = PATRON_LINEA.matcher(linea.trim());
        if (!m.matches()) {
            throw new IllegalArgumentException("Línea con formato inválido: " + linea);
        }
        try {
            return new RegistroPuntuacion(
                    m.group(1), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)));
        } catch (NumberFormatException e) { // números fuera del rango de int
            throw new IllegalArgumentException("Número fuera de rango en la línea: " + linea, e);
        }
    }
}