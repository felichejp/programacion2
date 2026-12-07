package boton.modelo;

/**
 * Personaje principal BOTÓN: se mueve en 4 direcciones y protege sus invariantes de vidas e invulnerabilidad.
 */
public final class Pato extends Entidad {

    public static final int VIDAS_INICIALES = 3;
    public static final int VIDAS_MAXIMAS = 5;
    public static final double RADIO = 18.0;
    public static final double PASO = 5.0;
    public static final double POSICION_INICIAL_X = 400.0;
    public static final double POSICION_INICIAL_Y = 540.0;
    public static final int DURACION_INVULNERABILIDAD = 90;

    private int vidas = VIDAS_INICIALES;
    private int puntos;
    private int framesInvulnerable;

    public Pato() {
        super(POSICION_INICIAL_X, POSICION_INICIAL_Y, RADIO);
    }

    public int vidas() {
        return vidas;
    }

    public int puntos() {
        return puntos;
    }

    public int framesInvulnerable() {
        return framesInvulnerable;
    }

    public boolean esInvulnerable() {
        return framesInvulnerable > 0;
    }

    public boolean estaVivo() {
        return vidas > 0;
    }

    /** Mueve a BOTÓN manteniéndolo siempre dentro de los límites visibles de la pantalla. */
    public void mover(double dx, double dy) {
        double nuevaX = Math.clamp(x() + dx, RADIO, ANCHO_PANTALLA - RADIO);
        double nuevaY = Math.clamp(y() + dy, RADIO, ALTO_PANTALLA - RADIO);
        fijarPosicion(nuevaX, nuevaY);
    }

    public void reiniciarEnAcera() {
        fijarPosicion(POSICION_INICIAL_X, POSICION_INICIAL_Y);
    }

    public boolean recibirGolpe() {
        if (esInvulnerable() || !estaVivo()) {
            return false;
        }
        vidas--;
        reiniciarEnAcera();
        framesInvulnerable = DURACION_INVULNERABILIDAD;
        return true;
    }

    public void ganarVida() {
        vidas = Math.min(VIDAS_MAXIMAS, vidas + 1);
    }

    public void sumarPuntos(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("Los puntos a sumar no pueden ser negativos: " + cantidad);
        }
        puntos += cantidad;
    }

    public void actualizar() {
        if (framesInvulnerable > 0) {
            framesInvulnerable--;
        }
    }

    public void fijarEstado(int nuevasVidas, int nuevosPuntos, int nuevosFramesInvulnerable) {
        if (nuevasVidas < 0 || nuevasVidas > VIDAS_MAXIMAS) {
            throw new IllegalArgumentException("Vidas fuera de rango [0, " + VIDAS_MAXIMAS + "]: " + nuevasVidas);
        }
        if (nuevosPuntos < 0 || nuevosFramesInvulnerable < 0) {
            throw new IllegalArgumentException("Puntos e invulnerabilidad no pueden ser negativos.");
        }
        this.vidas = nuevasVidas;
        this.puntos = nuevosPuntos;
        this.framesInvulnerable = nuevosFramesInvulnerable;
    }
}
