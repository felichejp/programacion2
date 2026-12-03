package inicio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Tabla de récords (Ranking) que mantiene los registros ordenados (Sesión 20).
 */
public final class TablaRanking {

    private final List<RegistroPuntuacion> registros = new ArrayList<>();

    public void registrar(RegistroPuntuacion nuevo) {
        if (nuevo == null) {
            throw new IllegalArgumentException("El registro no puede ser nulo.");
        }
        registros.add(nuevo);
        Collections.sort(registros);
    }

    public List<RegistroPuntuacion> top(int limite) {
        int fin = Math.max(0, Math.min(limite, registros.size()));
        return List.copyOf(registros.subList(0, fin));
    }

    public List<RegistroPuntuacion> ordenadosPor(Comparator<RegistroPuntuacion> comparador) {
        if (comparador == null) {
            throw new IllegalArgumentException("El comparador no puede ser nulo.");
        }
        List<RegistroPuntuacion> copia = new ArrayList<>(registros);
        copia.sort(comparador);
        return List.copyOf(copia);
    }

    public int buscarPorPuntos(int puntosBuscados) {
        int izq = 0;
        int der = registros.size() - 1;
        while (izq <= der) {
            int mid = (izq + der) >>> 1;
            int midPuntos = registros.get(mid).puntos();
            if (midPuntos == puntosBuscados) {
                return mid;
            } else if (midPuntos > puntosBuscados) {
                izq = mid + 1;
            } else {
                der = mid - 1;
            }
        }
        return -(izq + 1);
    }
}