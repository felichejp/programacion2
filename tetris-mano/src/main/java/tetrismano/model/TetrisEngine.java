package tetrismano.model;

import java.util.List;

/**
 * Reglas del Tetris, sin dibujo ni entrada: se puede probar y reutilizar con cualquier interfaz.
 *
 * <p>Uso tipico, una vez por frame (60 por segundo):
 * <pre>{@code
 *   engine.move(-1);          // segun la entrada
 *   engine.rotate();
 *   engine.tick(softDrop);    // gravedad, bloqueo, animacion de lineas y avisos
 * }</pre>
 */
public final class TetrisEngine {
    public static final int COLS = 10, ROWS = 20;
    /** Frames que una pieza apoyada espera antes de fijarse. */
    public static final int LOCK_DELAY = 30;
    /** Frames que dura el parpadeo de las lineas completas. */
    public static final int CLEAR_FRAMES = 20;
    /** Con caida rapida la pieza baja una fila cada este numero de frames. */
    public static final int SOFT_DROP_FRAMES = 2;
    /** Duracion (frames) de los avisos de linea multiple y de subida de nivel. */
    public static final int CLEAR_POPUP_FRAMES = 70, LEVEL_POPUP_FRAMES = 80;

    /** Piezas siguientes que se guardan con la partida. */
    public static final int PREVIEW_SAVED = 7;

    /** Desplazamientos que se prueban al rotar si la pieza no cabe ("wall kicks"). */
    private static final int[][] KICKS = {{0, 0}, {-1, 0}, {1, 0}, {-2, 0}, {2, 0}, {0, -1}};

    private final Board board = new Board(COLS, ROWS);
    private final PieceBag bag;
    private final ScoreKeeper scores;
    private String playerName = "Jugador";
    private int lastRank = -1;

    private GameState state = GameState.MENU;
    private Piece current;
    private Tetromino held;
    private boolean canHold;
    private int score, lines, record;
    private int gravityTick, lockTimer, clearTimer, popupTimer;
    private boolean autoPaused;
    private List<Integer> clearing = List.of();
    private String popup = "";

    /**
     * @param bag    generador de piezas
     * @param scores donde se registran los resultados (tabla de puntajes)
     */
    public TetrisEngine(PieceBag bag, ScoreKeeper scores) {
        this.bag = bag;
        this.scores = scores;
        this.record = scores.best();
    }

    /** Nombre con el que se registran los puntajes en la tabla. */
    public void setPlayerName(String name) { this.playerName = name; }

    public String playerName() { return playerName; }

    // ------------------------------------------------------------------ ciclo de vida

    /** Vacia el tablero y empieza una partida nueva. */
    public void newGame() {
        board.reset();
        bag.reset();
        score = 0;
        lines = 0;
        held = null;
        popup = "";
        popupTimer = 0;
        autoPaused = false;
        lastRank = -1;
        clearing = List.of();
        state = GameState.PLAYING;
        spawn(bag.next());
    }

    // ------------------------------------------------------------------ guardar / continuar

    /**
     * Foto de la partida para guardarla. Solo es posible jugando o en pausa
     * (no durante la animacion de lineas, ni en el menu o tras perder).
     */
    public GameSnapshot snapshot() {
        if (state != GameState.PLAYING && state != GameState.PAUSED)
            throw new IllegalStateException("Solo se puede guardar una partida en curso (estado " + state + ")");
        bag.peek(PREVIEW_SAVED - 1);                       // asegura que la cola tenga las proximas piezas
        List<Tetromino> queue = bag.snapshot();
        return new GameSnapshot(board.toArray(), current.type(), current.cells(), current.x(), current.y(),
                held, canHold, score, lines, queue);
    }

    /** Carga una partida guardada. Queda en pausa para que el jugador la reanude cuando quiera. */
    public void restore(GameSnapshot s) {
        board.load(s.board());
        Piece p = new Piece(s.piece(), s.cells(), s.x(), s.y());
        if (board.collides(p)) throw new IllegalArgumentException("La pieza guardada no cabe en el tablero");
        bag.restore(s.queue());
        current = p;
        held = s.held();
        canHold = s.canHold();
        score = s.score();
        lines = s.lines();
        gravityTick = 0;
        lockTimer = 0;
        popup = "";
        popupTimer = 0;
        lastRank = -1;
        clearing = List.of();
        state = GameState.PAUSED;
        autoPaused = false;
    }

    /** Pausa la partida. {@code auto} indica que la pausa la provoco la perdida de la mano. */
    public void pause(boolean auto) {
        if (state != GameState.PLAYING) return;
        state = GameState.PAUSED;
        autoPaused = auto;
    }

    public void resume() {
        if (state != GameState.PAUSED) return;
        state = GameState.PLAYING;
        autoPaused = false;
    }

    public void toMenu() { state = GameState.MENU; }

    // ------------------------------------------------------------------ acciones

