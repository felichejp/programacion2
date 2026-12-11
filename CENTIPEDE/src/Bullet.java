import gamelab.graphics.GameCanvas;

public final class Bullet extends EntidadCentipede {
    public Bullet(double x, double y) {
        super(x, y, GameConstants.CELL_SIZE, GameConstants.CELL_SIZE);
    }

    @Override
    public void update() {
        moveBy(0, -GameConstants.BULLET_SPEED);
        if (y() + height() < GameConstants.HUD_ROWS * GameConstants.CELL_SIZE) {
            destroy();
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (!isAlive() || Assets.bullet == null) return;
        canvas.drawImage(Assets.bullet, x() - width() * 0.5, y(), width() * 2, height());
    }
}