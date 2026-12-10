package tetrismano.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tetrismano.model.GameSnapshot;
import tetrismano.model.Tetromino;

class FileSaveGameRepositoryTest {

    static GameSnapshot sample() {
        int[][] board = new int[20][10];
        board[19][0] = 3;
        board[18][9] = 7;
        return new GameSnapshot(board, Tetromino.T, new int[][]{{1, 0}, {0, 1}, {1, 1}, {2, 1}}, 4, 5,
                Tetromino.I, false, 1234, 12, List.of(Tetromino.O, Tetromino.S, Tetromino.Z));
    }

    @Test
    @DisplayName("Sin archivo no hay partida guardada")
    void nothingSaved(@TempDir Path dir) {
        FileSaveGameRepository r = new FileSaveGameRepository(dir.resolve("partida.sav"));
        assertFalse(r.exists());
        assertEquals(Optional.empty(), r.load());
    }

    @Test
    @DisplayName("Guardar y cargar devuelve la misma partida")
    void roundTrip(@TempDir Path dir) {
        FileSaveGameRepository r = new FileSaveGameRepository(dir.resolve("partida.sav"));
        r.save(sample());
        assertTrue(r.exists());
        assertEquals(sample(), r.load().orElseThrow());
    }

    @Test
    @DisplayName("delete() borra la partida guardada")
    void deleteRemoves(@TempDir Path dir) {
        FileSaveGameRepository r = new FileSaveGameRepository(dir.resolve("partida.sav"));
        r.save(sample());
        r.delete();
        assertFalse(r.exists());
    }

    @Test
    @DisplayName("Un archivo danado se ignora")
    void corruptFile(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("partida.sav");
        Files.writeString(f, "score=no-es-numero\n");
        assertEquals(Optional.empty(), new FileSaveGameRepository(f).load());
    }

    @Test
    @DisplayName("El archivo es texto legible")
    void humanReadable(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("partida.sav");
        new FileSaveGameRepository(f).save(sample());
        String txt = Files.readString(f);
        assertTrue(txt.contains("score=1234"));
        assertTrue(txt.contains("piece=T"));
    }

    @Test
    @DisplayName("El repositorio en memoria tambien guarda y borra")
    void inMemory() {
        InMemorySaveGameRepository r = new InMemorySaveGameRepository();
        r.save(sample());
        assertTrue(r.load().isPresent());
        r.delete();
        assertFalse(r.exists());
    }
}
