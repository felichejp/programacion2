package inicio;

/**
 * Catálogo de peces y hallazgos descubribles en el mar, escalados a tamaños proporcionales.
 */
public enum TipoPez {

    PEZ_PAYASO("Pez Payaso", 15.0, 2.0, 320.0, 395.0, "/sprites/pezpayaso.png"),
    PEZ_DORADO("Pez Dorado", 16.0, 1.8, 325.0, 415.0, "/sprites/pezdorado.png"),
    PEZ_BLANCO("Pez Blanco", 19.0, 2.2, 345.0, 445.0, "/sprites/pezblanco.png"),
    PEZ_ANGEL("Pez Ángel", 20.0, 1.5, 350.0, 455.0, "/sprites/pezangle.png"),
    HUACHINANGO("Huachinango", 24.0, 1.9, 385.0, 485.0, "/sprites/huachinango.png"),
    TORTUGA("Tortuga Marina", 26.0, 1.2, 360.0, 490.0, "/sprites/turtle.png"),
    PEZ_VELA("Pez Vela", 46.0, 3.0, 395.0, 505.0, "/sprites/pez-vela.png"),
    RELIQUIA_ORO("Reliquia de Oro", 18.0, 0.7, 500.0, 540.0, "/sprites/reliquiaOro.png");

    private final String nombre;
    private final double radio;
    private final double rapidez;
    private final double profundidadMin;
    private final double profundidadMax;
    private final String rutaSprite;

    TipoPez(
            String nombre,
            double radio,
            double rapidez,
            double profundidadMin,
            double profundidadMax,
            String rutaSprite) {
        this.nombre = nombre;
        this.radio = radio;
        this.rapidez = rapidez;
        this.profundidadMin = profundidadMin;
        this.profundidadMax = profundidadMax;
        this.rutaSprite = rutaSprite;
    }

    public String nombre() {
        return nombre;
    }

    public double radio() {
        return radio;
    }

    public double rapidez() {
        return rapidez;
    }

    public double profundidadMin() {
        return profundidadMin;
    }

    public double profundidadMax() {
        return profundidadMax;
    }

    public String rutaSprite() {
        return rutaSprite;
    }

    /** Devuelve una profundidad válida dentro del rango de esta especie (0.0 = min, 1.0 = max). */
    public double calcularProfundidad(double proporcion) {
        double p = Math.max(0.0, Math.min(1.0, proporcion));
        return profundidadMin + p * (profundidadMax - profundidadMin);
    }
}
