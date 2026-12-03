package inicio;

/**
 * Funciones de cinemática, geometría vectorial y choque elástico 2D con masas.
 */
public final class FisicaEspacial {

    private FisicaEspacial() {
    }

    public static double normalizarAngulo(double grados) {
        return ((grados % 360.0) + 360.0) % 360.0;
    }

    public static double limitarValor(double valor, double min, double max) {
        return Math.max(min, Math.min(max, valor));
    }

    public static double[] limitarMagnitud(double vx, double vy, double maxRapidez) {
        double magnitud = Math.hypot(vx, vy);
        if (magnitud > maxRapidez && magnitud > 1e-9) {
            double escala = maxRapidez / magnitud;
            return new double[]{vx * escala, vy * escala};
        }
        return new double[]{vx, vy};
    }

    public static double[] vectorDireccion(double anguloGrados) {
        double rad = Math.toRadians(anguloGrados);
        return new double[]{Math.sin(rad), -Math.cos(rad)};
    }

    public static double[] velocidadEnAngulo(double rapidez, double anguloGrados) {
        double[] u = vectorDireccion(anguloGrados);
        return new double[]{rapidez * u[0], rapidez * u[1]};
    }

    public static double anguloDeVector(double vx, double vy) {
        return normalizarAngulo(Math.toDegrees(Math.atan2(vx, -vy)));
    }

    /**
     * Paso 1: Resuelve el choque elástico 2D entre dos asteroides (a y b) con masas mA y mB.
     * Consulta la Sección 5 de docs/course/practicas-asteroids/fisica-2d-asteroids.md.
     */
    public static void rebotarAsteroides(Asteroide a, Asteroide b) {
        double dx = b.x() - a.x();
        double dy = b.y() - a.y();
        double d = Math.hypot(dx, dy);
        double sumaRadios = a.radio() + b.radio();

        // Corrección de traslape (siempre, aunque se alejen)
        double nx, ny;
        if (d <= 1e-6) {
            nx = 1.0; ny = 0.0;
        } else {
            nx = dx / d;
            ny = dy / d;
        }

        // Si hay traslape, separar posicionalmente en proporción inversa a la masa
        if (d < sumaRadios) {
            double overlap = sumaRadios - (d <= 1e-6 ? 0.0 : d);
            double mA = a.masa();
            double mB = b.masa();
            double totalMasa = mA + mB;
            double factorA = mB / totalMasa;
            double factorB = mA / totalMasa;
            a.fijarPosicion(a.x() - nx * overlap * factorA, a.y() - ny * overlap * factorA);
            b.fijarPosicion(b.x() + nx * overlap * factorB, b.y() + ny * overlap * factorB);
        } else {
            // No hay traslape: sin colisión ni cambio de velocidad
            return;
        }

        // Velocidad relativa en la normal
        double vn = (a.velocidadX() - b.velocidadX()) * nx + (a.velocidadY() - b.velocidadY()) * ny;

        // Si ya se alejan (vn <= 0), no aplicar impulso
        if (vn <= 0) {
            return;
        }

        double mA = a.masa();
        double mB = b.masa();
        double j = 2.0 * vn / (mA + mB);

        a.fijarVelocidad(a.velocidadX() - j * mB * nx, a.velocidadY() - j * mB * ny);
        b.fijarVelocidad(b.velocidadX() + j * mA * nx, b.velocidadY() + j * mA * ny);
    }
}