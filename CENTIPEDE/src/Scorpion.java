import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

public final class Scorpion extends EntidadCentipede {
    private static final double BASE_SPEED = 3.0;
    private final double vx;

    public Scorpion(int row, int dirX) {
        this(row, dirX, 1);
    }

    public Scorpion(int row, int dirX, int level) {
        super(dirX > 0 ? -GameConstants.CELL_SIZE * 1.5 : GameConstants.SCREEN_WIDTH,
              row * GameConstants.CELL_SIZE,
              GameConstants.CELL_SIZE * 1.5,
              GameConstants.CELL_SIZE);
        double mult = Math.min(1.8, 1.0 + (Math.max(1, level) - 1) * 0.12);
        this.vx = (dirX >= 0 ? 1 : -1) * (BASE_SPEED * mult);
        this.animDelay = 4;
    }

    /** Cruza horizontalmente envenenando los hongos que encuentra a su paso. */
    @Override
    public void update(PlayField field) {
        if (!isAlive()) return;
        advanceAnimation(4);
        moveBy(vx, 0);

        if (field != null) {
            int row = PlayField.worldToRow(centerY());
            int col = PlayField.worldToCol(centerX());
            Mushroom m = field.getMushroomAt(row, col);
            if (m != null) {
                m.poison();
            }
        }

        if ((vx > 0 && x() > GameConstants.SCREEN_WIDTH + 20)
                || (vx < 0 && x() + width() < -20)) {
            destroy();
        }
    }

    public void updateScorpion(PlayField field) {
        update(field);
    }

    @Override
    public void update() {
        update((PlayField) null);
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (!isAlive() || Assets.scorpionRight[0] == null) return;
        GameImage sprite = (vx >= 0) ? Assets.scorpionRight[animFrame % 4] : Assets.scorpionLeft[animFrame % 4];
        canvas.drawImage(sprite, x(), y(), width(), height());
    }
}