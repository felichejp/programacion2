package inicio;

/**
 * Utilidades de cinemática y trigonometría en 2D para el plano de juego (800 x 600).
 * Convención angular: 0 grados apunta hacia arriba (-Y) y crece en sentido horario.
 */
public final class FisicaEspacial {

    private static final double VUELTA_COMPLETA = 360.0;
    private static final double TOLERANCIA_CERO = 1e-9;

    private FisicaEspacial() {
    }

    /** Ajusta cualquier ángulo en grados para ubicarlo dentro del rango [0.0, 360.0). */
    public static double normalizarAngulo(double grados) {
        double resto = grados % VUELTA_COMPLETA;
        return resto < 0.0 ? resto + VUELTA_COMPLETA : resto;
    }

    /** Acota un valor numérico dentro de los límites cerrados [min, max]. */
    public static double limitarValor(double valor, double min, double max) {
        if (valor < min) {
            return min;
        }
        return valor > max ? max : valor;
    }

    /**
     * Si la norma del vector (vx, vy) rebasa maxRapidez, lo recorta manteniendo su orientación.
     */
    public static double[] limitarMagnitud(double vx, double vy, double maxRapidez) {
        double normaCuadrada = vx * vx + vy * vy;
        if (normaCuadrada <= maxRapidez * maxRapidez) {
            return new double[]{vx, vy};
        }
        double norma = Math.sqrt(normaCuadrada);
        if (norma <= TOLERANCIA_CERO) {
            return new double[]{vx, vy};
        }
        double factor = maxRapidez / norma;
        return new double[]{vx * factor, vy * factor};
    }

    /**
     * Calcula el vector unitario {ux, uy} asociado a un ángulo en grados.
     * En coordenadas de pantalla, 0 grados equivale al vector (0, -1).
     */
    public static double[] vectorDireccion(double anguloGrados) {
        double radianes = Math.toRadians(anguloGrados);
        double compX = Math.sin(radianes);
        double compY = -Math.cos(radianes);
        return new double[]{compX, compY};
    }

    /** Construye el vector velocidad con la rapidez y orientación indicadas. */
    public static double[] velocidadEnAngulo(double rapidez, double anguloGrados) {
        double[] direccion = vectorDireccion(anguloGrados);
        return new double[]{direccion[0] * rapidez, direccion[1] * rapidez};
    }

    /**
     * Determina el ángulo normalizado en [0, 360) correspondiente al vector (vx, vy).
     */
    public static double anguloDeVector(double vx, double vy) {
        double anguloRad = Math.atan2(vx, -vy);
        return normalizarAngulo(Math.toDegrees(anguloRad));
    }
}
