package inicio;

/**
 * Categorías de tamaño para los asteroides, incluyendo radio, masa, puntaje y ángulos de división.
 */
public enum TamanoAsteroide {
    GRANDE(36.0, 4.0, 20, new double[]{45.0, 180.0, -45.0}),
    MEDIANO(22.0, 2.0, 50, new double[]{60.0, -60.0}),
    PEQUENO(12.0, 1.0, 100, new double[]{});

    private final double radio;
    private final double masa;
    private final int puntos;
    private final double[] angulosFragmentacion;

    TamanoAsteroide(double radio, double masa, int puntos, double[] angulosFragmentacion) {
        this.radio = radio;
        this.masa = masa;
        this.puntos = puntos;
        this.angulosFragmentacion = angulosFragmentacion.clone();
    }

    public double radio() {
        return radio;
    }

    public double masa() {
        return masa;
    }

    public int puntos() {
        return puntos;
    }

    /** Devuelve una copia defensiva de los desvíos angulares para los fragmentos hijos. */
    public double[] angulosFragmentacion() {
        return angulosFragmentacion.clone();
    }

    /** Retorna la escala inmediata inferior o null si ya es el tamaño mínimo. */
    public TamanoAsteroide siguienteTamano() {
        if (this == GRANDE) {
            return MEDIANO;
        }
        return this == MEDIANO ? PEQUENO : null;
    }
}
