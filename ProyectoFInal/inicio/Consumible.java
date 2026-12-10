package inicio;

import java.util.Random;

import gamelab.geometry.Circle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;

public class Consumible extends Entidad {
    private final TipoConsumible tipo;
    private double tiempoRestante = Config.DURACION_CONSUMIBLE;
    private boolean recogido = false;

    public Consumible(double x, double y, TipoConsumible tipo) {
        super(x, y, 0, 0, Config.RADIO_CONSUMIBLE);
        this.tipo = tipo;
    }

    public static Consumible aleatorio(Random random) {
        double r = Config.RADIO_CONSUMIBLE;
        double x = random.nextDouble(r, Config.WIDTH - r);
        double y = random.nextDouble(r, Config.HEIGHT - r);
        TipoConsumible[] tipos = TipoConsumible.values();
        return new Consumible(x, y, tipos[random.nextInt(tipos.length)]);
    }

    public TipoConsumible getTipo() {
        return tipo;
    }

    public double getTiempoRestante() {
        return tiempoRestante;
    }

    public boolean estaRecogido() {
        return recogido;
    }

    public boolean estaCaducado() {
        return tiempoRestante <= 0;
    }

    /** Da el efecto al player; solo funciona una vez y antes de caducar. */
    public boolean aplicar(Player player) {
        if (recogido || estaCaducado() || player == null) {
            return false;
        }
        switch (tipo) {
            case VIDA -> player.ganarVidas(1);
            case ESCUDO -> player.ganarEscudos(1);
        }
        recogido = true;
        return true;
    }

    public Circle circulo() {
        return new Circle(getX(), getY(), getRadio());
    }

    @Override
    public void update() {
        if (tiempoRestante > 0) {
            tiempoRestante--;
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        // En los ultimos 2 s se dibuja 8 frames si y 8 no para parpadear
        if (tiempoRestante < 2 * Config.SEGUNDO && ((int) tiempoRestante / 8) % 2 == 0) {
            return;
        }
        canvas.setColor(tipo.color());
        canvas.fillCircle(getX(), getY(), getRadio());
        canvas.setColor(Color.WHITE);
        canvas.drawCircle(getX(), getY(), getRadio());
        canvas.drawText(tipo.letra(), getX() - getRadio() / 2, getY() + getRadio() / 2, (int) getRadio());
    }
}
