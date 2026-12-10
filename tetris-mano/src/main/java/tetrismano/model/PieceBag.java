package tetrismano.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/**
 * Generador de piezas con el sistema de "bolsa de 7": cada 7 piezas salen
 * las 7 distintas en orden aleatorio, asi nunca hay rachas injustas.
 * Permite mirar las siguientes piezas sin consumirlas ({@link #peek(int)}).
 */
public final class PieceBag {
    private final Supplier<List<Tetromino>> refill;
    private final List<Tetromino> queue = new ArrayList<>();

    /** Bolsa aleatoria; pasa un {@link Random} con semilla para obtener secuencias reproducibles. */
    public PieceBag(Random random) {
        this(() -> {
            List<Tetromino> b = new ArrayList<>(Arrays.asList(Tetromino.values()));
            Collections.shuffle(b, random);
            return b;
        });
    }

    private PieceBag(Supplier<List<Tetromino>> refill) { this.refill = refill; }

    /** Bolsa que repite siempre la misma secuencia (util en pruebas y tutoriales). */
    public static PieceBag fixed(Tetromino... sequence) {
        if (sequence.length == 0) throw new IllegalArgumentException("La secuencia no puede estar vacia");
        List<Tetromino> seq = List.of(sequence);
        return new PieceBag(() -> seq);
    }

    /** @return la pieza en la posicion {@code index} de la cola, sin sacarla. */
    public Tetromino peek(int index) {
        while (queue.size() <= index) queue.addAll(refill.get());
        return queue.get(index);
    }

    /** Saca y devuelve la siguiente pieza. */
    public Tetromino next() {
        Tetromino t = peek(0);
        queue.remove(0);
        return t;
    }

    /** @return copia de las piezas que ya estan en la cola (para guardar la partida). */
    public List<Tetromino> snapshot() { return List.copyOf(queue); }

    /** Sustituye la cola por las piezas indicadas; despues sigue rellenando normalmente. */
    public void restore(List<Tetromino> pieces) {
        queue.clear();
        queue.addAll(pieces);
    }

    /** Vacia la cola: la proxima pieza saldra de una bolsa nueva. */
    public void reset() { queue.clear(); }
}
