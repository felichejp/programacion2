package tetrismano.input;

/** Fuente de manos para el juego (la real es {@link HandInput}; las pruebas usan una falsa). */
public interface HandSource {
    /** @return la mano de ese lado si se ve ahora mismo, o {@code null}. */
    Hand hand(Side side);

    /** @return {@code true} si el rastreador esta enviando datos (aunque no vea manos). */
    boolean trackerAlive();

    /** @return {@code true} si alguna vez llegaron datos (la camara llego a funcionar). */
    boolean trackerSeen();

    /** @return descripcion del ultimo error, o {@code null}. */
    String error();
}
