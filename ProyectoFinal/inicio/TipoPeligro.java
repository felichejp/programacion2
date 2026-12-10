package inicio;

/**
 * Criaturas peligrosas o colosales que jalan/cortan la caña al engancharse, terminando la partida.
 */
public enum TipoPeligro {

    PIRANA(
            "Piraña",
            17.0,
            2.7,
            330.0,
            445.0,
            "¡Una Piraña mordió y cortó tu caña!",
            "/sprites/pirana.png"),
    ANGUILA_ELECTRICA(
            "Anguila Eléctrica",
            36.0,
            2.0,
            360.0,
            470.0,
            "¡Una Anguila Eléctrica electrocutó tu línea!",
            "/sprites/Electric_Eel.png"),
    TIBURON_MARTILLO(
            "Tiburón Martillo",
            52.0,
            2.2,
            410.0,
            515.0,
            "¡Un Tiburón Martillo jaló tu caña al fondo!",
            "/sprites/hammerhead-shark.png"),
    TIBURON_BLANCO(
            "Tiburón Blanco",
            58.0,
            2.4,
            425.0,
            518.0,
            "¡Un Tiburón Blanco destrozó tu caña!",
            "/sprites/pngtree-great-white-shark.png"),
    ORCA(
            "Orca",
            66.0,
            1.9,
            440.0,
            520.0,
            "¡Una Orca jaló tu caña con fuerza brutal!",
            "/sprites/orca.png"),
    TIBURON_BALLENA(
            "Tiburón Ballena",
            86.0,
            1.1,
            460.0,
            525.0,
            "¡Un Tiburón Ballena jaló tu caña demasiado fuerte!",
            "/sprites/tballena.png");

    private final String nombre;
    private final double radio;
    private final double rapidez;
    private final double profundidadMin;
    private final double profundidadMax;
    private final String mensajeDerrota;
    private final String rutaSprite;

    TipoPeligro(
            String nombre,
            double radio,
            double rapidez,
            double profundidadMin,
            double profundidadMax,
            String mensajeDerrota,
            String rutaSprite) {
        this.nombre = nombre;
        this.radio = radio;
        this.rapidez = rapidez;
        this.profundidadMin = profundidadMin;
        this.profundidadMax = profundidadMax;
        this.mensajeDerrota = mensajeDerrota;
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

    public String mensajeDerrota() {
        return mensajeDerrota;
    }

    public String rutaSprite() {
        return rutaSprite;
    }

    public double calcularProfundidad(double proporcion) {
        double p = Math.max(0.0, Math.min(1.0, proporcion));
        return profundidadMin + p * (profundidadMax - profundidadMin);
    }
}
