package autopista;

import gamelab.core.GameObject;
import gamelab.geometry.Rectangle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Input;
import gamelab.input.Key;

/**
 * Vehículo controlado por el jugador mediante teclado dentro de los límites de la autopista.
 */
public final class CarroJugador implements GameObject {

    public static final double ANCHO = 48.0;
    public static final double ALTO = 108.0;
    public static final double HITBOX_MARGEN_X = 6.0;
    public static final double HITBOX_MARGEN_Y = 8.0;
    public static final double VELOCIDAD_LATERAL = 6.5;

    public static final int VIDAS_INICIALES = 3;
    public static final int DURACION_INVULNERABLE = 90;

    public static final double LIMITE_IZQUIERDO = AutopistaScroller.CARRIL_MIN_X;
    public static final double LIMITE_DERECHO = AutopistaScroller.CARRIL_MAX_X;

    private final GameImage sprite;
    private Input input;
    private double x;
    private final double y;
    private int vidas = VIDAS_INICIALES;
    private int framesInvulnerable;

    public CarroJugador(double x, double y, GameImage sprite) {
        this.x = acotarX(x);
        this.y = y;
        this.sprite = sprite;
    }

    /** Limita la posición horizontal X dentro de los bordes izquierdo y derecho del asfalto. */
    private static double acotarX(double candidatoX) {
        double maxX = LIMITE_DERECHO - ANCHO;
        return Math.max(LIMITE_IZQUIERDO, Math.min(maxX, candidatoX));
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public int vidas() {
        return vidas;
    }

    public int framesInvulnerable() {
        return framesInvulnerable;
    }

    public boolean esInvulnerable() {
        return framesInvulnerable > 0;
    }

    public boolean estaDestruido() {
        return vidas <= 0;
    }

    public void fijarInput(Input input) {
        this.input = input;
    }

    public void fijarEstado(double nuevoX, int nuevasVidas) {
        this.x = acotarX(nuevoX);
        this.vidas = Math.max(0, nuevasVidas);
        this.framesInvulnerable = 0;
    }

    /** Resta una vida y activa invulnerabilidad temporal si no está protegido. */
    public boolean recibirChoque() {
        if (esInvulnerable() || estaDestruido()) {
            return false;
        }
        vidas--;
        framesInvulnerable = DURACION_INVULNERABLE;
        return true;
    }

    /** Devuelve el rectángulo de colisión reducido para que los roces visuales sean justos. */
    public Rectangle hitbox() {
        return new Rectangle(
                x + HITBOX_MARGEN_X,
                y + HITBOX_MARGEN_Y,
                ANCHO - 2.0 * HITBOX_MARGEN_X,
                ALTO - 2.0 * HITBOX_MARGEN_Y);
    }

    @Override
    public void update() {
        // Descontar frames de invulnerabilidad en cada tick
        if (framesInvulnerable > 0) {
            framesInvulnerable--;
        }
        // Mover el carro lateralmente con Flechas o A/D si no está destruido
        if (input != null && !estaDestruido()) {
            boolean izq = input.isKeyDown(Key.LEFT) || input.isKeyDown(Key.A);
            boolean der = input.isKeyDown(Key.RIGHT) || input.isKeyDown(Key.D);
            if (izq != der) {
                double delta = izq ? -VELOCIDAD_LATERAL : VELOCIDAD_LATERAL;
                x = acotarX(x + delta);
            }
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        // Parpadeo visual durante la invulnerabilidad post-choque
        if (esInvulnerable() && (framesInvulnerable / 5) % 2 == 1) {
            return;
        }
        if (sprite != null) {
            canvas.drawImage(sprite, x, y, ANCHO, ALTO);
        } else {
            canvas.setColor(Color.WHITE);
            canvas.fillRectangle(x, y, ANCHO, ALTO);
        }
    }
}
