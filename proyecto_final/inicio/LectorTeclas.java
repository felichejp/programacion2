package proyecto_final.inicio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

// Cuenta las pulsaciones de cada tecla direccional y, si recibe una ruta, las persiste.
final class LectorTeclas {
    // Conserva un contador independiente para cada direccion.
    private final Map<DireccionConteo, Integer> conteos =
            new EnumMap<>(DireccionConteo.class);
    // Archivo donde se guardan los contadores entre ejecuciones.
    private final Path archivo;

    // Crea un contador en memoria, util para pruebas que no necesitan archivos.
    LectorTeclas() {
        archivo = null;
        inicializarConteos();
    }

    // Carga los contadores desde archivo o crea el archivo con valores iniciales en cero.
    LectorTeclas(Path archivo) throws IOException {
        this.archivo = Objects.requireNonNull(archivo, "La ruta del archivo es obligatoria");
        inicializarConteos();
        if (Files.exists(archivo)) {
            cargar();
        } else {
            guardar();
        }
    }

    // Inicializa todas las teclas para que las que falten en el archivo valgan cero.
    private void inicializarConteos() {
        for (DireccionConteo direccion : DireccionConteo.values()) {
            conteos.put(direccion, 0);
        }
    }

    // Incrementa el contador, lo guarda en disco y devuelve su nuevo total.
    int registrar(DireccionConteo direccion) throws IOException {
        Objects.requireNonNull(direccion, "La direccion es obligatoria");
        int nuevoConteo = conteos.get(direccion) + 1;
        conteos.put(direccion, nuevoConteo);
        guardar();
        return nuevoConteo;
    }

    // Lee los valores guardados en formato DIRECCION=numero.
    private void cargar() throws IOException {
        int numeroLinea = 0;
        for (String linea : Files.readAllLines(archivo, StandardCharsets.UTF_8)) {
            numeroLinea++;
            if (linea.isBlank()) {
                continue;
            }

            String[] partes = linea.split("=", 2);
            if (partes.length != 2) {
                throw new IOException("Formato inválido en " + archivo + ":" + numeroLinea);
            }
            try {
                DireccionConteo direccion = DireccionConteo.valueOf(partes[0].trim());
                int cantidad = Integer.parseInt(partes[1].trim());
                if (cantidad < 0) {
                    throw new IOException("El contador no puede ser negativo en " + archivo
                            + ":" + numeroLinea);
                }
                conteos.put(direccion, cantidad);
            } catch (IllegalArgumentException excepcion) {
                throw new IOException("Tecla o cantidad inválida en " + archivo + ":"
                        + numeroLinea, excepcion);
            }
        }
    }

    // Escribe todos los contadores y crea la carpeta datos si todavía no existe.
    private void guardar() throws IOException {
        if (archivo == null) {
            return;
        }
        Path directorio = archivo.getParent();
        if (directorio != null) {
            Files.createDirectories(directorio);
        }

        StringBuilder contenido = new StringBuilder();
        for (DireccionConteo direccion : DireccionConteo.values()) {
            contenido.append(direccion.name())
                    .append('=')
                    .append(conteos.get(direccion))
                    .append(System.lineSeparator());
        }
        Files.writeString(archivo, contenido, StandardCharsets.UTF_8);
    }

    // Devuelve la cantidad registrada para una direccion.
    int contar(DireccionConteo direccion) {
        Objects.requireNonNull(direccion, "La direccion es obligatoria");
        return conteos.get(direccion);
    }

    // Representa las cuatro teclas direccionales que puede contar el lector.
    enum DireccionConteo {
        ARRIBA,
        ABAJO,
        IZQUIERDA,
        DERECHA
    }
}
