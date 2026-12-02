package inicio;

import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Input;
import gamelab.input.Key;

/**
 * Nave del jugador con desplazamiento inercial y disparo de proyectiles desde su proa.
 */
public final class Nave extends EntidadMovil {

    public static final double RADIO = 18.0;
    public static final double ACELERACION_ANGULAR = 0.25;
    public static final double VELOCIDAD_ANGULAR_MAX = 4.5;
    public static final double AMORTIGUAMIENTO_ANGULAR = 0.96;
    public static final double EMPUJE_AVANCE = 0.16;
    public static final double EMPUJE_REVERSA = 0.10;
    public static final double VELOCIDAD_MAX = 6.5;

    private final GameImage sprite;
    private Input input;
    private double anguloGrados;
    private double velocidadAngular;

    public Nave(double x, double y, GameImage sprite) {
        super(x, y);
        this.sprite = sprite;
    }

    public void fijarInput(Input input) {
        this.input = input;
    }

    public double anguloGrados() {
        return anguloGrados;
    }

    public double velocidadAngular() {
        return velocidadAngular;
    }

    /** Aplica rotación y aceleración lineal correspondientes a un frame de entrada. */
    public void aplicarPropulsores(boolean izquierda, boolean derecha, boolean avance, boolean reversa) {
        actualizarRotacion(izquierda, derecha);
        aplicarEmpujeLineal(avance, reversa);
    }

    private void actualizarRotacion(boolean izquierda, boolean derecha) {
        if (izquierda ^ derecha) {
            double incremento = izquierda ? -ACELERACION_ANGULAR : ACELERACION_ANGULAR;
            velocidadAngular = FisicaEspacial.limitarValor(
                    velocidadAngular + incremento,
                    -VELOCIDAD_ANGULAR_MAX,
                    VELOCIDAD_ANGULAR_MAX);
        } else {
            velocidadAngular *= AMORTIGUAMIENTO_ANGULAR;
        }
        anguloGrados = FisicaEspacial.normalizarAngulo(anguloGrados + velocidadAngular);
    }

    private void aplicarEmpujeLineal(boolean avance, boolean reversa) {
        if (!(avance ^ reversa)) {
            return;
        }
        double empuje = avance ? EMPUJE_AVANCE : -EMPUJE_REVERSA;
        double[] dir = FisicaEspacial.vectorDireccion(anguloGrados);
        double vxNueva = velocidadX() + dir[0] * empuje;
        double vyNueva = velocidadY() + dir[1] * empuje;
        double[] velAcotada = FisicaEspacial.limitarMagnitud(vxNueva, vyNueva, VELOCIDAD_MAX);
        fijarVelocidad(velAcotada[0], velAcotada[1]);
    }

    /** Instancia un disparo que parte desde la punta frontal de la nave. */
    public Disparo crearDisparoDesdePunta(GameImage spriteDisparo) {
        double[] punta = FisicaEspacial.velocidadEnAngulo(RADIO, anguloGrados);
        double[] vel = FisicaEspacial.velocidadEnAngulo(Disparo.RAPIDEZ_ESTANDAR, anguloGrados);
        return new Disparo(
                x() + punta[0],
                y() + punta[1],
                vel[0],
                vel[1],
                Disparo.RADIO_NORMAL,
                spriteDisparo);
    }

    @Override
    public void update() {
        if (input != null) {
            aplicarPropulsores(
                    input.isKeyDown(Key.LEFT) || input.isKeyDown(Key.A),
                    input.isKeyDown(Key.RIGHT) || input.isKeyDown(Key.D),
                    input.isKeyDown(Key.UP) || input.isKeyDown(Key.W),
                    input.isKeyDown(Key.DOWN) || input.isKeyDown(Key.S));
        }
        avanzarSegunVelocidad();
        envolverEnPantalla(RADIO);
    }

    @Override
    public void draw(GameCanvas canvas) {
        canvas.drawImageRotated(sprite, x(), y(), anguloGrados);
    }
}
