package tetrismano.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tetrismano.input.Gesture;
import tetrismano.input.HandFixtures;
import tetrismano.input.Side;
import tetrismano.model.GameState;
import tetrismano.model.Piece;
import tetrismano.model.PieceBag;
import tetrismano.model.TetrisEngine;
import tetrismano.model.Tetromino;
import tetrismano.persistence.HighScores;
import tetrismano.persistence.InMemorySaveGameRepository;

class GameControllerTest {
    private FakeHands hands;
    private FakeControls keys;
    private InMemorySaveGameRepository saves;

    @BeforeEach
    void setUp() {
        hands = new FakeHands();
        keys = new FakeControls();
        saves = new InMemorySaveGameRepository();
    }

    private GameController controller(Tetromino... seq) {
        return new GameController(new TetrisEngine(PieceBag.fixed(seq), HighScores.inMemory()), hands, saves);
    }

    private void frames(GameController c, int n) {
        for (int i = 0; i < n; i++) { c.update(keys); keys.endFrame(); }
    }

    private GameController playing(PlayMode mode, Tetromino... seq) {
        GameController c = controller(seq);
        c.startGame(mode);
        return c;
    }

    @Test
    @DisplayName("ENTER en el menu empieza con la mano derecha por defecto")
    void enterStartsGame() {
        GameController c = controller(Tetromino.O);
        keys.press(Action.CONFIRM);
        frames(c, 1);
        assertEquals(GameState.PLAYING, c.engine().state());
        assertEquals(PlayMode.RIGHT, c.mode());
    }

    @Test
    @DisplayName("La tecla I + ENTER elige la mano izquierda")
    void pickLeftWithKeyboard() {
        GameController c = controller(Tetromino.O);
        keys.press(Action.PICK_LEFT);
        frames(c, 1);
        keys.press(Action.CONFIRM);
        frames(c, 1);
        assertEquals(PlayMode.LEFT, c.mode());
    }

    @Test
    @DisplayName("ESC en el menu pide salir")
    void escapeInMenuExits() {
        GameController c = controller(Tetromino.O);
        keys.press(Action.BACK);
        frames(c, 1);
        assertTrue(c.exitRequested());
    }

    @Test
    @DisplayName("Mantener pinza con la mano derecha en el menu empieza la partida")
    void pinchInMenuStarts() {
        GameController c = controller(Tetromino.O);
        hands.set(HandFixtures.hand(Side.RIGHT, Gesture.PINCH, 0.5, 0.5, 0));
        frames(c, MenuSelector.HOLD_FRAMES);
        assertEquals(GameState.PLAYING, c.engine().state());
        assertEquals(PlayMode.RIGHT, c.mode());
    }

    @Test
    @DisplayName("P pausa y reanuda")
    void pauseToggle() {
        GameController c = playing(PlayMode.RIGHT, Tetromino.O);
        keys.press(Action.PAUSE);
        frames(c, 1);
        assertEquals(GameState.PAUSED, c.engine().state());
        keys.press(Action.PAUSE);
        frames(c, 1);
        assertEquals(GameState.PLAYING, c.engine().state());
    }

    @Test
    @DisplayName("Pausa automatica si la camara funciona y la mano desaparece")
    void autoPause() {
        GameController c = playing(PlayMode.RIGHT, Tetromino.O);
        hands.seen = true;
        frames(c, GameController.AUTO_PAUSE_FRAMES + 1);
        assertEquals(GameState.PAUSED, c.engine().state());
        assertTrue(c.engine().isAutoPaused());
        hands.set(HandFixtures.hand(Side.RIGHT, Gesture.NONE, 0.5, 0.5, 0));
        frames(c, 1);
        assertEquals(GameState.PLAYING, c.engine().state());
    }

    @Test
    @DisplayName("Sin camara (solo teclado) no hay pausa automatica")
    void noAutoPauseWithoutTracker() {
        GameController c = playing(PlayMode.RIGHT, Tetromino.O);
        frames(c, 200);
        assertNotEquals(GameState.PAUSED, c.engine().state());
    }

    @Test
    @DisplayName("Una pinza mantenida rota la pieza una sola vez")
    void pinchRotatesOnce() {
        GameController c = playing(PlayMode.RIGHT, Tetromino.T);
        hands.set(HandFixtures.hand(Side.RIGHT, Gesture.PINCH, 0.5, 0.3, 0));
        frames(c, 10);
        Piece once = Piece.spawn(Tetromino.T, 10).rotatedClockwise();
        assertTrue(once.sameShape(c.engine().current()));
    }

    @Test
    @DisplayName("El puno hace caida instantanea")
    void fistHardDrops() {
        GameController c = playing(PlayMode.RIGHT, Tetromino.O);
        hands.set(HandFixtures.hand(Side.RIGHT, Gesture.FIST, 0.5, 0.3, 0));
        frames(c, 3);
        assertEquals(4, c.engine().board().filledCells());
        assertTrue(c.engine().score() > 0);
    }

