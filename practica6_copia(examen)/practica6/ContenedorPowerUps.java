package practica6;

import gamelab.geometry.Collision;
import gamelab.graphics.GameCanvas;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Contenedor genérico acotado (Sesión 19) para administrar cualquier subtipo de PowerUp.
 */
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

    public void updateAll() {
        Iterator<T> it = items.iterator();
        while (it.hasNext()) {
            T item = it.next();
            item.update();
            if (item.expirado()) {
                it.remove();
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
        Iterator<T> it = items.iterator();
        while (it.hasNext()) {
            T item = it.next();
            if (Collision.overlaps(nave.circulo(), item.circulo())) {
                item.aplicarA(nave);
                recogidos.add(item);
                it.remove();
            }
        }
        return recogidos;
    }

    // Implementación Parte 3: vaciar power-ups activos al reiniciar partida
    public void limpiar() {
        items.clear();
    }
}