    /** Mueve la pieza {@code dx} columnas. @return {@code true} si se pudo mover. */
    public boolean move(int dx) {
        if (state != GameState.PLAYING) return false;
        Piece p = current.moved(dx, 0);
        if (board.collides(p)) return false;
        current = p;
        lockTimer = Math.min(lockTimer, LOCK_DELAY / 2);   // moverse da algo de tiempo extra
        return true;
    }

    /** Rota en sentido horario probando los "wall kicks". @return {@code true} si se pudo rotar. */
    public boolean rotate() {
        if (state != GameState.PLAYING || !current.type().rotates()) return false;
        Piece r = current.rotatedClockwise();
        for (int[] k : KICKS) {
            Piece candidate = r.moved(k[0], k[1]);
            if (!board.collides(candidate)) {
                current = candidate;
                lockTimer = Math.min(lockTimer, LOCK_DELAY / 2);
                return true;
            }
        }
        return false;
    }

    /** Deja caer la pieza hasta el fondo y la fija al instante. */
    public void hardDrop() {
        if (state != GameState.PLAYING) return;
        Piece g = ghost();
        score += (g.y() - current.y()) * Scoring.HARD_DROP_POINTS;
        current = g;
        lock();
    }

    /**
     * Guarda la pieza actual para mas tarde (o la cambia por la guardada).
     * Solo se puede usar una vez por pieza. @return {@code true} si se guardo.
     */
    public boolean hold() {
        if (state != GameState.PLAYING || !canHold) return false;
        Tetromino out = current.type();
        Tetromino in = held != null ? held : bag.next();
        held = out;
        spawn(in);
        canHold = false;
        return true;
    }

    /**
     * Avanza un frame: cuenta atras de avisos, animacion de lineas y gravedad/bloqueo.
     * @param softDrop {@code true} si el jugador pide caida rapida
     */
    public void tick(boolean softDrop) {
        if (popupTimer > 0) popupTimer--;
        switch (state) {
            case CLEARING -> { if (--clearTimer <= 0) finishClear(); }
            case PLAYING -> gravity(softDrop);
            default -> { }
        }
    }

    // ------------------------------------------------------------------ reglas internas

    private void gravity(boolean soft) {
        if (board.collides(current.moved(0, 1))) {
            if (++lockTimer >= LOCK_DELAY) lock();
            return;
        }
        lockTimer = 0;
        if (++gravityTick >= (soft ? SOFT_DROP_FRAMES : Scoring.gravityFrames(level()))) {
            gravityTick = 0;
            current = current.moved(0, 1);
            if (soft) score += Scoring.SOFT_DROP_POINTS;
        }
    }

    private void spawn(Tetromino type) {
        current = Piece.spawn(type, COLS);
        gravityTick = 0;
        lockTimer = 0;
        canHold = true;
        if (board.collides(current)) gameOver();
    }

    private void gameOver() {
        state = GameState.GAME_OVER;
        lastRank = score > 0 ? scores.submit(playerName, score, lines, level()) : -1;
        record = Math.max(record, scores.best());
    }

    private void lock() {
        board.place(current);
        clearing = board.fullRows();
        if (clearing.isEmpty()) {
            spawn(bag.next());
            return;
        }
        int n = clearing.size();
        score += Scoring.pointsForLines(n, level());
        popup = Scoring.clearLabel(n);
        popupTimer = n >= 2 ? CLEAR_POPUP_FRAMES : 0;
        clearTimer = CLEAR_FRAMES;
        state = GameState.CLEARING;
    }

    private void finishClear() {
        board.clearRows(clearing);
        int before = level();
        lines += clearing.size();
        if (level() > before) {
            popup = "NIVEL " + level();
            popupTimer = LEVEL_POPUP_FRAMES;
        }
        clearing = List.of();
        state = GameState.PLAYING;
        spawn(bag.next());
    }

    // ------------------------------------------------------------------ consultas

    /** @return donde caeria la pieza actual si se soltara ahora. */
    public Piece ghost() {
        Piece g = current;
        while (!board.collides(g.moved(0, 1))) g = g.moved(0, 1);
        return g;
    }

    /** @return la pieza {@code i} de la cola de siguientes (0 = la proxima). */
    public Tetromino next(int i) { return bag.peek(i); }

    public GameState state() { return state; }
    public Board board() { return board; }
    public Piece current() { return current; }
    public Tetromino held() { return held; }
    public boolean canHold() { return canHold; }
    public int score() { return score; }
    public int lines() { return lines; }
    public int level() { return Scoring.levelForLines(lines); }
    public int record() { return record; }
    public boolean isAutoPaused() { return autoPaused; }
    public List<Integer> clearingRows() { return clearing; }
    public int clearTimer() { return clearTimer; }
    public String popup() { return popup; }
    public int popupTimer() { return popupTimer; }

    /** @return puesto conseguido en la tabla en la ultima partida (1 = primero) o -1. */
    public int lastRank() { return lastRank; }

    /** @return {@code true} si la partida termino con un record nuevo. */
    public boolean isNewRecord() { return lastRank == 1; }
}
