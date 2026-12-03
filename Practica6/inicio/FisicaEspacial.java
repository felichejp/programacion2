package practicas.Practica6.inicio;

public final class FisicaEspacial {

    public static final double ANCHO = 0;
    public static final double ALTO = 0;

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

    public static void rebotarAsteroides(Asteroide a, Asteroide b) {
        // Paso 1a: Distancia y normal unitaria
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
            nx = 1.0;
            ny = 0.0;
        } else {
            nx = dx / d;
            ny = dy / d;
        }

        double mA = a.masa();
        double mB = b.masa();
        double masaTotal = mA + mB;
        double solapamiento = sumaRadios - d;

        if (solapamiento > 0.0 && masaTotal > 0.0) {
            double desplazamientoA = solapamiento * (mB / masaTotal);
            double desplazamientoB = solapamiento * (mA / masaTotal);

            a.fijarPosicion(a.x() - nx * desplazamientoA, a.y() - ny * desplazamientoA);
            b.fijarPosicion(b.x() + nx * desplazamientoB, b.y() + ny * desplazamientoB);
        }

        double vxA = a.velocidadX();
        double vyA = a.velocidadY();
        double vxB = b.velocidadX();
        double vyB = b.velocidadY();

        double vn = (vxA - vxB) * nx + (vyA - vyB) * ny;

        if (vn > 0.0) {
            double j = (2.0 * vn) / masaTotal;

            double nuevaVxA = vxA - j * mB * nx;
            double nuevaVyA = vyA - j * mB * ny;
            double nuevaVxB = vxB + j * mA * nx;
            double nuevaVyB = vyB + j * mA * ny;

            a.fijarVelocidad(nuevaVxA, nuevaVyA);
            b.fijarVelocidad(nuevaVxB, nuevaVyB);
        }
    }
}