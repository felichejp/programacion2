package tetrismano.model;

/**
 * Pieza en juego: un {@link Tetromino}, su forma actual (rotada) y su posicion en el tablero.
 *
 * <p>Es <b>inmutable</b>: mover o rotar devuelve una pieza nueva. Esto permite "probar"
 * un movimiento contra el {@link Board} y descartarlo si colisiona.
 */
public final class Piece {
    private final Tetromino type;
    private final int[][] cells;
    private final int x, y;

    /**
     * @param type  tipo de pieza
     * @param cells exactamente 4 celdas {dx, dy} relativas a (x, y)
     * @param x     columna de la esquina superior izquierda
     * @param y     fila de la esquina superior izquierda (puede ser negativa)
     */
    public Piece(Tetromino type, int[][] cells, int x, int y) {
        if (cells == null || cells.length != 4) throw new IllegalArgumentException("Una pieza tiene 4 celdas");
        this.type = type;
        this.cells = Shapes.copy(cells);
        this.x = x;
        this.y = y;
    }

    /** Crea la pieza centrada en la fila superior de un tablero de {@code cols} columnas. */
    public static Piece spawn(Tetromino type, int cols) {
        int[][] c = type.cells();
        return new Piece(type, c, cols / 2 - Shapes.width(c) / 2, 0);
    }

    public Tetromino type() { return type; }
    public int x() { return x; }
    public int y() { return y; }
    public int[][] cells() { return Shapes.copy(cells); }
    public int width() { return Shapes.width(cells); }
    public int height() { return Shapes.height(cells); }

    /** @return la misma pieza desplazada (dx, dy). */
    public Piece moved(int dx, int dy) { return new Piece(type, cells, x + dx, y + dy); }

    /** @return la pieza rotada 90 grados en sentido horario, en la misma posicion. */
    public Piece rotatedClockwise() {
        return type.rotates() ? new Piece(type, Shapes.rotateClockwise(cells), x, y) : this;
    }

    /** @return las 4 celdas en coordenadas absolutas del tablero. */
    public int[][] absoluteCells() {
        int[][] r = new int[cells.length][2];
        for (int i = 0; i < cells.length; i++) { r[i][0] = x + cells[i][0]; r[i][1] = y + cells[i][1]; }
        return r;
    }

    /** @return {@code true} si ambas piezas tienen la misma forma (ignorando la posicion). */
    public boolean sameShape(Piece other) { return Shapes.sameCells(cells, other.cells); }

    @Override public String toString() { return type + "@(" + x + "," + y + ")"; }
}
