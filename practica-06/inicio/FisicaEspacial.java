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
        double d = Math.hypot(b.x() - a.x(), b.y() - a.y());
        if(d > a.radio() + b.radio()) {
            return;
        }

        double nx;
        double ny;
        if(d <= 1e-6) {
            nx = 1.0;
            ny = 0.0;
        } 
        else {
            nx = (b.x() - a.x()) / d;
            ny = (b.y() - a.y()) / d;
        }

        double movA = (a.radio() + b.radio() - d) * (b.masa() / (a.masa() + b.masa()));
        double movB = (a.radio() + b.radio() - d) * (a.masa() / (a.masa() + b.masa()));
        a.fijarPosicion(a.x() - movA * nx, a.y() - movA * ny);
        b.fijarPosicion(b.x() + movB * nx, b.y() + movB * ny);

        double velocidadRelativaNormal = (a.velocidadX() - b.velocidadX()) * nx + (a.velocidadY() - b.velocidadY()) * ny;
        if (velocidadRelativaNormal <= 0) return;
        
        double j = (2 * velocidadRelativaNormal) / (a.masa() + b.masa());
        a.fijarVelocidad(a.velocidadX() - j * b.masa() * nx, a.velocidadY() - j * b.masa() * ny);
        b.fijarVelocidad(b.velocidadX() + j * a.masa() * nx, b.velocidadY() + j * a.masa() * ny); 

        // TODO (Paso 1a): Calcula dx = b.x() - a.x(), dy = b.y() - a.y() y d = Math.hypot(dx, dy).
        // Si d > a.radio() + b.radio(), retorna. Calcula la normal unitaria (nx, ny) con salvaguarda si d <= 1e-6.
        // TODO (Paso 1b): Corrige el traslape posicional (sumaRadios - d) desplazando a y b en proporción inversa a sus masas.
        // TODO (Paso 1c): Calcula vn = (vxA - vxB)*nx + (vyA - vyB)*ny. Si vn > 0, aplica el impulso j = 2*vn / (mA + mB).
    }
}