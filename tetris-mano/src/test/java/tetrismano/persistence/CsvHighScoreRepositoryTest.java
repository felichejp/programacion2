package tetrismano.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CsvHighScoreRepositoryTest {
    private static final LocalDateTime T = LocalDateTime.of(2026, 12, 8, 18, 30, 5);

    @Test
    @DisplayName("Si no existe el CSV no hay puntajes")
    void missingFile(@TempDir Path dir) {
        assertTrue(new CsvHighScoreRepository(dir.resolve("puntajes.csv")).load().isEmpty());
    }

    @Test
    @DisplayName("Guardar y leer conserva todos los campos")
    void roundTrip(@TempDir Path dir) {
        Path f = dir.resolve("puntajes.csv");
        List<ScoreEntry> in = List.of(new ScoreEntry("Ana", 1200, 14, 2, T), new ScoreEntry("Luis", 300, 3, 1, T));
        new CsvHighScoreRepository(f).save(in);
        assertEquals(in, new CsvHighScoreRepository(f).load());
    }

    @Test
    @DisplayName("El CSV tiene cabecera y es legible en una hoja de calculo")
    void writesHeader(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("puntajes.csv");
        new CsvHighScoreRepository(f).save(List.of(new ScoreEntry("Ana", 5, 0, 1, T)));
        List<String> lines = Files.readAllLines(f);
        assertEquals(CsvHighScoreRepository.HEADER, lines.get(0));
        assertEquals("Ana,5,0,1,2026-12-08T18:30:05", lines.get(1));
    }

    @Test
    @DisplayName("Nombres con comas y comillas se escapan correctamente")
    void escapesSpecialCharacters(@TempDir Path dir) {
        Path f = dir.resolve("p.csv");
        ScoreEntry tricky = new ScoreEntry("O'Neil, \"el Rayo\"", 10, 1, 1, T);
        new CsvHighScoreRepository(f).save(List.of(tricky));
        assertEquals(List.of(tricky), new CsvHighScoreRepository(f).load());
    }

    @Test
    @DisplayName("Las lineas danadas se ignoran sin perder las buenas")
    void skipsBadLines(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("p.csv");
        Files.writeString(f, CsvHighScoreRepository.HEADER + "\n"
                + "Ana,100,1,1,2026-12-08T10:00:00\n"
                + "basura\n"
                + "Luis,abc,1,1,2026-12-08T10:00:00\n"
                + "\n");
        List<ScoreEntry> got = new CsvHighScoreRepository(f).load();
        assertEquals(1, got.size());
        assertEquals("Ana", got.get(0).name());
    }

    @Test
    @DisplayName("Crea la carpeta del CSV si no existe")
    void createsFolders(@TempDir Path dir) {
        Path f = dir.resolve("datos/puntajes.csv");
        new CsvHighScoreRepository(f).save(List.of(new ScoreEntry("A", 1, 0, 1, T)));
        assertTrue(Files.exists(f));
    }
}
