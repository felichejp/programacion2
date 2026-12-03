package practica6_terminado.inicio;

import java.util.ArrayList;
import java.util.List;

/**
 * Monitor sincronizado para comunicar el hilo productor de power-ups con el hilo principal de gamelab.
 */
public final class BuzonEspacial {

    private final List<PowerUp> pendientes = new ArrayList<>();
    private int totalDepositados;

    public synchronized void depositar(PowerUp item) {
        if (item == null) {
            throw new IllegalArgumentException("El power-up no puede ser nulo.");
        }
        pendientes.add(item);
        totalDepositados++;
    }

    public synchronized List<PowerUp> extraerPendientes() {
        List<PowerUp> extraidos = new ArrayList<>(pendientes);
        pendientes.clear();
        return extraidos;
    }

    public synchronized int totalDepositados() {
        return totalDepositados;
    }
}