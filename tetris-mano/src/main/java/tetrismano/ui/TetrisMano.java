package tetrismano.ui;

import gamelab.core.Game;
import gamelab.graphics.GameCanvas;
import java.nio.file.Path;
import java.util.Random;
import tetrismano.config.AppConfig;
import tetrismano.game.GameController;
import tetrismano.input.HandInput;
import tetrismano.input.TrackerLauncher;
import tetrismano.model.GameState;
import tetrismano.model.PieceBag;
import tetrismano.model.TetrisEngine;
import tetrismano.persistence.FileSaveGameRepository;
import tetrismano.persistence.HighScores;
import tetrismano.persistence.SaveGameRepository;

/**
 * Punto de entrada: ventana GameLab de Tetris controlado con la mano (MediaPipe).
 * <ul>
 *   <li>Mover la mano a los lados = mover la pieza</li>
 *   <li>Pinza (pulgar + indice) = rotar</li>
 *   <li>Puno = caida instantanea</li>
 *   <li>Bajar la mano = caida rapida</li>
 * </ul>
 * Teclado: flechas, ESPACIO, C (guardar pieza), P (pausa), G (guardar partida), ESC (menu / salir).
 */
public final class TetrisMano extends Game {
    private final AppConfig config;
    private final HandInput hands = new HandInput();
    private final HighScores scores;
    private final SaveGameRepository saves;
    private final GameController controller;
    private final Renderer renderer;
    private final GameLabControls controls = new GameLabControls(this::input);

    public TetrisMano(AppConfig config) {
        super("Tetris con la mano - MediaPipe + GameLab", Renderer.W, Renderer.H);
        this.config = config;
        this.scores = HighScores.csv(config.scoresFile());
        if (scores.importLegacy(Path.of("record.txt")))
            System.out.println("Importado el record antiguo de record.txt a " + config.scoresFile());
        this.saves = new FileSaveGameRepository(config.saveFile());
        TetrisEngine engine = new TetrisEngine(new PieceBag(new Random()), scores);
        engine.setPlayerName(config.playerName());
        this.controller = new GameController(engine, hands, saves);
        this.renderer = new Renderer(controller, scores);
    }

    @Override public void start() {
        if (config.camera()) {
            hands.listen(config.port());
            TrackerLauncher.launch(Path.of("").toAbsolutePath(), config.port(), config.cameraIndex(),
                    config.preview(), hands);
        } else {
            hands.reportError("Modo teclado (--no-camera)");
        }
        Runtime.getRuntime().addShutdownHook(new Thread(this::autoSave, "autosave"));
    }

    @Override public void update() {
        controller.update(controls);
        if (controller.exitRequested()) stop();
    }

    @Override public void draw(GameCanvas cv) { renderer.draw(cv); }

    /** Si se cierra la ventana a media partida, se guarda para continuarla despues. */
    private void autoSave() {
        GameState s = controller.engine().state();
        if (s != GameState.PLAYING && s != GameState.PAUSED) return;
        try {
            saves.save(controller.engine().snapshot());
            System.out.println("Partida guardada automaticamente en " + config.saveFile());
        } catch (RuntimeException e) {
            System.err.println("No se pudo guardar la partida al salir: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        AppConfig config;
        try {
            config = AppConfig.parse(args);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(2);
            return;
        }
        if (config.help()) {
            System.out.println(AppConfig.usage());
            return;
        }
        new TetrisMano(config).run();
    }
}
