package tetrismano.persistence;

import java.util.Optional;
import tetrismano.model.GameSnapshot;

/** Donde se guarda una partida en pausa para continuarla mas tarde. */
public interface SaveGameRepository {
    void save(GameSnapshot snapshot);

    /** @return la partida guardada, o vacio si no hay ninguna o esta danada. */
    Optional<GameSnapshot> load();

    boolean exists();

    void delete();
}
