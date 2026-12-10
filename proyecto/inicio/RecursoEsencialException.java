package proyecto.inicio;

public class RecursoEsencialException extends RuntimeException{
     private final String ruta;

    public RecursoEsencialException(String ruta, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.ruta = ruta;
    }

    public String ruta() {
        return ruta;
    }
}
