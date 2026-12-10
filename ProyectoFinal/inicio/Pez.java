package inicio;

import gamelab.graphics.Color;
import gamelab.graphics.GameImage;

/** Pez descubrible. Su especie define tamaño, rapidez y profundidad */
public final class Pez extends ElementoMarino {

    private final TipoPez tipo;

    public Pez(TipoPez tipo, double x, double y, boolean haciaDerecha, GameImage sprite) {
        super(x, y, haciaDerecha ? tipo.rapidez() : -tipo.rapidez(), tipo.radio(), sprite);
        this.tipo = tipo;
    }

    public TipoPez tipo() {
        return tipo;
    }

    @Override
    public String nombre() {
        return tipo.nombre();
    }

    @Override
    protected Color colorRespaldo() {
        return Color.YELLOW;
    }
}
