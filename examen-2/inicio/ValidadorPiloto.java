package inicio;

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

    public static RegistroPuntuacion parsearLineaSegura(String linea) {
        // TODO (Paso 2): Usa grupos de captura ^([A-Z]{3}-\d{2})\s*;\s*(\d+)\s*;\s*(\d+)$
        // para extraer callsign, puntos y asteroidesDestruidos.
        if (linea.matches("^([A-Z]{3}-\\d{2})\\s*;\\s*(\\d+)\\s*;\\s*(\\d+)$")){
            linea.split(";");
        }
        throw new IllegalArgumentException("No implementado");
    }
}