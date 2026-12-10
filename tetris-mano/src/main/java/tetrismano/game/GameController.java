package tetrismano.game;

import java.util.Optional;
import tetrismano.input.Gesture;
import tetrismano.input.Hand;
import tetrismano.input.HandMapping;
import tetrismano.input.HandSource;
import tetrismano.input.GestureFilter;
import tetrismano.input.Side;
import tetrismano.model.GameSnapshot;
import tetrismano.model.GameState;
import tetrismano.model.TetrisEngine;
import tetrismano.persistence.SaveGameRepository;

/**
 * Une la entrada (teclado + mano) con el {@link TetrisEngine}. No dibuja ni depende de GameLab,
 * por eso se puede probar con teclado y manos falsos.
 *
 * <p>Llamar a {@link #update(Controls)} una vez por frame.
 */
public final class GameController {
    /** Frames sin ver la mano (con camara activa) antes de pausar solo (~1 s). */
    public static final int AUTO_PAUSE_FRAMES = 60;
    /** Frames entre movimientos repetidos con teclado y con la mano. */
    public static final int KEY_REPEAT = 6, HAND_REPEAT = 2;
    /** Duracion de los mensajes breves (~2 s). */
    public static final int MESSAGE_FRAMES = 120;

    private final TetrisEngine engine;
    private final HandSource hands;
    private final SaveGameRepository saves;
    private final GestureFilter filter = new GestureFilter();
    private final ActiveHandSelector selector = new ActiveHandSelector();
    private final MenuSelector menu = new MenuSelector();

    private PlayMode mode = PlayMode.RIGHT;
    private Hand active;
    private int noHandFrames, moveCooldown, messageTimer;
    private String message = "";
    private boolean exitRequested, showScores;

    public GameController(TetrisEngine engine, HandSource hands, SaveGameRepository saves) {
        this.engine = engine;
        this.hands = hands;
        this.saves = saves;
    }

    /** Avanza un frame. */
    public void update(Controls keys) {
        ActiveHandSelector.Selection sel = selector.select(hands);
        if (sel.switched()) filter.reset(sel.hand().gesture());
        active = sel.hand();
        filter.update(active);
        boolean pinch = filter.pressed(Gesture.PINCH);
        boolean fist = filter.pressed(Gesture.FIST);
        if (messageTimer > 0 && --messageTimer == 0) message = "";

        boolean soft = false, skipTick = false;
        switch (engine.state()) {
            case MENU -> updateMenu(keys);
            case PLAYING -> {
                PlayResult r = updatePlaying(keys, pinch, fist);
                soft = r.soft;
                skipTick = r.dropped;
            }
            case PAUSED -> updatePaused(keys, pinch);
            case CLEARING -> { }
            case GAME_OVER -> {
                if (pinch || keys.pressed(Action.CONFIRM)) restart();
                else if (keys.pressed(Action.BACK)) engine.toMenu();
            }
        }
        if (!skipTick) engine.tick(soft);
    }

    // ------------------------------------------------------------------ estados

    private void updateMenu(Controls keys) {
        if (keys.pressed(Action.BACK)) {
            if (showScores) showScores = false; else exitRequested = true;
            return;
        }
        if (keys.pressed(Action.SCORES)) showScores = !showScores;
        if (keys.pressed(Action.LEFT)) menu.left();
        if (keys.pressed(Action.RIGHT)) menu.right();
        if (keys.pressed(Action.PICK_LEFT)) menu.select(PlayMode.LEFT.ordinal());
        if (keys.pressed(Action.PICK_RIGHT)) menu.select(PlayMode.RIGHT.ordinal());
        if (keys.pressed(Action.PICK_ANY)) menu.select(PlayMode.ANY.ordinal());
        if (keys.pressed(Action.CONTINUE)) {
            continueSaved();
            return;
        }
        if (keys.pressed(Action.CONFIRM) || keys.pressed(Action.DROP)) {
            startGame(menu.selected());
            return;
        }
        Hand l = hands.hand(Side.LEFT), r = hands.hand(Side.RIGHT);
        menu.updatePinch(l != null && l.gesture() == Gesture.PINCH, r != null && r.gesture() == Gesture.PINCH)
            .ifPresent(this::startGame);
    }

    private record PlayResult(boolean soft, boolean dropped) { }

