import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Instantánea inmutable (Snapshot) y serializable del estado completo de una partida.
 * Permite que el hilo secundario de autoguardado (AutoGuardadoTask) escriba en disco
 * sin sufrir desfases ni condiciones de carrera mientras el juego sigue corriendo.
 */
public final class EstadoPartida implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Estructura inmutable que guarda posición, salud y veneno de un hongo. */
    public record DatoHongo(int row, int col, int health, boolean poisoned) implements Serializable {}

    /** Estructura inmutable que guarda posición, orientación y estado de caída de un segmento. */
    public record DatoSegmento(double x, double y, boolean isHead, int dirX, double speed, boolean poisonedDive) implements Serializable {}

    private final int nivel;
    private final int puntos;
    private final int enemigosEliminados;
    private final int vidas;
    private final double playerX;
    private final double playerY;
    private final List<DatoHongo> hongos;
    private final List<DatoSegmento> segmentos;

    public EstadoPartida(int nivel, int puntos, int enemigosEliminados, int vidas,
                         double playerX, double playerY,
                         List<DatoHongo> hongos, List<DatoSegmento> segmentos) {
        this.nivel = nivel;
        this.puntos = puntos;
        this.enemigosEliminados = enemigosEliminados;
        this.vidas = vidas;
        this.playerX = playerX;
        this.playerY = playerY;
        // List.copyOf garantiza colecciones inmutables seguras entre hilos
        this.hongos = List.copyOf(hongos);
        this.segmentos = List.copyOf(segmentos);
    }

    /**
     * Extrae una fotografía exacta del tablero, el jugador y los segmentos vivos
     * en el fotograma actual para su serialización posterior.
     */
    public static EstadoPartida capturar(int nivel, int puntos, int enemigosEliminados,
                                         Player player, PlayField field, List<CentipedeSegment> cadena) {
        List<DatoHongo> listaHongos = new ArrayList<>();
        for (Mushroom m : field.allMushrooms()) {
            listaHongos.add(new DatoHongo(m.row(), m.col(), m.health(), m.isPoisoned()));
        }
        List<DatoSegmento> listaSegs = new ArrayList<>();
        for (CentipedeSegment s : cadena) {
            if (s.isAlive()) {
                listaSegs.add(new DatoSegmento(s.x(), s.y(), s.isHead(), s.dirX(), s.speed(), s.isPoisonedDive()));
            }
        }
        return new EstadoPartida(nivel, puntos, enemigosEliminados, player.lives(),
                player.x(), player.y(), listaHongos, listaSegs);
    }

    public int nivel() { return nivel; }
    public int puntos() { return puntos; }
    public int enemigosEliminados() { return enemigosEliminados; }
    public int vidas() { return vidas; }
    public double playerX() { return playerX; }
    public double playerY() { return playerY; }
    public List<DatoHongo> hongos() { return hongos; }
    public List<DatoSegmento> segmentos() { return segmentos; }
}