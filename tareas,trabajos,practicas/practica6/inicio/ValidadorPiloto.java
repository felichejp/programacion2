package inicio;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validación y extracción con expresiones regulares precompiladas (Sesión 24).
 */
public final class ValidadorPiloto {

    private static final Pattern PATRON_CALLSIGN = Pattern.compile("^[A-Z]{3}-\\d{2}$");
    private static final Pattern PATRON_LINEA_RANKING =
            Pattern.compile("^([A-Z]{3}-\\d{2})\\s*;\\s*(\\d+)\\s*;\\s*(\\d+)$");

    private ValidadorPiloto() {
    }

    public static boolean esCallsignValido(String texto) {
        // TODO (Paso 1): Compila el patrón ^[A-Z]{3}-\d{2}$ y verifica matches().
        return texto != null && PATRON_CALLSIGN.matcher(texto).matches();
    }

    public static RegistroPuntuacion parsearLineaSegura(String linea) {
        // TODO (Paso 2): Usa grupos de captura ^([A-Z]{3}-\d{2})\s*;\s*(\d+)\s*;\s*(\d+)$
        // para extraer callsign, puntos y asteroidesDestruidos.
        if (linea == null) {
            throw new IllegalArgumentException("La línea de ranking no puede ser nula.");
        }
        Matcher matcher = PATRON_LINEA_RANKING.matcher(linea.trim());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Formato de línea inválido: " + linea);
        }
        String callsign = matcher.group(1);
        int puntos = Integer.parseInt(matcher.group(2));
        int asteroidesDestruidos = Integer.parseInt(matcher.group(3));
        return new RegistroPuntuacion(callsign, puntos, asteroidesDestruidos);
    }
}