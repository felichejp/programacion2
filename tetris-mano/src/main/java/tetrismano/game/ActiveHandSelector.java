package tetrismano.game;

import tetrismano.input.Hand;
import tetrismano.input.HandSource;
import tetrismano.input.Side;

/**
 * Decide que mano controla el juego segun el {@link PlayMode}.
 * En modo {@link PlayMode#ANY} se queda con la ultima mano usada y cambia a la otra solo si la pierde.
 */
public final class ActiveHandSelector {
    /** Resultado: la mano activa (o {@code null}) y si acaba de cambiar de lado. */
    public record Selection(Hand hand, boolean switched) { }

    private PlayMode mode = PlayMode.RIGHT;
    private Side lastSide = Side.RIGHT;

    public void setMode(PlayMode mode) {
        this.mode = mode;
        if (mode.side() != null) lastSide = mode.side();
    }

    public PlayMode mode() { return mode; }

    public Selection select(HandSource src) {
        if (mode.side() != null) return new Selection(src.hand(mode.side()), false);
        Hand h = src.hand(lastSide);
        if (h != null) return new Selection(h, false);
        Hand other = src.hand(lastSide.other());
        if (other == null) return new Selection(null, false);
        lastSide = other.side();
        return new Selection(other, true);
    }
}
