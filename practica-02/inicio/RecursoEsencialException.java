package inicio;

/**
 * Excepción en tiempo de ejecución lanzada cuando falta un recurso gráfico indispensable.
 */
public final class RecursoEsencialException extends RuntimeException {

    private final String ruta;

    public RecursoEsencialException(String ruta, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.ruta = ruta;
    }

    public String ruta() {
        return ruta;
    }
}
