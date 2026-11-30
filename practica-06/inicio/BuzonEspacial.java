package inicio;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Monitor sincronizado para comunicar el hilo productor de power-ups con el hilo principal de gamelab.
 */
public final class BuzonEspacial {

    private final List<PowerUp> pendientes = new ArrayList<>();
    private int totalDepositados;

    public synchronized void depositar(PowerUp item) {
        if (item == null) {
            throw new IllegalArgumentException("El power-up no puede ser null");
        }
        pendientes.add(item);
        totalDepositados++;
    }

    public synchronized List<PowerUp> extraerPendientes() {
        List<PowerUp> copia = new ArrayList<>(pendientes);
        pendientes.clear();
        return copia;
    }

    public synchronized int totalDepositados() {
        return totalDepositados;
    }
}
