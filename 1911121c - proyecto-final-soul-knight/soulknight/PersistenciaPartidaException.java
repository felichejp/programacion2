package soulknight;

public class PersistenciaPartidaException extends Exception {

    private static final long serialVersionUID = 1L;

    public PersistenciaPartidaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaPartidaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
