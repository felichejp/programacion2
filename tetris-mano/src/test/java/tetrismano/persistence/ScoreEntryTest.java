package tetrismano.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ScoreEntryTest {
    private static final LocalDateTime T = LocalDateTime.of(2026, 12, 8, 10, 0);

    @Test
    @DisplayName("Un puntaje negativo no es valido")
    void negativeScore() {
        assertThrows(IllegalArgumentException.class, () -> new ScoreEntry("Ana", -1, 0, 1, T));
    }

    @Test
    @DisplayName("Un nombre vacio se cambia por 'Jugador'")
    void blankName() {
        assertEquals("Jugador", new ScoreEntry("   ", 10, 0, 1, T).name());
        assertEquals("Jugador", new ScoreEntry(null, 10, 0, 1, T).name());
    }

    @Test
    @DisplayName("El nombre se limpia: sin saltos de linea y maximo 16 caracteres")
    void nameSanitized() {
        assertEquals("Ana Maria", new ScoreEntry(" Ana\nMaria ", 1, 0, 1, T).name());
        assertEquals(16, new ScoreEntry("x".repeat(40), 1, 0, 1, T).name().length());
    }
}
