package tetrismano.model;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Foto completa de una partida en curso, para guardarla y continuarla mas tarde.
 * Inmutable: copia los arrays al crearse y al leerse.
 *
 * @param board   celdas del tablero [fila][columna]
 * @param piece   tipo de la pieza que cae
 * @param cells   forma actual (rotada) de la pieza
 * @param x       columna de la pieza
 * @param y       fila de la pieza
 * @param held    pieza guardada con "hold" (o {@code null})
 * @param canHold si aun se puede usar "hold" con la pieza actual
 * @param score   puntos
 * @param lines   lineas completadas
 * @param queue   piezas siguientes en orden
 */
public record GameSnapshot(int[][] board, Tetromino piece, int[][] cells, int x, int y,
                           Tetromino held, boolean canHold, int score, int lines, List<Tetromino> queue) {

    public GameSnapshot {
        Objects.requireNonNull(piece, "piece");
        if (score < 0 || lines < 0) throw new IllegalArgumentException("puntos/lineas negativos");
        board = Shapes.copy(board);
        cells = Shapes.copy(cells);
        queue = List.copyOf(queue);
    }

    @Override public int[][] board() { return Shapes.copy(board); }
    @Override public int[][] cells() { return Shapes.copy(cells); }

    @Override public boolean equals(Object o) {
        return o instanceof GameSnapshot s && Arrays.deepEquals(board, s.board) && piece == s.piece
                && Arrays.deepEquals(cells, s.cells) && x == s.x && y == s.y && held == s.held
                && canHold == s.canHold && score == s.score && lines == s.lines && queue.equals(s.queue);
    }

    @Override public int hashCode() {
        return Objects.hash(Arrays.deepHashCode(board), piece, Arrays.deepHashCode(cells), x, y, held,
                canHold, score, lines, queue);
    }

    @Override public String toString() {
        return "GameSnapshot[piece=" + piece + "@(" + x + "," + y + "), held=" + held + ", score=" + score
                + ", lines=" + lines + ", queue=" + queue + "]";
    }
}
