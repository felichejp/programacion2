package tetrismano.input;

/** Las manos de un paquete: izquierda y/o derecha ({@code null} si no se ve). */
public record HandFrame(Hand left, Hand right) {
    public static final HandFrame EMPTY = new HandFrame(null, null);

    public Hand hand(Side side) { return side == Side.LEFT ? left : right; }

    public boolean isEmpty() { return left == null && right == null; }
}
