package inicio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Hilo productor: cada cierto tiempo suelta un pez, basura o peligro por un borde del mar y lo
 * deja en el {@link BuzonMarino}. Usa bolsas barajadas para que aparezcan todas las especies
 * y todos los peligros de manera variada sin largas rachas repetidas.
 */
public final class GeneradorMarino implements Runnable {

    public static final long INTERVALO_POR_DEFECTO_MS = 1200L;
    /** Probabilidades acumuladas: 58% descubribles, 15% basura, 27% peligros. */
    public static final double PROB_PEZ = 0.58;
    public static final double PROB_BASURA = 0.73;
    public static final double Y_MIN_BASURA = 330.0;
    public static final double Y_MAX_BASURA = 535.0;

    private final BuzonMarino buzon;
    private final CargadorDeSprites sprites;
    private final long intervaloMs;
    private final Random azar;
    private final List<TipoPez> bolsaPeces = new ArrayList<>();
    private final List<TipoPeligro> bolsaPeligros = new ArrayList<>();
    private volatile boolean activo = true;

    public GeneradorMarino(BuzonMarino buzon, CargadorDeSprites sprites, long intervaloMs, Random azar) {
        if (buzon == null || sprites == null || azar == null) {
            throw new IllegalArgumentException("Buzón, sprites y generador aleatorio son obligatorios.");
        }
        if (intervaloMs <= 0) {
            throw new IllegalArgumentException("El intervalo debe ser positivo.");
        }
        this.buzon = buzon;
        this.sprites = sprites;
        this.intervaloMs = intervaloMs;
        this.azar = azar;
    }

    public void detener() {
        activo = false;
    }

    private synchronized TipoPez siguienteTipoPez() {
        if (bolsaPeces.isEmpty()) {
            Collections.addAll(bolsaPeces, TipoPez.values());
            Collections.shuffle(bolsaPeces, azar);
        }
        return bolsaPeces.remove(bolsaPeces.size() - 1);
    }

    private synchronized TipoPeligro siguienteTipoPeligro() {
        if (bolsaPeligros.isEmpty()) {
            Collections.addAll(bolsaPeligros, TipoPeligro.values());
            Collections.shuffle(bolsaPeligros, azar);
        }
        return bolsaPeligros.remove(bolsaPeligros.size() - 1);
    }

    /** Crea un pez/hallazgo variado justo en el borde de entrada. */
    public Pez crearPez() {
        boolean haciaDerecha = azar.nextBoolean();
        TipoPez tipo = siguienteTipoPez();
        double x = bordeX(tipo.radio(), haciaDerecha);
        double y = tipo.calcularProfundidad(azar.nextDouble());
        return new Pez(tipo, x, y, haciaDerecha, sprites.pez(tipo));
    }

    /** Crea un elemento aleatorio justo fuera de la pantalla, nadando hacia adentro. */
    public ElementoMarino crearElemento() {
        boolean haciaDerecha = azar.nextBoolean();
        double suerte = azar.nextDouble();
        if (suerte < PROB_PEZ) {
            return crearPez();
        }
        if (suerte < PROB_BASURA) {
            Basura.Tipo tipo = Basura.Tipo.values()[azar.nextInt(Basura.Tipo.values().length)];
            double x = bordeX(tipo.radio(), haciaDerecha);
            double y = Y_MIN_BASURA + azar.nextDouble() * (Y_MAX_BASURA - Y_MIN_BASURA);
            return new Basura(tipo, x, y, haciaDerecha, sprites.basura(tipo));
        }
        TipoPeligro tipo = siguienteTipoPeligro();
        double x = bordeX(tipo.radio(), haciaDerecha);
        double y = tipo.calcularProfundidad(azar.nextDouble());
        return new Peligro(tipo, x, y, haciaDerecha, sprites.peligro(tipo));
    }

    private static double bordeX(double radio, boolean haciaDerecha) {
        double margen = radio * 1.25;
        return haciaDerecha ? -margen : EntidadMovil.ANCHO + margen;
    }

    @Override
    public void run() {
        while (activo) {
            try {
                Thread.sleep(intervaloMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            if (!activo) {
                break;
            }
            buzon.depositar(crearElemento());
        }
    }
}
