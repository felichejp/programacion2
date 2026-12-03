package practica6;

import java.util.ArrayList;
import java.util.List;

/**
 * Monitor sincronizado para comunicar el hilo productor de power-ups con el
 * hilo principal de gamelab.
 */
public final class BuzonEspacial {

    private final List<PowerUp> pendientes = new ArrayList<>();
    // Implementación Parte 2: capacidad acotada y conteo de descartes
    private final int capacidadMaxima;
    private int totalDepositados;
    private int totalDescartados;

    public BuzonEspacial() {
        this(Integer.MAX_VALUE);
    }

    // Implementación Parte 2: constructor con capacidad máxima
    public BuzonEspacial(int capacidadMaxima) {
        if (capacidadMaxima <= 0) {
            throw new IllegalArgumentException(
                    "La capacidad máxima debe ser mayor que cero: " + capacidadMaxima);
        }
        this.capacidadMaxima = capacidadMaxima;
    }

    // Implementación Parte 2: retorna false y cuenta descartes cuando alcanza capacidadMaxima
    public synchronized boolean depositar(PowerUp item) {
        if (item == null) {
            throw new IllegalArgumentException("El power-up a depositar no puede ser nulo.");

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

    // Implementación Parte 2: total de ítems descartados por buzón lleno
    public synchronized int totalDescartados() {
        return totalDescartados;

    }
}
