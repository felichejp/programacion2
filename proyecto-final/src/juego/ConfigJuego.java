package juego;

/**
 * Panel central de balanceo y pruebas en vivo.
 * Modifica estas constantes para ajustar dificultad o probar mecanicas frente al profe.
 */
public final class ConfigJuego {

    private ConfigJuego() {}

    // --- PANTALLA Y SALAS ---
    public static final int ANCHO = 900;
    public static final int ALTO = 650;
    public static final int SALA_INICIAL = 1;       // Cambiar a 4 para ir directo al Jefe
    public static final int TOTAL_SALAS = 4;

    // --- JUGADOR (VIDA, ESCUDO Y ENERGIA) ---
    public static final int VIDA_MAXIMA_JUGADOR = 100;
    public static final int ESCUDO_MAXIMO_JUGADOR = 60;
    public static final int ENERGIA_MAXIMA_JUGADOR = 120;
    public static final double VELOCIDAD_JUGADOR = 4.3;
    public static final boolean JUGADOR_INMORTAL = false; // true = no recibe dano

    // --- DASH ---
    public static final double VELOCIDAD_DASH = 12.0;
    public static final int DURACION_DASH_FRAMES = 10;
    public static final int COOLDOWN_DASH_FRAMES = 50;

    // --- ARMAS Y DANO ---
    public static final int DANO_PISTOLA = 22;      // Subir a 9999 para matar de 1 golpe
    public static final int DANO_ESCOPETA = 18;
    public static final int DANO_RIFLE = 15;
    public static final int COOLDOWN_DISPARO_BASE = 13; // 0 = disparo continuo sin espera

    // --- ENEMIGOS ---
    public static final boolean ENEMIGOS_INVENCIBLES = false; // true = monstruos con vida infinita
    public static final int VIDA_SLIME = 45;
    public static final int VIDA_ARQUERO = 65;
    public static final int VIDA_JEFE = 360;
}
