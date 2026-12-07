package boton.modelo;

/**
 * Moneda coleccionable que otorga +100 puntos bonus.
 */
public final class Moneda extends ItemRecolectable {

    public static final double RADIO = 12.0;
    public static final int VALOR_PUNTOS = 100;

    public Moneda(double x, double y, int duracionTicks) {
        super(x, y, RADIO, duracionTicks);
    }

    @Override
    public String tipo() {
        return "MONEDA";
    }

    @Override
    public void aplicarA(Pato pato) {
        pato.sumarPuntos(VALOR_PUNTOS);
    }
}
