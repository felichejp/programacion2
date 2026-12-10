package tetrismano.persistence;

import java.util.List;

/** Donde se leen y guardan las entradas de la tabla de puntajes. */
public interface HighScoreRepository {
    /** @return las entradas guardadas (lista vacia si no hay ninguna o no se pueden leer). */
    List<ScoreEntry> load();

    /** Sustituye el contenido guardado por estas entradas. */
    void save(List<ScoreEntry> entries);
}
