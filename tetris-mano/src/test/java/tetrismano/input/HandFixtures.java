package tetrismano.input;

import java.util.Arrays;

/** Utilidades de prueba para fabricar manos sinteticas. */
public final class HandFixtures {
    private HandFixtures() { }

    /** Mano con los 21 puntos en (x, y): la palma queda exactamente en (x, y). */
    public static Hand hand(Side side, Gesture g, double x, double y, long time) {
        double[] pts = new double[Hand.POINTS * 2];
        for (int i = 0; i < Hand.POINTS; i++) { pts[2 * i] = x; pts[2 * i + 1] = y; }
        return new Hand(side, g, pts, time);
    }

    /** Texto de un bloque de paquete UDP con todos los puntos en (x, y). */
    public static String block(String side, int gesture, double x, double y) {
        StringBuilder sb = new StringBuilder(side).append(' ').append(gesture);
        double[] p = new double[Hand.POINTS * 2];
        Arrays.fill(p, 0);
        for (int i = 0; i < Hand.POINTS; i++) sb.append(' ').append(x).append(' ').append(y);
        return sb.toString();
    }
}
