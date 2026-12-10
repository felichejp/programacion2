package tetrismano.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HighScoreTableTest {
    private static ScoreEntry e(String n, int s, int minute) {
        return new ScoreEntry(n, s, 0, 1, LocalDateTime.of(2026, 1, 1, 0, minute));
    }

    @Test
    @DisplayName("Una tabla vacia tiene mejor puntaje 0")
    void emptyBestIsZero() {
        assertEquals(0, new HighScoreTable(List.of()).best());
    }

    @Test
    @DisplayName("Las entradas quedan ordenadas de mayor a menor")
    void sortedDescending() {
        HighScoreTable t = new HighScoreTable(List.of(e("a", 10, 0), e("b", 50, 1), e("c", 30, 2)));
        assertEquals(List.of(50, 30, 10), t.entries().stream().map(ScoreEntry::score).toList());
        assertEquals(50, t.best());
    }

    @Test
    @DisplayName("add() devuelve el puesto (1 = primero)")
    void addReturnsRank() {
        HighScoreTable t = new HighScoreTable(List.of(e("a", 100, 0), e("b", 50, 1)));
        assertEquals(2, t.add(e("c", 70, 2)));
        assertEquals(1, t.add(e("d", 500, 3)));
    }

    @Test
    @DisplayName("Solo se guardan los 10 mejores")
    void keepsTopTen() {
        HighScoreTable t = new HighScoreTable(List.of());
        for (int i = 1; i <= 10; i++) t.add(e("p" + i, i * 10, i));
        assertEquals(-1, t.add(e("bajo", 5, 30)));
        assertEquals(10, t.entries().size());
        assertEquals(10, t.add(e("justo", 15, 31)));
        assertEquals(15, t.entries().get(9).score());
    }

    @Test
    @DisplayName("En empate gana quien lo consiguio primero")
    void tiesKeepOlderFirst() {
        HighScoreTable t = new HighScoreTable(List.of(e("viejo", 100, 0)));
        assertEquals(2, t.add(e("nuevo", 100, 5)));
        assertEquals("viejo", t.entries().get(0).name());
    }

    @Test
    @DisplayName("qualifies() indica si un puntaje entraria en la tabla")
    void qualifies() {
        HighScoreTable t = new HighScoreTable(List.of());
        assertFalse(t.qualifies(0));
        assertTrue(t.qualifies(1));
        for (int i = 1; i <= 10; i++) t.add(e("p", 100, i));
        assertFalse(t.qualifies(100));
        assertTrue(t.qualifies(101));
    }
}
