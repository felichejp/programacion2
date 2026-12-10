package tetrismano.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class TetrominoTest {

    @Test
    @DisplayName("Existen exactamente las 7 piezas clasicas")
    void hasSevenPieces() {
        assertEquals(7, Tetromino.values().length);
    }

    @ParameterizedTest
    @EnumSource(Tetromino.class)
    @DisplayName("Cada pieza tiene 4 celdas")
    void eachPieceHasFourCells(Tetromino t) {
        assertEquals(4, t.cells().length);
    }

    @ParameterizedTest
    @EnumSource(Tetromino.class)
    @DisplayName("Las celdas estan normalizadas (minimo x = 0, minimo y = 0)")
    void cellsAreNormalized(Tetromino t) {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        for (int[] c : t.cells()) { minX = Math.min(minX, c[0]); minY = Math.min(minY, c[1]); }
        assertEquals(0, minX);
        assertEquals(0, minY);
    }

    @Test
    @DisplayName("El indice de color es unico y va de 1 a 7")
    void colorIndexIsUniqueAndPositive() {
        Set<Integer> seen = new HashSet<>();
        for (Tetromino t : Tetromino.values()) {
            assertTrue(t.colorIndex() >= 1 && t.colorIndex() <= 7);
            assertTrue(seen.add(t.colorIndex()));
        }
    }

    @Test
    @DisplayName("Solo el cuadrado (O) no rota")
    void onlyOIsNotRotatable() {
        for (Tetromino t : Tetromino.values()) assertEquals(t != Tetromino.O, t.rotates());
    }

    @Test
    @DisplayName("cells() devuelve una copia defensiva")
    void cellsIsDefensiveCopy() {
        int[][] c = Tetromino.T.cells();
        c[0][0] = 99;
        assertNotEquals(99, Tetromino.T.cells()[0][0]);
    }
}
