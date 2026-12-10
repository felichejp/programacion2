package tetrismano.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HighScoresTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-08T12:00:00Z"), ZoneOffset.UTC);

    @Test
    @DisplayName("submit() registra el resultado con fecha y lo persiste")
    void submitPersists() {
        InMemoryHighScoreRepository repo = new InMemoryHighScoreRepository();
        HighScores hs = new HighScores(repo, CLOCK);
        assertEquals(1, hs.submit("Ana", 900, 9, 1));
        assertEquals(900, hs.best());
        ScoreEntry saved = repo.load().get(0);
        assertEquals(LocalDateTime.of(2026, 12, 8, 12, 0), saved.date());
        assertEquals(9, saved.lines());
    }

    @Test
    @DisplayName("Un puntaje 0 o que no entra en la tabla no se guarda")
    void zeroNotSaved() {
        InMemoryHighScoreRepository repo = new InMemoryHighScoreRepository();
        HighScores hs = new HighScores(repo, CLOCK);
        assertEquals(-1, hs.submit("Ana", 0, 0, 1));
        assertTrue(repo.load().isEmpty());
    }

    @Test
    @DisplayName("Lee la tabla existente al crearse")
    void loadsExisting() {
        InMemoryHighScoreRepository repo = new InMemoryHighScoreRepository(
                List.of(new ScoreEntry("Luis", 500, 5, 1, LocalDateTime.of(2026, 1, 1, 0, 0))));
        assertEquals(500, new HighScores(repo, CLOCK).best());
    }

    @Test
    @DisplayName("Importa el record del antiguo record.txt si la tabla esta vacia")
    void importsLegacyRecord(@TempDir Path dir) throws Exception {
        Path legacy = dir.resolve("record.txt");
        Files.writeString(legacy, "4321");
        HighScores hs = new HighScores(new InMemoryHighScoreRepository(), CLOCK);
        assertTrue(hs.importLegacy(legacy));
        assertEquals(4321, hs.best());
        assertFalse(hs.importLegacy(legacy));
    }
}
