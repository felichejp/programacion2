package juegozombies;

import gamelab.graphics.GameImage;

/**
 * Adaptador de GameImage que reporta el ancho y alto objetivo en píxeles
 * para que los sprites grandes se dibujen acordes a su tamaño de colisión.
 */
public final class SpriteEscalado implements GameImage {

    private final GameImage original;
    private final int anchoObjetivo;
    private final int altoObjetivo;

    public SpriteEscalado(GameImage original, int anchoObjetivo, int altoObjetivo) {
        this.original = original;
        this.anchoObjetivo = Math.max(1, anchoObjetivo);
        this.altoObjetivo = Math.max(1, altoObjetivo);
    }

    public GameImage original() {
        return original;
    }

    @Override
    public int width() {
        return anchoObjetivo;
    }

    @Override
    public int height() {
        return altoObjetivo;
    }
}