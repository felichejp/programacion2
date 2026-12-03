package inicio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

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
        Objects.requireNonNull(comparador, "El comparador no puede ser nulo.");
        List<RegistroPuntuacion> copia = new ArrayList<>(registros);
        copia.sort(comparador);
        return List.copyOf(copia);
    }

    public int buscarPorPuntos(int puntosBuscados) {
        if (puntosBuscados < 0) {
            return -1;
        }
        Comparator<RegistroPuntuacion> soloPuntosDesc =
                (a, b) -> Integer.compare(b.puntos(), a.puntos());
        List<RegistroPuntuacion> ordenados = ordenadosPor(soloPuntosDesc);
        RegistroPuntuacion clave = new RegistroPuntuacion("BUSQ", puntosBuscados, 0);
        return Collections.binarySearch(ordenados, clave, soloPuntosDesc);
    }
}