package inicio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Administra los puntajes en memoria manteniendo el orden natural y consultas ordenadas.
 */
public final class TablaRanking {

    private static final Comparator<RegistroPuntuacion> SOLO_POR_PUNTOS_DESC =
            Comparator.comparingInt(RegistroPuntuacion::puntos).reversed();

    private final List<RegistroPuntuacion> registros = new ArrayList<>();

    /** Inserta un registro válido y reordena la colección interna según su orden natural. */
    public void registrar(RegistroPuntuacion nuevo) {
        if (nuevo == null) {
            throw new IllegalArgumentException("No es posible registrar una puntuación nula.");
        }
        registros.add(nuevo);
        Collections.sort(registros);
    }

    /** Devuelve una vista inmutable con los primeros {@code n} registros del ranking. */
    public List<RegistroPuntuacion> top(int n) {
        if (n <= 0 || registros.isEmpty()) {
            return List.of();
        }
        return registros.stream().limit(n).toList();
    }

    public int totalRegistros() {
        return registros.size();
    }

    /** Genera una lista inmutable ordenada bajo un criterio externo sin alterar el estado interno. */
    public List<RegistroPuntuacion> ordenadosPor(Comparator<RegistroPuntuacion> comparador) {
        return registros.stream().sorted(comparador).toList();
    }

    /**
     * Localiza mediante búsqueda binaria la posición de un puntaje exacto dentro de la
     * proyección ordenada descendentemente por puntos.
     */
    public int buscarPorPuntos(int puntosBuscados) {
        if (puntosBuscados < 0 || registros.isEmpty()) {
            return -1;
        }
        List<RegistroPuntuacion> vistaPuntos = ordenadosPor(SOLO_POR_PUNTOS_DESC);
        RegistroPuntuacion pivote = new RegistroPuntuacion("BUSQUEDA", puntosBuscados, 0);
        return Collections.binarySearch(vistaPuntos, pivote, SOLO_POR_PUNTOS_DESC);
    }
}
