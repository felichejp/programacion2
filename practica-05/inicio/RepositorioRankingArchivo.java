package inicio;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Persistencia en texto plano (CSV) de la TablaRanking usando try-con-recursos (Sesiones 22 y 23).
 */
public final class RepositorioRankingArchivo {

    private int lineasInvalidasOmitidas;

    public void guardar(Path archivo, TablaRanking ranking) throws IOException {
        Path padre = archivo.getParent();
        if (padre != null) {
            Files.createDirectories(padre);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            for (RegistroPuntuacion registro : ranking.top(Integer.MAX_VALUE)) {
                writer.write(registro.callsign()
                        + "," + registro.puntos()
                        + "," + registro.asteroidesDestruidos());
                writer.newLine();
            }
        }
    }

    public TablaRanking cargar(Path archivo) throws IOException {
        lineasInvalidasOmitidas = 0;
        TablaRanking ranking = new TablaRanking();
        if (Files.notExists(archivo)) {
            return ranking;
        }
        try (BufferedReader reader = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                if (linea.isBlank()) {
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
                    int asteroides = Integer.parseInt(partes[2].trim());
                    ranking.registrar(new RegistroPuntuacion(callsign, puntos, asteroides));
                } catch (IllegalArgumentException e) {
                    lineasInvalidasOmitidas++;
                }
            }
        }
        return ranking;
    }

    public int lineasInvalidasOmitidas() {
        return lineasInvalidasOmitidas;
    }
}