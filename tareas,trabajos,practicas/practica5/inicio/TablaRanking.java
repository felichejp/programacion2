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
        // Mantiene el orden natural definido en RegistroPuntuacion.compareTo
        Collections.sort(registros);
    }

    public List<RegistroPuntuacion> top(int limite) {
        int fin = Math.max(0, Math.min(limite, registros.size()));
        return List.copyOf(registros.subList(0, fin));
    }

    public List<RegistroPuntuacion> ordenadosPor(Comparator<RegistroPuntuacion> comparador) {
        if (comparador == null) {
            return List.copyOf(registros);
        }
        // Trabaja sobre una copia para no mutar el orden natural de la lista interna
        List<RegistroPuntuacion> copia = new ArrayList<>(registros);
        copia.sort(comparador);
        return List.copyOf(copia);
    }

    public int buscarPorPuntos(int puntosBuscados) {
        Comparator<RegistroPuntuacion> porPuntosDesc =
                (a, b) -> Integer.compare(b.puntos(), a.puntos());
        List<RegistroPuntuacion> ordenadaPorPuntos = ordenadosPor(porPuntosDesc);
        RegistroPuntuacion clave = new RegistroPuntuacion("BUSQUEDA", puntosBuscados, 0);
        return Collections.binarySearch(ordenadaPorPuntos, clave, porPuntosDesc);
    }
}