package inicio;
import gamelab.core.Game;
import gamelab.core.World;
import gamelab.graphics.GameCanvas;
import gamelab.input.Input;
import gamelab.input.Key;

import java.nio.file.Path;
import java.nio.file.Paths;

public final class SpaceInvadersGame extends Game {
    private final World world = new World();
    private final SpaceInvadersSimulation simulation;
    private final GameStateRepository repository;
    private final SpaceInvadersGameObject gameObject;

    public SpaceInvadersGame(int width, int height, Path savePath) {
        super("Space Invaders - GameLab", width, height);
        this.simulation = new SpaceInvadersSimulation(width, height);
        this.repository = new FileGameStateRepository(savePath);
        this.gameObject = new SpaceInvadersGameObject(simulation, this::stepSimulation);
        this.world.add(this.gameObject);
    }

    private void stepSimulation() {
        Input in = input();

        if (in.isKeyPressed(Key.ESCAPE) || in.isKeyPressed(Key.P)) {
            simulation.togglePause();
            gameObject.setStatusBanner(simulation.getStatus() == GameStatus.PAUSED ? "Pausado" : "Reanudado");
        }

        if (in.isKeyPressed(Key.S)) {
            simulation.saveTo(repository);
            gameObject.setStatusBanner("Estado guardado.");
        }

        if (in.isKeyPressed(Key.L)) {
            boolean loaded = simulation.loadFrom(repository);
            gameObject.setStatusBanner(loaded ? "Estado cargado." : "No hay partida guardada.");
        }

        if (in.isKeyPressed(Key.R)) {
            simulation.resetNewGame();
            gameObject.setStatusBanner("Nueva partida iniciada.");
        }

        boolean moveLeft = in.isKeyDown(Key.LEFT) || in.isKeyDown(Key.A);
        boolean moveRight = in.isKeyDown(Key.RIGHT) || in.isKeyDown(Key.D);
        boolean shoot = in.isKeyPressed(Key.SPACE);

        simulation.update(SpaceInvadersSimulation.DEFAULT_DT, moveLeft, moveRight, shoot);
    }

    @Override
    public void start() {
        // La simulación y el objeto principal ya se inicializan en el constructor.
    }

    @Override
    public void update() {
        world.update();
    }

    @Override
    public void draw(GameCanvas canvas) {
        world.draw(canvas);
    }

    public static void main(String[] args) {
        SpaceInvadersGame game = new SpaceInvadersGame(800, 600, Paths.get("saves/space_invaders.save"));
        game.run();
    }
}