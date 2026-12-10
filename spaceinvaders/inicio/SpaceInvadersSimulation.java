package inicio;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public final class SpaceInvadersSimulation {
    public static final double DEFAULT_DT = 1.0 / 60.0;

    public static final class Invader {
        public double x;
        public double y;
        public final double width;
        public final double height;
        public final int points;
        public boolean alive;

        public Invader(double x, double y, double width, double height, int points, boolean alive) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.points = points;
            this.alive = alive;
        }

        public GameSnapshot.InvaderState toState() {
            return new GameSnapshot.InvaderState(x, y, width, height, points, alive);
        }
    }

    public static final class Projectile {
        public double x;
        public double y;
        public final double width;
        public final double height;
        public final double speedY;
        public final boolean fromPlayer;

        public Projectile(double x, double y, double width, double height, double speedY, boolean fromPlayer) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.speedY = speedY;
            this.fromPlayer = fromPlayer;
        }

        public GameSnapshot.ProjectileState toState() {
            return new GameSnapshot.ProjectileState(x, y, width, height, speedY, fromPlayer);
        }
    }

    private final double worldWidth;
    private final double worldHeight;
    private final double playerWidth = 44.0;
    private final double playerHeight = 20.0;
    private final double playerSpeed = 300.0;
    private final double baseInvaderSpeedX = 70.0;
    private final double invaderDropStep = 18.0;
    private final double playerBulletSpeed = -460.0;
    private final double enemyBulletSpeed = 240.0;
    private final double backgroundScrollSpeedY = 65.0;

    private GameStatus status = GameStatus.RUNNING;
    private int score = 0;
    private int wave = 1;
    private int lives = 3;
    private double playerX;
    private double playerY;
    private int invaderDirection = 1;
    private double backgroundOffsetY = 0.0;
    private double fireCooldown = 0.0;
    private double enemyFireTimer = 0.0;
    private int enemyFireCursor = 0;

    private final List<Invader> invaders = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();

    public SpaceInvadersSimulation(double worldWidth, double worldHeight) {
        if (worldWidth <= 0 || worldHeight <= 0) {
            throw new IllegalArgumentException("Las dimensiones del mundo deben ser positivas.");
        }
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        resetNewGame();
    }

    public void resetNewGame() {
        this.status = GameStatus.RUNNING;
        this.score = 0;
        this.wave = 1;
        this.lives = 3;
        this.playerX = (worldWidth - playerWidth) / 2.0;
        this.playerY = worldHeight - playerHeight - 28.0;
        this.invaderDirection = 1;
        this.backgroundOffsetY = 0.0;
        this.fireCooldown = 0.0;
        this.enemyFireTimer = 0.0;
        this.enemyFireCursor = 0;
        spawnWave(1);
    }

    public void spawnWave(int waveNumber) {
        this.wave = Math.max(1, waveNumber);
        this.invaders.clear();
        this.projectiles.clear();
        this.invaderDirection = 1;

        int rows = 4;
        int cols = 8;
        double invW = 36.0;
        double invH = 22.0;
        double gapX = 14.0;
        double gapY = 14.0;
        double totalGridWidth = cols * invW + (cols - 1) * gapX;
        double startX = Math.max(20.0, (worldWidth - totalGridWidth) / 2.0);
        double startY = 56.0 + Math.min(40.0, (this.wave - 1) * 8.0);

        for (int r = 0; r < rows; r++) {
            int rowPoints = (rows - r) * 10;
            for (int c = 0; c < cols; c++) {
                double x = startX + c * (invW + gapX);
                double y = startY + r * (invH + gapY);
                invaders.add(new Invader(x, y, invW, invH, rowPoints, true));
            }
        }
    }

    public void togglePause() {
        if (status == GameStatus.RUNNING) {
            status = GameStatus.PAUSED;
        } else if (status == GameStatus.PAUSED) {
            status = GameStatus.RUNNING;
        }
    }

    public void update(double dt, boolean moveLeft, boolean moveRight, boolean shootPressed) {
        if (dt < 0) {
            throw new IllegalArgumentException("dt no puede ser negativo.");
        }
        if (status != GameStatus.RUNNING) {
            return;
        }

        backgroundOffsetY = (backgroundOffsetY + backgroundScrollSpeedY * dt) % worldHeight;

        if (fireCooldown > 0.0) {
            fireCooldown = Math.max(0.0, fireCooldown - dt);
        }
        double dirX = (moveRight ? 1.0 : 0.0) - (moveLeft ? 1.0 : 0.0);
        if (dirX != 0.0) {
            playerX = clamp(playerX + dirX * playerSpeed * dt, 0.0, Math.max(0.0, worldWidth - playerWidth));
        }
        if (shootPressed && fireCooldown <= 0.0) {
            double bulletW = 5.0;
            double bulletH = 14.0;
            double bulletX = playerX + (playerWidth - bulletW) / 2.0;
            double bulletY = playerY - bulletH;
            projectiles.add(new Projectile(bulletX, bulletY, bulletW, bulletH, playerBulletSpeed, true));
            fireCooldown = 0.25;
        }

        double currentInvSpeed = baseInvaderSpeedX + (wave - 1) * 12.0;
        boolean hitEdge = false;
        for (Invader inv : invaders) {
            if (!inv.alive) {
                continue;
            }
            double nextX = inv.x + invaderDirection * currentInvSpeed * dt;
            if (nextX <= 0.0 || nextX + inv.width >= worldWidth) {
                hitEdge = true;
                break;
            }
        }

        if (hitEdge) {
            invaderDirection = -invaderDirection;
        }
        for (Invader inv : invaders) {
            if (!inv.alive) {
                continue;
            }
            if (hitEdge) {
                inv.y += invaderDropStep;
                inv.x = clamp(inv.x + invaderDirection * currentInvSpeed * dt, 0.0, Math.max(0.0, worldWidth - inv.width));
            } else {
                inv.x += invaderDirection * currentInvSpeed * dt;
            }
            if (inv.y + inv.height >= playerY) {
                lives = 0;
                status = GameStatus.GAME_OVER;
                return;
            }
        }

        enemyFireTimer += dt;
        if (enemyFireTimer >= 1.2) {
            enemyFireTimer = 0.0;
            fireNextAliveInvader();
        }

        Iterator<Projectile> it = projectiles.iterator();
        while (it.hasNext()) {
            Projectile p = it.next();
            p.y += p.speedY * dt;

            if (p.y + p.height < 0.0 || p.y > worldHeight) {
                it.remove();
                continue;
            }

            if (p.fromPlayer) {
                boolean hitInvader = false;
                for (Invader inv : invaders) {
                    if (inv.alive && overlaps(p.x, p.y, p.width, p.height, inv.x, inv.y, inv.width, inv.height)) {
                        inv.alive = false;
                        score += inv.points;
                        hitInvader = true;
                        break;
                    }
                }
                if (hitInvader) {
                    it.remove();
                }
            } else {
                if (overlaps(p.x, p.y, p.width, p.height, playerX, playerY, playerWidth, playerHeight)) {
                    it.remove();
                    lives--;
                    if (lives <= 0) {
                        lives = 0;
                        status = GameStatus.GAME_OVER;
                        return;
                    }
                }
            }
        }

        if (aliveInvadersCount() == 0) {
            spawnWave(wave + 1);
        }
    }
