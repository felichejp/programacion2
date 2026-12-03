package practicas.Practica6.inicio;

import gamelab.graphics.GameCanvas;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class ContenedorPowerUps<T extends PowerUp> {

    private final List<T> items = new ArrayList<>();

    public void agregar(T item) {
        if (item == null) {
            throw new IllegalArgumentException("El power-up no puede ser nulo.");
        }
        items.add(item);
    }

    public List<T> activos() {
        return List.copyOf(items);
    }

    public void limpiar() {
        items.clear();
    }

    public void updateAll() {
        Iterator<T> iterator = items.iterator();
        while (iterator.hasNext()) {
            T item = iterator.next();
            item.update();
            if (item.expirado()) {
                iterator.remove();
            }
        }
    }

    public void drawAll(GameCanvas canvas) {
        for (T item : items) {
            item.draw(canvas);
        }
    }

    public List<T> recolectarColisiones(Nave nave) {
        List<T> recogidos = new ArrayList<>();
        Iterator<T> iterator = items.iterator();

        while (iterator.hasNext()) {
            T item = iterator.next();
            if (item.colisionaCon(nave)) {
                item.aplicarA(nave);
                recogidos.add(item);
                iterator.remove();
            }
        }

        return recogidos;
    }
}