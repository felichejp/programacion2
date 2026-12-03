package lan;

/**
 * Tamaños de asteroide con radio, masa, puntos, ángulos de fragmentación y código compacto de red.
 */
public enum TamanoAsteroide {
    GRANDE("G", 36.0, 4.0, 20, new double[]{45.0, 180.0, -45.0}),
    MEDIANO("M", 22.0, 2.0, 50, new double[]{60.0, -60.0}),
    PEQUENO("P", 12.0, 1.0, 100, new double[]{});

    private final String codigo;
    private final double radio;
    private final double masa;
    private final int puntos;
    private final double[] angulosFragmentacion;

    TamanoAsteroide(String codigo, double radio, double masa, int puntos, double[] angulosFragmentacion) {
        this.codigo = codigo;
        this.radio = radio;
        this.masa = masa;
        this.puntos = puntos;
        this.angulosFragmentacion = angulosFragmentacion.clone();
    }

    public String codigo() {
        return codigo;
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

    public double[] angulosFragmentacion() {
        return angulosFragmentacion.clone();
    }

    public TamanoAsteroide siguienteTamano() {
        return switch (this) {
            case GRANDE -> MEDIANO;
            case MEDIANO -> PEQUENO;
            case PEQUENO -> null;
        };
    }

    public static TamanoAsteroide desdeCodigo(String codigo) {
        return switch (codigo) {
            case "G" -> GRANDE;
            case "M" -> MEDIANO;
            case "P" -> PEQUENO;
            default -> throw new IllegalArgumentException("Código de tamaño desconocido: " + codigo);
        };
    }
}