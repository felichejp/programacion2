package juegozombies;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Input;

public final class Jugador extends EntidadMovil {

    public static final double RADIO = 18.0;
    public static final double RAPIDEZ_MOVIMIENTO = 3.2;
    public static final double VELOCIDAD_GIRO = 4.5;
    public static final int VIDAS_INICIALES = 3;
    public static final int FRAMES_INVULNERABLE = 90;

    private static final Color COLOR_ESCUDO = new Color(0, 220, 255);
    private static final Color COLOR_JUGADOR = new Color(70, 170, 255);

    private final GameImage sprite;
    private Input input;
    private double anguloGrados;
    private int vidas;
    private int framesInvulnerable;
    private int enfriamientoDisparo;
    private int municionRafaga;

    public Jugador(double x, double y, GameImage sprite) {
        super(x, y, 0.0, 0.0);
        this.sprite = sprite;
        this.vidas = VIDAS_INICIALES;
    }

    public int municionRafaga() {
        return municionRafaga;
    }

    public void ganarVida(int cantidad) {
        if (cantidad > 0) {
            this.vidas += cantidad;
        }
    }

    public void agregarRafaga(int disparos) {
        if (disparos > 0) {
            this.municionRafaga += disparos;
        }
    }

    public void fijarInput(Input input) {
        this.input = input;
    }

    public double anguloGrados() {
        return anguloGrados;
    }

    public void fijarAngulo(double anguloGrados) {
        this.anguloGrados = anguloGrados;
    }

    public int vidas() {
        return vidas;
    }

    public void fijarVidas(int vidas) {
        this.vidas = Math.max(0, vidas);
    }

    public boolean esInvulnerable() {
        return framesInvulnerable > 0;
    }

    public int framesInvulnerable() {
        return framesInvulnerable;
    }

    public double radio() {
        return RADIO;
    }

    public void aplicarControles(boolean izq, boolean der, boolean arriba, boolean abajo) {
        if (izq && !der) {
            anguloGrados -= VELOCIDAD_GIRO;
        } else if (der && !izq) {
            anguloGrados += VELOCIDAD_GIRO;
        }

        double mx = 0.0;
        double my = 0.0;
        if (arriba && !abajo) {
            my -= 1.0;
        } else if (abajo && !arriba) {
            my += 1.0;
        }
        if (izq && !der) {
            mx -= 1.0;
        } else if (der && !izq) {
            mx += 1.0;
        }

        if (mx != 0.0 && my != 0.0) {
            double invNorm = 1.0 / Math.sqrt(2.0);
            mx *= invNorm;
            my *= invNorm;
        }

        fijarVelocidad(mx * RAPIDEZ_MOVIMIENTO, my * RAPIDEZ_MOVIMIENTO);
        if (mx != 0.0 || my != 0.0) {
            anguloGrados = Math.toDegrees(Math.atan2(my, mx));
        }
        if (input == null) {
            avanzar();
        }
    }

    public Bala intentarDisparar(boolean quiereDisparar, GameImage spriteBala) {
        if (!quiereDisparar || enfriamientoDisparo > 0) {
            return null;
        }
        boolean usaRafaga = municionRafaga > 0;
        if (usaRafaga) {
            municionRafaga--;
            enfriamientoDisparo = 4;
        } else {
            enfriamientoDisparo = 10;
        }
        double rad = Math.toRadians(anguloGrados);
        double bx = x() + Math.cos(rad) * (RADIO + Bala.RADIO + 2.0);
        double by = y() + Math.sin(rad) * (RADIO + Bala.RADIO + 2.0);
        return new Bala(bx, by, anguloGrados, spriteBala);
    }

    public boolean recibirGolpe() {
        if (esInvulnerable() || vidas <= 0) {
            return false;
        }
        vidas--;
        framesInvulnerable = FRAMES_INVULNERABLE;
        return true;
    }

    public void update() {
        if (framesInvulnerable > 0) {
            framesInvulnerable--;
        }
        if (enfriamientoDisparo > 0) {
            enfriamientoDisparo--;
        }
    }

    public void draw(GameCanvas canvas) {
        if (sprite != null) {
            canvas.drawImageRotated(sprite, x(), y(), anguloGrados);
        } else {
            canvas.setColor(esInvulnerable() ? COLOR_ESCUDO : COLOR_JUGADOR);
            canvas.fillCircle(x(), y(), RADIO);
        }
        if (esInvulnerable()) {
            canvas.setColor(COLOR_ESCUDO);
            canvas.drawCircle(x(), y(), RADIO + 5.0);
        }
    }
}