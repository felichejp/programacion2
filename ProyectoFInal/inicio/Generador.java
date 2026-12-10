package inicio;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Function;

/**
 * Cada "intervalo" frames crea entre min y max objetos usando la fabrica.
 * Cuenta frames en lugar de usar hilos, asi todo corre en el ciclo del juego.
 */
public final class Generador<T> {
    private final double intervalo;
    private final int min;
    private final int max;
    private final Function<Random, T> fabrica;
    private final Random random;
    private double restante;

    public Generador(double intervalo, double primeraEspera, int min, int max,
                     Function<Random, T> fabrica, Random random) {
        if (intervalo <= 0 || min < 0 || max < min) {
            throw new IllegalArgumentException("Generador mal configurado: intervalo=" + intervalo
                    + " min=" + min + " max=" + max);
        }
        this.intervalo = intervalo;
        this.restante = primeraEspera;
        this.min = min;
        this.max = max;
        this.fabrica = fabrica;
        this.random = random;
    }

    /** Avanza un frame; devuelve los objetos nuevos o una lista vacia si aun no toca. */
    public List<T> update() {
        restante--;
        if (restante > 0) {
            return List.of();
        }
        restante = intervalo;

        int cantidad = random.nextInt(min, max + 1);
        List<T> nuevos = new ArrayList<>(cantidad);
        for (int i = 0; i < cantidad; i++) {
            nuevos.add(fabrica.apply(random));
        }
        return nuevos;
    }

    public double getRestante() {
        return restante;
    }
}
