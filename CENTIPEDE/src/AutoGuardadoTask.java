import java.io.IOException;
import java.nio.file.Path;

/**
 * Hilo consumidor en segundo plano encargado de serializar en disco las instantáneas
 * inmutables (EstadoPartida) sin provocar tirones de E/S en el hilo de renderizado.
 */
public final class AutoGuardadoTask implements Runnable {
    private final RepositorioPartida repositorio;
    private final Path archivoDestino;
    private final BuzonEventos buzon;

    private EstadoPartida pendiente;
    private volatile boolean activo = true;
    private int guardadosExitosos;

    public AutoGuardadoTask(RepositorioPartida repositorio, Path archivoDestino, BuzonEventos buzon) {
        this.repositorio = repositorio;
        this.archivoDestino = archivoDestino;
        this.buzon = buzon;
    }

    /**
     * Registra una nueva instantánea de partida para guardar y despierta al hilo worker.
     * Si llegan múltiples solicitudes rápidas, conserva la más reciente.
     */
    public synchronized void solicitarGuardado(EstadoPartida snapshot) {
        if (snapshot == null) return;
        this.pendiente = snapshot;
        notifyAll();
    }

    public synchronized int guardadosExitosos() {
        return guardadosExitosos;
    }

    /** Detiene el hilo y lo despierta si estaba esperando en wait(). */
    public synchronized void detener() {
        this.activo = false;
        notifyAll();
    }

    @Override
    public void run() {
        while (activo) {
            EstadoPartida aGuardar;
            synchronized (this) {
                // Duerme sin consumir CPU hasta que exista una partida pendiente o se detenga el hilo
                while (activo && pendiente == null) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                if (!activo && pendiente == null) {
                    break;
                }
                aGuardar = pendiente;
                pendiente = null;
            }

            // Escritura binaria en disco fuera del bloque sincronizado para no bloquear al juego
            if (aGuardar != null) {
                try {
                    repositorio.guardar(archivoDestino, aGuardar);
                    synchronized (this) {
                        guardadosExitosos++;
                    }
                    // Notifica al hilo gráfico que el guardado concluyó
                    if (buzon != null) {
                        buzon.depositar(new BuzonEventos.EventoJuego(
                                BuzonEventos.TipoEvento.AUTOSAVE_COMPLETADO, guardadosExitosos, 0, "Saved"));
                    }
                } catch (IOException e) {
                    System.err.println("Error en autoguardado asíncrono: " + e.getMessage());
                }
            }
        }
    }
}