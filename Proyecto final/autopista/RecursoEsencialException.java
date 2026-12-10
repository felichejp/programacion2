package autopista;

/**
 * Excepción no comprobada cuando falta un sprite indispensable para ejecutar el juego.
 */
public final class RecursoEsencialException extends RuntimeException {

    private final String ruta;

    public RecursoEsencialException(String ruta, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.ruta = ruta;
    }

    /** Ruta del recurso faltante que originó el error. */
    public String ruta() {
        return ruta;
    }
}
