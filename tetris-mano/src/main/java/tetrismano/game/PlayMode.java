package tetrismano.game;

import tetrismano.input.Side;

/** Con que mano se juega. */
public enum PlayMode {
    LEFT("Izquierda", "izquierda", Side.LEFT),
    RIGHT("Derecha", "derecha", Side.RIGHT),
    ANY("Cualquiera", "", null);

    private final String label, hint;
    private final Side side;

    PlayMode(String label, String hint, Side side) {
        this.label = label;
        this.hint = hint;
        this.side = side;
    }

    /** Texto para el menu. */
    public String label() { return label; }

    /** Texto corto para mensajes ("muestra tu mano derecha"). */
    public String hint() { return hint; }

    /** Mano obligatoria, o {@code null} si vale cualquiera. */
    public Side side() { return side; }
}
