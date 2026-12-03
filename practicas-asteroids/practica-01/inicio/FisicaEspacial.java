package inicio;

/**
 * Funciones de cinemática y geometría vectorial en 2D para el espacio de pantalla (800 x 600).
 *
 * <p>Consulta las ecuaciones en la guía de Física Bidimensional (2D) de Asteroids.
 */
public final class FisicaEspacial {

    private FisicaEspacial() {
    }

    /** Normaliza cualquier ángulo en grados al intervalo [0.0, 360.0). */
    public static double normalizarAngulo(double grados) {
        return ((grados % 360.0) + 360.0) % 360.0;
    }

    /** Restringe un escalar al intervalo cerrado [min, max]. */
    public static double limitarValor(double valor, double min, double max) {
        return Math.max(min, Math.min(max, valor));
    }

    /**
     * Paso 1: Si la magnitud de (vx, vy) supera maxRapidez, reescala el vector conservando su dirección.
     */
    public static double[] limitarMagnitud(double vx, double vy, double maxRapidez) {
        if (maxRapidez < 0.0) {
            throw new IllegalArgumentException("La rapidez máxima no puede ser negativa: " + maxRapidez);
        }

        double magnitudActual = Math.hypot(vx, vy);
        // Solo reescalamos si supera el tope y el vector no es nulo (evita división entre cero)
        if (magnitudActual > maxRapidez && magnitudActual > 0.0) {
            double factorEscala = maxRapidez / magnitudActual;
            return new double[]{vx * factorEscala, vy * factorEscala};
        }
        return new double[]{vx, vy};
    }

    /**
     * Paso 2: Devuelve el vector unitario de dirección {ux, uy} para un ángulo en grados.
     * En GameLab 0 grados apunta hacia arriba (-y) y crece en sentido horario: u = (sin(rad), -cos(rad)).
     */
    public static double[] vectorDireccion(double anguloGrados) {
        double anguloRadianes = Math.toRadians(anguloGrados);
        return new double[]{Math.sin(anguloRadianes), -Math.cos(anguloRadianes)};
    }

    /** Devuelve un vector velocidad de magnitud rapidez apuntando en anguloGrados. */
    public static double[] velocidadEnAngulo(double rapidez, double anguloGrados) {
        double[] u = vectorDireccion(anguloGrados);
        return new double[]{rapidez * u[0], rapidez * u[1]};
    }

    /**
     * Paso 3: Obtiene el ángulo en [0, 360) correspondiente a un vector (vx, vy) usando Math.atan2(vx, -vy).
     */
    public static double anguloDeVector(double vx, double vy) {
        // Evita el -0.0 de IEEE 754 cuando vy es 0.0 para que el vector nulo (0, 0) devuelva 0.0°
        double yInvertida = (vy == 0.0) ? 0.0 : -vy;
        double anguloGrados = Math.toDegrees(Math.atan2(vx, yInvertida));
        return normalizarAngulo(anguloGrados);
    }
}
