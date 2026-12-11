import java.util.ArrayList;
import java.util.List;

/**
 * Cola de mensajes segura para hilos (Thread-Safe) que implementa el patrón
 * Productor-Consumidor entre los hilos secundarios y el hilo gráfico principal.
 */
public final class BuzonEventos {

    /** Tipos de eventos asíncronos soportados por el motor del juego. */
    public enum TipoEvento {
        SPAWN_SPIDER,
        SPAWN_FLEA,
        SPAWN_SCORPION,
        SPAWN_EXTRA_HEAD,
        AUTOSAVE_COMPLETADO
    }

    /** Mensaje inmutable que transporta el tipo de evento, parámetros enteros y descripción. */
    public record EventoJuego(TipoEvento tipo, int param1, int param2, String detalle) {}

    private final List<EventoJuego> pendientes = new ArrayList<>();
    private int totalDepositados;

    /**
     * Deposita un nuevo evento en la cola de forma sincronizada para evitar
     * condiciones de carrera cuando múltiples hilos escriben simultáneamente.
     */
    public synchronized void depositar(EventoJuego evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento no puede ser nulo.");
        }
        pendientes.add(evento);
        totalDepositados++;
    }

    /**
     * Extrae y vacía atómicamente todos los eventos acumulados hasta el fotograma actual,
     * devolviendo una copia independiente para que el hilo gráfico los procese sin bloqueos.
     */
    public synchronized List<EventoJuego> extraerPendientes() {
        List<EventoJuego> copia = new ArrayList<>(pendientes);
        pendientes.clear();
        return copia;
    }

    /** Devuelve el histórico total de eventos depositados (útil para métricas y pruebas TDD). */
    public synchronized int totalDepositados() {
        return totalDepositados;
    }
}