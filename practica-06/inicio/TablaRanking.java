package inicio;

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
        registros.sort(null);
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
        int bajo = 0;
        int alto = registros.size() - 1;

        while (bajo <= alto) {
            int medio = bajo + (alto - bajo) / 2;
            int puntosMedios = registros.get(medio).puntos();

            if (puntosMedios == puntosBuscados) {
                return medio;
            }
            if (puntosMedios > puntosBuscados) {
                bajo = medio + 1;
            } else {
                alto = medio - 1;
            }
        }
        return -(bajo + 1);
    }

    public List<RegistroPuntuacion> topOrdenadoPor(Comparator<RegistroPuntuacion> comparador, int limite) {
        List<RegistroPuntuacion> ordenados = new ArrayList<>(this.registros);
        ordenados.sort(comparador);
        int listLimitada = Math.min(limite, ordenados.size());
        return List.copyOf(ordenados.subList(0, listLimitada));
    }

    public int buscarPorCallsign(String callsignBuscado){
        if (callsignBuscado == null || callsignBuscado.isBlank()) {
            throw new IllegalArgumentException("El callsign no puede estar vacío.");
        }
        String callsignNormalizado = callsignBuscado.trim().toUpperCase();
        List<RegistroPuntuacion> registrosPorCallsign = ordenadosPor(RegistroPuntuacion.POR_CALLSIGN);
        for (int i = 0; i < registrosPorCallsign.size(); i++) {
            if (registrosPorCallsign    .get(i).callsign().equals(callsignNormalizado)) {
                return i;
            }
        }
        return -1;
    }
}