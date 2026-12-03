package inicio;

/**
 * Funciones de cinemática, geometría vectorial y choque elástico 2D con masas.
 *
 * <p>Convención angular de GameLab: 0 grados apunta hacia arriba (0, -1) y los ángulos positivos
 * giran en sentido horario: u(theta) = (sin(theta), -cos(theta)).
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
     * Si la magnitud de (vx, vy) supera maxRapidez, reescala el vector conservando su dirección.
     */
    public static double[] limitarMagnitud(double vx, double vy, double maxRapidez) {
        double magnitud = Math.hypot(vx, vy);
        if (magnitud > maxRapidez && magnitud > 1e-9) {
            double escala = maxRapidez / magnitud;
            return new double[]{vx * escala, vy * escala};
        }
        return new double[]{vx, vy};
    }

    /** Devuelve el vector unitario de dirección {ux, uy} para un ángulo en grados. */
    public static double[] vectorDireccion(double anguloGrados) {
        double rad = Math.toRadians(anguloGrados);
        return new double[]{Math.sin(rad), -Math.cos(rad)};
    }

    /** Devuelve un vector velocidad de magnitud rapidez apuntando en anguloGrados. */
    public static double[] velocidadEnAngulo(double rapidez, double anguloGrados) {
        double[] u = vectorDireccion(anguloGrados);
        return new double[]{rapidez * u[0], rapidez * u[1]};
    }

    /** Obtiene el ángulo en [0, 360) correspondiente a un vector (vx, vy). */
    public static double anguloDeVector(double vx, double vy) {
        return normalizarAngulo(Math.toDegrees(Math.atan2(vx, -vy)));
    }

    /**
     * Paso 1: Resuelve el choque elástico 2D entre dos asteroides (a y b) con masas mA y mB.
     * Consulta la Sección 5 de Física Bidimensional (2D) del Videojuego Asteroids.
     */
    public static void rebotarAsteroides(Asteroide a, Asteroide b) {
        // TODO (Paso 1a): Calcula dx = b.x() - a.x(), dy = b.y() - a.y() y d = Math.hypot(dx, dy).
        // Si d > a.radio() + b.radio(), retorna. Calcula la normal unitaria (nx, ny) con salvaguarda si d <= 1e-6.
        double dx = b.x() - a.x();
        double dy = b.y() - a.y();
        double d = Math.hypot(dx, dy);
        double sumaRadios = a.radio() + b.radio();

        if (d > sumaRadios) {
            return;
        }

        double nx;
        double ny;
        if (d <= 1e-6) {
            // Salvaguarda para centros coincidentes: evita división entre cero (NaN).
            nx = 1.0;
            ny = 0.0;
        } else {
            nx = dx / d;
            ny = dy / d;
        }

        double mA = a.masa();
        double mB = b.masa();
        double masaTotal = mA + mB;

        // TODO (Paso 1b): Corrige el traslape posicional (sumaRadios - d) desplazando a y b en proporción inversa a sus masas.
        double solape = sumaRadios - d;
        if (solape > 0.0 && masaTotal > 1e-9) {
            double sepA = solape * (mB / masaTotal);
            double sepB = solape * (mA / masaTotal);
            a.desplazar(-nx * sepA, -ny * sepA);
            b.desplazar(nx * sepB, ny * sepB);
        }

        // TODO (Paso 1c): Calcula vn = (vxA - vxB) * nx + (vyA - vyB) * ny.
        // Si vn > 0, aplica el impulso j = 2 * vn / (mA + mB).
        double vn = (a.velocidadX() - b.velocidadX()) * nx + (a.velocidadY() - b.velocidadY()) * ny;
        if (vn > 0.0 && masaTotal > 1e-9) {
            double j = (2.0 * vn) / masaTotal;
            double nuevaVxA = a.velocidadX() - j * mB * nx;
            double nuevaVyA = a.velocidadY() - j * mB * ny;
            double nuevaVxB = b.velocidadX() + j * mA * nx;
            double nuevaVyB = b.velocidadY() + j * mA * ny;

            a.fijarVelocidad(nuevaVxA, nuevaVyA);
            b.fijarVelocidad(nuevaVxB, nuevaVyB);
        }
    }
}