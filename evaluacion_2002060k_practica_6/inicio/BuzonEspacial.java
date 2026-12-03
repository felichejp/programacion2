package inicio;

import java.util.ArrayList;
import java.util.List;

/**
 * Monitor sincronizado con capacidad acotada para transferir power-ups desde hilos productores
 * al hilo principal del juego, contabilizando los descartes cuando la cola está llena.
 */
public final class BuzonEspacial {

    private final List<PowerUp> pendientes = new ArrayList<>();
    private final int capacidadMaxima;
    private int totalDepositados;
    private int totalDescartados;

    /** Crea un buzón sin límite práctico de capacidad. */
    public BuzonEspacial() {
        this(Integer.MAX_VALUE);
    }

    /** Crea un buzón con capacidad máxima estrictamente positiva. */
    public BuzonEspacial(int capacidadMaxima) {
        if (capacidadMaxima <= 0) {
            throw new IllegalArgumentException("La capacidad máxima debe ser mayor que cero: " + capacidadMaxima);
        }
        this.capacidadMaxima = capacidadMaxima;
    }

    /**
     * Intenta insertar un power-up bajo exclusión mutua.
     * Devuelve {@code false} e incrementa {@code totalDescartados} si el buzón alcanzó su capacidad.
     */
    public synchronized boolean depositar(PowerUp item) {
        if (item == null) {
            throw new IllegalArgumentException("No se puede depositar un power-up nulo.");
        }
        if (pendientes.size() >= capacidadMaxima) {
            totalDescartados++;
            return false;
        }
        pendientes.add(item);
        totalDepositados++;
        return true;
    }

    /** Extrae y vacía atómicamente todos los power-ups acumulados hasta el momento. */
    public synchronized List<PowerUp> extraerPendientes() {
        List<PowerUp> lote = List.copyOf(pendientes);
        pendientes.clear();
        return lote;
    }

    /** Retorna el histórico total de elementos aceptados de forma segura entre hilos. */
    public synchronized int totalDepositados() {
        return totalDepositados;
    }

    /** Retorna el histórico total de elementos descartados por buzón lleno. */
    public synchronized int totalDescartados() {
        return totalDescartados;
    }
}
