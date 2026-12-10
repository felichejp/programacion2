package tetrismano.game;

import java.util.EnumMap;
import java.util.Map;
import tetrismano.input.Hand;
import tetrismano.input.HandSource;
import tetrismano.input.Side;

/** Fuente de manos controlada por la prueba. */
final class FakeHands implements HandSource {
    final Map<Side, Hand> hands = new EnumMap<>(Side.class);
    boolean seen, alive;

    void set(Hand h) { hands.put(h.side(), h); seen = alive = true; }
    void clear() { hands.clear(); }

    @Override public Hand hand(Side side) { return hands.get(side); }
    @Override public boolean trackerAlive() { return alive; }
    @Override public boolean trackerSeen() { return seen; }
    @Override public String error() { return null; }
}
