package practicas.Practica6.inicio;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Persistencia en texto plano (CSV) de la TablaRanking usando try-con-recursos (Sesiones 22 y 23).
 */
public final class RepositorioRankingArchivo {

    private int lineasInvalidasOmitidas;

    public void guardar(Path archivo, TablaRanking ranking) throws IOException {
    }

    public TablaRanking cargar(Path archivo) throws IOException {
        return new TablaRanking();
    }

    public int lineasInvalidasOmitidas() {
        return lineasInvalidasOmitidas;
    }
}