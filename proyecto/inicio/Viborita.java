package proyecto.inicio;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

public final class Viborita {

    public static final int VIDAS_INICIALES = 3;
    public static final int PUNTOS_POR_COMIDA = 10;
    public static final int COMIDAS_POR_NIVEL = 5;
    public static final int INTERVALO_INICIAL_MILLIS = 160;
    public static final int INTERVALO_MINIMO_MILLIS = 60;
    private static final int LONGITUD_INICIAL = 3;

    public enum Direccion {
        ARRIBA(0, -1, "/viboraup.png"),
        ABAJO(0, 1, "/viboradown.png"),
        IZQUIERDA(-1, 0, "/viboraleft.png"),
        DERECHA(1, 0, "/vibora.png");

        private final int dx;
        private final int dy;
        private final String recursoSprite;

        Direccion(int dx, int dy, String recursoSprite) {
            this.dx = dx;
            this.dy = dy;
            this.recursoSprite = recursoSprite;
        }

        public String recursoSprite() {
            return recursoSprite;
        }

        private boolean esOpuesta(Direccion otra) {
            return dx + otra.dx == 0 && dy + otra.dy == 0;
        }
    }

    private final int columnas;
    private final int filas;
    private final Deque<Posicion> segmentos = new ArrayDeque<>();
    private Direccion direccion = Direccion.DERECHA;
    private int vidas = VIDAS_INICIALES;
    private int puntos;
    private int comidas;
    private int crecimientoPendiente;

    public Viborita(int columnas, int filas) {
        if (columnas < LONGITUD_INICIAL || filas < 3) {
            throw new IllegalArgumentException("El tablero debe medir al menos 3 por 3 celdas.");
        }
        this.columnas = columnas;
        this.filas = filas;
        reiniciarPosicion();
    }

    public Posicion cabeza() {
        return segmentos.getFirst();
    }

    public List<Posicion> posiciones() {
        return List.copyOf(segmentos);
    }

    public Direccion direccion() {
        return direccion;
    }

    public int longitud() {
        return segmentos.size();
    }

    public int vidas() {
        return vidas;
    }

    public int puntos() {
        return puntos;
    }

    public int nivel() {
        return comidas / COMIDAS_POR_NIVEL + 1;
    }

    public int intervaloMovimientoMillis() {
        return Math.max(INTERVALO_MINIMO_MILLIS,
                INTERVALO_INICIAL_MILLIS - (nivel() - 1) * 12);
    }

    public boolean contiene(Posicion posicion) {
        return segmentos.contains(Objects.requireNonNull(posicion, "La posición no puede ser nula."));
    }

    public boolean cambiarDireccion(Direccion nuevaDireccion) {
        Objects.requireNonNull(nuevaDireccion, "La dirección no puede ser nula.");
        if (segmentos.size() > 1 && direccion.esOpuesta(nuevaDireccion)) {
            return false;
        }
        direccion = nuevaDireccion;
        return true;
    }

    public boolean avanzar() {
        Posicion anterior = cabeza();
        Posicion nuevaCabeza = new Posicion(
                Math.floorMod(anterior.x() + direccion.dx, columnas),
                Math.floorMod(anterior.y() + direccion.dy, filas));
        List<Posicion> siguientes = new ArrayList<>(segmentos);
        if (crecimientoPendiente == 0) {
            siguientes.remove(siguientes.size() - 1);
        }
        if (siguientes.contains(nuevaCabeza)) {
            return false;
        }
        siguientes.add(0, nuevaCabeza);
        segmentos.clear();
        segmentos.addAll(siguientes);
        if (crecimientoPendiente > 0) {
            crecimientoPendiente--;
        }
        return true;
    }

    public void comer() {
        puntos += PUNTOS_POR_COMIDA;
        comidas++;
        crecimientoPendiente++;
    }

    public void perderVidaYReiniciar() {
        if (vidas > 0) {
            vidas--;
        }
        crecimientoPendiente = 0;
        reiniciarPosicion();
    }

    private void reiniciarPosicion() {
        segmentos.clear();
        direccion = Direccion.DERECHA;
        int centroX = columnas / 2;
        int centroY = filas / 2;
        for (int i = 0; i < LONGITUD_INICIAL; i++) {
            segmentos.addLast(new Posicion(Math.floorMod(centroX - i, columnas), centroY));
        }
    }
}
