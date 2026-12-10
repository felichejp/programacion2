package inicio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Guarda el tiempo de cada partida en un CSV con columnas fecha,segundos. */
public final class Puntajes {
    public static final String ARCHIVO = "puntajes.csv";
    public static final String ENCABEZADO = "fecha,segundos";

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Puntajes() {}

    /** Agrega una linea al final; si el archivo no existe lo crea con encabezado. */
    public static boolean guardar(Path ruta, double segundos) {
        // Locale.US para que el decimal sea punto y no coma (romperia las columnas)
        String linea = LocalDateTime.now().format(FORMATO_FECHA) + ","
                + String.format(Locale.US, "%.2f", segundos) + System.lineSeparator();
        try {
            if (!Files.exists(ruta)) {
                linea = ENCABEZADO + System.lineSeparator() + linea;
            }
            Files.writeString(ruta, linea, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return true;
        } catch (IOException e) {
            System.err.println("[Puntajes] No se pudo guardar en " + ruta + " (" + e.getMessage() + ")");
            return false;
        }
    }

    /** Mayor tiempo del archivo, omitiendo lineas invalidas; 0 si no hay datos. */
    public static double mejor(Path ruta) {
        if (!Files.isRegularFile(ruta)) {
            return 0;
        }
        double mejor = 0;
        try {
            for (String linea : Files.readAllLines(ruta, StandardCharsets.UTF_8)) {
                int coma = linea.lastIndexOf(',');
                if (coma < 0) {
                    continue;
                }
                try {
                    mejor = Math.max(mejor, Double.parseDouble(linea.substring(coma + 1).trim()));
                } catch (NumberFormatException e) {
                    // encabezado o linea invalida
                }
            }
        } catch (IOException e) {
            System.err.println("[Puntajes] No se pudo leer " + ruta + " (" + e.getMessage() + ")");
        }
        return mejor;
    }
}
