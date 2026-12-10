package tetrismano.input;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GestureFilterTest {
    private final GestureFilter f = new GestureFilter();

    private Hand h(Gesture g, double x) { return HandFixtures.hand(Side.RIGHT, g, x, 0.5, 0); }

    @Test
    @DisplayName("Un gesto debe durar 3 frames para ser estable")
    void needsThreeFrames() {
        f.update(h(Gesture.PINCH, 0.5));
        f.update(h(Gesture.PINCH, 0.5));
        assertEquals(Gesture.NONE, f.stable());
        f.update(h(Gesture.PINCH, 0.5));
        assertEquals(Gesture.PINCH, f.stable());
    }

    @Test
    @DisplayName("El flanco 'pressed' solo dura un frame")
    void pressedIsEdge() {
        for (int i = 0; i < 3; i++) f.update(h(Gesture.FIST, 0.5));
        assertTrue(f.pressed(Gesture.FIST));
        assertFalse(f.pressed(Gesture.PINCH));
        f.update(h(Gesture.FIST, 0.5));
        assertFalse(f.pressed(Gesture.FIST));
    }

    @Test
    @DisplayName("Un parpadeo de 1 frame no cambia el gesto estable")
    void ignoresFlicker() {
        for (int i = 0; i < 3; i++) f.update(h(Gesture.NONE, 0.5));
        f.update(h(Gesture.PINCH, 0.5));
        f.update(h(Gesture.NONE, 0.5));
        f.update(h(Gesture.NONE, 0.5));
        assertEquals(Gesture.NONE, f.stable());
    }

    @Test
    @DisplayName("La posicion X se suaviza (60% anterior, 40% nueva)")
    void smoothsX() {
        f.update(h(Gesture.NONE, 0.5));
        assertEquals(0.5, f.smoothX(), 1e-9);
        f.update(h(Gesture.NONE, 1.0));
        assertEquals(0.7, f.smoothX(), 1e-9);
    }

    @Test
    @DisplayName("Sin mano se pierde la posicion")
    void noHandResetsPosition() {
        f.update(h(Gesture.NONE, 0.5));
        assertTrue(f.hasHand());
        f.update(null);
        assertFalse(f.hasHand());
    }

    @Test
    @DisplayName("reset() fija el gesto sin generar flanco")
    void resetSuppressesEdge() {
        f.reset(Gesture.PINCH);
        f.update(h(Gesture.PINCH, 0.5));
        assertEquals(Gesture.PINCH, f.stable());
        assertFalse(f.pressed(Gesture.PINCH));
    }
}
