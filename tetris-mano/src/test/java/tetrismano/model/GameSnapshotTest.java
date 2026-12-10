package tetrismano.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tetrismano.persistence.HighScores;

class GameSnapshotTest {

    private static TetrisEngine engine(Tetromino... seq) {
        return new TetrisEngine(PieceBag.fixed(seq), HighScores.inMemory());
    }

    @Test
    @DisplayName("Guardar y restaurar conserva tablero, pieza, puntos y siguientes")
    void snapshotRoundTrip() {
        TetrisEngine a = engine(Tetromino.I, Tetromino.O, Tetromino.T);
        a.newGame();
        a.hardDrop();
        a.hold();
        a.move(-1);
        a.tick(true);
        a.tick(true);
        a.pause(false);
        GameSnapshot s = a.snapshot();

        TetrisEngine b = new TetrisEngine(new PieceBag(new java.util.Random(1)), HighScores.inMemory());
        b.restore(s);
        assertEquals(GameState.PAUSED, b.state());
        assertEquals(a.score(), b.score());
        assertEquals(a.lines(), b.lines());
        assertEquals(a.held(), b.held());
        assertEquals(a.canHold(), b.canHold());
        assertEquals(a.current().x(), b.current().x());
        assertEquals(a.current().y(), b.current().y());
        assertTrue(a.current().sameShape(b.current()));
        assertEquals(a.board().filledCells(), b.board().filledCells());
        for (int i = 0; i < 3; i++) assertEquals(a.next(i), b.next(i));
        b.resume();
        assertEquals(GameState.PLAYING, b.state());
    }

    @Test
    @DisplayName("No se puede guardar desde el menu")
    void cannotSnapshotInMenu() {
        assertThrows(IllegalStateException.class, () -> engine(Tetromino.O).snapshot());
    }

    @Test
    @DisplayName("Una partida con tablero de otro tamano se rechaza")
    void rejectsWrongBoardSize() {
        GameSnapshot bad = new GameSnapshot(new int[5][5], Tetromino.O, Tetromino.O.cells(), 0, 0,
                null, true, 0, 0, List.of(Tetromino.O));
        assertThrows(IllegalArgumentException.class, () -> engine(Tetromino.O).restore(bad));
    }

    @Test
    @DisplayName("Dos instantaneas iguales son equals (compara el contenido de los arrays)")
    void snapshotEquality() {
        TetrisEngine a = engine(Tetromino.O);
        a.newGame();
        assertEquals(a.snapshot(), a.snapshot());
        assertEquals(a.snapshot().hashCode(), a.snapshot().hashCode());
    }

    @Test
    @DisplayName("PieceBag.restore() pone las piezas guardadas al frente")
    void bagRestore() {
        PieceBag bag = PieceBag.fixed(Tetromino.I);
        bag.restore(List.of(Tetromino.Z, Tetromino.S));
        assertEquals(List.of(Tetromino.Z, Tetromino.S), bag.snapshot());
        assertEquals(Tetromino.Z, bag.next());
        assertEquals(Tetromino.S, bag.next());
        assertEquals(Tetromino.I, bag.next());
    }
}
