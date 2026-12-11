import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

/**
 * Efectos visuales temporales (explosiones y puntajes flotantes de la araña).
 * Hereda de EntidadCentipede para actualizarse y dibujarse dentro del bucle polimórfico,
 * autodestruyéndose al concluir su animación.
 */
public final class VisualEffect extends EntidadCentipede {

    /** Define la cantidad de fotogramas y duración (en ticks) de cada tipo de efecto. */
    public enum Type {
        ENEMY_EXPLOSION(6, 3),   // 6 frames * 3 ticks = 18 ticks de duración
        PLAYER_EXPLOSION(8, 4),  // 8 frames * 4 ticks = 32 ticks de duración
        SCORE_300(1, 45),        // Etiqueta estática flotante durante 45 ticks
        SCORE_600(1, 45),
        SCORE_900(1, 45);

        final int frames;
        final int delay;

        Type(int frames, int delay) {
            this.frames = frames;
            this.delay = delay;
        }
    }

    private final Type type;
    private int ticksAlive = 0;

    public VisualEffect(double x, double y, Type type) {
        super(x, y, GameConstants.CELL_SIZE * 1.5, GameConstants.CELL_SIZE);
        this.type = type;
        this.animDelay = type.delay;
    }

    public Type type() { return type; }
    public int currentFrame() { return animFrame; }

    /** Avanza la animación o eleva suavemente el puntaje flotante hasta agotar su vida útil. */
    @Override
    public void update() {
        if (!isAlive()) return;
        ticksAlive++;
        if (type.frames == 1) {
            moveBy(0, -0.5);
            if (ticksAlive >= type.delay) {
                destroy();
            }
        } else {
            animTick++;
            if (animTick >= animDelay) {
                animTick = 0;
                animFrame++;
                if (animFrame >= type.frames) {
                    destroy();
                }
            }
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (!isAlive() || Assets.enemyExplosion[0] == null) return;
        GameImage sprite = switch (type) {
            case ENEMY_EXPLOSION  -> Assets.enemyExplosion[Math.min(5, animFrame)];
            case PLAYER_EXPLOSION -> Assets.playerExplosion[Math.min(7, animFrame)];
            case SCORE_300        -> Assets.score300;
            case SCORE_600        -> Assets.score600;
            case SCORE_900        -> Assets.score900;
        };
        canvas.drawImage(sprite, x(), y(), width(), height());
    }
}