    @Test
    @DisplayName("Mover la mano a la derecha lleva la pieza a la derecha")
    void handMovesPiece() {
        GameController c = playing(PlayMode.RIGHT, Tetromino.O);
        hands.set(HandFixtures.hand(Side.RIGHT, Gesture.NONE, 0.95, 0.3, 0));
        frames(c, 30);
        assertEquals(8, c.engine().current().x());
        assertEquals(8, c.targetColumn());
    }

    @Test
    @DisplayName("Mantener la flecha izquierda mueve la pieza hasta la pared")
    void keyboardMoves() {
        GameController c = playing(PlayMode.RIGHT, Tetromino.O);
        keys.press(Action.LEFT).hold(Action.LEFT);
        frames(c, 40);
        assertEquals(0, c.engine().current().x());
    }

    @Test
    @DisplayName("ESC durante la partida vuelve al menu")
    void escapeReturnsToMenu() {
        GameController c = playing(PlayMode.RIGHT, Tetromino.O);
        keys.press(Action.BACK);
        frames(c, 1);
        assertEquals(GameState.MENU, c.engine().state());
        assertFalse(c.exitRequested());
    }

    @Test
    @DisplayName("ENTER tras el fin del juego empieza otra partida")
    void restartAfterGameOver() {
        GameController c = playing(PlayMode.RIGHT, Tetromino.O);
        for (int y = 2; y < 20; y++) c.engine().board().set(4, y, 1);
        keys.press(Action.DROP);
        frames(c, 1);
        assertEquals(GameState.GAME_OVER, c.engine().state());
        keys.press(Action.CONFIRM);
        frames(c, 1);
        assertEquals(GameState.PLAYING, c.engine().state());
        assertEquals(0, c.engine().board().filledCells());
    }

    @Test
    @DisplayName("C guarda la pieza (hold)")
    void holdKey() {
        GameController c = playing(PlayMode.RIGHT, Tetromino.I, Tetromino.O);
        keys.press(Action.HOLD);
        frames(c, 1);
        assertEquals(Tetromino.I, c.engine().held());
    }

    @Test
    @DisplayName("G en pausa guarda la partida y vuelve al menu")
    void saveFromPause() {
        GameController c = playing(PlayMode.RIGHT, Tetromino.O);
        keys.press(Action.DROP);
        frames(c, 1);
        int score = c.engine().score();
        keys.press(Action.PAUSE);
        frames(c, 1);
        keys.press(Action.SAVE);
        frames(c, 1);
        assertEquals(GameState.MENU, c.engine().state());
        assertTrue(saves.exists());
        assertEquals(score, saves.load().orElseThrow().score());
        assertEquals("Partida guardada", c.message());
    }

    @Test
    @DisplayName("G sin pausa no guarda nada")
    void saveOnlyWhenPaused() {
        GameController c = playing(PlayMode.RIGHT, Tetromino.O);
        keys.press(Action.SAVE);
        frames(c, 1);
        assertFalse(saves.exists());
    }

    @Test
    @DisplayName("C en el menu continua la partida guardada (en pausa) y la borra")
    void continueSavedGame() {
        GameController a = playing(PlayMode.RIGHT, Tetromino.O);
        keys.press(Action.DROP);
        frames(a, 1);
        keys.press(Action.PAUSE);
        frames(a, 1);
        keys.press(Action.SAVE);
        frames(a, 1);
        int score = a.engine().score();

        GameController b = controller(Tetromino.I);
        assertTrue(b.hasSavedGame());
        keys.press(Action.CONTINUE);
        frames(b, 1);
        assertEquals(GameState.PAUSED, b.engine().state());
        assertEquals(score, b.engine().score());
        assertEquals(4, b.engine().board().filledCells());
        assertFalse(saves.exists());
        keys.press(Action.PAUSE);
        frames(b, 1);
        assertEquals(GameState.PLAYING, b.engine().state());
    }

    @Test
    @DisplayName("C sin partida guardada avisa y sigue en el menu")
    void continueWithoutSave() {
        GameController c = controller(Tetromino.O);
        keys.press(Action.CONTINUE);
        frames(c, 1);
        assertEquals(GameState.MENU, c.engine().state());
        assertEquals("No hay partida guardada", c.message());
    }

    @Test
    @DisplayName("T en el menu muestra/oculta la tabla de puntajes")
    void toggleScores() {
        GameController c = controller(Tetromino.O);
        assertFalse(c.showingScores());
        keys.press(Action.SCORES);
        frames(c, 1);
        assertTrue(c.showingScores());
        keys.press(Action.SCORES);
        frames(c, 1);
        assertFalse(c.showingScores());
    }

    @Test
    @DisplayName("Los mensajes desaparecen solos")
    void messageExpires() {
        GameController c = controller(Tetromino.O);
        keys.press(Action.CONTINUE);
        frames(c, 1);
        frames(c, GameController.MESSAGE_FRAMES);
        assertEquals("", c.message());
    }
}
