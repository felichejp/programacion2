package tetrismano.input;

import java.util.Arrays;
import java.util.Objects;

/**
 * Una mano detectada por MediaPipe: 21 puntos normalizados (0..1) y su gesto.
 * Inmutable: cada paquete UDP crea manos nuevas.
 *
 * @param side    lado de la mano
 * @param gesture gesto reconocido
 * @param pts     42 valores: x0, y0, x1, y1, ... x20, y20
 * @param time    instante de recepcion (ms)
 */
public record Hand(Side side, Gesture gesture, double[] pts, long time) {
    /** Puntos (landmarks) por mano en MediaPipe. */
    public static final int POINTS = 21;
    /** Muneca y los 4 nudillos (MCP): definen el centro de la palma. */
    private static final int[] PALM = {0, 5, 9, 13, 17};

    public Hand {
        Objects.requireNonNull(side, "side");
        Objects.requireNonNull(gesture, "gesture");
        if (pts == null || pts.length != POINTS * 2)
            throw new IllegalArgumentException("Se esperaban " + POINTS * 2 + " coordenadas");
        pts = pts.clone();
    }

    @Override public double[] pts() { return pts.clone(); }

    public double x(int i) { return pts[2 * i]; }

    public double y(int i) { return pts[2 * i + 1]; }

    /** Centro de la palma (promedio de muneca y nudillos), mas estable que un solo punto. */
    public double palmX() { double s = 0; for (int i : PALM) s += x(i); return s / PALM.length; }

    public double palmY() { double s = 0; for (int i : PALM) s += y(i); return s / PALM.length; }

    @Override public boolean equals(Object o) {
        return o instanceof Hand h && side == h.side && gesture == h.gesture && time == h.time
                && Arrays.equals(pts, h.pts);
    }

    @Override public int hashCode() { return Objects.hash(side, gesture, time, Arrays.hashCode(pts)); }

    @Override public String toString() {
        return "Hand[" + side + ", " + gesture + ", palm=(" + palmX() + "," + palmY() + ")]";
    }
}
