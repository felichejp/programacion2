package inicio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Ranking simple en memoria (se pierde al cerrar el juego; el guardado en CSV queda para el final). */
public final class RankingPesca {

    private final List<RegistroPesca> registros = new ArrayList<>();

    public void registrar(RegistroPesca nuevo) {
        if (nuevo == null) {
            throw new IllegalArgumentException("El registro no puede ser nulo.");
        }
        registros.add(nuevo);
        Collections.sort(registros);
    }

    public int tamano() {
        return registros.size();
    }

    /** Los mejores {@code limite} registros (lista vacía si no hay ninguno). */
    public List<RegistroPesca> top(int limite) {
        int fin = Math.max(0, Math.min(limite, registros.size()));
        return List.copyOf(registros.subList(0, fin));
    }

    /** Mejor registro o null si todavía no hay partidas. */
    public RegistroPesca mejor() {
        return registros.isEmpty() ? null : registros.get(0);
    }

    /** Formatea segundos como MM:SS (ej. 75.4 -> "01:15"). */
    public static String formatearTiempo(double segundos) {
        if (segundos < 0) {
            throw new IllegalArgumentException("El tiempo no puede ser negativo.");
        }
        long total = (long) segundos;
        return String.format("%02d:%02d", total / 60, total % 60);
    }
}
