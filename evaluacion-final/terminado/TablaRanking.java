package terminado;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Tabla de récords en memoria (Sesión 20: Collections.sort, Comparator y Collections.binarySearch).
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

    public List<RegistroPuntuacion> ordenadosPor(Comparator<RegistroPuntuacion> comparador) {
        List<RegistroPuntuacion> copia = new ArrayList<>(registros);
        copia.sort(comparador);
        return List.copyOf(copia);
    }

    public int buscarPorPuntos(int puntosBuscados) {
        if (puntosBuscados < 0 || registros.isEmpty()) {
            return -1;
        }
        Comparator<RegistroPuntuacion> soloPuntos = (a, b) -> Integer.compare(b.puntos(), a.puntos());
        List<RegistroPuntuacion> ordenada = ordenadosPor(soloPuntos);
        RegistroPuntuacion clave = new RegistroPuntuacion("BUSQUEDA", puntosBuscados, 0);
        return Collections.binarySearch(ordenada, clave, soloPuntos);
    }

    /**
     * Devuelve los primeros 'limite' registros según 'comparador'
     * sin alterar la lista interna (y lista vacía si limite <= 0).
     */
    public List<RegistroPuntuacion> topOrdenadoPor(
            Comparator<RegistroPuntuacion> comparador, int limite) {
        if (comparador == null) {
            throw new IllegalArgumentException("El comparador no puede ser nulo.");
        }
        if (limite <= 0 || registros.isEmpty()) {
            return List.of();
        }
        List<RegistroPuntuacion> ordenados = ordenadosPor(comparador);
        int tope = Math.min(limite, ordenados.size());
        return List.copyOf(ordenados.subList(0, tope));
    }

    /**
     * Ordena una copia por callsign ascendente (normalizado a mayúsculas)
     * y utiliza Collections.binarySearch con un Comparator consistente para localizar el registro.
     */
    public int buscarPorCallsign(String callsignBuscado) {
        if (callsignBuscado == null || callsignBuscado.isBlank() || registros.isEmpty()) {
            return -1;
        }
        String normalizado = callsignBuscado.trim().toUpperCase(Locale.ROOT);
        Comparator<RegistroPuntuacion> soloCallsignAsc =
                Comparator.comparing(RegistroPuntuacion::callsign);
        List<RegistroPuntuacion> copiaOrdenada = ordenadosPor(soloCallsignAsc);
        RegistroPuntuacion clave = new RegistroPuntuacion(normalizado, 0, 0);
        return Collections.binarySearch(copiaOrdenada, clave, soloCallsignAsc);
    }
}
