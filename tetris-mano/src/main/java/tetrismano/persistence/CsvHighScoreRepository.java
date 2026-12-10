package tetrismano.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Guarda la tabla de puntajes en un archivo CSV (RFC 4180) que se puede abrir con
 * LibreOffice Calc o Excel:
 * <pre>
 * nombre,puntos,lineas,nivel,fecha
 * Ana,1200,14,2,2026-12-08T18:30:05
 * </pre>
 * Los campos con comas, comillas o saltos de linea se escriben entre comillas.
 * Las lineas que no se pueden leer se ignoran (no se pierde el resto de la tabla).
 * La escritura es atomica: primero a un archivo temporal y despues se renombra.
 */
public final class CsvHighScoreRepository implements HighScoreRepository {
    public static final String HEADER = "nombre,puntos,lineas,nivel,fecha";
    private final Path file;

    public CsvHighScoreRepository(Path file) { this.file = file; }

    public Path file() { return file; }

    @Override public List<ScoreEntry> load() {
        List<ScoreEntry> out = new ArrayList<>();
        if (!Files.exists(file)) return out;
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line.isBlank() || line.equals(HEADER)) continue;
                ScoreEntry e = parseLine(line);
                if (e != null) out.add(e);
            }
        } catch (IOException e) {
            System.err.println("No se pudo leer " + file + ": " + e.getMessage());
        }
        return out;
    }

    @Override public void save(List<ScoreEntry> entries) {
        StringBuilder sb = new StringBuilder(HEADER).append('\n');
        for (ScoreEntry e : entries) {
            sb.append(escape(e.name())).append(',').append(e.score()).append(',').append(e.lines()).append(',')
              .append(e.level()).append(',').append(e.date().truncatedTo(ChronoUnit.SECONDS)).append('\n');
        }
        try {
            Path abs = file.toAbsolutePath();
            if (abs.getParent() != null) Files.createDirectories(abs.getParent());
            Path tmp = abs.resolveSibling(abs.getFileName() + ".tmp");
            Files.writeString(tmp, sb.toString(), StandardCharsets.UTF_8);
            Files.move(tmp, abs, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            System.err.println("No se pudo guardar " + file + ": " + e.getMessage());
        }
    }

    /** Convierte una linea CSV en una entrada, o {@code null} si esta danada. */
    static ScoreEntry parseLine(String line) {
        List<String> f = split(line);
        if (f == null || f.size() != 5) return null;
        try {
            return new ScoreEntry(f.get(0), Integer.parseInt(f.get(1).trim()), Integer.parseInt(f.get(2).trim()),
                    Integer.parseInt(f.get(3).trim()), LocalDateTime.parse(f.get(4).trim()));
        } catch (NumberFormatException | DateTimeParseException e) {
            return null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** Escapa un campo segun RFC 4180. */
    static String escape(String s) {
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r"))
            return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }

    /** Divide una linea CSV respetando comillas. @return campos, o {@code null} si las comillas no cierran. */
    static List<String> split(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (quoted) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                else if (c == '"') quoted = false;
                else cur.append(c);
            } else if (c == '"') {
                quoted = true;
            } else if (c == ',') {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        if (quoted) return null;
        out.add(cur.toString());
        return out;
    }
}
