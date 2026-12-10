package tetrismano.model;

/** Reglas de puntuacion, nivel y velocidad (estilo Tetris clasico de NES/Guideline). */
public final class Scoring {
    private Scoring() { }

    /** Puntos base por 0, 1, 2, 3 y 4 lineas. */
    private static final int[] LINE_POINTS = {0, 100, 300, 500, 800};
    private static final String[] LABELS = {"", "", "¡DOBLE!", "¡TRIPLE!", "¡TETRIS!"};

    /** Puntos por cada fila que baja la pieza con caida rapida. */
    public static final int SOFT_DROP_POINTS = 1;
    /** Puntos por cada fila que baja la pieza con caida instantanea. */
    public static final int HARD_DROP_POINTS = 2;
    /** Lineas necesarias para subir de nivel. */
    public static final int LINES_PER_LEVEL = 10;

    public static int pointsForLines(int lines, int level) {
        if (lines < 0 || lines >= LINE_POINTS.length) throw new IllegalArgumentException("lineas: " + lines);
        return LINE_POINTS[lines] * level;
    }

    public static int levelForLines(int lines) { return lines / LINES_PER_LEVEL + 1; }

    /** Frames que tarda la pieza en bajar una fila: 48 en nivel 1, 5 menos por nivel, minimo 3. */
    public static int gravityFrames(int level) { return Math.max(3, 48 - (level - 1) * 5); }

    /** Texto a mostrar al completar varias lineas a la vez. */
    public static String clearLabel(int lines) {
        if (lines < 0 || lines >= LABELS.length) throw new IllegalArgumentException("lineas: " + lines);
        return LABELS[lines];
    }
}
