import gamelab.graphics.GameCanvas;

public final class Player extends EntidadCentipede {
    private int lives;
    private int invulnerableFrames;
    private Bullet activeBullet;

    public Player() {
        super(
            (GameConstants.SCREEN_WIDTH - GameConstants.CELL_SIZE) / 2.0,
            (GameConstants.ROWS - 2) * GameConstants.CELL_SIZE,
            GameConstants.CELL_SIZE,
            GameConstants.CELL_SIZE
        );
        this.lives = GameConstants.INITIAL_LIVES;
    }

    public int lives() { return lives; }
    public void setLives(int lives) { this.lives = Math.max(0, lives); }
    public boolean isInvulnerable() { return invulnerableFrames > 0; }
    public int invulnerableFrames() { return invulnerableFrames; }
    public Bullet activeBullet() { return activeBullet; }
    public boolean canShoot() { return activeBullet == null || !activeBullet.isAlive(); }

    public void move(double dx, double dy, PlayField field) {
        double minX = 0;
        double maxX = GameConstants.SCREEN_WIDTH - width();
        double minY = GameConstants.PLAYER_ZONE_START_ROW * GameConstants.CELL_SIZE + height() * 0.2;
        double maxY = GameConstants.SCREEN_HEIGHT - height() * 1.45;

        boolean encimado = collidesWithMushroom(x(), y(), field);

        double targetX = Math.max(minX, Math.min(maxX, x() + dx));
        if (encimado || !collidesWithMushroom(targetX, y(), field)) {
            setPosition(targetX, y());
        }

        double targetY = Math.max(minY, Math.min(maxY, y() + dy));
        if (encimado || !collidesWithMushroom(x(), targetY, field)) {
            setPosition(x(), targetY);
        }
    }

    private boolean collidesWithMushroom(double px, double py, PlayField field) {
        if (field == null) return false;

        // 1. Cuerpo principal y base de la nave (evita sentarse encima de hongos y choca de lado a su altura)
        if (overlapsGrid(px + 3, px + width() - 3, py + height() * 0.45, py + height() * 1.40, field)) {
            return true;
        }

        // 2. Punta central del cañón (estrecha para no engancharse en diagonal al pasar por debajo de un hongo)
        return overlapsGrid(px + 9, px + width() - 9, py + 2, py + height() * 0.45, field);
    }

    private boolean overlapsGrid(double left, double right, double top, double bottom, PlayField field) {
        int leftCol   = PlayField.worldToCol(left);
        int rightCol  = PlayField.worldToCol(right);
        int topRow    = PlayField.worldToRow(top);
        int bottomRow = PlayField.worldToRow(bottom);

        for (int r = topRow; r <= bottomRow; r++) {
            for (int c = leftCol; c <= rightCol; c++) {
                if (field.isCellBlocked(r, c)) {
                    return true;
                }
            }
        }
        return false;
    }

    public Bullet shoot() {
        if (!canShoot()) {
            return null;
        }
        activeBullet = new Bullet(x(), y() - GameConstants.CELL_SIZE * 0.5);
        return activeBullet;
    }

    public boolean loseLife() {
        if (isInvulnerable() || lives <= 0) {
            return false;
        }
        lives--;
        resetPosition();
        invulnerableFrames = GameConstants.INVULNERABLE_FRAMES;
        return true;
    }

    public void resetPosition() {
        setPosition(
            (GameConstants.SCREEN_WIDTH - GameConstants.CELL_SIZE) / 2.0,
            (GameConstants.ROWS - 2) * GameConstants.CELL_SIZE
        );
        activeBullet = null;
    }

    @Override
    public void update() {
        if (invulnerableFrames > 0) {
            invulnerableFrames--;
        }
        if (activeBullet != null && !activeBullet.isAlive()) {
            activeBullet = null;
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (Assets.playerReady == null) return;
        if (isInvulnerable() && (invulnerableFrames / 4) % 2 == 0) {
            return;
        }
        if (canShoot()) {
            canvas.drawImage(Assets.playerReady, x() - width() * 0.5, y() - height() * 0.5, width() * 2, height() * 2);
        } else {
            canvas.drawImage(Assets.playerShooting, x() - width() * 0.5, y(), width() * 2, height());
        }
    }
}