package boton.hilos;

import boton.modelo.ItemRecolectable;
import java.util.ArrayList;
import java.util.List;

/**
 * Monitor sincronizado para comunicar el hilo productor de ítems con el hilo principal de GameLab.
 */
public final class BuzonObjetos {

    private final List<ItemRecolectable> pendientes = new ArrayList<>();
    private int totalDepositados;

    public synchronized void depositar(ItemRecolectable item) {
        if (item == null) {
            throw new IllegalArgumentException("El ítem a depositar no puede ser nulo.");
        }
        pendientes.add(item);
        totalDepositados++;
    }

    public synchronized List<ItemRecolectable> extraerPendientes() {
        List<ItemRecolectable> copia = new ArrayList<>(pendientes);
        pendientes.clear();
        return copia;
    }

    public synchronized int totalDepositados() {
        return totalDepositados;
    }
}
