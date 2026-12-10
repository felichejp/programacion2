package inicio;

import java.util.List;

public record GameSnapshot(
        GameStatus status,
        int score,
        int wave,
        int lives,
        double playerX,
        double playerY,
        int invaderDirection,
        double backgroundOffsetY,
        List<InvaderState> invaders,
        List<ProjectileState> projectiles
) {
    public record InvaderState(double x, double y, double width, double height, int points, boolean alive) {}

    public record ProjectileState(double x, double y, double width, double height, double speedY, boolean fromPlayer) {}
}
