package tetrismano.model;

/**
 * Las siete piezas clasicas del Tetris.
 *
 * <p>Cada pieza guarda sus 4 celdas ya normalizadas (la celda mas a la izquierda
 * tiene {@code x = 0} y la mas alta {@code y = 0}). El indice de color
 * ({@link #colorIndex()}) es el valor que la pieza deja escrito en el {@link Board}.
 */
public enum Tetromino {
    I(new int[][]{{0, 1}, {1, 1}, {2, 1}, {3, 1}}),
    O(new int[][]{{1, 0}, {2, 0}, {1, 1}, {2, 1}}),
    T(new int[][]{{1, 0}, {0, 1}, {1, 1}, {2, 1}}),
    S(new int[][]{{1, 0}, {2, 0}, {0, 1}, {1, 1}}),
    Z(new int[][]{{0, 0}, {1, 0}, {1, 1}, {2, 1}}),
    J(new int[][]{{0, 0}, {0, 1}, {1, 1}, {2, 1}}),
    L(new int[][]{{2, 0}, {0, 1}, {1, 1}, {2, 1}});

    private final int[][] cells;

    Tetromino(int[][] raw) { this.cells = Shapes.normalize(raw); }

    /** @return copia de las 4 celdas {x, y} normalizadas. */
    public int[][] cells() { return Shapes.copy(cells); }

    /** @return valor 1..7 que identifica el color de la pieza en el tablero (0 = vacio). */
    public int colorIndex() { return ordinal() + 1; }

    /** @return {@code false} solo para el cuadrado, que no cambia al rotar. */
    public boolean rotates() { return this != O; }
}
