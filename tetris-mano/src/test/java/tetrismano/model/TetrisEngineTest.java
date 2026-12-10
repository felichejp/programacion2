package tetrismano.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.List;
import tetrismano.persistence.HighScores;
import tetrismano.persistence.InMemoryHighScoreRepository;
import tetrismano.persistence.ScoreEntry;

class TetrisEngineTest {

    private static TetrisEngine engine(Tetromino... seq) {
        return new TetrisEngine(PieceBag.fixed(seq), HighScores.inMemory());
    }

    private static TetrisEngine started(Tetromino... seq) {
        TetrisEngine e = engine(seq);
        e.newGame();
        return e;
    }

    @Test
    @DisplayName("El juego empieza en el menu")
    void startsInMenu() {
        assertEquals(GameState.MENU, engine(Tetromino.O).state());
    }

    @Test
    @DisplayName("En el menu las acciones de juego no hacen nada")
    void actionsIgnoredInMenu() {
        TetrisEngine e = engine(Tetromino.O);
        assertFalse(e.move(-1));
        assertFalse(e.rotate());
    }

    @Test
    @DisplayName("newGame() pone el juego en marcha con una pieza arriba")
    void newGameSpawnsPiece() {
        TetrisEngine e = started(Tetromino.O);
        assertEquals(GameState.PLAYING, e.state());
        assertEquals(0, e.score());
        assertEquals(0, e.lines());
        assertEquals(1, e.level());
        assertEquals(Tetromino.O, e.current().type());
        assertEquals(0, e.current().y());
    }

    @Test
    @DisplayName("La pieza se mueve a la izquierda hasta la pared")
    void moveStopsAtWall() {
        TetrisEngine e = started(Tetromino.O);
        for (int i = 0; i < 4; i++) assertTrue(e.move(-1));
        assertFalse(e.move(-1));
        assertEquals(0, e.current().x());
    }

    @Test
    @DisplayName("La caida instantanea da 2 puntos por fila y fija la pieza")
    void hardDropScoresAndLocks() {
        TetrisEngine e = started(Tetromino.O);
        e.hardDrop();
        assertEquals(36, e.score());
        assertEquals(4, e.board().filledCells());
        assertEquals(0, e.current().y());
    }

    @Test
    @DisplayName("La gravedad baja la pieza cada 48 frames en nivel 1")
    void gravityMovesPiece() {
        TetrisEngine e = started(Tetromino.O);
        for (int i = 0; i < 47; i++) e.tick(false);
        assertEquals(0, e.current().y());
        e.tick(false);
        assertEquals(1, e.current().y());
    }

    @Test
    @DisplayName("La caida rapida baja cada 2 frames y suma 1 punto")
    void softDrop() {
        TetrisEngine e = started(Tetromino.O);
        e.tick(true);
        e.tick(true);
        assertEquals(1, e.current().y());
        assertEquals(1, e.score());
    }

    @Test
    @DisplayName("Una pieza apoyada se fija tras el retardo de bloqueo")
    void lockDelay() {
        TetrisEngine e = started(Tetromino.O);
        while (e.current().y() < 18) e.tick(true);
        for (int i = 0; i < TetrisEngine.LOCK_DELAY - 1; i++) {
            e.tick(false);
            assertEquals(18, e.current().y());
        }
        e.tick(false);
        assertEquals(0, e.current().y());
        assertEquals(4, e.board().filledCells());
    }

    @Test
    @DisplayName("Completar una linea pasa a CLEARING y luego la elimina")
    void singleLineClear() {
        TetrisEngine e = started(Tetromino.O);
        for (int x = 0; x < 10; x++) if (x != 4 && x != 5) e.board().set(x, 19, 1);
        e.hardDrop();
        assertEquals(GameState.CLEARING, e.state());
        assertEquals(java.util.List.of(19), e.clearingRows());
        assertEquals(36 + 100, e.score());
        for (int i = 0; i < TetrisEngine.CLEAR_FRAMES; i++) e.tick(false);
        assertEquals(GameState.PLAYING, e.state());
        assertEquals(1, e.lines());
        assertEquals(2, e.board().filledCells());
    }

    @Test
    @DisplayName("Un TETRIS da 800 puntos y muestra el aviso")
    void tetrisClear() {
        TetrisEngine e = started(Tetromino.I);
        for (int y = 16; y < 20; y++) for (int x = 1; x < 10; x++) e.board().set(x, y, 2);
        assertTrue(e.rotate());
        while (e.move(-1)) { }
        assertEquals(0, e.current().x());
        e.hardDrop();
        assertEquals(32 + 800, e.score());
        assertEquals("¡TETRIS!", e.popup());
        assertTrue(e.popupTimer() > 0);
    }

