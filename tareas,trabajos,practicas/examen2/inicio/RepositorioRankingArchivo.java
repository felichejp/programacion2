package inicio;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Persistencia en texto plano (CSV) de la TablaRanking.
 */
public final class RepositorioRankingArchivo {

    private static final String CABECERA = "callsign,puntos,asteroidesDestruidos";

    private int lineasInvalidasOmitidas;

    public void guardar(Path archivo, TablaRanking ranking) throws IOException {
        if (archivo == null || ranking == null) {
            throw new IllegalArgumentException("El archivo y el ranking no pueden ser nulos.");
        }

        try (BufferedWriter writer = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            writer.write(CABECERA);
            writer.newLine();
            List<RegistroPuntuacion> topRegistros = ranking.top(100);
            for (RegistroPuntuacion registro : topRegistros) {
                writer.write(registro.callsign() + "," + registro.puntos() + ","
                        + registro.asteroidesDestruidos());
                writer.newLine();
            }
        }
    }

    public void guardar(
            Path archivo, TablaRanking ranking, int lineasInvalidasOmitidas, int asteroidesDestruidos)
            throws IOException {
        guardar(archivo, ranking);
    }

    public int lineasInvalidasOmitidas() {
        return lineasInvalidasOmitidas;
    }

    public TablaRanking cargar(Path archivo) throws IOException {
        lineasInvalidasOmitidas = 0;
        TablaRanking ranking = new TablaRanking();
        if (archivo == null || !Files.exists(archivo)) {
            return ranking;
        }

        try (BufferedReader reader = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            boolean primeraLinea = true;
            while ((linea = reader.readLine()) != null) {
                String limpia = linea.trim();
                if (primeraLinea) {
                    primeraLinea = false;
                    if (limpia.equalsIgnoreCase(CABECERA)) {
                        continue;
                    }
                }
                if (limpia.isEmpty()) {
                    continue;
                }

                String[] partes = limpia.split(",", -1);
                if (partes.length != 3) {
                    lineasInvalidasOmitidas++;
                    continue;
                }

                try {
                    String callsign = partes[0].trim().toUpperCase(Locale.ROOT);
                    if (!ValidadorPiloto.esCallsignValido(callsign)) {
                        lineasInvalidasOmitidas++;
                        continue;
                    }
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
}
