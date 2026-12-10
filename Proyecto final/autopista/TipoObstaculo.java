package autopista;

/**
 * Tipos de obstáculos que bajan con movimiento constante por la autopista.
 */
public enum TipoObstaculo {
    // Dimensiones del sprite (ancho, alto), márgenes internos del hitbox y puntos al esquivarlo
    CARRO_ENEMIGO(48.0, 108.0, 6.0, 8.0, 10),
    CONO(38.0, 38.0, 4.0, 4.0, 5);

    private final double ancho;
    private final double alto;
    private final double margenHitboxX;
    private final double margenHitboxY;
    private final int puntosPorEsquivar;

    TipoObstaculo(double ancho, double alto, double margenHitboxX, double margenHitboxY, int puntosPorEsquivar) {
        this.ancho = ancho;
        this.alto = alto;
        this.margenHitboxX = margenHitboxX;
        this.margenHitboxY = margenHitboxY;
        this.puntosPorEsquivar = puntosPorEsquivar;
    }

    public double ancho() {
        return ancho;
    }

    public double alto() {
        return alto;
    }

    public double margenHitboxX() {
        return margenHitboxX;
    }

    public double margenHitboxY() {
        return margenHitboxY;
    }

    public int puntosPorEsquivar() {
        return puntosPorEsquivar;
    }
}
