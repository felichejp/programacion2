import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class TablaRanking {
    public static final int MAX_RECORDS = 5;
    private final List<RegistroPuntuacion> registros = new ArrayList<>();

    public boolean calificaParaTop(int puntos, int limite) {
        if (puntos <= 0) return false;
        if (registros.size() < limite) return true;
        List<RegistroPuntuacion> ordenados = top(limite);
        return puntos > ordenados.get(ordenados.size() - 1).puntos();
    }

    public void registrar(RegistroPuntuacion nuevo) {
        if (nuevo == null || nuevo.puntos() <= 0) return;
        registros.add(nuevo);
        registros.sort(Comparator.comparingInt(RegistroPuntuacion::puntos).reversed());
    }

    public void registrarTop(RegistroPuntuacion nuevo, int maxRegistros) {
        registrar(nuevo);
        while (registros.size() > maxRegistros) {
            registros.remove(registros.size() - 1);
        }
    }

    public List<RegistroPuntuacion> top(int n) {
        List<RegistroPuntuacion> copia = new ArrayList<>(registros);
        copia.sort(Comparator.comparingInt(RegistroPuntuacion::puntos).reversed());
        int tope = Math.min(n, copia.size());
        return Collections.unmodifiableList(copia.subList(0, tope));
    }

    public List<RegistroPuntuacion> ordenadosPor(Comparator<RegistroPuntuacion> comparador) {
        List<RegistroPuntuacion> copia = new ArrayList<>(registros);
        copia.sort(comparador);
        return Collections.unmodifiableList(copia);
    }

    public int size() {
        return registros.size();
    }

    public int highestScore() {
        return registros.isEmpty() ? 0 : top(1).get(0).puntos();
    }
}