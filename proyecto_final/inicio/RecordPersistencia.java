package proyecto_final.inicio;

// Importa operaciones de archivos y caracteres usadas para leer y guardar el récord.
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

// Administra la lectura y escritura del récord en disco.
final class RecordPersistencia {
    // Ruta del archivo donde se persiste el puntaje.
    private final Path archivo;

    // Recibe y valida la ruta antes de guardar el estado.
    RecordPersistencia(Path archivo) {
        this.archivo = Objects.requireNonNull(archivo, "La ruta del récord es obligatoria");
    }

    // Lee el récord; si no existe archivo todavía devuelve cero.
    int leer() throws IOException {
        if (!Files.exists(archivo)) {
            return 0;
        }

        String contenido = Files.readString(archivo, StandardCharsets.UTF_8).trim();
        try {
            int record = Integer.parseInt(contenido);
            if (record < 0) {
                throw new IOException("El récord guardado no puede ser negativo");
            }
            return record;
        } catch (NumberFormatException exception) {
            throw new IOException("El archivo del récord no contiene un número válido", exception);
        }
    }

    // Sustituye el récord solo cuando los puntos recibidos sean mayores.
    boolean guardarSiEsRecord(int puntos) throws IOException {
        if (puntos < 0) {
            throw new IllegalArgumentException("La puntuación no puede ser negativa");
        }
        if (puntos <= leer()) {
            return false;
        }

        Path directorio = archivo.getParent();
        if (directorio != null) {
            Files.createDirectories(directorio);
        }
        Files.writeString(archivo, Integer.toString(puntos), StandardCharsets.UTF_8);
        return true;
    }
}
