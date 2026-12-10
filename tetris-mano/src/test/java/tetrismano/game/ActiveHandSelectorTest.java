package tetrismano.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tetrismano.input.Gesture;
import tetrismano.input.HandFixtures;
import tetrismano.input.Side;

class ActiveHandSelectorTest {
    private final FakeHands hands = new FakeHands();
    private final ActiveHandSelector sel = new ActiveHandSelector();

    @Test
    @DisplayName("En modo IZQUIERDA ignora la mano derecha")
    void fixedModeIgnoresOtherHand() {
        sel.setMode(PlayMode.LEFT);
        hands.set(HandFixtures.hand(Side.RIGHT, Gesture.NONE, 0.5, 0.5, 0));
        assertNull(sel.select(hands).hand());
        hands.set(HandFixtures.hand(Side.LEFT, Gesture.NONE, 0.5, 0.5, 0));
        assertEquals(Side.LEFT, sel.select(hands).hand().side());
    }

    @Test
    @DisplayName("En modo CUALQUIERA cambia a la otra mano si la actual desaparece")
    void anyModeSwitches() {
        sel.setMode(PlayMode.ANY);
        hands.set(HandFixtures.hand(Side.LEFT, Gesture.PINCH, 0.5, 0.5, 0));
        ActiveHandSelector.Selection s = sel.select(hands);
        assertEquals(Side.LEFT, s.hand().side());
        assertTrue(s.switched());
        assertFalse(sel.select(hands).switched());
    }

    @Test
    @DisplayName("En modo CUALQUIERA mantiene la ultima mano si ambas estan")
    void anyModeKeepsLastSide() {
        sel.setMode(PlayMode.ANY);
        hands.set(HandFixtures.hand(Side.RIGHT, Gesture.NONE, 0.5, 0.5, 0));
        hands.set(HandFixtures.hand(Side.LEFT, Gesture.NONE, 0.5, 0.5, 0));
        assertEquals(Side.RIGHT, sel.select(hands).hand().side());
    }
}
