/**
 * Representa el depósito de combustible de una nave con capacidad fija.
 * Garantiza la invariante {@code 0 <= nivel <= capacidad} con {@code capacidad > 0}.
 */
public final class TanqueDeCombustible {

    private final double capacidad;
    private double nivel;

    /**
     * Crea un tanque vacío con la capacidad indicada.
     *
     * @param capacidad capacidad máxima del tanque (debe ser finita y mayor que 0)
     * @throws IllegalArgumentException si la capacidad no es finita o es menor o igual que 0
     */
    public TanqueDeCombustible(double capacidad) {
        if (!Double.isFinite(capacidad) || capacidad <= 0.0) {
            throw new IllegalArgumentException("La capacidad debe ser un número finito mayor que 0");
        }
        this.capacidad = capacidad;
        this.nivel = 0.0;
    }

    public double capacidad() {
        return capacidad;
    }

    public double nivel() {
        return nivel;
    }

    public boolean estaVacio() {
        return nivel == 0.0;
    }

    public double porcentaje() {
        return (nivel / capacidad) * 100.0;
    }

    /**
     * Añade combustible sin superar la capacidad del tanque.
     *
     * @param cantidad cantidad de combustible a añadir (no negativa ni NaN)
     * @return el sobrante que no cupo, o {@code 0.0} si cupo toda la cantidad
     * @throws IllegalArgumentException si la cantidad es negativa o NaN
     */
    public double llenar(double cantidad) {
        validarCantidadNoNegativa(cantidad);
        double espacioDisponible = capacidad - nivel;
        if (cantidad > espacioDisponible) {
            nivel = capacidad;
            return cantidad - espacioDisponible;
        }
        nivel += cantidad;
        return 0.0;
    }

    /**
     * Retira combustible del tanque solo si hay nivel suficiente.
     *
     * @param cantidad cantidad de combustible a consumir (no negativa ni NaN)
     * @return {@code true} si se retiró el combustible; {@code false} si no había suficiente
     * @throws IllegalArgumentException si la cantidad es negativa o NaN
     */
    public boolean consumir(double cantidad) {
        validarCantidadNoNegativa(cantidad);
        if (cantidad <= nivel) {
            nivel -= cantidad;
            return true;
        }
        return false;
    }

    private static void validarCantidadNoNegativa(double cantidad) {
        if (Double.isNaN(cantidad) || cantidad < 0.0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa ni NaN");
        }
    }
}
