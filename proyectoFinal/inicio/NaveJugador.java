package inicio;

import gamelab.geometry.Circle;
import gamelab.geometry.Rectangle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Input;
import gamelab.input.Key;

/**
 * Nave del jugador con movimiento horizontal tipo Breakout/Arcade, disparos,
 * vidas y escudo.
 */
public final class NaveJugador extends EntidadMovil {

    public static final double ANCHO_NAVE = 90.0;
    public static final double ALTO_NAVE = 72.0;
    public static final double RADIO_COLISION = 46.0;
    public static final double Y_INICIAL = 545.0;
    public static final double VELOCIDAD_HORIZONTAL = 6.2;

    public static final int VIDAS_INICIALES = 3;
    public static final int DURACION_ESCUDO_IMPACTO = 150;
    public static final int COOLDOWN_NORMAL = 12;
    public static final int COOLDOWN_AMETRALLADORA = 5;

    private final GameImage sprite;
    private Input input;
    private int vidas = VIDAS_INICIALES;
    private int framesEscudo;
    private int municionEspecial;
    private int cooldownDisparo;

    public NaveJugador(double x, double y, GameImage sprite) {
        super(x, y);
        this.sprite = sprite;
    }

    public void fijarInput(Input input) {
        this.input = input;
    }

    public int vidas() {
        return vidas;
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

    public void ganarVida() {
        vidas++;
    }

    public void fijarVidas(int nuevasVidas) {
        this.vidas = Math.max(1, nuevasVidas);
    }

    public void equiparAmetralladora(int municion) {
        if (municion > 0) {
            this.municionEspecial += municion;
            this.cooldownDisparo = 0;
        }
    }

    public void activarEscudo(int frames) {
        if (frames > this.framesEscudo) {
            this.framesEscudo = frames;
        }
    }

    public Rectangle rectangulo() {
        return new Rectangle(x() - ANCHO_NAVE / 2.0, y() - ALTO_NAVE / 2.0, ANCHO_NAVE, ALTO_NAVE);
    }

    public Circle circulo() {
        return new Circle(x(), y(), RADIO_COLISION);
    }

    /**
     * Mueve la nave horizontalmente y la mantiene dentro de los bordes izquierdo y
     * derecho.
     */
    public void moverHorizontal(boolean izquierda, boolean derecha) {
        double vx = 0.0;
        if (izquierda != derecha) {
            vx = izquierda ? -VELOCIDAD_HORIZONTAL : VELOCIDAD_HORIZONTAL;
        }
        fijarVelocidad(vx, 0.0);
        avanzarSegunVelocidad();
        limitarHorizontal(ANCHO_NAVE / 2.0);
    }

    public Disparo intentarDisparar(
            boolean presionadoEstaFrame,
            boolean mantenidoDown,
            GameImage spriteNormal,
            GameImage spriteEspecial) {
        if (tieneAmetralladora()) {
            if ((presionadoEstaFrame || mantenidoDown) && cooldownDisparo == 0) {
                municionEspecial--;
                cooldownDisparo = COOLDOWN_AMETRALLADORA;
                return new Disparo(
                        x(), y() - ALTO_NAVE / 2.0 - Disparo.RADIO_ESPECIAL,
                        0.0, -Disparo.RAPIDEZ_JUGADOR,
                        Disparo.RADIO_ESPECIAL, 2, true, spriteEspecial);
            }
            return null;
        }
        if (presionadoEstaFrame && cooldownDisparo == 0) {
            cooldownDisparo = COOLDOWN_NORMAL;
            return new Disparo(
                    x(), y() - ALTO_NAVE / 2.0 - Disparo.RADIO_NORMAL,
                    0.0, -Disparo.RAPIDEZ_JUGADOR,
                    Disparo.RADIO_NORMAL, 1, true, spriteNormal);
        }
        return null;
    }

    public boolean recibirImpacto() {
        if (tieneEscudo() || vidas <= 0) {
            return false;
        }
        vidas--;
        framesEscudo = DURACION_ESCUDO_IMPACTO;
        return true;
    }

    @Override
    public void update() {
        if (framesEscudo > 0) {
            framesEscudo--;
        }
        if (cooldownDisparo > 0) {
            cooldownDisparo--;
        }
        boolean izquierda = input != null && (input.isKeyDown(Key.LEFT) || input.isKeyDown(Key.A));
        boolean derecha = input != null && (input.isKeyDown(Key.RIGHT) || input.isKeyDown(Key.D));
        moverHorizontal(izquierda, derecha);
    }

    @Override
    public void draw(GameCanvas canvas) {
        Rectangle r = rectangulo();
        if (sprite != null) {
            canvas.drawImage(sprite, r.x(), r.y(), r.width(), r.height());
        } else {
            canvas.setColor(new Color(70, 220, 255));
            canvas.fillRectangle(r.x(), r.y(), r.width(), r.height());
        }
        if (tieneEscudo()) {
            canvas.setColor(new Color(0, 220, 255));
            canvas.drawCircle(x(), y(), RADIO_COLISION + 8.0);
        }
    }
}
