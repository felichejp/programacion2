package boton.modelo;

/**
 * Contrato común para ítems recolectables (monedas y botiquines) con duración limitada.
 */
public abstract class ItemRecolectable extends Entidad {

    public static final int DURACION_POR_DEFECTO = 600;

    private int ticksRestantes;

    protected ItemRecolectable(double x, double y, double radio, int duracionTicks) {
        super(x, y, radio);
        if (duracionTicks < 0) {
            throw new IllegalArgumentException("La duración no puede ser negativa: " + duracionTicks);
        }
        this.ticksRestantes = duracionTicks;
    }

    public final int ticksRestantes() {
        return ticksRestantes;
    }

    public final boolean expirado() {
        return ticksRestantes <= 0;
    }

    public final void actualizar() {
        if (ticksRestantes > 0) {
            ticksRestantes--;
        }
    }

    public abstract String tipo();

    public abstract void aplicarA(Pato pato);
}
