package inicio;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validación y extracción con expresiones regulares precompiladas (Sesión 24).
 */
public final class ValidadorPiloto {

    private ValidadorPiloto() {
    }

    public static boolean esCallsignValido(String texto) {
        // TODO (Paso 1): Compila el patrón ^[A-Z]{3}-\d{2}$ y verifica matches().

        // boolean valido = 

        return texto.matches("^[A-Z]{3}-\\d{2}$");
    }

    private static final Pattern LINEA_SEGURA = 
        Pattern.compile("^([A-Z]{3}-\\d{2})\\s*;\\s*(\\d+)\\s*;\\s*(\\d+)$");

    public static RegistroPuntuacion parsearLineaSegura(String linea) {
    if (linea == null) {
        return null; // o lanza IllegalArgumentException si tu enunciado lo pide
    }
    Matcher m = LINEA_SEGURA.matcher(linea);
    if (!m.matches()) {
        return null;
    }
    return new RegistroPuntuacion(
            m.group(1),
            Integer.parseInt(m.group(2)),
            Integer.parseInt(m.group(3)));
} 
}