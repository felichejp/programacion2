package practicas.Practica6.inicio;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ValidadorPiloto {

    public record RegistroPiloto(String callsign, int puntos, int asteroidesDestruidos) {
    }

    private static final Pattern PATRON_CALLSIGN = Pattern.compile("^[A-Z]{3}-\\d{2}$");

    private static final Pattern PATRON_LINEA = Pattern.compile("^\\s*([A-Z]{3}-\\d{2})\\s*;\\s*(\\d+)\\s*;\\s*(\\d+)\\s*$");

    public static boolean esCallsignValido(String callsign) {
        if (callsign == null) {
            return false;
        }
        return PATRON_CALLSIGN.matcher(callsign).matches();
    }

    public static RegistroPiloto parsearLineaSegura(String linea) {
        if (linea == null) {
            return null;
        }
        Matcher matcher = PATRON_LINEA.matcher(linea);
        if (matcher.matches()) {
            String callsign = matcher.group(1);
            int puntos = Integer.parseInt(matcher.group(2));
            int asteroides = Integer.parseInt(matcher.group(3));
            return new RegistroPiloto(callsign, puntos, asteroides);
        }
        return null;
    }
}