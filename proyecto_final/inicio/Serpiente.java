package proyecto_final.inicio;

// Colecciones usadas para guardar el cuerpo y recorrer sus segmentos.
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

// Contiene el estado y las reglas de movimiento de la serpiente.
final class Serpiente {
    // Direcciones posibles y desplazamiento horizontal/vertical de cada una.
    enum Direccion {
        ARRIBA(0, -1),
        ABAJO(0, 1),
        IZQUIERDA(-1, 0),
        DERECHA(1, 0);

        private final int cambioColumna;
        private final int cambioFila;

        // Guarda los cambios de fila y columna asociados a la dirección.
        Direccion(int cambioColumna, int cambioFila) {
            this.cambioColumna = cambioColumna;
            this.cambioFila = cambioFila;
        }

        Direccion opuesta() {
            return switch (this) {
                case ARRIBA -> ABAJO;
                case ABAJO -> ARRIBA;
                case IZQUIERDA -> DERECHA;
                case DERECHA -> IZQUIERDA;
            };
        }

        int cambioColumna() {
            return cambioColumna;
        }

        int cambioFila() {
            return cambioFila;
        }
    }

    // Representa una posición del tablero mediante columna y fila.
    record Celda(int columna, int fila) {
    }

    // Resultado que el juego puede usar después de intentar un movimiento.
    enum ResultadoMovimiento {
        AVANZO,
        COMIO,
        CHOQUE
    }

    private final Deque<Celda> segmentos = new ArrayDeque<>();
    private Direccion direccion;

    // Crea una serpiente con tres segmentos empezando en la celda indicada.
    Serpiente(int columna, int fila) {
        this(List.of(
                new Celda(columna, fila),
                new Celda(columna - 1, fila),
                new Celda(columna - 2, fila)), Direccion.DERECHA);
    }

    // Valida y copia los segmentos iniciales antes de crear la serpiente.
    Serpiente(List<Celda> segmentosIniciales, Direccion direccionInicial) {
        Objects.requireNonNull(segmentosIniciales, "Los segmentos son obligatorios");
        if (segmentosIniciales.isEmpty()) {
            throw new IllegalArgumentException("La serpiente debe tener al menos un segmento");
        }
        segmentosIniciales.forEach(segmento ->
                segmentos.addLast(Objects.requireNonNull(segmento, "Segmento nulo")));
        direccion = Objects.requireNonNull(direccionInicial, "La dirección es obligatoria");
    }

    // Cambia de dirección salvo que el giro sea directamente hacia atrás.
    boolean cambiarDireccion(Direccion nuevaDireccion) {
        Objects.requireNonNull(nuevaDireccion, "La dirección es obligatoria");
        if (nuevaDireccion == direccion.opuesta()) {
            return false;
        }
        direccion = nuevaDireccion;
        return true;
    }

    // Version simplificada que permite comprobar movimiento contra una manzana normal.
    ResultadoMovimiento avanzar(int columnas, int filas, Celda manzana) {
        return avanzar(columnas, filas, manzana, null);
    }

    // Calcula el siguiente movimiento, detecta choque/comida y actualiza el cuerpo.
    ResultadoMovimiento avanzar(
            int columnas, int filas, Celda manzana, Celda manzanaHuidiza) {
        // Las dimensiones deben ser positivas para que el tablero sea válido.
        if (columnas <= 0 || filas <= 0) {
            throw new IllegalArgumentException("El tablero debe tener dimensiones positivas");
        }

        // Obtiene la cabeza actual y calcula la siguiente celda según la dirección.
        Celda cabeza = segmentos.peekFirst();
        Celda siguiente = new Celda(
                cabeza.columna() + direccion.cambioColumna,
                cabeza.fila() + direccion.cambioFila);

        // Un movimiento fuera de los límites termina el juego.
        if (siguiente.columna() < 0 || siguiente.columna() >= columnas
                || siguiente.fila() < 0 || siguiente.fila() >= filas) {
            return ResultadoMovimiento.CHOQUE;
        }

        // El siguiente movimiento es comida si coincide con cualquiera de las frutas.
        boolean comio = siguiente.equals(manzana) || siguiente.equals(manzanaHuidiza);
        // Permite entrar en la cola cuando esta se va a liberar en el mismo movimiento.
        Celda cola = segmentos.peekLast();
        if (segmentos.contains(siguiente) && (comio || !siguiente.equals(cola))) {
            return ResultadoMovimiento.CHOQUE;
        }

        // Inserta la nueva cabeza al principio del cuerpo.
        segmentos.addFirst(siguiente);
        // Sin haber comido se elimina la cola; al comer se conserva el crecimiento.
        if (!comio) {
            segmentos.removeLast();
        }
        return comio ? ResultadoMovimiento.COMIO : ResultadoMovimiento.AVANZO;
    }

    // Devuelve la celda que ocupa la cabeza.
    Celda cabeza() {
        return segmentos.peekFirst();
    }

    // Entrega una copia inmutable de los segmentos para que otras clases no los modifiquen.
    List<Celda> segmentos() {
        return List.copyOf(segmentos);
    }

    // Devuelve la dirección actual de movimiento.
    Direccion direccion() {
        return direccion;
    }

    // Indica si la serpiente ocupa una celda determinada.
    boolean ocupa(Celda celda) {
        return segmentos.contains(celda);
    }
}
