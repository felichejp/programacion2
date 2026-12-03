package practicas.Practica6.inicio;

import gamelab.graphics.GameImage;

public final class EstrellaVida extends PowerUp {

    public static final double RADIO = 12.0;
    private int y;

    public EstrellaVida(double x, double y, GameImage sprite) {
        super(x, y, RADIO, sprite);
    }

    @Override
    public void aplicarA(Nave nave) {
        nave.ganarVida();
    }

    @Override
    protected boolean colisionaCon(Nave nave) {
        double dx = this.x - nave.getX();
        double dy = this.y - nave.getX();
        double distanciaRadios = RADIO + nave.getRadio();

        return dx * dx + dy * dy <= distanciaRadios * distanciaRadios;
    }
}