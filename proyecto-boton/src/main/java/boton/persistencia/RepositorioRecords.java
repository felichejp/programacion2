package boton.persistencia;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Persiste y ordena las mejores puntuaciones de los jugadores en un archivo CSV sencillo.
 */
public class RepositorioRecords {

    public record Registro(String nombre, int puntos) {
    }

    public List<Registro> cargar(Path archivo) {
        List<Registro> lista = new ArrayList<>();
        if (!Files.exists(archivo)) {
            return lista;
        }
        try {
            for (String linea : Files.readAllLines(archivo)) {
                String limpia = linea.trim();
                if (limpia.isEmpty()) {
                    continue;
                }
                String[] partes = limpia.split(",");
                if (partes.length == 2) {
                    try {
                        lista.add(new Registro(partes[0].trim(), Integer.parseInt(partes[1].trim())));
                    } catch (NumberFormatException ignored) {
                        // Omite líneas corruptas
                    }
                }
            }
        } catch (IOException ignored) {
            // Si no se puede leer, devuelve la lista vacía
        }
        lista.sort(Comparator.comparingInt(Registro::puntos).reversed());
        return lista;
    }

    public List<Registro> guardarYListar(Path archivo, String nombre, int puntos, int limite) {
        List<Registro> lista = new ArrayList<>(cargar(archivo));
        lista.add(new Registro(nombre, puntos));
        lista.sort(Comparator.comparingInt(Registro::puntos).reversed());
        if (lista.size() > limite) {
            lista = new ArrayList<>(lista.subList(0, limite));
        }
        List<String> lineas = new ArrayList<>();
        for (Registro r : lista) {
            lineas.add(r.nombre() + "," + r.puntos());
        }
        try {
            Files.write(archivo, lineas);
        } catch (IOException ignored) {
            // Mantiene el juego activo aunque falle la escritura
        }
        return lista;
    }
}
