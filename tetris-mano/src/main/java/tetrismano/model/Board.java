package tetrismano.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tablero de juego: una rejilla de {@code cols x rows} celdas.
 * Cada celda vale 0 si esta vacia o el {@link Tetromino#colorIndex()} de la pieza que la ocupa.
 * Las filas por encima del tablero ({@code y < 0}) se consideran libres.
 */
public final class Board {
    private final int cols, rows;
    private final int[][] grid;

    public Board(int cols, int rows) {
        if (cols <= 0 || rows <= 0) throw new IllegalArgumentException("Tamano de tablero invalido");
        this.cols = cols;
        this.rows = rows;
        this.grid = new int[rows][cols];
    }

    public int cols() { return cols; }
    public int rows() { return rows; }

    public boolean isInside(int x, int y) { return x >= 0 && x < cols && y >= 0 && y < rows; }

    public int get(int x, int y) { check(x, y); return grid[y][x]; }

    public void set(int x, int y, int value) { check(x, y); grid[y][x] = value; }

    private void check(int x, int y) {
        if (!isInside(x, y)) throw new IndexOutOfBoundsException("(" + x + "," + y + ") fuera del tablero");
    }

    /** @return {@code true} si la pieza se sale por los lados o el fondo, o pisa una celda ocupada. */
    public boolean collides(Piece p) {
        for (int[] c : p.absoluteCells()) {
            int x = c[0], y = c[1];
            if (x < 0 || x >= cols || y >= rows || (y >= 0 && grid[y][x] != 0)) return true;
        }
        return false;
    }

    /** Escribe la pieza en el tablero. Las celdas por encima del tablero se descartan. */
    public void place(Piece p) {
        for (int[] c : p.absoluteCells()) if (isInside(c[0], c[1])) grid[c[1]][c[0]] = p.type().colorIndex();
    }

    /** @return indices (de arriba a abajo) de las filas completas. */
    public List<Integer> fullRows() {
        List<Integer> full = new ArrayList<>();
        for (int y = 0; y < rows; y++) {
            boolean ok = true;
            for (int x = 0; x < cols && ok; x++) ok = grid[y][x] != 0;
            if (ok) full.add(y);
        }
        return full;
    }

    /** Elimina las filas indicadas y baja todo lo que habia encima. */
    public void clearRows(List<Integer> rowsToClear) {
        List<Integer> sorted = new ArrayList<>(rowsToClear);
        sorted.sort(null);                                   // de arriba a abajo: los indices siguen validos
        for (int y : sorted) {
            for (int k = y; k > 0; k--) grid[k] = grid[k - 1].clone();
            grid[0] = new int[cols];
        }
    }

    /** @return numero de celdas ocupadas. */
    public int filledCells() {
        int n = 0;
        for (int[] row : grid) for (int v : row) if (v != 0) n++;
        return n;
    }

    /** @return copia de la rejilla [fila][columna]. */
    public int[][] toArray() { return Shapes.copy(grid); }

    /** Copia en el tablero una rejilla del mismo tamano. */
    public void load(int[][] cells) {
        if (cells.length != rows) throw new IllegalArgumentException("Se esperaban " + rows + " filas");
        for (int[] row : cells) if (row.length != cols) throw new IllegalArgumentException("Se esperaban " + cols + " columnas");
        for (int y = 0; y < rows; y++) grid[y] = cells[y].clone();
    }

    public void reset() { for (int[] row : grid) Arrays.fill(row, 0); }
}
