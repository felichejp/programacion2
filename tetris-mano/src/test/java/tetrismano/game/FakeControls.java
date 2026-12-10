package tetrismano.game;

import java.util.EnumSet;
import java.util.Set;

/** Teclado falso: 'pressed' dura un solo frame, 'down' hasta que se suelta. */
final class FakeControls implements Controls {
    private final Set<Action> pressed = EnumSet.noneOf(Action.class);
    private final Set<Action> down = EnumSet.noneOf(Action.class);

    FakeControls press(Action a) { pressed.add(a); return this; }
    FakeControls hold(Action a) { down.add(a); return this; }
    FakeControls release(Action a) { down.remove(a); return this; }
    void endFrame() { pressed.clear(); }

    @Override public boolean pressed(Action a) { return pressed.contains(a); }
    @Override public boolean down(Action a) { return down.contains(a); }
}
