package tetrismano.persistence;

import java.util.List;

/** Repositorio en memoria (pruebas o partidas sin guardar en disco). */
public final class InMemoryHighScoreRepository implements HighScoreRepository {
    private List<ScoreEntry> entries;

    public InMemoryHighScoreRepository() { this(List.of()); }

    public InMemoryHighScoreRepository(List<ScoreEntry> initial) { this.entries = List.copyOf(initial); }

    @Override public List<ScoreEntry> load() { return entries; }
    @Override public void save(List<ScoreEntry> e) { entries = List.copyOf(e); }
}
