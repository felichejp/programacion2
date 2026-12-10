package tetrismano.input;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HandMappingTest {

    @ParameterizedTest(name = "x={0} -> {1}")
    @CsvSource({"0.0,0.0", "0.2,0.0", "0.5,0.5", "0.8,1.0", "1.0,1.0"})
    @DisplayName("La zona util de la camara se convierte en 0..1")
    void ratioClamps(double x, double expected) {
        assertEquals(expected, HandMapping.ratio(x), 1e-9);
    }

    @Test
    @DisplayName("El ratio se convierte en columna segun el ancho de la pieza")
    void targetColumn() {
        assertEquals(0, HandMapping.targetColumn(0, 10, 2));
        assertEquals(8, HandMapping.targetColumn(1, 10, 2));
        assertEquals(4, HandMapping.targetColumn(0.5, 10, 3));
    }

    @Test
    @DisplayName("Caida rapida solo con la mano abierta y abajo")
    void softDropZone() {
        assertTrue(HandMapping.isSoftDrop(HandFixtures.hand(Side.LEFT, Gesture.NONE, 0.5, 0.9, 0), Gesture.NONE));
        assertFalse(HandMapping.isSoftDrop(HandFixtures.hand(Side.LEFT, Gesture.NONE, 0.5, 0.5, 0), Gesture.NONE));
        assertFalse(HandMapping.isSoftDrop(HandFixtures.hand(Side.LEFT, Gesture.FIST, 0.5, 0.9, 0), Gesture.FIST));
        assertFalse(HandMapping.isSoftDrop(null, Gesture.NONE));
    }
}
