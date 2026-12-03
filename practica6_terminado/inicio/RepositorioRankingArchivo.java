package practica6_terminado.inicio;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Persistencia en texto plano (CSV) de la TablaRanking usando try-con-recursos (Sesiones 22 y 23).
 */
public final class RepositorioRankingArchivo {

    private int lineasInvalidasOmitidas;

    public void guardar(Path archivo, TablaRanking ranking) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            for (RegistroPuntuacion registro : ranking.ordenadosPor(Comparator.naturalOrder())) {
                escritor.write(registro.callsign() + "," + registro.puntos() + ","
                        + registro.asteroidesDestruidos());
                escritor.newLine();
            }
        }
    }

    public TablaRanking cargar(Path archivo) throws IOException {
        TablaRanking ranking = new TablaRanking();
        lineasInvalidasOmitidas = 0;
        try (BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                try {
                    String[] columnas = linea.split(",", -1);
                    if (columnas.length != 3) {
                        throw new IllegalArgumentException("La línea debe tener tres columnas.");
                    }
                    String callsign = columnas[0].trim();
                    String callsignNormalizado = callsign.toUpperCase(Locale.ROOT);
                    if (!ValidadorPiloto.esCallsignValido(callsignNormalizado)) {
                        throw new IllegalArgumentException("El callsign tiene un formato inválido.");
                    }
                    ranking.registrar(new RegistroPuntuacion(
                            callsignNormalizado,
                            Integer.parseInt(columnas[1].trim()),
                            Integer.parseInt(columnas[2].trim())));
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