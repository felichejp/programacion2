package tetrismano.input;

/** Gestos que reconoce el rastreador de Python. */
public enum Gesture {
    /** Mano abierta o gesto no reconocido. */
    NONE(0),
    /** Pulgar e indice juntos: rotar / confirmar. */
    PINCH(1),
    /** Mano cerrada: caida instantanea. */
    FIST(2);

    private final int code;

    Gesture(int code) { this.code = code; }

    public int code() { return code; }

    /** @return el gesto con ese codigo; los codigos desconocidos se tratan como {@link #NONE}. */
    public static Gesture fromCode(int code) {
        for (Gesture g : values()) if (g.code == code) return g;
        return NONE;
    }
}
