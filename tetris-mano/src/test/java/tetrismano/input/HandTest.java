package tetrismano.input;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HandTest {

    @Test
    @DisplayName("La palma es el promedio de la muneca y los 4 nudillos")
    void palmIsAverage() {
        double[] pts = new double[42];
        int[] palm = {0, 5, 9, 13, 17};
        double[] xs = {0.1, 0.2, 0.3, 0.4, 0.5};
        for (int k = 0; k < palm.length; k++) { pts[2 * palm[k]] = xs[k]; pts[2 * palm[k] + 1] = 1 - xs[k]; }
        Hand h = new Hand(Side.LEFT, Gesture.NONE, pts, 0);
        assertEquals(0.3, h.palmX(), 1e-9);
        assertEquals(0.7, h.palmY(), 1e-9);
    }

    @Test
    @DisplayName("Una mano necesita 42 coordenadas")
    void requiresFortyTwoValues() {
        assertThrows(IllegalArgumentException.class, () -> new Hand(Side.LEFT, Gesture.NONE, new double[10], 0));
    }

    @Test
    @DisplayName("La mano copia sus puntos (inmutable)")
    void copiesPoints() {
        double[] pts = new double[42];
        Hand h = new Hand(Side.RIGHT, Gesture.NONE, pts, 0);
        pts[0] = 0.9;
        assertEquals(0.0, h.x(0));
    }

    @ParameterizedTest(name = "codigo {0} = {1}")
    @CsvSource({"0,NONE", "1,PINCH", "2,FIST", "7,NONE", "-1,NONE"})
    @DisplayName("Gesture.fromCode traduce el codigo del rastreador")
    void gestureFromCode(int code, Gesture expected) {
        assertEquals(expected, Gesture.fromCode(code));
    }

    @Test
    @DisplayName("Side.other() y Side.fromCode()")
    void sideHelpers() {
        assertEquals(Side.RIGHT, Side.LEFT.other());
        assertEquals(Side.LEFT, Side.fromCode("L"));
        assertEquals(Side.RIGHT, Side.fromCode("R"));
        assertNull(Side.fromCode("?"));
    }
}
