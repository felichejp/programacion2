package terminado;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validación y extracción con expresiones regulares precompiladas (Sesión 24).
 */
public final class ValidadorPiloto {

    // Patrones precompilados una sola vez para evitar recompilar la regex en cada llamada
    private static final Pattern PATRON_CALLSIGN = Pattern.compile("^[A-Z]{3}-\\d{2}$");
    private static final Pattern PATRON_LINEA_SEGURA =
            Pattern.compile("^([A-Z]{3}-\\d{2})\\s*;\\s*(\\d+)\\s*;\\s*(\\d+)$");

    private ValidadorPiloto() {
    }

    public static boolean esCallsignValido(String texto) {
        return texto != null && PATRON_CALLSIGN.matcher(texto).matches();
    }

    public static RegistroPuntuacion parsearLineaSegura(String linea) {
        if (linea == null) {
            throw new IllegalArgumentException(
                    "La línea no puede ser nula; se esperaba 'AAA-99 ; puntos ; destruidos'.");
        }

        Matcher matcher = PATRON_LINEA_SEGURA.matcher(linea.trim());
        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "Formato inválido (se esperaba 'AAA-99 ; puntos ; destruidos'): " + linea);
        }

        String callsign = matcher.group(1);
        int puntos = Integer.parseInt(matcher.group(2));
        int destruidos = Integer.parseInt(matcher.group(3));
        return new RegistroPuntuacion(callsign, puntos, destruidos);
    }
}
