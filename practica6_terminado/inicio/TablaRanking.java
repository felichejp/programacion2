package practica6_terminado.inicio;

import java.util.ArrayList;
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
        registros.sort(Comparator.naturalOrder());
    }

    public List<RegistroPuntuacion> top(int limite) {
        int fin = Math.max(0, Math.min(limite, registros.size()));
        return List.copyOf(registros.subList(0, fin));
    }

    public List<RegistroPuntuacion> ordenadosPor(Comparator<RegistroPuntuacion> comparador) {
        if (comparador == null) {
            throw new IllegalArgumentException("El comparador no puede ser nulo.");
        }
        List<RegistroPuntuacion> ordenados = new ArrayList<>(registros);
        ordenados.sort(comparador);
        return List.copyOf(ordenados);
    }

    public int buscarPorPuntos(int puntosBuscados) {
        for (int i = 0; i < registros.size(); i++) {
            if (registros.get(i).puntos() == puntosBuscados) {
                return i;
            }
        }
        return -1;
    }
}
