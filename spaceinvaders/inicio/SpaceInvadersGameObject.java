package inicio;

import gamelab.core.GameObject;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;

public class SpaceInvadersGameObject implements GameObject {
    private final SpaceInvadersSimulation simulation;
    private final Runnable onUpdateTick;
    private String statusBanner = "";

    public SpaceInvadersGameObject(SpaceInvadersSimulation simulation, Runnable onUpdateTick) {
        this.simulation = simulation;
        this.onUpdateTick = onUpdateTick;
    }

    public void setStatusBanner(String statusBanner) {
        this.statusBanner = statusBanner == null ? "" : statusBanner;
    }

    @Override
    public void update() {
        if (onUpdateTick != null) {
            onUpdateTick.run();
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        double w = canvas.width();
        double h = canvas.height();

        canvas.clear(Color.BLACK);

        double offset = simulation.getBackgroundOffsetY();
        canvas.setColor(Color.GRAY);
        for (int i = 0; i < 24; i++) {
            double baseX = ((i * 97) % Math.max(1, (int) w));
            double starY = ((i * 53 + offset) % h);
            canvas.fillRectangle(baseX, starY, 2.0, 6.0);
        }

        canvas.setColor(Color.GREEN);
        canvas.fillRectangle(
                simulation.getPlayerX(),
                simulation.getPlayerY(),
                simulation.getPlayerWidth(),
                simulation.getPlayerHeight()
        );

        for (SpaceInvadersSimulation.Invader inv : simulation.getInvaders()) {
            if (!inv.alive) {
                continue;
            }
            canvas.setColor(inv.points >= 30 ? Color.YELLOW : Color.RED);
            canvas.fillRectangle(inv.x, inv.y, inv.width, inv.height);
        }

        for (SpaceInvadersSimulation.Projectile p : simulation.getProjectiles()) {
            canvas.setColor(p.fromPlayer ? Color.WHITE : Color.BLUE);
            canvas.fillRectangle(p.x, p.y, p.width, p.height);
        }

        canvas.setColor(Color.WHITE);
        canvas.drawText(
                "SCORE: " + simulation.getScore()
                        + "   WAVE: " + simulation.getWave()
                        + "   LIVES: " + simulation.getLives(),
                16.0,
                26.0,
                16
        );
        canvas.drawText(
                "[A/D o <-/->] Mover  [SPACE] Disparar  [P/ESC] Pausa  [S] Guardar  [L] Cargar  [R] Reiniciar",
                16.0,
                h - 14.0,
                12
        );

        if (!statusBanner.isBlank()) {
            canvas.setColor(Color.YELLOW);
            canvas.drawText(statusBanner, 16.0, 50.0, 14);
        }

        if (simulation.getStatus() == GameStatus.PAUSED) {
            canvas.setColor(Color.YELLOW);
            canvas.drawText("JUEGO EN PAUSA", w / 2.0 - 80.0, h / 2.0, 24);
        } else if (simulation.getStatus() == GameStatus.GAME_OVER) {
            canvas.setColor(Color.RED);
            canvas.drawText("GAME OVER - Pulsa R para reiniciar", w / 2.0 - 165.0, h / 2.0, 22);
        }
    }
}