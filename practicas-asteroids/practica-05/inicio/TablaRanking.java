package inicio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Tabla de récords en memoria (Sesión 20: Collections.sort, Comparator y Collections.binarySearch).
 */
public final class TablaRanking {

    private final List<RegistroPuntuacion> registros = new ArrayList<>();

    /**
     * Paso 1: Agrega un nuevo registro y mantiene la lista interna ordenada por su orden natural.
     */
    public void registrar(RegistroPuntuacion nuevo) {
        if (nuevo == null) {
            throw new IllegalArgumentException("El registro no puede ser nulo.");
        }
        registros.add(nuevo);
        Collections.sort(registros);
    }

    /**
     * Devuelve los primeros n registros según el orden natural (sin mutar ni exponer la lista interna).
     */
    public List<RegistroPuntuacion> top(int n) {
        if (n <= 0 || registros.isEmpty()) {
            return List.of();
        }
        int limite = Math.min(n, registros.size());
        return List.copyOf(registros.subList(0, limite));
    }

    public int totalRegistros() {
        return registros.size();
    }

    /**
     * Paso 2 y 3: Devuelve una copia inmutable ordenada según el Comparator recibido,
     * sin alterar el orden natural de la lista interna.
     */
    public List<RegistroPuntuacion> ordenadosPor(Comparator<RegistroPuntuacion> comparador) {
        if (comparador == null) {
            throw new IllegalArgumentException("El comparador no puede ser nulo.");
        }
        List<RegistroPuntuacion> copia = new ArrayList<>(registros);
        copia.sort(comparador);
        return List.copyOf(copia);
    }

    /**
     * Paso 4: Busca con Collections.binarySearch el índice de un puntaje exacto dentro de la vista
     * ordenada descendentemente por puntos.
     */
    public int buscarPorPuntos(int puntosBuscados) {
        if (puntosBuscados < 0 || registros.isEmpty()) {
            return -1;
        }
        // La búsqueda binaria exige que la lista esté ordenada exactamente con el mismo comparador de búsqueda
        Comparator<RegistroPuntuacion> soloPuntos = (a, b) -> Integer.compare(b.puntos(), a.puntos());
        List<RegistroPuntuacion> ordenada = ordenadosPor(soloPuntos);
        RegistroPuntuacion clave = new RegistroPuntuacion("BUSQUEDA", puntosBuscados, 0);
        return Collections.binarySearch(ordenada, clave, soloPuntos);
    }
}
