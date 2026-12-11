import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class PlayField {
    private final Mushroom[][] grid = new Mushroom[GameConstants.ROWS][GameConstants.COLS];

    public boolean inBounds(int row, int col) {
        return row >= 0 && row < GameConstants.ROWS && col >= 0 && col < GameConstants.COLS;
    }

    public Mushroom getMushroomAt(int row, int col) {
        if (!inBounds(row, col)) return null;
        return grid[row][col];
    }

    public boolean spawnMushroom(int row, int col) {
        if (!inBounds(row, col) || row < GameConstants.HUD_ROWS || row >= GameConstants.ROWS - 1) {
            return false;
        }
        if (grid[row][col] != null) {
            return false;
        }
        grid[row][col] = new Mushroom(row, col);
        return true;
    }

    public void setMushroom(Mushroom m) {
        if (m != null && inBounds(m.row(), m.col())) {
            grid[m.row()][m.col()] = m;
        }
    }

    public void removeMushroom(int row, int col) {
        if (inBounds(row, col)) {
            grid[row][col] = null;
        }
    }

    public boolean isCellBlocked(int row, int col) {
        return getMushroomAt(row, col) != null;
    }

    public boolean isCellPoisoned(int row, int col) {
        Mushroom m = getMushroomAt(row, col);
        return m != null && m.isPoisoned();
    }

    public int countMushroomsInPlayerZone() {
        int count = 0;
        for (int r = GameConstants.PLAYER_ZONE_START_ROW; r < GameConstants.ROWS; r++) {
            for (int c = 0; c < GameConstants.COLS; c++) {
                if (grid[r][c] != null) count++;
            }
        }
        return count;
    }

    public int healAllMushrooms() {
        int healedCount = 0;
        for (int r = 0; r < GameConstants.ROWS; r++) {
            for (int c = 0; c < GameConstants.COLS; c++) {
                Mushroom m = grid[r][c];
                if (m != null && m.heal()) {
                    healedCount++;
                }
            }
        }
        return healedCount;
    }

    public void generateInitialField(int count) {
        clear();
        int placed = 0;
        int attempts = 0;
        while (placed < count && attempts < count * 15) {
            attempts++;
            int r = ThreadLocalRandom.current().nextInt(GameConstants.HUD_ROWS + 1, GameConstants.ROWS - 2);
            int c = ThreadLocalRandom.current().nextInt(0, GameConstants.COLS);
            if (spawnMushroom(r, c)) {
                placed++;
            }
        }
    }

    public void clear() {
        for (int r = 0; r < GameConstants.ROWS; r++) {
            for (int c = 0; c < GameConstants.COLS; c++) {
                grid[r][c] = null;
            }
        }
    }

    public List<Mushroom> allMushrooms() {
        List<Mushroom> list = new ArrayList<>();
        for (int r = 0; r < GameConstants.ROWS; r++) {
            for (int c = 0; c < GameConstants.COLS; c++) {
                if (grid[r][c] != null) list.add(grid[r][c]);
            }
        }
        return list;
    }

    public static int worldToCol(double x) {
        return Math.max(0, Math.min(GameConstants.COLS - 1, (int) (x / GameConstants.CELL_SIZE)));
    }

    public static int worldToRow(double y) {
        return Math.max(0, Math.min(GameConstants.ROWS - 1, (int) (y / GameConstants.CELL_SIZE)));
    }
}