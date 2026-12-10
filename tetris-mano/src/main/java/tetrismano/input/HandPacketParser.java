package tetrismano.input;

/**
 * Traduce el texto que envia {@code tracker/hand_tracker.py} por UDP.
 *
 * <p>Formato: un bloque por mano separado por {@code ;}
 * <pre>L g x0 y0 x1 y1 ... x20 y20;R g x0 y0 ...</pre>
 * donde {@code g} es el codigo de {@link Gesture}. Un paquete vacio significa "sin manos".
 * Los bloques mal formados se ignoran.
 */
public final class HandPacketParser {
    private HandPacketParser() { }

    public static HandFrame parse(String msg, long time) {
        if (msg == null || msg.isBlank()) return HandFrame.EMPTY;
        Hand left = null, right = null;
        for (String block : msg.split(";")) {
            Hand h = parseBlock(block, time);
            if (h == null) continue;
            if (h.side() == Side.LEFT) left = h; else right = h;
        }
        return new HandFrame(left, right);
    }

    private static Hand parseBlock(String block, long time) {
        String[] f = block.trim().split("\\s+");
        if (f.length != 2 + Hand.POINTS * 2) return null;
        Side side = Side.fromCode(f[0]);
        if (side == null) return null;
        try {
            double[] pts = new double[Hand.POINTS * 2];
            for (int i = 0; i < pts.length; i++) pts[i] = Double.parseDouble(f[2 + i]);
            return new Hand(side, Gesture.fromCode(Integer.parseInt(f[1])), pts, time);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
