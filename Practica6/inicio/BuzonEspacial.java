package practicas.Practica6.inicio;

import java.util.ArrayList;
import java.util.List;

public class BuzonEspacial {
    private final List<PowerUp> pendientes = new ArrayList<>();
    private final int capacidadMaxima;
    private int totalDepositados = 0;
    private int totalDescartados = 0;

    public BuzonEspacial() {
        this(Integer.MAX_VALUE);
    }

    public BuzonEspacial(int capacidadMaxima) {
        if (capacidadMaxima <= 0) {
            throw new IllegalArgumentException("capacidadMaxima debe ser mayor que 0");
        }
        this.capacidadMaxima = capacidadMaxima;
    }

    public synchronized boolean depositar(PowerUp item) {
        if (item == null) {
            return false;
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
        List<PowerUp> extraidos = new ArrayList<>(pendientes);
        pendientes.clear();
        return extraidos;
    }

    public synchronized int totalDepositados() {
        return totalDepositados;
    }

    public synchronized int totalDescartados() {
        return totalDescartados;
    }
}