package tetrismano.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BoardTest {
    private Board board;

    @BeforeEach
    void setUp() { board = new Board(10, 20); }

    private void fillRow(int y) { for (int x = 0; x < board.cols(); x++) board.set(x, y, 1); }

    @Test
    @DisplayName("Un tablero nuevo esta vacio")
    void newBoardIsEmpty() {
        assertEquals(0, board.filledCells());
        assertEquals(10, board.cols());
        assertEquals(20, board.rows());
    }

    @Test
    @DisplayName("Colisiona con la pared izquierda")
    void collidesWithLeftWall() {
        assertTrue(board.collides(new Piece(Tetromino.O, Tetromino.O.cells(), -1, 5)));
    }

    @Test
    @DisplayName("Colisiona con la pared derecha")
    void collidesWithRightWall() {
        assertTrue(board.collides(new Piece(Tetromino.O, Tetromino.O.cells(), 9, 5)));
        assertFalse(board.collides(new Piece(Tetromino.O, Tetromino.O.cells(), 8, 5)));
    }

    @Test
    @DisplayName("Colisiona con el suelo")
    void collidesWithFloor() {
        assertTrue(board.collides(new Piece(Tetromino.O, Tetromino.O.cells(), 0, 19)));
        assertFalse(board.collides(new Piece(Tetromino.O, Tetromino.O.cells(), 0, 18)));
    }

    @Test
    @DisplayName("Colisiona con una celda ocupada")
    void collidesWithOccupiedCell() {
        board.set(4, 10, 3);
        assertTrue(board.collides(new Piece(Tetromino.O, Tetromino.O.cells(), 3, 9)));
    }

    @Test
    @DisplayName("Por encima del tablero (y < 0) no hay colision")
    void aboveTopDoesNotCollide() {
        assertFalse(board.collides(new Piece(Tetromino.O, Tetromino.O.cells(), 0, -1)));
    }

    @Test
    @DisplayName("place() escribe el color de la pieza")
    void placeWritesColor() {
        board.place(new Piece(Tetromino.O, Tetromino.O.cells(), 0, 18));
        assertEquals(Tetromino.O.colorIndex(), board.get(0, 18));
        assertEquals(Tetromino.O.colorIndex(), board.get(1, 19));
        assertEquals(4, board.filledCells());
    }

    @Test
    @DisplayName("place() ignora las celdas por encima del tablero")
    void placeIgnoresCellsAboveTop() {
        board.place(new Piece(Tetromino.O, Tetromino.O.cells(), 0, -1));
        assertEquals(2, board.filledCells());
    }

    @Test
    @DisplayName("fullRows() detecta filas completas")
    void detectsFullRows() {
        fillRow(19);
        fillRow(17);
        board.set(0, 18, 1);
        assertEquals(List.of(17, 19), board.fullRows());
    }

    @Test
    @DisplayName("clearRows() baja las filas de arriba")
    void clearRowsShiftsDown() {
        fillRow(19);
        board.set(3, 18, 5);
        board.clearRows(List.of(19));
        assertEquals(5, board.get(3, 19));
        assertEquals(1, board.filledCells());
    }

    @Test
    @DisplayName("clearRows() con filas no contiguas conserva el orden")
    void clearNonAdjacentRows() {
        fillRow(19);
        board.set(2, 18, 4);
        fillRow(17);
        board.set(7, 16, 6);
        board.clearRows(List.of(17, 19));
        assertEquals(4, board.get(2, 19));
        assertEquals(6, board.get(7, 18));
        assertEquals(2, board.filledCells());
    }

    @Test
    @DisplayName("reset() vacia el tablero")
    void resetEmptiesBoard() {
        fillRow(5);
        board.reset();
        assertEquals(0, board.filledCells());
    }

    @Test
    @DisplayName("Acceder fuera del tablero lanza excepcion")
    void outOfBoundsThrows() {
        assertThrows(IndexOutOfBoundsException.class, () -> board.get(10, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> board.set(0, 20, 1));
    }
}
