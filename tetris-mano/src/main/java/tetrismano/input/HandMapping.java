package tetrismano.input;

/** Convierte la posicion de la mano en ordenes del juego. */
public final class HandMapping {
    /** Zona util horizontal de la camara: fuera de ella la pieza queda pegada a la pared. */
    public static final double RANGE_MIN = 0.20, RANGE_MAX = 0.80;
    /** Con la palma por debajo de esta altura (0 = arriba, 1 = abajo) se activa la caida rapida. */
    public static final double SOFT_DROP_Y = 0.72;

    private HandMapping() { }

    /** @return la posicion X de la mano convertida a 0..1 dentro de la zona util. */
    public static double ratio(double x) {
        return Math.max(0, Math.min(1, (x - RANGE_MIN) / (RANGE_MAX - RANGE_MIN)));
    }

    /** @return columna a la que apunta la mano para una pieza de ancho {@code pieceWidth}. */
    public static int targetColumn(double ratio, int cols, int pieceWidth) {
        return (int) Math.round(ratio * (cols - pieceWidth));
    }

    /** @return {@code true} si la mano esta abierta y en la zona baja de la camara. */
    public static boolean isSoftDrop(Hand h, Gesture stable) {
        return h != null && h.palmY() > SOFT_DROP_Y && stable == Gesture.NONE;
    }
}
