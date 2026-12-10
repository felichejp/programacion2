package tetrismano.input;

/**
 * Limpia la senal de la mano activa:
 * <ul>
 *   <li><b>Antirrebote</b>: un gesto debe repetirse {@value #STABLE_FRAMES} frames seguidos para aceptarse.</li>
 *   <li><b>Flanco</b>: {@link #pressed(Gesture)} es {@code true} solo en el frame en que el gesto empieza,
 *       asi una pinza mantenida rota una sola vez.</li>
 *   <li><b>Suavizado</b> exponencial de la posicion X de la palma.</li>
 * </ul>
 */
public final class GestureFilter {
    public static final int STABLE_FRAMES = 3;
    /** Peso de la muestra nueva en el suavizado (0..1). */
    public static final double ALPHA = 0.4;

    private double smoothX = -1;
    private Gesture candidate = Gesture.NONE, stable = Gesture.NONE, previous = Gesture.NONE;
    private Gesture edge = Gesture.NONE;
    private int candidateFrames;

    /** Procesa la mano de este frame ({@code null} si no se ve). Llamar una vez por frame. */
    public void update(Hand h) {
        Gesture raw;
        if (h == null) {
            raw = Gesture.NONE;
            smoothX = -1;
        } else {
            raw = h.gesture();
            double x = h.palmX();
            smoothX = smoothX < 0 ? x : smoothX * (1 - ALPHA) + x * ALPHA;
        }
        if (raw == candidate) candidateFrames++;
        else { candidate = raw; candidateFrames = 1; }
        if (candidateFrames >= STABLE_FRAMES) stable = candidate;
        edge = stable != previous ? stable : Gesture.NONE;
        previous = stable;
    }

    /** Fija el gesto actual sin producir flanco (al cambiar de mano activa). */
    public void reset(Gesture g) {
        candidate = stable = previous = g;
        candidateFrames = STABLE_FRAMES;
        edge = Gesture.NONE;
        smoothX = -1;
    }

    /** @return {@code true} solo en el frame en que {@code g} se vuelve estable. */
    public boolean pressed(Gesture g) { return g != Gesture.NONE && edge == g; }

    public Gesture stable() { return stable; }

    /** @return X suavizada de la palma (0..1), o -1 si no hay mano. */
    public double smoothX() { return smoothX; }

    public boolean hasHand() { return smoothX >= 0; }
}
