package tetrismano.persistence;

import java.util.Optional;
import tetrismano.model.GameSnapshot;

/** Partida guardada en memoria (pruebas). */
public final class InMemorySaveGameRepository implements SaveGameRepository {
    private GameSnapshot saved;

    @Override public void save(GameSnapshot s) { saved = s; }
    @Override public Optional<GameSnapshot> load() { return Optional.ofNullable(saved); }
    @Override public boolean exists() { return saved != null; }
    @Override public void delete() { saved = null; }
}
