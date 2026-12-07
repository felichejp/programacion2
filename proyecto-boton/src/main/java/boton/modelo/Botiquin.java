package boton.modelo;

/**
 * Botiquín que otorga +1 vida al pato BOTÓN sin superar el máximo permitido.
 */
public final class Botiquin extends ItemRecolectable {

    public static final double RADIO = 14.0;

    public Botiquin(double x, double y, int duracionTicks) {
        super(x, y, RADIO, duracionTicks);
    }

    @Override
    public String tipo() {
        return "BOTIQUIN";
    }

    @Override
    public void aplicarA(Pato pato) {
        pato.ganarVida();
    }
}
