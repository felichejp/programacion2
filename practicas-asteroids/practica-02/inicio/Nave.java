package inicio;

import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Input;
import gamelab.input.Key;

/**
 * Nave espacial con cinemática 2D y creación de disparos desde la punta de la nariz.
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

    public void aplicarPropulsores(boolean izquierda, boolean derecha, boolean avance, boolean reversa) {
        actualizarGiro(izquierda, derecha);
        aplicarEmpuje(avance, reversa);
    }

    /** Acelera o amortigua el giro manteniendo la velocidad angular dentro de [-w_max, +w_max]. */
    private void actualizarGiro(boolean izquierda, boolean derecha) {
        if (izquierda != derecha) {
            double aceleracion = izquierda ? -ACELERACION_ANGULAR : ACELERACION_ANGULAR;
            this.velocidadAngular = FisicaEspacial.limitarValor(
                    this.velocidadAngular + aceleracion,
                    -VELOCIDAD_ANGULAR_MAX,
                    VELOCIDAD_ANGULAR_MAX);
        } else {
            // Sin giro neto (ningún lado o ambos a la vez), el amortiguamiento frena la rotación
            this.velocidadAngular *= AMORTIGUAMIENTO_ANGULAR;
        }

        this.anguloGrados = FisicaEspacial.normalizarAngulo(this.anguloGrados + this.velocidadAngular);
    }

    /** Suma el empuje en la dirección actual de la nave respetando VELOCIDAD_MAX. */
    private void aplicarEmpuje(boolean avance, boolean reversa) {
        if (avance == reversa) {
            return;
        }

        double magnitudEmpuje = avance ? EMPUJE_AVANCE : -EMPUJE_REVERSA;
        double[] direccion = FisicaEspacial.vectorDireccion(this.anguloGrados);

        double nuevaVx = velocidadX() + direccion[0] * magnitudEmpuje;
        double nuevaVy = velocidadY() + direccion[1] * magnitudEmpuje;

        double[] velocidadLimitada = FisicaEspacial.limitarMagnitud(nuevaVx, nuevaVy, VELOCIDAD_MAX);
        fijarVelocidad(velocidadLimitada[0], velocidadLimitada[1]);
    }

    /**
     * Paso 1: Crea un proyectil en la punta de la nave viajando en la dirección actual.
     */
    public Disparo crearDisparoDesdePunta(GameImage spriteDisparo) {
        double[] direccion = FisicaEspacial.vectorDireccion(this.anguloGrados);
        // La punta del cañón está a distancia RADIO desde el centro de la nave
        double puntaX = x() + direccion[0] * RADIO;
        double puntaY = y() + direccion[1] * RADIO;
        double[] velocidad = FisicaEspacial.velocidadEnAngulo(Disparo.RAPIDEZ_ESTANDAR, this.anguloGrados);
        return new Disparo(puntaX, puntaY, velocidad[0], velocidad[1], Disparo.RADIO_NORMAL, spriteDisparo);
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