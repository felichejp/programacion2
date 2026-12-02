package inicio;

import gamelab.geometry.Circle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Input;
import gamelab.input.Key;

/**
 * Nave espacial con cinemática inercial, vidas, escudo temporal y modo de disparo especial.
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
    public static final int DURACION_ESCUDO = 180;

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

    /** Activa la ametralladora con la cantidad de disparos indicada y reinicia el enfriamiento. */
    public void equiparAmetralladora(int disparos) {
        if (disparos <= 0) {
            return;
        }
        this.municionEspecial = disparos;
        this.enfriamientoDisparo = 0;
    }

    /**
     * Genera un disparo según el armamento activo: automático con ráfagas si hay munición
     * especial, o tiro único al presionar la tecla en modo estándar.
     */
    public Disparo intentarDisparar(
            boolean pulsoEspacio,
            boolean mantieneEspacio,
            GameImage spriteNormal,
            GameImage spriteAmetralladora) {
        if (tieneAmetralladora()) {
            if (!mantieneEspacio || enfriamientoDisparo > 0) {
                return null;
            }
            municionEspecial--;
            enfriamientoDisparo = CADENCIA_AMETRALLADORA;
            return crearDisparoDesdePunta(RADIO_DISPARO_AMETRALLADORA, spriteAmetralladora);
        }
        return pulsoEspacio ? crearDisparoDesdePunta(Disparo.RADIO_NORMAL, spriteNormal) : null;
    }

    public boolean recibirImpacto() {
        if (tieneEscudo() || vidas <= 0) {
            return false;
        }
        vidas--;
        reiniciarEnCentro();
        framesEscudo = DURACION_ESCUDO;
        return true;
    }

    private void reiniciarEnCentro() {
        fijarPosicion(ANCHO * 0.5, ALTO * 0.5);
        fijarVelocidad(0.0, 0.0);
        velocidadAngular = 0.0;
        anguloGrados = 0.0;
    }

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

    public Disparo crearDisparoDesdePunta(GameImage spriteDisparo) {
        return crearDisparoDesdePunta(Disparo.RADIO_NORMAL, spriteDisparo);
    }

    public Disparo crearDisparoDesdePunta(double radioDisparo, GameImage spriteDisparo) {
        double[] punta = FisicaEspacial.velocidadEnAngulo(RADIO, anguloGrados);
        double[] vel = FisicaEspacial.velocidadEnAngulo(Disparo.RAPIDEZ_ESTANDAR, anguloGrados);
        return new Disparo(
                x() + punta[0],
                y() + punta[1],
                vel[0],
                vel[1],
                radioDisparo,
                spriteDisparo);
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
