package tetrismano.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PieceBagTest {

    @Test
    @DisplayName("Las primeras 7 piezas contienen cada tipo exactamente una vez")
    void firstSevenContainAll() {
        PieceBag bag = new PieceBag(new Random(42));
        Set<Tetromino> seen = EnumSet.noneOf(Tetromino.class);
        for (int i = 0; i < 7; i++) assertTrue(seen.add(bag.next()));
        assertEquals(7, seen.size());
    }

    @Test
    @DisplayName("Las piezas 8 a 14 forman otra bolsa completa")
    void secondBagIsComplete() {
        PieceBag bag = new PieceBag(new Random(7));
        for (int i = 0; i < 7; i++) bag.next();
        Set<Tetromino> seen = EnumSet.noneOf(Tetromino.class);
        for (int i = 0; i < 7; i++) seen.add(bag.next());
        assertEquals(7, seen.size());
    }

    @Test
    @DisplayName("peek() no consume y next() devuelve lo mismo")
    void peekDoesNotConsume() {
        PieceBag bag = new PieceBag(new Random(1));
        Tetromino first = bag.peek(0);
        Tetromino second = bag.peek(1);
        assertEquals(first, bag.next());
        assertEquals(second, bag.next());
    }

    @Test
    @DisplayName("Con la misma semilla la secuencia es identica")
    void deterministicWithSeed() {
        PieceBag a = new PieceBag(new Random(123)), b = new PieceBag(new Random(123));
        for (int i = 0; i < 21; i++) assertEquals(a.next(), b.next());
    }

    @Test
    @DisplayName("Una bolsa fija repite la secuencia indicada")
    void fixedBagCycles() {
        PieceBag bag = PieceBag.fixed(Tetromino.I, Tetromino.O);
        List<Tetromino> got = new ArrayList<>();
        for (int i = 0; i < 5; i++) got.add(bag.next());
        assertEquals(List.of(Tetromino.I, Tetromino.O, Tetromino.I, Tetromino.O, Tetromino.I), got);
    }

    @Test
    @DisplayName("peek() puede mirar mas alla de la bolsa actual")
    void peekAcrossBagBoundary() {
        PieceBag bag = PieceBag.fixed(Tetromino.S, Tetromino.Z);
        assertEquals(Tetromino.Z, bag.peek(3));
    }

    @Test
    @DisplayName("Una bolsa fija vacia no es valida")
    void fixedBagNeedsPieces() {
        assertThrows(IllegalArgumentException.class, PieceBag::fixed);
    }
}
