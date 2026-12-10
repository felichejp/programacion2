package inicio;

import java.util.ArrayList;
import java.util.List;

/**
 * Monitor sincronizado: el hilo generador deposita aquí lo que entra al mar y el hilo principal
 * del juego lo recoge en cada {@code update()} sin condiciones de carrera.
 */
public final class BuzonMarino {

    private final List<ElementoMarino> pendientes = new ArrayList<>();
    private int totalDepositados;

    public synchronized void depositar(ElementoMarino elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("El elemento marino no puede ser nulo.");
        }
        pendientes.add(elemento);
        totalDepositados++;
    }

    /** Devuelve una copia de lo pendiente y deja el buzón vacío. */
    public synchronized List<ElementoMarino> extraerPendientes() {
        List<ElementoMarino> copia = new ArrayList<>(pendientes);
        pendientes.clear();
        return copia;
    }

    public synchronized int totalDepositados() {
        return totalDepositados;
    }
}
