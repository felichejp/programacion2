package tetrismano.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ScoringTest {

    @ParameterizedTest(name = "{0} lineas en nivel 1 = {1} puntos")
    @CsvSource({"0,0", "1,100", "2,300", "3,500", "4,800"})
    @DisplayName("Puntos por lineas en nivel 1")
    void pointsAtLevelOne(int lines, int points) {
        assertEquals(points, Scoring.pointsForLines(lines, 1));
    }

    @Test
    @DisplayName("Los puntos se multiplican por el nivel")
    void pointsScaleWithLevel() {
        assertEquals(2400, Scoring.pointsForLines(4, 3));
    }

    @Test
    @DisplayName("Mas de 4 lineas o negativas no es valido")
    void invalidLineCount() {
        assertThrows(IllegalArgumentException.class, () -> Scoring.pointsForLines(5, 1));
        assertThrows(IllegalArgumentException.class, () -> Scoring.pointsForLines(-1, 1));
    }

    @ParameterizedTest(name = "{0} lineas = nivel {1}")
    @CsvSource({"0,1", "9,1", "10,2", "25,3", "100,11"})
    @DisplayName("El nivel sube cada 10 lineas")
    void levelFromLines(int lines, int level) {
        assertEquals(level, Scoring.levelForLines(lines));
    }

    @Test
    @DisplayName("La gravedad se acelera con el nivel y tiene un minimo")
    void gravityFrames() {
        assertEquals(48, Scoring.gravityFrames(1));
        assertEquals(43, Scoring.gravityFrames(2));
        assertEquals(3, Scoring.gravityFrames(50));
    }

    @Test
    @DisplayName("Etiquetas para lineas multiples")
    void clearLabels() {
        assertEquals("", Scoring.clearLabel(1));
        assertEquals("¡DOBLE!", Scoring.clearLabel(2));
        assertEquals("¡TRIPLE!", Scoring.clearLabel(3));
        assertEquals("¡TETRIS!", Scoring.clearLabel(4));
    }
}
