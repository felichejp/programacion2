package snake;

public enum Direccion {
    ARRIBA(0, -1),
    ABAJO(0, 1),
    IZQUIERDA(-1, 0),
    DERECHA(1, 0);

    public final int dx;
    public final int dy;

    Direccion(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public boolean esOpuesta(Direccion otra) {
        return this.dx + otra.dx == 0 && this.dy + otra.dy == 0;
    }
}
