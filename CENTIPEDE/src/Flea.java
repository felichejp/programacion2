import gamelab.graphics.GameCanvas;
import java.util.concurrent.ThreadLocalRandom;

public final class Flea extends EntidadCentipede {
    private static final double BASE_SPEED = 3.5;

    private int hp = 2;
    private double speed;
    private int lastSpawnedRow = -1;

    public Flea(int col) {
        this(col, 1);
    }

    public Flea(int col, int level) {
        super(col * GameConstants.CELL_SIZE, GameConstants.HUD_ROWS * GameConstants.CELL_SIZE,
              GameConstants.CELL_SIZE * 1.3, GameConstants.CELL_SIZE);
        double mult = Math.min(1.8, 1.0 + (Math.max(1, level) - 1) * 0.12);
        this.speed = BASE_SPEED * mult;
        this.animDelay = 3;
    }

    public int hp() { return hp; }
    public double speed() { return speed; }

    public boolean takeDamage() {
        hp--;
        if (hp == 1) {
            speed *= 2.0;
            return false;
        }
        if (hp <= 0) {
            destroy();
            return true;
        }
        return false;
    }

    /** Desciende verticalmente sembrando hongos en celdas vacías. */
    @Override
    public void update(PlayField field) {
        if (!isAlive()) return;
        advanceAnimation(4);
        moveBy(0, speed);

        int row = PlayField.worldToRow(centerY());
        int col = PlayField.worldToCol(centerX());
        if (field != null && row != lastSpawnedRow && row < GameConstants.ROWS - 2) {
            lastSpawnedRow = row;
            if (!field.isCellBlocked(row, col) && ThreadLocalRandom.current().nextInt(100) < 35) {
                field.spawnMushroom(row, col);
            }
        }

        if (y() > GameConstants.SCREEN_HEIGHT) {
            destroy();
        }
    }

    public void updateFlea(PlayField field) {
        update(field);
    }

    @Override
    public void update() {
        update((PlayField) null);
    }
    @Override
    public void draw(GameCanvas canvas) {
        if (!isAlive() || Assets.flea[0] == null) return;
        canvas.drawImage(Assets.flea[animFrame % 4], x(), y(), width(), height());
    }
}