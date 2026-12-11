import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

public final class Mushroom extends EntidadCentipede {
    public static final int MAX_HEALTH = 4;

    private final int row;
    private final int col;
    private int health;
    private boolean poisoned;

    public Mushroom(int row, int col) {
        super(col * GameConstants.CELL_SIZE, row * GameConstants.CELL_SIZE,
              GameConstants.CELL_SIZE, GameConstants.CELL_SIZE);
        this.row = row;
        this.col = col;
        this.health = MAX_HEALTH;
        this.poisoned = false;
    }

    public int row() { return row; }
    public int col() { return col; }
    public int health() { return health; }
    public boolean isPoisoned() { return poisoned; }
    public boolean isDamaged() { return health < MAX_HEALTH; }

    public void takeDamage() {
        if (health > 0) {
            health--;
            if (health == 0) {
                destroy();
            }
        }
    }

    public void poison() {
        this.poisoned = true;
    }

    public boolean heal() {
        boolean wasDamagedOrPoisoned = isDamaged() || poisoned;
        this.health = MAX_HEALTH;
        this.poisoned = false;
        return wasDamagedOrPoisoned;
    }

    public void restoreState(int health, boolean poisoned) {
        this.health = Math.max(1, Math.min(MAX_HEALTH, health));
        this.poisoned = poisoned;
    }

    public int spriteIndex() {
        return Math.max(0, Math.min(3, MAX_HEALTH - health));
    }

    @Override
    public void update() {}

    @Override
    public void draw(GameCanvas canvas) {
        if (!isAlive() || Assets.mushroomNormal[0] == null) return;
        GameImage sprite = poisoned
                ? Assets.mushroomPoison[spriteIndex()]
                : Assets.mushroomNormal[spriteIndex()];
        canvas.drawImage(sprite, x(), y(), width(), height());
    }
}