    @Test
    @DisplayName("Rotar junto a la pared usa un 'wall kick'")
    void rotationWallKick() {
        TetrisEngine e = started(Tetromino.I);
        e.rotate();
        while (e.current().x() < 8) e.move(1);
        assertTrue(e.rotate());
        assertEquals(6, e.current().x());
        assertEquals(4, e.current().width());
    }

    @Test
    @DisplayName("Si la rotacion no cabe, se rechaza")
    void rotationRejectedWhenNoRoom() {
        TetrisEngine e = started(Tetromino.I);
        e.rotate();
        while (e.move(1)) { }
        assertEquals(9, e.current().x());
        assertFalse(e.rotate());
        assertEquals(1, e.current().width());
    }

    @Test
    @DisplayName("El cuadrado no rota")
    void oDoesNotRotate() {
        assertFalse(started(Tetromino.O).rotate());
    }

    @Test
    @DisplayName("Fin del juego cuando la nueva pieza no cabe y se registra en la tabla")
    void gameOverRegistersScore() {
        InMemoryHighScoreRepository repo = new InMemoryHighScoreRepository();
        TetrisEngine e = new TetrisEngine(PieceBag.fixed(Tetromino.O), new HighScores(repo, java.time.Clock.systemDefaultZone()));
        e.setPlayerName("Ana");
        e.newGame();
        for (int y = 4; y < 20; y++) e.board().set(4, y, 1);
        e.hardDrop();
        assertEquals(GameState.PLAYING, e.state());
        e.hardDrop();
        assertEquals(GameState.GAME_OVER, e.state());
        assertEquals(4, e.score());
        assertEquals(1, repo.load().size());
        assertEquals("Ana", repo.load().get(0).name());
        assertEquals(4, e.record());
        assertEquals(1, e.lastRank());
        assertTrue(e.isNewRecord());
    }

    @Test
    @DisplayName("Una partida con 0 puntos no entra en la tabla")
    void zeroScoreNotRegistered() {
        InMemoryHighScoreRepository repo = new InMemoryHighScoreRepository();
        TetrisEngine e = new TetrisEngine(PieceBag.fixed(Tetromino.O), new HighScores(repo, java.time.Clock.systemDefaultZone()));
        e.newGame();
        for (int y = 2; y < 20; y++) e.board().set(4, y, 1);
        e.hardDrop();
        assertEquals(GameState.GAME_OVER, e.state());
        assertTrue(repo.load().isEmpty());
        assertEquals(-1, e.lastRank());
        assertFalse(e.isNewRecord());
    }

    @Test
    @DisplayName("El record se lee de la tabla de puntajes al crear el motor")
    void recordLoadedFromStore() {
        InMemoryHighScoreRepository repo = new InMemoryHighScoreRepository(
                List.of(new ScoreEntry("Luis", 500, 5, 1, java.time.LocalDateTime.now())));
        TetrisEngine e = new TetrisEngine(PieceBag.fixed(Tetromino.O), new HighScores(repo, java.time.Clock.systemDefaultZone()));
        assertEquals(500, e.record());
    }

    @Test
    @DisplayName("En pausa la pieza no cae; al reanudar sigue")
    void pauseAndResume() {
        TetrisEngine e = started(Tetromino.O);
        e.pause(false);
        assertEquals(GameState.PAUSED, e.state());
        assertFalse(e.isAutoPaused());
        for (int i = 0; i < 100; i++) e.tick(true);
        assertEquals(0, e.current().y());
        e.resume();
        assertEquals(GameState.PLAYING, e.state());
    }

    @Test
    @DisplayName("Guardar pieza (hold): solo una vez por pieza y luego intercambia")
    void holdPiece() {
        TetrisEngine e = started(Tetromino.I, Tetromino.O, Tetromino.T);
        assertTrue(e.hold());
        assertEquals(Tetromino.I, e.held());
        assertEquals(Tetromino.O, e.current().type());
        assertFalse(e.hold());
        e.hardDrop();
        assertEquals(Tetromino.T, e.current().type());
        assertTrue(e.hold());
        assertEquals(Tetromino.T, e.held());
        assertEquals(Tetromino.I, e.current().type());
    }

    @Test
    @DisplayName("La pieza fantasma marca donde caera")
    void ghostPiece() {
        TetrisEngine e = started(Tetromino.O);
        assertEquals(18, e.ghost().y());
        assertEquals(e.current().x(), e.ghost().x());
    }

    @Test
    @DisplayName("next() muestra las piezas que vienen")
    void nextPreview() {
        TetrisEngine e = started(Tetromino.I, Tetromino.O, Tetromino.T);
        assertEquals(Tetromino.O, e.next(0));
        assertEquals(Tetromino.T, e.next(1));
    }

    @Test
    @DisplayName("toMenu() vuelve al menu")
    void backToMenu() {
        TetrisEngine e = started(Tetromino.O);
        e.toMenu();
        assertEquals(GameState.MENU, e.state());
    }
}
