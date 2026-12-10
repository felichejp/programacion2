package inicio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FileGameStateRepository implements GameStateRepository {
    private final Path filePath;

    public FileGameStateRepository(Path filePath) {
        if (filePath == null) {
            throw new IllegalArgumentException("La ruta de guardado no puede ser nula.");
        }
        this.filePath = filePath;
    }

    @Override
    public void save(GameSnapshot snapshot) {
        if (snapshot == null) {
            throw new IllegalArgumentException("El snapshot no puede ser nulo.");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("VERSION=1\n");
        sb.append("STATUS=").append(snapshot.status().name()).append("\n");
        sb.append("SCORE=").append(snapshot.score()).append("\n");
        sb.append("WAVE=").append(snapshot.wave()).append("\n");
        sb.append("LIVES=").append(snapshot.lives()).append("\n");
        sb.append("PLAYER_X=").append(snapshot.playerX()).append("\n");
        sb.append("PLAYER_Y=").append(snapshot.playerY()).append("\n");
        sb.append("INV_DIR=").append(snapshot.invaderDirection()).append("\n");
        sb.append("BG_OFFSET_Y=").append(snapshot.backgroundOffsetY()).append("\n");

        List<GameSnapshot.InvaderState> invaders = snapshot.invaders();
        sb.append("INVADERS=").append(invaders.size()).append("\n");
        for (GameSnapshot.InvaderState inv : invaders) {
            sb.append(inv.x()).append(",")
              .append(inv.y()).append(",")
              .append(inv.width()).append(",")
              .append(inv.height()).append(",")
              .append(inv.points()).append(",")
              .append(inv.alive()).append("\n");
        }

        List<GameSnapshot.ProjectileState> projectiles = snapshot.projectiles();
        sb.append("PROJECTILES=").append(projectiles.size()).append("\n");
        for (GameSnapshot.ProjectileState p : projectiles) {
            sb.append(p.x()).append(",")
              .append(p.y()).append(",")
              .append(p.width()).append(",")
              .append(p.height()).append(",")
              .append(p.speedY()).append(",")
              .append(p.fromPlayer()).append("\n");
        }

        try {
            Path parent = filePath.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(filePath, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar el estado del juego.", e);
        }
    }

    @Override
    public Optional<GameSnapshot> load() {
        if (!Files.exists(filePath)) {
            return Optional.empty();
        }
        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            if (lines.isEmpty() || !"VERSION=1".equals(lines.get(0).trim())) {
                return Optional.empty();
            }

            GameStatus status = null;
            Integer score = null;
            Integer wave = null;
            Integer lives = null;
            Double playerX = null;
            Double playerY = null;
            Integer invDir = null;
            Double bgOffsetY = null;
            Integer expectedInvaders = null;
            Integer expectedProjectiles = null;

            List<GameSnapshot.InvaderState> invaders = new ArrayList<>();
            List<GameSnapshot.ProjectileState> projectiles = new ArrayList<>();

            int mode = 0;
            int remaining = 0;

            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (mode == 1 && remaining > 0) {
                    String[] parts = line.split(",");
                    if (parts.length != 6) {
                        return Optional.empty();
                    }
                    invaders.add(new GameSnapshot.InvaderState(
                            Double.parseDouble(parts[0]),
                            Double.parseDouble(parts[1]),
                            Double.parseDouble(parts[2]),
                            Double.parseDouble(parts[3]),
                            Integer.parseInt(parts[4]),
                            Boolean.parseBoolean(parts[5])
                    ));
                    remaining--;
                    if (remaining == 0) {
                        mode = 0;
                    }
                    continue;
                }
                if (mode == 2 && remaining > 0) {
                    String[] parts = line.split(",");
                    if (parts.length != 6) {
                        return Optional.empty();
                    }
                    projectiles.add(new GameSnapshot.ProjectileState(
                            Double.parseDouble(parts[0]),
                            Double.parseDouble(parts[1]),
                            Double.parseDouble(parts[2]),
                            Double.parseDouble(parts[3]),
                            Double.parseDouble(parts[4]),
                            Boolean.parseBoolean(parts[5])
                    ));
                    remaining--;
                    if (remaining == 0) {
                        mode = 0;
                    }
                    continue;
                }

                int eq = line.indexOf('=');
                if (eq <= 0) {
                    return Optional.empty();
                }
                String key = line.substring(0, eq);
                String val = line.substring(eq + 1);

                switch (key) {
                    case "STATUS" -> status = GameStatus.valueOf(val);
                    case "SCORE" -> score = Integer.parseInt(val);
                    case "WAVE" -> wave = Integer.parseInt(val);
                    case "LIVES" -> lives = Integer.parseInt(val);
                    case "PLAYER_X" -> playerX = Double.parseDouble(val);
                    case "PLAYER_Y" -> playerY = Double.parseDouble(val);
                    case "INV_DIR" -> invDir = Integer.parseInt(val);
                    case "BG_OFFSET_Y" -> bgOffsetY = Double.parseDouble(val);
                    case "INVADERS" -> {
                        expectedInvaders = Integer.parseInt(val);
                        if (expectedInvaders < 0) {
                            return Optional.empty();
                        }
                        if (expectedInvaders > 0) {
                            mode = 1;
                            remaining = expectedInvaders;
                        }
                    }
                    case "PROJECTILES" -> {
                        expectedProjectiles = Integer.parseInt(val);
                        if (expectedProjectiles < 0) {
                            return Optional.empty();
                        }
                        if (expectedProjectiles > 0) {
                            mode = 2;
                            remaining = expectedProjectiles;
                        }
                    }
                    default -> {
                        return Optional.empty();
                    }
                }
            }

            if (status == null || score == null || wave == null || lives == null
                    || playerX == null || playerY == null || invDir == null || bgOffsetY == null
                    || expectedInvaders == null || expectedProjectiles == null
                    || invaders.size() != expectedInvaders || projectiles.size() != expectedProjectiles) {
                return Optional.empty();
            }

            return Optional.of(new GameSnapshot(
                    status, score, wave, lives, playerX, playerY,
                    invDir, bgOffsetY, List.copyOf(invaders), List.copyOf(projectiles)
            ));
        } catch (RuntimeException | IOException e) {
            return Optional.empty();
        }
    }

    @Override
    public void delete() {
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo eliminar el archivo de guardado.", e);
        }
    }
}