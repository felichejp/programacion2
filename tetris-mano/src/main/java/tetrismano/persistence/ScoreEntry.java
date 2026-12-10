package tetrismano.persistence;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Una fila de la tabla de puntajes.
 *
 * @param name  nombre del jugador (se limpia: sin saltos de linea, max. {@value #MAX_NAME} caracteres)
 * @param score puntos (no negativo)
 * @param lines lineas completadas
 * @param level nivel alcanzado
 * @param date  fecha y hora en que termino la partida
 */
public record ScoreEntry(String name, int score, int lines, int level, LocalDateTime date) {
    public static final int MAX_NAME = 16;
    public static final String DEFAULT_NAME = "Jugador";

    public ScoreEntry {
        if (score < 0 || lines < 0 || level < 1) throw new IllegalArgumentException("Valores de puntaje invalidos");
        Objects.requireNonNull(date, "date");
        name = clean(name);
    }

    /** Normaliza un nombre de jugador. */
    public static String clean(String raw) {
        if (raw == null) return DEFAULT_NAME;
        String n = raw.replaceAll("[\\r\\n\\t]+", " ").replaceAll(" {2,}", " ").trim();
        if (n.isEmpty()) return DEFAULT_NAME;
        return n.length() > MAX_NAME ? n.substring(0, MAX_NAME) : n;
    }
}
