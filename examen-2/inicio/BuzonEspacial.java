package inicio;

import java.util.ArrayList;
import java.util.List;

/**
 * Monitor sincronizado para comunicar el hilo productor de power-ups con el hilo principal de gamelab.
 */
public final class BuzonEspacial {

    private final List<PowerUp> pendientes = new ArrayList<>();
    private int totalDepositados;

    public synchronized void depositar(PowerUp item) {
        // TODO (Paso 4): Validar no nulo, agregar a pendientes e incrementar totalDepositados.
    }

    public synchronized List<PowerUp> extraerPendientes() {
        // TODO (Paso 4): Crear una copia defensiva de pendientes, vaciar pendientes y retornar la copia.
        return List.of();
    }

    public synchronized int totalDepositados() {
        return totalDepositados;
    }
}