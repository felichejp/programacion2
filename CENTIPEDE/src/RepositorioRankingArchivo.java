import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Persiste y recupera la tabla de récords históricos en formato CSV (ranking.csv)
 * usando codificación UTF-8 y tolerancia ante líneas corruptas.
 */
public final class RepositorioRankingArchivo {
    private static final String CABECERA = "callsign,puntos,nivel,enemigos";
    private int lineasInvalidasOmitidas;

    /** Escribe la cabecera CSV y los registros ordenados de la tabla en disco. */
    public void guardar(Path archivo, TablaRanking ranking) throws IOException {
        Objects.requireNonNull(archivo, "Ruta nula.");
        Objects.requireNonNull(ranking, "Ranking nulo.");
        if (archivo.getParent() != null) {
            Files.createDirectories(archivo.getParent());
        }
        try (BufferedWriter w = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            w.write(CABECERA);
            w.newLine();
            for (RegistroPuntuacion r : ranking.top(100)) {
                w.write(r.callsign() + "," + r.puntos() + "," + r.nivelAlcanzado() + "," + r.enemigosEliminados());
                w.newLine();
            }
        }
    }

    /** Lee el archivo CSV línea por línea y reconstruye la TablaRanking en memoria. */
    public TablaRanking cargar(Path archivo) throws IOException {
        lineasInvalidasOmitidas = 0;
        TablaRanking tabla = new TablaRanking();
        if (archivo == null || !Files.exists(archivo)) {
            return tabla;
        }
        try (BufferedReader r = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            boolean primera = true;
            while ((linea = r.readLine()) != null) {
                if (primera) {
                    primera = false;
                    if (linea.trim().equalsIgnoreCase(CABECERA)) continue;
                }
                if (linea.isBlank()) continue;
                String[] p = linea.split(",", -1);
                if (p.length != 4 || p[0].isBlank()) {
                    lineasInvalidasOmitidas++;
                    continue;
                }
                try {
                    tabla.registrar(new RegistroPuntuacion(
                            p[0].trim(),
                            Integer.parseInt(p[1].trim()),
                            Integer.parseInt(p[2].trim()),
                            Integer.parseInt(p[3].trim())
                    ));
                } catch (IllegalArgumentException e) {
                    lineasInvalidasOmitidas++;
                }
            }
        }
        return tabla;
    }

    public int lineasInvalidasOmitidas() {
        return lineasInvalidasOmitidas;
    }
}