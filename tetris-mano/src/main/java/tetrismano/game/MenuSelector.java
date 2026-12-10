package tetrismano.game;

import java.util.Optional;

/**
 * Seleccion de mano en el menu, con teclado (flechas / I D A) o con la mano:
 * mantener una pinza {@value #HOLD_FRAMES} frames (~0,5 s) elige; con las dos manos = cualquiera.
 */
public final class MenuSelector {
    public static final int HOLD_FRAMES = 30;
    private static final PlayMode[] OPTIONS = PlayMode.values();

    private int index = PlayMode.RIGHT.ordinal();
    private int holdFrames;

    public void left() { index = (index + OPTIONS.length - 1) % OPTIONS.length; }

    public void right() { index = (index + 1) % OPTIONS.length; }

    public void select(int i) {
        if (i < 0 || i >= OPTIONS.length) throw new IllegalArgumentException("opcion " + i);
        index = i;
    }

    public PlayMode selected() { return OPTIONS[index]; }

    public int index() { return index; }

    /**
     * Procesa las pinzas de este frame.
     * @return el modo elegido cuando la pinza se ha mantenido el tiempo suficiente
     */
    public Optional<PlayMode> updatePinch(boolean leftPinch, boolean rightPinch) {
        if (!leftPinch && !rightPinch) {
            holdFrames = 0;
            return Optional.empty();
        }
        index = (leftPinch && rightPinch ? PlayMode.ANY : leftPinch ? PlayMode.LEFT : PlayMode.RIGHT).ordinal();
        if (++holdFrames >= HOLD_FRAMES) {
            holdFrames = 0;
            return Optional.of(selected());
        }
        return Optional.empty();
    }

    /** @return progreso de la pinza mantenida, de 0 a 1 (para la barra de carga). */
    public double progress() { return Math.min(1, holdFrames / (double) HOLD_FRAMES); }

    public void resetHold() { holdFrames = 0; }
}
