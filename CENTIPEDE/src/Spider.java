import gamelab.graphics.GameCanvas;
import java.util.concurrent.ThreadLocalRandom;

public final class Spider extends EntidadCentipede {
    private static final double SPEED_X = 2.5;
    private static final double SPEED_Y = 2.6;

    private final int dirX; // 1 = cruza hacia la derecha, -1 = cruza hacia la izquierda
    private double vx;
    private double vy;
    private int stateTimer;
    private int verticalStreak = 0;
    private final double minY;
    private final double maxY;

    private final double speedX;
    private final double speedY;

    public Spider(double x, double y, int dirX) {
        this(x, y, dirX, 1);
    }

    public Spider(double x, double y, int dirX, int level) {
        super(x, y, GameConstants.CELL_SIZE * 1.5, GameConstants.CELL_SIZE);
        double mult = Math.min(1.8, 1.0 + (Math.max(1, level) - 1) * 0.12);
        this.speedX = SPEED_X * mult;
        this.speedY = SPEED_Y * mult;
        this.dirX = (dirX >= 0) ? 1 : -1;
        this.vx = this.dirX * this.speedX;
        this.vy = this.speedY;
        this.minY = (GameConstants.HUD_ROWS + 6) * GameConstants.CELL_SIZE;
        this.maxY = GameConstants.SCREEN_HEIGHT - height();
        this.animDelay = 3;
        chooseNextPattern(true);
    }

    private void chooseNextPattern(boolean forceDiagonal) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        vy = rnd.nextBoolean() ? SPEED_Y : -SPEED_Y;

        // Máximo 1 tramo vertical seguido para que nunca se quede estancada en el sitio
        boolean goVertical = !forceDiagonal && verticalStreak == 0 && rnd.nextInt(3) == 1;
        if (goVertical) {
            vx = 0.0;
            verticalStreak++;
            stateTimer = rnd.nextInt(20, 40);
        } else {
            vx = dirX * SPEED_X;
            verticalStreak = 0;
            stateTimer = rnd.nextInt(30, 65);
        }
    }

    public int calculateScore(Player player) {
        if (player == null) return 300;
        double dist = Math.abs(player.centerY() - centerY());
        if (dist <= GameConstants.CELL_SIZE * 2.5) return 900;
        if (dist <= GameConstants.CELL_SIZE * 5.0) return 600;
        return 300;
    }

    /** Ejecuta el patrón errático en zigzag, rebote vertical y consumo de hongos. */
    @Override
    public void update(PlayField field) {
        if (!isAlive()) return;
        advanceAnimation(8);

        stateTimer--;
        if (stateTimer <= 0) {
            chooseNextPattern(false);
        }

        moveBy(vx, vy);

        if (y() <= minY) {
            setPosition(x(), minY);
            vy = Math.abs(vy);
        } else if (y() >= maxY) {
            setPosition(x(), maxY);
            vy = -Math.abs(vy);
        }

        if (field != null && ThreadLocalRandom.current().nextInt(100) < 20) {
            int row = PlayField.worldToRow(centerY());
            int col = PlayField.worldToCol(centerX());
            if (field.isCellBlocked(row, col)) {
                field.removeMushroom(row, col);
            }
        }

        if ((dirX > 0 && x() > GameConstants.SCREEN_WIDTH + 20)
                || (dirX < 0 && x() + width() < -20)) {
            destroy();
        }
    }

    public void updateSpider(PlayField field) {
        update(field);
    }

    @Override
    public void update() {
        update((PlayField) null);
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (!isAlive() || Assets.spider[0] == null) return;
        canvas.drawImage(Assets.spider[animFrame % 8], x(), y(), width(), height());
    }
}