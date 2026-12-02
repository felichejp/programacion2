package inicio;

import gamelab.geometry.Circle;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

/**
 * Base abstracta para objetos recolectables temporales que otorgan mejoras a la nave.
 */
public abstract class PowerUp extends EntidadMovil {

    public static final int DURACION_EN_PANTALLA = 600;

    private final double radio;
    private final GameImage sprite;
    private int framesRestantes;
    private double anguloGiro;

    protected PowerUp(double x, double y, double radio, GameImage sprite) {
        this(x, y, radio, sprite, DURACION_EN_PANTALLA);
    }

    protected PowerUp(double x, double y, double radio, GameImage sprite, int duracionFrames) {
        super(x, y);
        this.radio = radio;
        this.sprite = sprite;
        this.framesRestantes = duracionFrames;
    }

    public final double radio() {
        return radio;
    }

    public final Circle circulo() {
        return new Circle(x(), y(), radio);
    }

    public final boolean expirado() {
        return framesRestantes <= 0;
    }

    /** Ejecuta el efecto del recolectable sobre la nave indicada. */
    public abstract void aplicarA(Nave nave);

    @Override
    public void update() {
        if (framesRestantes > 0) {
            framesRestantes--;
        }
        anguloGiro = FisicaEspacial.normalizarAngulo(anguloGiro + 1.2);
    }

    @Override
    public void draw(GameCanvas canvas) {
        canvas.drawImageRotated(sprite, x(), y(), anguloGiro);
    }
}
