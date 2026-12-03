package inicio;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validación de indicativos y extracción segura de registros con expresiones regulares compiladas.
 */
public final class ValidadorPiloto {

    private static final Pattern PATRON_CALLSIGN = Pattern.compile("^[A-Z]{3}-\\d{2}$");
    private static final Pattern PATRON_REGISTRO =
            Pattern.compile("^([A-Z]{3}-\\d{2})\\s*;\\s*(\\d+)\\s*;\\s*(\\d+)$");

    private ValidadorPiloto() {
    }

    /** Verifica si el texto cumple exactamente el formato {@code AAA-99}. */
    public static boolean esCallsignValido(String texto) {
        if (texto == null) {
            return false;
        }
        return PATRON_CALLSIGN.matcher(texto).matches();
    }

    /**
     * Analiza una línea con formato {@code AAA-99 ; puntos ; destruidos} mediante grupos
     * de captura; lanza {@link IllegalArgumentException} si no coincide.
     */
    public static RegistroPuntuacion parsearLineaSegura(String linea) {
        if (linea == null) {
            throw new IllegalArgumentException(
                    "Entrada nula: se requiere el formato 'AAA-99 ; puntos ; destruidos'.");
        }
        Matcher coincidencia = PATRON_REGISTRO.matcher(linea.trim());
        if (!coincidencia.matches()) {
            throw new IllegalArgumentException(
                    "Línea con formato inválido (esperado 'AAA-99 ; puntos ; destruidos'): " + linea);
        }
        String indicativo = coincidencia.group(1);
        int puntaje = Integer.parseInt(coincidencia.group(2));
        int asteroides = Integer.parseInt(coincidencia.group(3));
        return new RegistroPuntuacion(indicativo, puntaje, asteroides);
    }
}
