package boton.modelo;

/**
 * Vehículo que circula horizontalmente por uno de los 5 carriles con envoltura toroidal.
 */
public final class Auto extends Entidad {

    public static final double RADIO = 22.0;

    private final double velocidadX;
    private final int carril;
    private final int variante;

    public Auto(double x, double y, double velocidadX, int carril, int variante) {
        super(x, y, RADIO);
        if (velocidadX == 0.0) {
            throw new IllegalArgumentException("La velocidad del auto no puede ser cero.");
        }
        if (carril < 1 || carril > 5) {
            throw new IllegalArgumentException("El carril debe estar entre 1 y 5: " + carril);
        }
        this.velocidadX = velocidadX;
        this.carril = carril;
        this.variante = variante;
    }

    public double velocidadX() {
        return velocidadX;
    }

    public int carril() {
        return carril;
    }

    public int variante() {
        return variante;
    }

    public void actualizar() {
        desplazar(velocidadX, 0.0);
        if (x() - RADIO > ANCHO_PANTALLA) {
            fijarPosicion(-RADIO, y());
        } else if (x() + RADIO < 0.0) {
            fijarPosicion(ANCHO_PANTALLA + RADIO, y());
        }
    }
}
