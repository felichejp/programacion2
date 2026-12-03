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
        if (archivo == null || ranking == null) {
            throw new IllegalArgumentException("Archivo y ranking no pueden ser nulos.");
        }

        try (BufferedWriter escritor = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            for (RegistroPuntuacion registro : ranking.top(Integer.MAX_VALUE)) {
                escritor.write(registro.callsign() + ","
                        + registro.puntos() + ","
                        + registro.asteroidesDestruidos());
                escritor.newLine();
            }
        }
    }

    public TablaRanking cargar(Path archivo) throws IOException {
        lineasInvalidasOmitidas = 0;
        TablaRanking ranking = new TablaRanking();

        if (archivo == null) {
            throw new IllegalArgumentException("El archivo no puede ser nulo.");
        }
        if (!Files.exists(archivo)) {
            return ranking;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                String[] campos = linea.split(",", -1);
                try {
                    if (campos.length != 3 || campos[0].isBlank()) {
                        throw new IllegalArgumentException("Formato inválido");
                    }
                    String callsign = campos[0].trim();
                    int puntos = Integer.parseInt(campos[1].trim());
                    int asteroides = Integer.parseInt(campos[2].trim());
                    ranking.registrar(new RegistroPuntuacion(callsign, puntos, asteroides));
                } catch (RuntimeException e) {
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