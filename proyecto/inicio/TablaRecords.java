package proyecto.inicio;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class TablaRecords {

    private final List<RegistroRecord> registros = new ArrayList<>();

    public void registrar(RegistroRecord registro) {
        if (registro == null) {
            throw new IllegalArgumentException("El record no puede ser nulo.");
        }
        registros.add(registro);
        registros.sort(Comparator.naturalOrder());
    }

    public List<RegistroRecord> top(int limite) {
        int fin = Math.max(0, Math.min(limite, registros.size()));
        return List.copyOf(registros.subList(0, fin));
    }
}
