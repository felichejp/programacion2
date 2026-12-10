package inicio;

import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Input;
import gamelab.input.Key;

/**
 * Nave espacial con cinemática 2D sin gravedad.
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

    /**
     * Paso 5: Aplica las ecuaciones físicas de propulsores de giro y empuje en un frame (dt = 1).
     */
    public void aplicarPropulsores(boolean izquierda, boolean derecha, boolean avance, boolean reversa) {
        // TODO (Paso 5a): Actualiza velocidadAngular con ACELERACION_ANGULAR, limítala a [-VELOCIDAD_ANGULAR_MAX, +VELOCIDAD_ANGULAR_MAX]
        // o multiplícala por AMORTIGUAMIENTO_ANGULAR si no se presiona un solo lado, y suma a anguloGrados normalizado.
        if (izquierda && !derecha) {
            velocidadAngular -= ACELERACION_ANGULAR;
            velocidadAngular = FisicaEspacial.limitarValor(
                    velocidadAngular, -VELOCIDAD_ANGULAR_MAX, VELOCIDAD_ANGULAR_MAX);
        } else if (derecha && !izquierda) {
            velocidadAngular += ACELERACION_ANGULAR;
            velocidadAngular = FisicaEspacial.limitarValor(
                    velocidadAngular, -VELOCIDAD_ANGULAR_MAX, VELOCIDAD_ANGULAR_MAX);
        } else {
            velocidadAngular *= AMORTIGUAMIENTO_ANGULAR;
        }
        anguloGrados = FisicaEspacial.normalizarAngulo(anguloGrados + velocidadAngular);

        // TODO (Paso 5b): Si avance != reversa, aplica el empuje con FisicaEspacial.vectorDireccion(anguloGrados),
        // súmalo a la velocidad actual y limita su magnitud a VELOCIDAD_MAX con FisicaEspacial.limitarMagnitud.
        if (avance != reversa) {
            double empuje = avance ? EMPUJE_AVANCE : -EMPUJE_REVERSA;
            double[] dir = FisicaEspacial.vectorDireccion(anguloGrados);
            double nuevaVx = velocidadX() + empuje * dir[0];
            double nuevaVy = velocidadY() + empuje * dir[1];
            double[] velLimitada = FisicaEspacial.limitarMagnitud(nuevaVx, nuevaVy, VELOCIDAD_MAX);
            fijarVelocidad(velLimitada[0], velLimitada[1]);
        }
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