/**
 * Estados discretos de la máquina de estados finitos de CentipedeGame.
 */
public enum GameState {
    MENU,          // Pantalla de título y opciones de inicio/carga
    PLAYING,       // Partida activa a 60 FPS
    PAUSED,        // Acción congelada con opción de guardado manual
    PLAYER_DYING,  // Animación de explosión del jugador y curación de hongos
    LEVEL_CLEAR,   // Transición entre oleadas antes de subir de nivel
    GAME_OVER      // Pantalla final con captura de iniciales y tabla Top 5
}