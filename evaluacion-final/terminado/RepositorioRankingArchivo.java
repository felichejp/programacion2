package terminado;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Persistencia de {@link TablaRanking} en archivo CSV UTF-8 con try-con-recursos (Sesiones 22 y 23).
 */
public final class RepositorioRankingArchivo {

    public static final String CABECERA = "callsign,puntos,asteroidesDestruidos";

    private int lineasInvalidasOmitidas;

    public int lineasInvalidasOmitidas() {
        return lineasInvalidasOmitidas;
    }

    /**
     * Paso 5a: Guarda los registros del ranking en formato CSV UTF-8 usando try-con-recursos.
     */
    public void guardar(Path archivo, TablaRanking ranking) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            writer.write(CABECERA);
            writer.newLine();
            for (RegistroPuntuacion reg : ranking.top(100)) {
                writer.write(reg.aLineaCsv());
                writer.newLine();
            }
        }
    }

    /**
     * Paso 5b y 6: Carga un TablaRanking desde un archivo CSV UTF-8.
     * - Si el archivo no existe, devuelve un TablaRanking vacío sin lanzar NoSuchFileException.
     * - Si hay líneas con formato inválido, las omite e incrementa lineasInvalidasOmitidas.
     */
    public TablaRanking cargar(Path archivo) throws IOException {
        lineasInvalidasOmitidas = 0;
        TablaRanking ranking = new TablaRanking();
        if (archivo == null || !Files.exists(archivo)) {
            return ranking;
        }
        try (BufferedReader reader = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String limpia = linea.trim();
                if (limpia.isEmpty() || limpia.equalsIgnoreCase(CABECERA)) {
                    continue;
                }
                String[] partes = linea.split(",", -1);
                if (partes.length != 3) {
                    lineasInvalidasOmitidas++;
                    continue;
                }
                try {
                    String callsign = partes[0];
                    int puntos = Integer.parseInt(partes[1].trim());
                    int destruidos = Integer.parseInt(partes[2].trim());
                    ranking.registrar(new RegistroPuntuacion(callsign, puntos, destruidos));
                } catch (IllegalArgumentException e) {
                    lineasInvalidasOmitidas++;
                }
            }
        }
        return ranking;
    }
}
