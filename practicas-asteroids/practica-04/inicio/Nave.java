package inicio;

import gamelab.geometry.Circle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Input;
import gamelab.input.Key;

/**
 * Nave espacial con cinemática inercial, vidas, escudo de reinicio y ametralladora especial (Práctica 4).
 */
public final class Nave extends EntidadMovil {

    public static final double RADIO = 18.0;
    public static final double ACELERACION_ANGULAR = 0.25;
    public static final double VELOCIDAD_ANGULAR_MAX = 4.5;
    public static final double AMORTIGUAMIENTO_ANGULAR = 0.96;
    public static final double EMPUJE_AVANCE = 0.16;
    public static final double EMPUJE_REVERSA = 0.10;
    public static final double VELOCIDAD_MAX = 6.5;

    public static final int VIDAS_INICIALES = 3;
    public static final int DURACION_ESCUDO = 180; // 3 segundos a 60 FPS

    public static final int CADENCIA_AMETRALLADORA = 5;
    public static final double RADIO_DISPARO_AMETRALLADORA = 8.0;

    private final GameImage sprite;
    private Input input;
    private double anguloGrados;
    private double velocidadAngular;
    private int vidas = VIDAS_INICIALES;
    private int framesEscudo;
    private int municionEspecial;
    private int enfriamientoDisparo;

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

    public int vidas() {
        return vidas;
    }

    public void ganarVida() {
        vidas++;
    }

    public int framesEscudo() {
        return framesEscudo;
    }

    public boolean tieneEscudo() {
        return framesEscudo > 0;
    }

    public int municionEspecial() {
        return municionEspecial;
    }

    public boolean tieneAmetralladora() {
        return municionEspecial > 0;
    }

    public Circle circulo() {
        return new Circle(x(), y(), RADIO);
    }

    public void equiparAmetralladora(int disparos) {
        if (disparos > 0) {
            this.municionEspecial = disparos;
            this.enfriamientoDisparo = 0;
        }
    }

    /**
     * Con munición especial dispara automáticamente mientras SPACE esté presionado respetando la cadencia;
     * al agotarse regresa al disparo normal por pulsación individual.
     */
    public Disparo intentarDisparar(
            boolean pulsoEspacio,
            boolean mantieneEspacio,
            GameImage spriteNormal,
            GameImage spriteAmetralladora) {
        if (this.municionEspecial > 0) {
            if (mantieneEspacio && this.enfriamientoDisparo <= 0) {
                this.municionEspecial--;
                this.enfriamientoDisparo = CADENCIA_AMETRALLADORA;
                return crearDisparoDesdePunta(RADIO_DISPARO_AMETRALLADORA, spriteAmetralladora);
            }
            return null;
        }
        if (pulsoEspacio) {
            return crearDisparoDesdePunta(Disparo.RADIO_NORMAL, spriteNormal);
        }
        return null;
    }

    public boolean recibirImpacto() {
        if (tieneEscudo() || this.vidas <= 0) {
            return false;
        }
        this.vidas--;
        fijarPosicion(ANCHO / 2.0, ALTO / 2.0);
        fijarVelocidad(0.0, 0.0);
        this.velocidadAngular = 0.0;
        this.anguloGrados = 0.0;
        this.framesEscudo = DURACION_ESCUDO;
        return true;
    }

    public void aplicarPropulsores(boolean izquierda, boolean derecha, boolean avance, boolean reversa) {
        actualizarGiro(izquierda, derecha);
        aplicarEmpuje(avance, reversa);
    }

    private void actualizarGiro(boolean izquierda, boolean derecha) {
        if (izquierda != derecha) {
            double aceleracion = izquierda ? -ACELERACION_ANGULAR : ACELERACION_ANGULAR;
            this.velocidadAngular = FisicaEspacial.limitarValor(
                    this.velocidadAngular + aceleracion,
                    -VELOCIDAD_ANGULAR_MAX,
                    VELOCIDAD_ANGULAR_MAX);
        } else {
            this.velocidadAngular *= AMORTIGUAMIENTO_ANGULAR;
        }
        this.anguloGrados = FisicaEspacial.normalizarAngulo(this.anguloGrados + this.velocidadAngular);
    }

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

    public Disparo crearDisparoDesdePunta(GameImage spriteDisparo) {
        return crearDisparoDesdePunta(Disparo.RADIO_NORMAL, spriteDisparo);
    }

    public Disparo crearDisparoDesdePunta(double radioDisparo, GameImage spriteDisparo) {
        double[] direccion = FisicaEspacial.vectorDireccion(this.anguloGrados);
        double puntaX = x() + direccion[0] * RADIO;
        double puntaY = y() + direccion[1] * RADIO;
        double[] velocidad = FisicaEspacial.velocidadEnAngulo(Disparo.RAPIDEZ_ESTANDAR, this.anguloGrados);
        return new Disparo(puntaX, puntaY, velocidad[0], velocidad[1], radioDisparo, spriteDisparo);
    }

    @Override
    public void update() {
        if (framesEscudo > 0) {
            framesEscudo--;
        }
        if (enfriamientoDisparo > 0) {
            enfriamientoDisparo--;
        }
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
        if (tieneEscudo()) {
            canvas.setColor(new Color(0, 220, 255));
            canvas.drawCircle(x(), y(), RADIO + 6.0);
        }
    }
}
