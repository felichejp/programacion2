import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utilidades de validación con expresiones regulares (Regex) y formateo localizado del HUD.
 */
public final class ValidadorJugador {
    // Exige exactamente 3 letras mayúsculas, un guion y 2 dígitos (ej. "UMH-26")
    private static final Pattern PATRON_CALLSIGN = Pattern.compile("^[A-Z]{3}-\\d{2}$");
    private static final Pattern PATRON_LINEA = Pattern.compile("^([A-Z]{3}-\\d{2})\\s*;\\s*(\\d+)\\s*;\\s*(\\d+)\\s*;\\s*(\\d+)$");

    private ValidadorJugador() {}

    public static boolean esCallsignValido(String texto) {
        return texto != null && PATRON_CALLSIGN.matcher(texto).matches();
    }

    public static RegistroPuntuacion parsearLineaSegura(String linea) {
        if (linea == null) {
            throw new IllegalArgumentException("La línea no puede ser nula.");
        }
        Matcher m = PATRON_LINEA.matcher(linea.trim());
        if (!m.matches()) {
            throw new IllegalArgumentException("Formato de línea inválido: " + linea);
        }
        return new RegistroPuntuacion(
                m.group(1),
                Integer.parseInt(m.group(2)),
                Integer.parseInt(m.group(3)),
                Integer.parseInt(m.group(4))
        );
    }
}