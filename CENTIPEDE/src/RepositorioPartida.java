import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Gestiona la persistencia binaria en disco de las partidas guardadas (savegame.dat)
 * mediante flujos de serialización de objetos de Java (ObjectOutputStream / ObjectInputStream).
 */
public final class RepositorioPartida {

    /** Serializa el objeto EstadoPartida en la ruta especificada, creando directorios si no existen. */
    public void guardar(Path archivo, EstadoPartida estado) throws IOException {
        Objects.requireNonNull(archivo, "La ruta no puede ser nula.");
        Objects.requireNonNull(estado, "El estado de partida no puede ser nulo.");
        if (archivo.getParent() != null) {
            Files.createDirectories(archivo.getParent());
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(archivo))) {
            oos.writeObject(estado);
        }
    }

    /** Deserializa y reconstruye el EstadoPartida desde disco; devuelve null si no existe archivo. */
    public EstadoPartida cargar(Path archivo) throws IOException, ClassNotFoundException {
        if (archivo == null || !Files.exists(archivo)) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(archivo))) {
            return (EstadoPartida) ois.readObject();
        }
    }

    /** Comprueba si hay una partida guardada disponible para mostrar la opción "Continuar" en el menú. */
    public boolean existePartidaGuardada(Path archivo) {
        return archivo != null && Files.exists(archivo);
    }

    /** Elimina el archivo de guardado (usado al terminar la partida en Game Over). */
    public void eliminarPartidaGuardada(Path archivo) throws IOException {
        if (archivo != null && Files.exists(archivo)) {
            Files.delete(archivo);
        }
    }
}