package tetrismano.input;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HandPacketParserTest {

    @Test
    @DisplayName("Un paquete vacio no contiene manos")
    void emptyPacket() {
        HandFrame f = HandPacketParser.parse("", 10);
        assertTrue(f.isEmpty());
        assertNull(f.left());
        assertNull(f.right());
    }

    @Test
    @DisplayName("Lee una mano derecha con su gesto y sus puntos")
    void parsesRightHand() {
        HandFrame f = HandPacketParser.parse(HandFixtures.block("R", 1, 0.25, 0.75), 99);
        Hand r = f.right();
        assertNotNull(r);
        assertNull(f.left());
        assertEquals(Side.RIGHT, r.side());
        assertEquals(Gesture.PINCH, r.gesture());
        assertEquals(0.25, r.x(8), 1e-9);
        assertEquals(0.75, r.y(20), 1e-9);
        assertEquals(99, r.time());
    }

    @Test
    @DisplayName("Lee dos manos separadas por ';'")
    void parsesTwoHands() {
        String msg = HandFixtures.block("L", 2, 0.1, 0.1) + ";" + HandFixtures.block("R", 0, 0.9, 0.9);
        HandFrame f = HandPacketParser.parse(msg, 0);
        assertEquals(Gesture.FIST, f.left().gesture());
        assertEquals(Gesture.NONE, f.right().gesture());
        assertSame(f.left(), f.hand(Side.LEFT));
    }

    @Test
    @DisplayName("Ignora bloques con un numero de campos incorrecto")
    void ignoresMalformedBlock() {
        String msg = "R 1 0.5 0.5;" + HandFixtures.block("L", 0, 0.3, 0.3);
        HandFrame f = HandPacketParser.parse(msg, 0);
        assertNull(f.right());
        assertNotNull(f.left());
    }

    @Test
    @DisplayName("Ignora bloques con numeros no validos")
    void ignoresNonNumeric() {
        String bad = HandFixtures.block("R", 0, 0.5, 0.5).replaceFirst("0\\.5", "abc");
        assertTrue(HandPacketParser.parse(bad, 0).isEmpty());
    }

    @Test
    @DisplayName("Ignora un lado desconocido")
    void ignoresUnknownSide() {
        assertTrue(HandPacketParser.parse(HandFixtures.block("X", 0, 0.5, 0.5), 0).isEmpty());
    }

    @Test
    @DisplayName("Tolera espacios extra")
    void toleratesExtraWhitespace() {
        String msg = "  " + HandFixtures.block("L", 0, 0.5, 0.5).replace(" ", "  ") + "  ";
        assertNotNull(HandPacketParser.parse(msg, 0).left());
    }

    @Test
    @DisplayName("null se trata como paquete vacio")
    void nullIsEmpty() {
        assertTrue(HandPacketParser.parse(null, 0).isEmpty());
    }
}
