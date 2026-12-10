package snake;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa a un jugador Snake en la cuadrícula.
 */
public final class Serpiente {

    private final String nombre;
    private final Color colorCabeza;
    private final Color colorCuerpo;
    private final List<Celda> segmentos = new ArrayList<>();

    private Direccion direccionActual;
    private Direccion direccionPendiente;
    private int crecimientoPendiente;
    private int ticksInvulnerable;

    public Serpiente(
            String nombre,
            int colInicial,
            int filaInicial,
            int longitudInicial,
            Direccion direccionInicial,
            Color colorCabeza,
            Color colorCuerpo) {
        this.nombre = nombre;
        this.colorCabeza = colorCabeza;
        this.colorCuerpo = colorCuerpo;
        this.direccionActual = direccionInicial;
        this.direccionPendiente = direccionInicial;

        for (int i = 0; i < longitudInicial; i++) {
            int col = colInicial - i * direccionInicial.dx;
            int fila = filaInicial - i * direccionInicial.dy;
            segmentos.add(new Celda(col, fila));
        }
    }

    public String nombre() {
        return nombre;
    }

    public Celda cabeza() {
        return segmentos.get(0);
    }

    public int longitud() {
        return segmentos.size();
    }

    public boolean esInvulnerable() {
        return ticksInvulnerable > 0;
    }

    public Direccion direccionActual() {
        return direccionActual;
    }

    public List<Celda> segmentos() {
        return List.copyOf(segmentos);
    }

    public int crecimientoPendiente() {
        return crecimientoPendiente;
    }

    public int ticksInvulnerable() {
        return ticksInvulnerable;
    }

    public static Serpiente restaurar(
            String nombre,
            List<Celda> segmentosRestaurados,
            Direccion direccion,
            int crecimientoPendiente,
            int ticksInvulnerable,
            Color colorCabeza,
            Color colorCuerpo) {
        Serpiente s = new Serpiente(nombre, 0, 0, 0, direccion, colorCabeza, colorCuerpo);
        s.segmentos.addAll(segmentosRestaurados);
        s.crecimientoPendiente = Math.max(0, crecimientoPendiente);
        s.ticksInvulnerable = Math.max(0, ticksInvulnerable);
        return s;
    }

    public void cambiarDireccion(Direccion nueva) {
        if (nueva != null && !direccionActual.esOpuesta(nueva)) {
            this.direccionPendiente = nueva;
        }
    }

    public void crecer(int cantidad) {
        if (cantidad > 0) {
            this.crecimientoPendiente += cantidad;
        }
    }

    public int perderCola(int cantidad, int longitudMinima) {
        if (ticksInvulnerable > 0 || cantidad <= 0) {
            return 0;
        }
        int removibles = Math.max(0, segmentos.size() - longitudMinima);
        int aQuitar = Math.min(cantidad, removibles);
        for (int i = 0; i < aQuitar; i++) {
            segmentos.remove(segmentos.size() - 1);
        }
        ticksInvulnerable = 10;
        return aQuitar;
    }

    public boolean avanzar(int totalColumnas, int totalFilas) {
        if (ticksInvulnerable > 0) {
            ticksInvulnerable--;
        }
        direccionActual = direccionPendiente;
        Celda actual = cabeza();
        int nuevaCol = actual.col() + direccionActual.dx;
        int nuevaFila = actual.fila() + direccionActual.dy;

        if (nuevaCol < 0 || nuevaCol >= totalColumnas || nuevaFila < 0 || nuevaFila >= totalFilas) {
            // Rebotar hacia una dirección válida dentro del tablero para no quedar atascado
            if (direccionActual == Direccion.IZQUIERDA || direccionActual == Direccion.DERECHA) {
                direccionActual = (actual.fila() < totalFilas / 2) ? Direccion.ABAJO : Direccion.ARRIBA;
            } else {
                direccionActual = (actual.col() < totalColumnas / 2) ? Direccion.DERECHA : Direccion.IZQUIERDA;
            }
            direccionPendiente = direccionActual;
            return true;
        }

        segmentos.add(0, new Celda(nuevaCol, nuevaFila));
        if (crecimientoPendiente > 0) {
            crecimientoPendiente--;
        } else {
            segmentos.remove(segmentos.size() - 1);
        }
        return false;
    }

    public boolean ocupa(Celda celda) {
        return segmentos.contains(celda);
    }

    public boolean ocupaCuerpoSinCabeza(Celda celda) {
        for (int i = 1; i < segmentos.size(); i++) {
            if (segmentos.get(i).equals(celda)) {
                return true;
            }
        }
        return false;
    }

    public void draw(GameCanvas canvas, int tamanoCelda, int offsetY) {
        if (ticksInvulnerable > 0 && ticksInvulnerable % 2 == 0) {
            return;
        }
        for (int i = segmentos.size() - 1; i >= 0; i--) {
            Celda c = segmentos.get(i);
            int x = c.col() * tamanoCelda;
            int y = offsetY + c.fila() * tamanoCelda;
            canvas.setColor(i == 0 ? colorCabeza : colorCuerpo);
            canvas.fillRectangle(x + 1, y + 1, tamanoCelda - 2, tamanoCelda - 2);
        }
    }
}
