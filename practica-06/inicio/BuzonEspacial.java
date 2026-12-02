package inicio;

import java.util.ArrayList;
import java.util.List;

/**
 * Búfer sincronizado para transferir power-ups desde hilos productores al hilo principal del juego.
 */
public final class BuzonEspacial {

    private final List<PowerUp> pendientes = new ArrayList<>();
    private int totalDepositados;

    /** Inserta un power-up en la cola compartida bajo exclusión mutua. */
    public synchronized void depositar(PowerUp item) {
        if (item == null) {
            throw new IllegalArgumentException("No se puede depositar un power-up nulo.");
        }
        pendientes.add(item);
        totalDepositados++;
    }

    /** Extrae y vacía atómicamente todos los power-ups acumulados hasta el momento. */
    public synchronized List<PowerUp> extraerPendientes() {
        List<PowerUp> lote = List.copyOf(pendientes);
        pendientes.clear();
        return lote;
    }

    /** Retorna el histórico total de elementos depositados de forma segura entre hilos. */
    public synchronized int totalDepositados() {
        return totalDepositados;
    }
}
