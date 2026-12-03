package inicio;

import java.util.regex.Pattern;
import java.util.regex.Matcher;
/**
 * Validación y extracción con expresiones regulares precompiladas (Sesión 24).
 */
public final class ValidadorPiloto {

    private static final Pattern PATRON_CALLSIGN = Pattern.compile("^[A-Z]{3}-\\d{2}$");
    private static final Pattern PATRON_LINEA = Pattern.compile("^([A-Z]{3}-\\d{2})\\s*;\\s*(\\d+)\\s*;\\s*(\\d+)$");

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
            throw new IllegalArgumentException("Línea inválida: null");
        }
        Matcher m = PATRON_LINEA.matcher(linea);
        if (!m.matches()) {
            throw new IllegalArgumentException("Línea inválida: " + linea);
        }
        try {
            String callsign = m.group(1);
            int puntos = Integer.parseInt(m.group(2));
            int asteroidesDestruidos = Integer.parseInt(m.group(3));
            return new RegistroPuntuacion(callsign, puntos, asteroidesDestruidos);
        }
        catch (Exception e) {
            throw new IllegalArgumentException("Línea inválida: " + linea + " | Error: " + e.getMessage(), e);
        }
    }
}