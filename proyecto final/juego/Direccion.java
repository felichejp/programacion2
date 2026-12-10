package juego;

/**
 * Representa las 4 direcciones en las que el jugador puede dirigir su objeto.
 * Cada valor guarda el signo de movimiento en X (horizontal) y en Y (vertical).
 */
public enum Direccion {
    ARRIBA(0, -1),    // Arriba resta en Y porque Y=0 esta arriba de la pantalla
    ABAJO(0, 1),      // Abajo suma en Y
    IZQUIERDA(-1, 0), // Izquierda resta en X
    DERECHA(1, 0);    // Derecha suma en X

    private final int dx;
    private final int dy;

    Direccion(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /** Signo de movimiento horizontal (-1 izquierda, 0 quieto, 1 derecha). */
    public int dx() {
        return dx;
    }

    /** Signo de movimiento vertical (-1 arriba, 0 quieto, 1 abajo). */
    public int dy() {
        return dy;
    }
}
