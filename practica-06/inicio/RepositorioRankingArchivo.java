package inicio;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Lectura y escritura de {@link TablaRanking} en archivos CSV codificados en UTF-8.
 */
public final class RepositorioRankingArchivo {

    public static final String CABECERA = "callsign,puntos,asteroidesDestruidos";
    private static final int MAX_EXPORTADOS = 100;

    private int lineasInvalidasOmitidas;

    public int lineasInvalidasOmitidas() {
        return lineasInvalidasOmitidas;
    }

    /** Persiste los mejores registros de la tabla en el archivo indicado. */
    public void guardar(Path archivo, TablaRanking ranking) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            escritor.write(CABECERA);
            escritor.newLine();
            for (RegistroPuntuacion registro : ranking.top(MAX_EXPORTADOS)) {
                escritor.write(registro.aLineaCsv());
                escritor.newLine();
            }
        }
    }

    /**
     * Carga un ranking desde disco ignorando líneas malformadas y contabilizando las omitidas.
     * Si el archivo no existe, retorna un ranking vacío sin lanzar excepción.
     */
    public TablaRanking cargar(Path archivo) throws IOException {
        lineasInvalidasOmitidas = 0;
        TablaRanking ranking = new TablaRanking();
        if (archivo == null || !Files.exists(archivo)) {
            return ranking;
        }
        try (BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                String recortada = linea.trim();
                if (recortada.isEmpty() || recortada.equalsIgnoreCase(CABECERA)) {
                    continue;
                }
                Optional<RegistroPuntuacion> parsed = parsearRegistro(linea);
                if (parsed.isPresent()) {
                    ranking.registrar(parsed.get());
                } else {
                    lineasInvalidasOmitidas++;
                }
            }
        }
        return ranking;
    }

    private static Optional<RegistroPuntuacion> parsearRegistro(String linea) {
        String[] campos = linea.split(",", -1);
        if (campos.length != 3) {
            return Optional.empty();
        }
        try {
            String callsign = campos[0];
            int puntos = Integer.parseInt(campos[1].trim());
            int destruidos = Integer.parseInt(campos[2].trim());
            return Optional.of(new RegistroPuntuacion(callsign, puntos, destruidos));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
