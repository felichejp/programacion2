package terminado;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Persistencia de {@link TablaRanking} en archivo CSV UTF-8 con try-con-recursos
 * y validación arcade del callsign mediante {@link ValidadorPiloto}.
 */
public final class RepositorioRankingArchivo {

    public static final String CABECERA = "callsign,puntos,asteroidesDestruidos";
    private static final int MAX_REGISTROS_GUARDADOS = 100;

    private int lineasInvalidasOmitidas;

    public int lineasInvalidasOmitidas() {
        return lineasInvalidasOmitidas;
    }

    /**
     * Guarda los registros del ranking en formato CSV UTF-8 usando try-con-recursos.
     */
    public void guardar(Path archivo, TablaRanking ranking) throws IOException {
        if (archivo == null || ranking == null) {
            throw new IllegalArgumentException("El archivo y el ranking no pueden ser nulos.");
        }
        if (archivo.getParent() != null) {
            Files.createDirectories(archivo.getParent());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            writer.write(CABECERA);
            writer.newLine();
            for (RegistroPuntuacion reg : ranking.top(MAX_REGISTROS_GUARDADOS)) {
                writer.write(reg.aLineaCsv());
                writer.newLine();
            }
        }
    }

    /**
     * Carga un {@link TablaRanking} desde un archivo CSV UTF-8.
     * - Si el archivo no existe, devuelve un ranking vacío sin lanzar excepción.
     * - Descarta líneas con columnas inválidas, enteros inválidos o callsigns fuera de formato AAA-99.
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
                registrarLineaCsv(linea, ranking);
            }
        }
        return ranking;
    }

    private void registrarLineaCsv(String linea, TablaRanking ranking) {
        String limpia = linea.trim();
        if (limpia.isEmpty() || limpia.equalsIgnoreCase(CABECERA)) {
            return;
        }

        String[] partes = linea.split(",", -1);
        if (partes.length != 3) {
            lineasInvalidasOmitidas++;
            return;
        }

        // Normaliza a mayúsculas y exige el formato arcade AAA-99 antes de construir el registro
        String callsignNormalizado = partes[0].trim().toUpperCase(Locale.ROOT);
        if (!ValidadorPiloto.esCallsignValido(callsignNormalizado)) {
            lineasInvalidasOmitidas++;
            return;
        }

        try {
            int puntos = Integer.parseInt(partes[1].trim());
            int destruidos = Integer.parseInt(partes[2].trim());
            ranking.registrar(new RegistroPuntuacion(callsignNormalizado, puntos, destruidos));
        } catch (IllegalArgumentException e) {
            lineasInvalidasOmitidas++;
        }
    }
}
