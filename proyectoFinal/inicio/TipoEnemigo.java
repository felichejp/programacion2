package inicio;

import gamelab.graphics.Color;

/**
 * Tipos de enemigos en bloques estilo Breakout con resistencia, puntos y color distintivo.
 */
public enum TipoEnemigo {
    EXPLORADOR(58.0, 24.0, 1, 20, new Color(65, 205, 255)),
    BLINDADO(58.0, 24.0, 3, 50, new Color(255, 170, 40)),
    COMANDANTE(58.0, 24.0, 4, 100, new Color(240, 70, 120));

    private final double ancho;
    private final double alto;
    private final int vidaMaxima;
    private final int puntos;
    private final Color color;

    TipoEnemigo(double ancho, double alto, int vidaMaxima, int puntos, Color color) {
        this.ancho = ancho;
        this.alto = alto;
        this.vidaMaxima = vidaMaxima;
        this.puntos = puntos;
        this.color = color;
    }

    public double ancho() {
        return ancho;
    }

    public double alto() {
        return alto;
    }

    public int vidaMaxima() {
        return vidaMaxima;
    }

    public int puntos() {
        return puntos;
    }

    public Color color() {
        return color;
    }
}
