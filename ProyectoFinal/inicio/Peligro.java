package inicio;

import gamelab.graphics.Color;
import gamelab.graphics.GameImage;

/** Criatura que jala la caña al engancharse y termina la partida */
public final class Peligro extends ElementoMarino {

    private final TipoPeligro tipo;

    public Peligro(TipoPeligro tipo, double x, double y, boolean haciaDerecha, GameImage sprite) {
        super(x, y, haciaDerecha ? tipo.rapidez() : -tipo.rapidez(), tipo.radio(), sprite);
        this.tipo = tipo;
    }

    public TipoPeligro tipo() {
        return tipo;
    }

    /** Mensaje de Game Over cuando este peligro jala la caña. */
    public String mensajeDerrota() {
        return tipo.mensajeDerrota();
    }

    @Override
    public String nombre() {
        return tipo.nombre();
    }

    @Override
    protected Color colorRespaldo() {
        return Color.RED;
    }
}
