package tetrismano.persistence;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Tabla de los {@value #MAX_ENTRIES} mejores puntajes, ordenada de mayor a menor.
 * En caso de empate queda primero quien lo consiguio antes. Logica pura, sin archivos.
 */
public final class HighScoreTable {
    public static final int MAX_ENTRIES = 10;
    private static final Comparator<ScoreEntry> ORDER =
            Comparator.comparingInt(ScoreEntry::score).reversed().thenComparing(ScoreEntry::date);

    private final List<ScoreEntry> entries = new ArrayList<>();

    public HighScoreTable(List<ScoreEntry> initial) {
        entries.addAll(initial);
        normalize();
    }

    private void normalize() {
        entries.sort(ORDER);
        while (entries.size() > MAX_ENTRIES) entries.remove(entries.size() - 1);
    }

    /** @return {@code true} si un puntaje asi entraria en la tabla. */
    public boolean qualifies(int score) {
        if (score <= 0) return false;
        return entries.size() < MAX_ENTRIES || score > entries.get(entries.size() - 1).score();
    }

    /** Anade una entrada. @return su puesto (1..10) o -1 si no entra. */
    public int add(ScoreEntry e) {
        if (!qualifies(e.score())) return -1;
        entries.add(e);
        normalize();
        int idx = entries.indexOf(e);
        return idx < 0 ? -1 : idx + 1;
    }

    /** @return el mejor puntaje, o 0 si la tabla esta vacia. */
    public int best() { return entries.isEmpty() ? 0 : entries.get(0).score(); }

    /** @return copia inmutable de las entradas, de mejor a peor. */
    public List<ScoreEntry> entries() { return List.copyOf(entries); }
}
