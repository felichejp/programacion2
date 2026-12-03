package lan;

/**
 * Estado de teclado enviado por cada cliente al servidor autoritativo.
 */
public record EstadoTeclas(
        boolean up,
        boolean down,
        boolean left,
        boolean right,
    // boolean wPressed,
        boolean spacePressed,
        boolean spaceDown) {

    public static final EstadoTeclas VACIO = new EstadoTeclas(false, false, false, false, false, false);
}