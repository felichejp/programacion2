package tetrismano.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PieceTest {

    @Test
    @DisplayName("La pieza aparece centrada arriba del tablero")
    void spawnIsCentered() {
        Piece i = Piece.spawn(Tetromino.I, 10);
        assertEquals(3, i.x());
        assertEquals(0, i.y());
        Piece t = Piece.spawn(Tetromino.T, 10);
        assertEquals(4, t.x());
    }

    @Test
    @DisplayName("moved() devuelve una pieza nueva y no modifica la original")
    void movedIsImmutable() {
        Piece p = Piece.spawn(Tetromino.L, 10);
        Piece q = p.moved(1, 2);
        assertEquals(p.x() + 1, q.x());
        assertEquals(p.y() + 2, q.y());
        assertEquals(4, p.x());
        assertEquals(0, p.y());
    }

    @Test
    @DisplayName("Rotar la I horizontal la deja vertical")
    void rotatingIMakesItVertical() {
        Piece i = Piece.spawn(Tetromino.I, 10);
        assertEquals(4, i.width());
        assertEquals(1, i.height());
        Piece r = i.rotatedClockwise();
        assertEquals(1, r.width());
        assertEquals(4, r.height());
    }

    @Test
    @DisplayName("Cuatro rotaciones devuelven la forma original")
    void fourRotationsAreIdentity() {
        Piece t = Piece.spawn(Tetromino.T, 10);
        Piece r = t.rotatedClockwise().rotatedClockwise().rotatedClockwise().rotatedClockwise();
        assertTrue(t.sameShape(r));
    }

    @Test
    @DisplayName("La rotacion de T cambia su forma")
    void rotationChangesShape() {
        Piece t = Piece.spawn(Tetromino.T, 10);
        assertFalse(t.sameShape(t.rotatedClockwise()));
    }

    @Test
    @DisplayName("El cuadrado O no cambia al rotar")
    void oRotationKeepsShape() {
        Piece o = Piece.spawn(Tetromino.O, 10);
        assertTrue(o.sameShape(o.rotatedClockwise()));
    }

    @Test
    @DisplayName("absoluteCells() suma la posicion de la pieza")
    void absoluteCellsAreOffset() {
        Piece o = new Piece(Tetromino.O, Tetromino.O.cells(), 5, 7);
        int[][] abs = o.absoluteCells();
        int[][] expected = {{5, 7}, {6, 7}, {5, 8}, {6, 8}};
        assertTrue(Arrays.deepEquals(expected, abs), Arrays.deepToString(abs));
    }

    @Test
    @DisplayName("Una pieza necesita exactamente 4 celdas")
    void rejectsInvalidCellCount() {
        assertThrows(IllegalArgumentException.class,
                () -> new Piece(Tetromino.T, new int[][]{{0, 0}}, 0, 0));
    }
}
