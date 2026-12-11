import gamelab.core.GameObject;
import gamelab.geometry.Circle;
import gamelab.graphics.GameCanvas;

/**
 * Clase base abstracta para todas las entidades del juego.
 * Centraliza coordenadas, dimensiones, hitboxes, estado de vida y animación.
 */
public abstract class EntidadCentipede implements GameObject {
    private double x;
    private double y;
    private final double width;
    private final double height;
    private boolean alive = true;

    protected int animFrame = 0;
    protected int animTick = 0;
    protected int animDelay = 4;

    protected EntidadCentipede(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public double x() { return x; }
    public double y() { return y; }
    public double width() { return width; }
    public double height() { return height; }
    public double centerX() { return x + width * 0.5; }
    public double centerY() { return y + height * 0.5; }
    public boolean isAlive() { return alive; }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void moveBy(double dx, double dy) {
        this.x += dx;
        this.y += dy;
    }

    public void destroy() {
        this.alive = false;
    }

    /** Hitbox circular centrada para detección de colisiones arcade. */
    public Circle hitboxCircle() {
        double radius = Math.min(width, height) * 0.42;
        return new Circle(centerX(), centerY(), radius);
    }

    protected void advanceAnimation(int totalFrames) {
        animTick++;
        if (animTick >= animDelay) {
            animTick = 0;
            animFrame = (animFrame + 1) % totalFrames;
        }
    }

    /**
     * Actualización polimórfica con acceso a la cuadrícula espacial.
     * Las entidades sin dependencia del tablero delegan al update() simple.
     */
    public void update(PlayField field) {
        update();
    }

    @Override
    public abstract void update();

    @Override
    public abstract void draw(GameCanvas canvas);
}