    private PlayResult updatePlaying(Controls keys, boolean pinch, boolean fist) {
        if (keys.pressed(Action.BACK)) { engine.toMenu(); return new PlayResult(false, true); }
        if (keys.pressed(Action.PAUSE)) { engine.pause(false); return new PlayResult(false, true); }

        noHandFrames = active == null ? noHandFrames + 1 : 0;
        if (hands.trackerSeen() && noHandFrames > AUTO_PAUSE_FRAMES) {
            engine.pause(true);
            return new PlayResult(false, true);
        }

        // movimiento horizontal: la palma marca la columna; las flechas tienen prioridad
        int dir = 0;
        int target = targetColumn();
        if (active != null && target >= 0) dir = Integer.compare(target, engine.current().x());
        boolean keyLeft = keys.down(Action.LEFT), keyRight = keys.down(Action.RIGHT);
        if (keyLeft || keyRight) dir = keyLeft ? -1 : 1;
        if (keys.pressed(Action.LEFT) || keys.pressed(Action.RIGHT)) moveCooldown = 0;
        if (dir != 0 && --moveCooldown <= 0) {
            engine.move(dir);
            moveCooldown = keyLeft || keyRight ? KEY_REPEAT : HAND_REPEAT;
        }

        if (pinch || keys.pressed(Action.ROTATE)) engine.rotate();
        if (keys.pressed(Action.HOLD)) engine.hold();
        if (fist || keys.pressed(Action.DROP)) {
            engine.hardDrop();
            return new PlayResult(false, true);
        }
        boolean soft = keys.down(Action.DOWN) || HandMapping.isSoftDrop(active, filter.stable());
        return new PlayResult(soft, false);
    }

    private void updatePaused(Controls keys, boolean pinch) {
        if (keys.pressed(Action.BACK)) { engine.toMenu(); return; }
        if (keys.pressed(Action.SAVE)) { saveAndQuit(); return; }
        boolean resume = keys.pressed(Action.PAUSE) || keys.pressed(Action.CONFIRM) || pinch
                || (engine.isAutoPaused() && active != null);
        if (resume) {
            engine.resume();
            noHandFrames = 0;
        }
    }

    // ------------------------------------------------------------------ acciones

    /** Empieza una partida nueva con la mano indicada. */
    public void startGame(PlayMode m) {
        useMode(m);
        restart();
    }

    private void useMode(PlayMode m) {
        mode = m;
        selector.setMode(m);
        menu.resetHold();
        showScores = false;
    }

    private void restart() {
        noHandFrames = 0;
        engine.newGame();
    }

    private void saveAndQuit() {
        try {
            saves.save(engine.snapshot());
            engine.toMenu();
            say("Partida guardada");
        } catch (RuntimeException e) {
            say("No se pudo guardar");
        }
    }

    private void continueSaved() {
        Optional<GameSnapshot> s = saves.load();
        if (s.isEmpty()) {
            say(saves.exists() ? "Partida guardada dañada" : "No hay partida guardada");
            return;
        }
        try {
            useMode(menu.selected());
            engine.restore(s.get());
            saves.delete();
            noHandFrames = 0;
            say("Partida recuperada: P o pinza para seguir");
        } catch (IllegalArgumentException e) {
            say("Partida guardada dañada");
        }
    }

    private void say(String text) {
        message = text;
        messageTimer = MESSAGE_FRAMES;
    }

    // ------------------------------------------------------------------ consultas para la vista

    /** @return columna a la que apunta la mano, o -1 si no aplica. */
    public int targetColumn() {
        if (engine.state() != GameState.PLAYING || !filter.hasHand()) return -1;
        return HandMapping.targetColumn(HandMapping.ratio(filter.smoothX()), TetrisEngine.COLS,
                engine.current().width());
    }

    public TetrisEngine engine() { return engine; }
    public HandSource hands() { return hands; }
    public PlayMode mode() { return mode; }
    public MenuSelector menu() { return menu; }
    public Hand activeHand() { return active; }
    public Gesture stableGesture() { return filter.stable(); }
    public boolean exitRequested() { return exitRequested; }
    public boolean showingScores() { return showScores; }
    public boolean hasSavedGame() { return saves.exists(); }
    public String message() { return message; }
    public int messageTimer() { return messageTimer; }
}
