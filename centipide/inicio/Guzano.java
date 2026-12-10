package inicio;

import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.ArrayList;
import java.util.List;

/** Nodo de una fila de gusano enlazada desde la cabeza hacia la cola. */
public abstract class Guzano extends EntidadMovil {
    private final GameImage sprite;
    private Guzano anterior;
    private Guzano siguiente;

    protected Guzano(double x, double y, GameImage sprite) {
        this(x, y, new ArrayList<>(), new ArrayList<>(), sprite);
    }

    protected Guzano(double x, double y, Guzano anterior, GameImage sprite) {
        this(x, y,
                anterior != null ? anterior.nodosCuerpo : new ArrayList<>(),
                anterior != null ? anterior.hongos : new ArrayList<>(),
                sprite);
    }

    protected Guzano(double x, double y, List<Guzano> nodosCuerpo, List<Hongo> hongos, GameImage sprite) {
        super(x, y, Configuraciones.Entidad.RADIO, nodosCuerpo, hongos);
        this.sprite = sprite;
    }

    public final Guzano anterior() { return anterior; }
    public final Guzano siguiente() { return siguiente; }

    /** Devuelve la cabeza recorriendo enlaces hacia delante. */
    public final CabezaGuzano lider() {
        Guzano nodo = this;
        while (nodo.anterior != null) nodo = nodo.anterior;
        return nodo instanceof CabezaGuzano cabeza ? cabeza : null;
    }

    final void fijarAnterior(Guzano nodo) { anterior = nodo; }
    final void fijarSiguiente(Guzano nodo) { siguiente = nodo; }

    @Override
    public void draw(GameCanvas canvas) {
        dibujarCentrada(canvas, sprite);
    }
}