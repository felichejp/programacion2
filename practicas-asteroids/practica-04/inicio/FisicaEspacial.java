package inicio;

/**
 * Funciones de cinemática, geometría vectorial y choque elástico 2D con masas.
 */
public final class FisicaEspacial {

    private static final double EPSILON_DISTANCIA = 1e-6;

    private FisicaEspacial() {
    }

    public static double normalizarAngulo(double grados) {
        return ((grados % 360.0) + 360.0) % 360.0;
    }

    public static double limitarValor(double valor, double min, double max) {
        return Math.max(min, Math.min(max, valor));
    }

    public static double[] limitarMagnitud(double vx, double vy, double maxRapidez) {
        if (maxRapidez < 0.0) {
            throw new IllegalArgumentException("La rapidez máxima no puede ser negativa: " + maxRapidez);
        }

        double magnitudActual = Math.hypot(vx, vy);
        if (magnitudActual > maxRapidez && magnitudActual > 0.0) {
            double factorEscala = maxRapidez / magnitudActual;
            return new double[]{vx * factorEscala, vy * factorEscala};
        }
        return new double[]{vx, vy};
    }

    public static double[] vectorDireccion(double anguloGrados) {
        double anguloRadianes = Math.toRadians(anguloGrados);
        return new double[]{Math.sin(anguloRadianes), -Math.cos(anguloRadianes)};
    }

    public static double[] velocidadEnAngulo(double rapidez, double anguloGrados) {
        double[] u = vectorDireccion(anguloGrados);
        return new double[]{rapidez * u[0], rapidez * u[1]};
    }

    public static double anguloDeVector(double vx, double vy) {
        double yInvertida = (vy == 0.0) ? 0.0 : -vy;
        return normalizarAngulo(Math.toDegrees(Math.atan2(vx, yInvertida)));
    }

    /**
     * Resuelve el choque elástico 2D entre dos asteroides (a y b) con masas mA y mB.
     */
    public static void rebotarAsteroides(Asteroide a, Asteroide b) {
        if (a == null || b == null || a == b) {
            return;
        }

        double dx = b.x() - a.x();
        double dy = b.y() - a.y();
        double distancia = Math.hypot(dx, dy);
        double sumaRadios = a.radio() + b.radio();
        if (distancia > sumaRadios) {
            return;
        }

        double nx = (distancia > EPSILON_DISTANCIA) ? dx / distancia : 1.0;
        double ny = (distancia > EPSILON_DISTANCIA) ? dy / distancia : 0.0;

        double masaTotal = a.masa() + b.masa();
        double solape = sumaRadios - distancia;
        if (solape > 0.0) {
            corregirTraslape(a, b, nx, ny, solape, masaTotal);
        }

        double velocidadNormalRelativa = (a.velocidadX() - b.velocidadX()) * nx
                + (a.velocidadY() - b.velocidadY()) * ny;
        if (velocidadNormalRelativa > 0.0) {
            aplicarImpulsoElastico(a, b, nx, ny, velocidadNormalRelativa, masaTotal);
        }
    }

    private static void corregirTraslape(
            Asteroide a, Asteroide b, double nx, double ny, double solape, double masaTotal) {
        double desplazamientoA = solape * (b.masa() / masaTotal);
        double desplazamientoB = solape * (a.masa() / masaTotal);
        a.desplazar(-nx * desplazamientoA, -ny * desplazamientoA);
        b.desplazar(nx * desplazamientoB, ny * desplazamientoB);
    }

    private static void aplicarImpulsoElastico(
            Asteroide a, Asteroide b, double nx, double ny, double velocidadNormal, double masaTotal) {
        double impulso = (2.0 * velocidadNormal) / masaTotal;
        a.fijarVelocidad(
                a.velocidadX() - (impulso * b.masa()) * nx,
                a.velocidadY() - (impulso * b.masa()) * ny);
        b.fijarVelocidad(
                b.velocidadX() + (impulso * a.masa()) * nx,
                b.velocidadY() + (impulso * a.masa()) * ny);
    }
}
