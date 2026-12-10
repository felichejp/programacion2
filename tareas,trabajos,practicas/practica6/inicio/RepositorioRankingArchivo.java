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
 * Persistencia en texto plano (CSV) de la TablaRanking usando try-con-recursos (Sesiones 22 y 23).
 */
public final class RepositorioRankingArchivo {

    private static final String CABECERA = "callsign,puntos,asteroidesDestruidos";

    private int lineasInvalidasOmitidas;

    public void guardar(Path archivo, TablaRanking ranking) throws IOException {
        if (archivo == null || ranking == null) {
            throw new IllegalArgumentException("El archivo y el ranking no pueden ser nulos.");
        }
        // try-con-recursos garantiza el cierre automático del escritor en UTF-8
        try (BufferedWriter writer = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            writer.write(CABECERA);
            writer.newLine();
            List<RegistroPuntuacion> topRegistros = ranking.top(100);
            for (RegistroPuntuacion reg : topRegistros) {
                writer.write(reg.callsign() + "," + reg.puntos() + "," + reg.asteroidesDestruidos());
                writer.newLine();
            }
        }
    }

    public TablaRanking cargar(Path archivo) throws IOException {
        lineasInvalidasOmitidas = 0;
        TablaRanking ranking = new TablaRanking();
        if (archivo == null || !Files.exists(archivo)) {
            return ranking;
        }

        // try-con-recursos garantiza el cierre automático del lector en UTF-8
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
                    String callsign = partes[0].trim();
                    if (!ValidadorPiloto.esCallsignValido(callsign.toUpperCase(Locale.ROOT))) {
                        lineasInvalidasOmitidas++;
                        continue;
                    }
                    int puntos = Integer.parseInt(partes[1].trim());
                    int asteroides = Integer.parseInt(partes[2].trim());
                    ranking.registrar(new RegistroPuntuacion(callsign, puntos, asteroides));
                } catch (IllegalArgumentException e) {
                    // Cubre NumberFormatException y callsign vacío o valores negativos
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