private void fireNextAliveInvader() {
    int rows = 4;
    int cols = 8;
    if (invaders.size() != rows * cols) {
        return;
    }

    for (int offset = 0; offset < cols; offset++) {
        int col = (enemyFireCursor + offset) % cols;
        for (int row = rows - 1; row >= 0; row--) {
            Invader inv = invaders.get(row * cols + col);
            if (inv.alive) {
                enemyFireCursor = (col + 1) % cols;
                double bw = 5.0;
                double bh = 12.0;
                double bx = inv.x + (inv.width - bw) / 2.0;
                double by = inv.y + inv.height + 2.0;
                projectiles.add(new Projectile(bx, by, bw, bh, enemyBulletSpeed, false));
                return;
            }
        }
    }
}
    //private void fireNextAliveInvader() {
      //  if (invaders.isEmpty()) {
        //    return;
        //}
        //int total = invaders.size();
        //for (int i = 0; i < total; i++) {
          //  int idx = (enemyFireCursor + i) % total;
            //Invader inv = invaders.get(idx);
            // if (inv.alive) {
               // enemyFireCursor = (idx + 1) % total;
                // double bw = 5.0;
               // double bh = 12.0;
               // double bx = inv.x + (inv.width - bw) / 2.0;
               // double by = inv.y + inv.height + 2.0;
               // projectiles.add(new Projectile(bx, by, bw, bh, enemyBulletSpeed, false));
               // return;
            // }
       // }
   // }

    public GameSnapshot toSnapshot() {
        List<GameSnapshot.InvaderState> invStates = invaders.stream().map(Invader::toState).toList();
        List<GameSnapshot.ProjectileState> projStates = projectiles.stream().map(Projectile::toState).toList();
        return new GameSnapshot(
                status, score, wave, lives, playerX, playerY,
                invaderDirection, backgroundOffsetY, invStates, projStates
        );
    }

    public void restoreSnapshot(GameSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "El snapshot no puede ser nulo.");
        this.status = snapshot.status();
        this.score = Math.max(0, snapshot.score());
        this.wave = Math.max(1, snapshot.wave());
        this.lives = Math.max(0, snapshot.lives());
        this.playerX = snapshot.playerX();
        this.playerY = snapshot.playerY();
        this.invaderDirection = (snapshot.invaderDirection() >= 0) ? 1 : -1;
        this.backgroundOffsetY = ((snapshot.backgroundOffsetY() % worldHeight) + worldHeight) % worldHeight;

        this.invaders.clear();
        for (GameSnapshot.InvaderState s : snapshot.invaders()) {
            this.invaders.add(new Invader(s.x(), s.y(), s.width(), s.height(), s.points(), s.alive()));
        }

        this.projectiles.clear();
        for (GameSnapshot.ProjectileState s : snapshot.projectiles()) {
            this.projectiles.add(new Projectile(s.x(), s.y(), s.width(), s.height(), s.speedY(), s.fromPlayer()));
        }
    }

    public void saveTo(GameStateRepository repository) {
        Objects.requireNonNull(repository, "El repositorio no puede ser nulo.");
        repository.save(toSnapshot());
    }

    public boolean loadFrom(GameStateRepository repository) {
        Objects.requireNonNull(repository, "El repositorio no puede ser nulo.");
        return repository.load().map(snap -> {
            restoreSnapshot(snap);
            return true;
        }).orElse(false);
    }

    private static boolean overlaps(
            double ax, double ay, double aw, double ah,
            double bx, double by, double bw, double bh
    ) {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by;
    }

    private static double clamp(double val, double min, double max) {
        return Math.max(min, Math.min(max, val));
    }

    public int aliveInvadersCount() {
        int count = 0;
        for (Invader inv : invaders) {
            if (inv.alive) {
                count++;
            }
        }
        return count;
    }

    public GameStatus getStatus() { return status; }
    public int getScore() { return score; }
    public int getWave() { return wave; }
    public int getLives() { return lives; }
    public double getPlayerX() { return playerX; }
    public double getPlayerY() { return playerY; }
    public double getPlayerWidth() { return playerWidth; }
    public double getPlayerHeight() { return playerHeight; }
    public int getInvaderDirection() { return invaderDirection; }
    public double getBackgroundOffsetY() { return backgroundOffsetY; }
    public List<Invader> getInvaders() { return List.copyOf(invaders); }
    public List<Projectile> getProjectiles() { return projectiles; }
    public double getWorldWidth() { return worldWidth; }
    public double getWorldHeight() { return worldHeight; }
}