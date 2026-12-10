package tetrismano.ui;

import gamelab.input.Input;
import gamelab.input.Key;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import tetrismano.game.Action;
import tetrismano.game.Controls;

/** Adaptador: traduce las {@link Action} del juego a teclas de GameLab. */
final class GameLabControls implements Controls {
    private static final Map<Action, Key[]> KEYS = new EnumMap<>(Action.class);

    static {
        KEYS.put(Action.LEFT, new Key[]{Key.LEFT});
        KEYS.put(Action.RIGHT, new Key[]{Key.RIGHT});
        KEYS.put(Action.ROTATE, new Key[]{Key.UP, Key.X});
        KEYS.put(Action.DOWN, new Key[]{Key.DOWN});
        KEYS.put(Action.DROP, new Key[]{Key.SPACE});
        KEYS.put(Action.HOLD, new Key[]{Key.C, Key.SHIFT});
        KEYS.put(Action.PAUSE, new Key[]{Key.P});
        KEYS.put(Action.CONFIRM, new Key[]{Key.ENTER});
        KEYS.put(Action.BACK, new Key[]{Key.ESCAPE});
        KEYS.put(Action.SAVE, new Key[]{Key.G});
        KEYS.put(Action.CONTINUE, new Key[]{Key.C});
        KEYS.put(Action.SCORES, new Key[]{Key.T});
        KEYS.put(Action.PICK_LEFT, new Key[]{Key.I});
        KEYS.put(Action.PICK_RIGHT, new Key[]{Key.D});
        KEYS.put(Action.PICK_ANY, new Key[]{Key.A});
    }

    private final Supplier<Input> input;

    GameLabControls(Supplier<Input> input) { this.input = input; }

    @Override public boolean pressed(Action a) {
        for (Key k : KEYS.get(a)) if (input.get().isKeyPressed(k)) return true;
        return false;
    }

    @Override public boolean down(Action a) {
        for (Key k : KEYS.get(a)) if (input.get().isKeyDown(k)) return true;
        return false;
    }
}
