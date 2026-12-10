package inicio;

import gamelab.geometry.Circle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Input;
import gamelab.input.Key;

import java.util.Random;

public class Player extends Entidad {
    private Input input;
    private int vidas = Config.VIDAS_INICIALES;
    private double timpoEscudo = 3*Config.SEGUNDO;
    private int escudos = Config.ESCUDOS_INICIALES;
    private final GameImage image;

    public Player(double x, double y, GameImage image) {
        super(x, y);
        this.image = image;
    }

    public void fijarInput(Input input) {
        this.input = input;
    }

    public void setTiempoEscudo(double time) {
        this.timpoEscudo = time*Config.SEGUNDO;
    }

    public int getVidas() { return vidas; }

    public void setVidas(int vidas) {
        this.vidas = Math.max(0, Math.min(vidas, Config.VIDAS_MAX));
    }

    public void ganarVidas(int vidas) {
        if (vidas > 0) {
            this.vidas = Math.min(this.vidas + vidas, Config.VIDAS_MAX);
        }
    }

    public void perderVidas(int vidas) {
        if (vidas > 0) {
            this.vidas = Math.max(this.vidas - vidas, 0);
        }
    }

    public boolean estaMuerto() {
        return vidas <= 0;
    }

    @Override
    public void movX(double direccion) {
        super.movX(direccion);
        setX(Math.max(getRadio(), Math.min(getX(), Config.WIDTH - getRadio())));
    }

    @Override
    public void movY(double direccion) {
        super.movY(direccion);
        setY(Math.max(getRadio(), Math.min(getY(), Config.HEIGHT - getRadio())));
    }

    public void movimiento (boolean top, boolean down, boolean right, boolean left) {
        if (top) movY(Config.DIRECCION_NEGATIVA);

        if (down) movY(Config.DIRECCION_POSITIVA);

        if (right) movX(Config.DIRECCION_POSITIVA);

        if (left) movX(Config.DIRECCION_NEGATIVA);
    }

    public void teletransportacion(boolean input){
        if (input) {
            Random random = new Random();
            double randomX = random.nextDouble(getRadio(), Config.WIDTH - getRadio());
            double randomY = random.nextDouble(getRadio(), Config.HEIGHT - getRadio());
            setX(randomX);
            setY(randomY);
        }
    }

    public boolean tieneEscudo() {
        return timpoEscudo > 0;
    }

    public boolean activarEscudo(boolean input) {
        if (!tieneEscudo() && escudos > 0 && Config.TIEMPO_ESCUDO > 0 && input) {
            escudos--;
            timpoEscudo = Config.TIEMPO_ESCUDO;
            return true;
        }
        return false;
    }
    public int getEscudos() {
        return this.escudos;
    }

    public void ganarEscudos(int escudos) {
        if (escudos > 0) {
            this.escudos = Math.min(this.escudos + escudos, Config.ESCUDOS_MAX);
        }
    }

    public boolean recibirImpacto() {
        if (this.vidas > 0 && !tieneEscudo()) {
            perderVidas(1);
            teletransportacion(true);
            timpoEscudo = 1*Config.SEGUNDO;

            return true;
        }
        return false;
    }

    public Circle circulo() {
        return new Circle(getX(), getY(), getRadio());
    }

    @Override
    public void update() {
        if (tieneEscudo()) {
            this.timpoEscudo -= 1;
        }

        if (input != null) {
            movimiento(
                input.isKeyDown(Key.W),
                input.isKeyDown(Key.S),
                input.isKeyDown(Key.D),
                input.isKeyDown(Key.A)
            );

            teletransportacion(input.isKeyPressed(Key.T));
            activarEscudo(input.isKeyPressed(Key.E));
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        canvas.drawImageRotated(image, getX(), getY(),0);
        if (tieneEscudo()) {
            canvas.setColor(Color.BLUE);
            canvas.drawCircle(getX(), getY(), getRadio()+10);
        }
    }
}
