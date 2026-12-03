package practicas.Practica6.inicio;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class TablaRanking {

    private final List<RegistroPuntuacion> registros = new ArrayList<>();

    public void registrar(RegistroPuntuacion nuevo) {
        if (nuevo == null) {
            throw new IllegalArgumentException("El registro no puede ser nulo.");
        }
        registros.add(nuevo);
    }

    public List<RegistroPuntuacion> top(int limite) {
        int fin = Math.max(0, Math.min(limite, registros.size()));
        return List.copyOf(registros.subList(0, fin));
    }

    public List<RegistroPuntuacion> ordenadosPor(Comparator<RegistroPuntuacion> comparador) {
        return List.copyOf(registros);
    }

    public int buscarPorPuntos(int puntosBuscados) {
        return -1;
    }

    public List<RegistroPuntuacion> topOrdenadoPor(Object eficiente, int i) {
        if (!(eficiente instanceof Comparator<?>)) {
            throw new IllegalArgumentException("El comparador no puede ser nulo ni tener un tipo incompatible.");
        }

        @SuppressWarnings("unchecked")
        Comparator<RegistroPuntuacion> comparador =
                (Comparator<RegistroPuntuacion>) eficiente;

        List<RegistroPuntuacion> ordenados = new ArrayList<>(registros);
        ordenados.sort(comparador);

        int fin = Math.max(0, Math.min(i, ordenados.size()));
        return List.copyOf(ordenados.subList(0, fin));
    }
}