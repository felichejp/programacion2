package boton.modelo;

/**
 * Zonas del juego en orden progresivo desde la ciudad de día hasta el estanque final.
 */
public enum Nivel {
    CIUDAD_DIA(1, "Ciudad de Día", 1.0, "/sprites/fondo_dia.png"),
    CIUDAD_ATARDECER(2, "Ciudad al Atardecer", 1.45, "/sprites/fondo_tarde.png"),
    CIUDAD_NOCHE(3, "Ciudad de Noche", 1.9, "/sprites/fondo_noche.png"),
    ESTANQUE(4, "Estanque de Patos", 0.0, "/sprites/fondo_estanque.png");

    private final int numero;
    private final String nombreVisible;
    private final double multiplicadorVelocidad;
    private final String rutaFondo;

    Nivel(int numero, String nombreVisible, double multiplicadorVelocidad, String rutaFondo) {
        this.numero = numero;
        this.nombreVisible = nombreVisible;
        this.multiplicadorVelocidad = multiplicadorVelocidad;
        this.rutaFondo = rutaFondo;
    }

    public int numero() {
        return numero;
    }

    public String nombreVisible() {
        return nombreVisible;
    }

    public double multiplicadorVelocidad() {
        return multiplicadorVelocidad;
    }

    public String rutaFondo() {
        return rutaFondo;
    }

    /** Devuelve el siguiente nivel en la progresión o {@code null} si ya llegó al estanque. */
    public Nivel siguiente() {
        return switch (this) {
            case CIUDAD_DIA -> CIUDAD_ATARDECER;
            case CIUDAD_ATARDECER -> CIUDAD_NOCHE;
            case CIUDAD_NOCHE -> ESTANQUE;
            case ESTANQUE -> null;
        };
    }

    /** Busca un nivel por su número identificador (1..4). */
    public static Nivel porNumero(int numero) {
        for (Nivel nivel : values()) {
            if (nivel.numero == numero) {
                return nivel;
            }
        }
        throw new IllegalArgumentException("Número de nivel inválido: " + numero);
    }
}
