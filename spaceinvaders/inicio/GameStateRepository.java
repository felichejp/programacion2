package inicio;

import java.util.Optional;

public interface GameStateRepository {
    void save(GameSnapshot snapshot);
    Optional<GameSnapshot> load();
    void delete();
}