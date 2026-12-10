package inicio;

import gamelab.graphics.GameImage;

public final class CuerpoGuzano extends Guzano {
    public CuerpoGuzano(double x, double y, Guzano anterior, GameImage sprite) {
        super(x, y, anterior, sprite);
        fijarAnterior(anterior);
        fijarSiguiente(null);
        nodosCuerpo.add(this);
    }

    @Override
    public void update() { }
}
