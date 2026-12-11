public final class GameConstants {
    private GameConstants() {}

    // Cuadrícula clásica de Centipede (30 columnas x 32 filas)
    public static final int COLS = 30;
    public static final int ROWS = 32;
    public static final int TILE_BASE = 8;
    public static final int SCALE = 3;
    public static final int CELL_SIZE = TILE_BASE * SCALE; // 24 px

    // Dimensiones de ventana (720 x 768 px)
    public static final int SCREEN_WIDTH = COLS * CELL_SIZE;
    public static final int SCREEN_HEIGHT = ROWS * CELL_SIZE;

    // Zona inferior del jugador (últimas 6 filas: 26..31) y HUD superior
    public static final int PLAYER_ZONE_START_ROW = 26;
    public static final int HUD_ROWS = 2;

    // Parámetros del jugador y proyectil
    public static final double PLAYER_SPEED = 4.0;
    public static final double BULLET_SPEED = 12.0;
    public static final int INITIAL_LIVES = 3;
    public static final int INVULNERABLE_FRAMES = 120; // 2 segundos a 60 FPS

    // Puntuaciones arcade oficiales
    public static final int SCORE_MUSHROOM_DESTROY = 1;
    public static final int SCORE_MUSHROOM_HEAL = 5;
    public static final int SCORE_CENTIPEDE_BODY = 10;
    public static final int SCORE_CENTIPEDE_HEAD = 100;
    public static final int SCORE_FLEA = 200;
    public static final int SCORE_SCORPION = 1000;
    public static final int[] SCORE_SPIDER = {300, 600, 900};
}