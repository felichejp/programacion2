package tetrismano.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import tetrismano.model.ScoreKeeper;

/**
 * Servicio de puntajes: une la {@link HighScoreTable} (reglas) con un
 * {@link HighScoreRepository} (CSV, memoria...). Implementa el puerto {@link ScoreKeeper}
 * que usa el motor del juego.
 */
public final class HighScores implements ScoreKeeper {
    private final HighScoreRepository repository;
    private final Clock clock;
    private final HighScoreTable table;

    public HighScores(HighScoreRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
        this.table = new HighScoreTable(repository.load());
    }

    /** Tabla que solo vive en memoria. */
    public static HighScores inMemory() {
        return new HighScores(new InMemoryHighScoreRepository(), Clock.systemDefaultZone());
    }

    /** Tabla guardada en un CSV. */
    public static HighScores csv(Path file) {
        return new HighScores(new CsvHighScoreRepository(file), Clock.systemDefaultZone());
    }

    @Override public int best() { return table.best(); }

    @Override public int submit(String player, int score, int lines, int level) {
        if (!table.qualifies(score)) return -1;
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        int rank = table.add(new ScoreEntry(player, score, lines, Math.max(1, level), now));
        if (rank > 0) repository.save(table.entries());
        return rank;
    }

    /** @return las entradas de mejor a peor. */
    public List<ScoreEntry> entries() { return table.entries(); }

    /**
     * Migra el record de la version 1 ({@code record.txt}, un numero) si la tabla esta vacia.
     * @return {@code true} si se importo algo
     */
    public boolean importLegacy(Path recordTxt) {
        if (!table.entries().isEmpty() || !Files.exists(recordTxt)) return false;
        try {
            int value = Integer.parseInt(Files.readString(recordTxt).trim());
            return value > 0 && submit("Récord v1", value, 0, 1) > 0;
        } catch (IOException | NumberFormatException e) {
            return false;
        }
    }
}
