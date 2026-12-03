package inicio;

import java.util.ArrayList;
import java.util.List;

/**
 * Monitor sincronizado para comunicar el hilo productor de power-ups con el hilo principal de gamelab.
 */
public final class BuzonEspacial {

    private final int capacidadMaxima;
    private final List<PowerUp> pendientes = new ArrayList<>();
    private int totalDepositados;
    private int totalDescartados;

    public BuzonEspacial() {
        this(Integer.MAX_VALUE);
    }

    public BuzonEspacial(int capacidadMaxima) {
        if (capacidadMaxima <= 0) {
            throw new IllegalArgumentException("La capacidad máxima debe ser mayor que cero.");
        }
        this.capacidadMaxima = capacidadMaxima;
    }

    public synchronized boolean depositar(PowerUp item) {
        if (item == null) {
            throw new IllegalArgumentException("El power-up no puede ser null");
        }
        if (pendientes.size() >= capacidadMaxima) {
            totalDescartados++;
            return false;
        }
        pendientes.add(item);
        totalDepositados++;
        return true;
    }

    public synchronized List<PowerUp> extraerPendientes() {
        List<PowerUp> copia = new ArrayList<>(pendientes);
        pendientes.clear();
        return copia;
    }

    public synchronized int totalDepositados() {
        return totalDepositados;
    }

    public synchronized int totalDescartados() {
        return totalDescartados;
    }
}
