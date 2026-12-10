package tetrismano.input;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TrackerLauncherTest {

    @Test
    @DisplayName("La variable TETRIS_PYTHON tiene prioridad absoluta")
    void envWins(@TempDir Path dir) {
        assertEquals(List.of("/opt/py"), TrackerLauncher.pythonCandidates("/opt/py", dir));
    }

    @Test
    @DisplayName("Sin variable, usa el .venv del proyecto si existe y luego los del sistema")
    void prefersProjectVenv(@TempDir Path dir) throws Exception {
        Path py = dir.resolve(".venv/bin/python");
        Files.createDirectories(py.getParent());
        Files.createFile(py);
        List<String> c = TrackerLauncher.pythonCandidates(null, dir);
        assertEquals(py.toString(), c.get(0));
        assertTrue(c.contains("python3"));
    }

    @Test
    @DisplayName("Sin venv, prueba python3, python y py")
    void systemFallback(@TempDir Path dir) {
        assertEquals(List.of("python3", "python", "py"), TrackerLauncher.pythonCandidates("", dir));
    }
}
