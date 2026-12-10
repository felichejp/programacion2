package tetrismano.game;

/** Estado del teclado en el frame actual. */
public interface Controls {
    /** @return {@code true} solo en el frame en que se pulsa la tecla. */
    boolean pressed(Action a);

    /** @return {@code true} mientras la tecla siga pulsada. */
    boolean down(Action a);
}
