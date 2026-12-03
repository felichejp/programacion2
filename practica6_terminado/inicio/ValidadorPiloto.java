package practica6_terminado.inicio;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validación y extracción con expresiones regulares precompiladas (Sesión 24).
 */
public final class ValidadorPiloto {

    private static final Pattern CALLSIGN = Pattern.compile("^[A-Z]{3}-\\d{2}$");
    private static final Pattern LINEA_PUNTUACION =
            Pattern.compile("^([A-Z]{3}-\\d{2})\\s*;\\s*(\\d+)\\s*;\\s*(\\d+)$");

    private ValidadorPiloto() {
    }

    public static boolean esCallsignValido(String texto) {
        return texto != null && CALLSIGN.matcher(texto).matches();
    }

    public static RegistroPuntuacion parsearLineaSegura(String linea) {
        if (linea == null) {
            throw new IllegalArgumentException("La línea de puntuación no puede ser nula.");
        }
        Matcher matcher = LINEA_PUNTUACION.matcher(linea);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Formato de puntuación inválido.");
        }
        try {
            return new RegistroPuntuacion(
                    matcher.group(1),
                    Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3)));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Los valores numéricos están fuera de rango.", e);
        }
    }
}