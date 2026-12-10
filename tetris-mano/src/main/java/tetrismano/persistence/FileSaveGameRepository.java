package tetrismano.persistence;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import tetrismano.model.GameSnapshot;
import tetrismano.model.Tetromino;

/**
 * Guarda la partida en un archivo de texto {@code clave=valor} (por defecto {@code partida.sav}):
 * <pre>
 * version=1
 * score=1234
 * lines=12
 * piece=T
 * x=4
 * y=5
 * cells=1,0;0,1;1,1;2,1
 * held=I            (o "-")
 * canHold=false
 * queue=O,S,Z
 * rows=20
 * cols=10
 * row.0=0000000000  (un digito 0..7 por celda)
 * ...
 * </pre>
 */
public final class FileSaveGameRepository implements SaveGameRepository {
    public static final int VERSION = 1;
    private final Path file;

    public FileSaveGameRepository(Path file) { this.file = file; }

    public Path file() { return file; }

    @Override public void save(GameSnapshot s) {
        Properties p = new Properties();
        p.setProperty("version", String.valueOf(VERSION));
        p.setProperty("score", String.valueOf(s.score()));
        p.setProperty("lines", String.valueOf(s.lines()));
        p.setProperty("piece", s.piece().name());
        p.setProperty("x", String.valueOf(s.x()));
        p.setProperty("y", String.valueOf(s.y()));
        StringBuilder cells = new StringBuilder();
        for (int[] c : s.cells()) cells.append(cells.isEmpty() ? "" : ";").append(c[0]).append(',').append(c[1]);
        p.setProperty("cells", cells.toString());
        p.setProperty("held", s.held() == null ? "-" : s.held().name());
        p.setProperty("canHold", String.valueOf(s.canHold()));
        p.setProperty("queue", String.join(",", s.queue().stream().map(Enum::name).toList()));
        int[][] board = s.board();
        p.setProperty("rows", String.valueOf(board.length));
        p.setProperty("cols", String.valueOf(board.length == 0 ? 0 : board[0].length));
        for (int y = 0; y < board.length; y++) {
            StringBuilder row = new StringBuilder();
            for (int v : board[y]) row.append(v);
            p.setProperty("row." + y, row.toString());
        }
        try {
            Path abs = file.toAbsolutePath();
            if (abs.getParent() != null) Files.createDirectories(abs.getParent());
            Path tmp = abs.resolveSibling(abs.getFileName() + ".tmp");
            try (Writer w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                p.store(w, "Tetris Mano - partida guardada");
            }
            Files.move(tmp, abs, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la partida en " + file + ": " + e.getMessage(), e);
        }
    }

    @Override public Optional<GameSnapshot> load() {
        if (!Files.exists(file)) return Optional.empty();
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(r);
            int rows = num(p, "rows"), cols = num(p, "cols");
            int[][] board = new int[rows][cols];
            for (int y = 0; y < rows; y++) {
                String row = p.getProperty("row." + y);
                if (row == null || row.length() != cols) return Optional.empty();
                for (int x = 0; x < cols; x++) board[y][x] = Character.digit(row.charAt(x), 10);
            }
            String[] cellText = req(p, "cells").split(";");
            int[][] cells = new int[cellText.length][2];
            for (int i = 0; i < cellText.length; i++) {
                String[] xy = cellText[i].split(",");
                cells[i][0] = Integer.parseInt(xy[0].trim());
                cells[i][1] = Integer.parseInt(xy[1].trim());
            }
            String heldText = req(p, "held");
            List<Tetromino> queue = new ArrayList<>();
            for (String t : req(p, "queue").split(",")) if (!t.isBlank()) queue.add(Tetromino.valueOf(t.trim()));
            return Optional.of(new GameSnapshot(board, Tetromino.valueOf(req(p, "piece")), cells,
                    num(p, "x"), num(p, "y"), heldText.equals("-") ? null : Tetromino.valueOf(heldText),
                    Boolean.parseBoolean(req(p, "canHold")), num(p, "score"), num(p, "lines"), queue));
        } catch (IOException | RuntimeException e) {
            System.err.println("Partida guardada danada (" + file + "): " + e.getMessage());
            return Optional.empty();
        }
    }

    @Override public boolean exists() { return Files.exists(file); }

    @Override public void delete() {
        try { Files.deleteIfExists(file); }
        catch (IOException e) { System.err.println("No se pudo borrar " + file + ": " + e.getMessage()); }
    }

    private static String req(Properties p, String key) {
        String v = p.getProperty(key);
        if (v == null) throw new IllegalArgumentException("falta '" + key + "'");
        return v.trim();
    }

    private static int num(Properties p, String key) { return Integer.parseInt(req(p, key)); }
}
