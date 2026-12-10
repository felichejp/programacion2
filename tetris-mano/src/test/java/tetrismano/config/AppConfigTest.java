package tetrismano.config;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AppConfigTest {

    @Test
    @DisplayName("Valores por defecto sin argumentos")
    void defaults() {
        AppConfig c = AppConfig.parse();
        assertEquals(5005, c.port());
        assertEquals(0, c.cameraIndex());
        assertTrue(c.camera());
        assertFalse(c.preview());
        assertEquals(Path.of("puntajes.csv"), c.scoresFile());
        assertEquals(Path.of("partida.sav"), c.saveFile());
        assertEquals("Jugador", c.playerName());
    }

    @Test
    @DisplayName("Lee todas las opciones de la linea de comandos")
    void parsesAllOptions() {
        AppConfig c = AppConfig.parse("--port", "6000", "--camera", "2", "--no-camera",
                "--preview", "--scores", "x/p.csv", "--save", "x/s.sav", "--name", "Ana");
        assertEquals(6000, c.port());
        assertEquals(2, c.cameraIndex());
        assertFalse(c.camera());
        assertTrue(c.preview());
        assertEquals(Path.of("x/p.csv"), c.scoresFile());
        assertEquals(Path.of("x/s.sav"), c.saveFile());
        assertEquals("Ana", c.playerName());
    }

    @Test
    @DisplayName("Un puerto fuera de rango no es valido")
    void invalidPort() {
        assertThrows(IllegalArgumentException.class, () -> AppConfig.parse("--port", "70000"));
        assertThrows(IllegalArgumentException.class, () -> AppConfig.parse("--port", "abc"));
    }

    @Test
    @DisplayName("Una opcion desconocida o sin valor no es valida")
    void unknownOption() {
        assertThrows(IllegalArgumentException.class, () -> AppConfig.parse("--volar"));
        assertThrows(IllegalArgumentException.class, () -> AppConfig.parse("--port"));
    }

    @Test
    @DisplayName("--help activa la ayuda y el texto de uso la describe")
    void help() {
        assertTrue(AppConfig.parse("--help").help());
        assertTrue(AppConfig.usage().contains("--no-camera"));
    }
}
