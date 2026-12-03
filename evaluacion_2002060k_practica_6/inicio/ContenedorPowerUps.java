package inicio;

import gamelab.geometry.Collision;
import gamelab.graphics.GameCanvas;
import java.util.ArrayList;
import java.util.List;

/**
 * Colección genérica parametrizada para gestionar el ciclo de vida y recolección de {@link PowerUp}.
 */
public final class ContenedorPowerUps<T extends PowerUp> {

    private final List<T> items = new ArrayList<>();

    public void agregar(T item) {
        if (item == null) {
            throw new IllegalArgumentException("No se permite agregar un power-up nulo.");
        }
        items.add(item);
    }

    public List<T> activos() {
        return List.copyOf(items);
    }

    /** Elimina todos los power-ups activos del contenedor. */
    public void limpiar() {
        items.clear();
    }

    /** Actualiza el temporizador de todos los ítems y descarta los que ya expiraron. */
    public void updateAll() {
        items.forEach(PowerUp::update);
        items.removeIf(PowerUp::expirado);
    }

    public void drawAll(GameCanvas canvas) {
        items.forEach(item -> item.draw(canvas));
    }

    /**
     * Detecta colisiones entre la nave y los ítems activos, aplica sus efectos,
     * los elimina del contenedor y devuelve la lista de recolectados.
     */
    public List<T> recolectarColisiones(Nave nave) {
        List<T> recolectados = new ArrayList<>();
        for (T item : items) {
            if (Collision.overlaps(nave.circulo(), item.circulo())) {
                item.aplicarA(nave);
                recolectados.add(item);
            }
        }
        if (!recolectados.isEmpty()) {
            items.removeAll(recolectados);
        }
        return recolectados;
    }
}
