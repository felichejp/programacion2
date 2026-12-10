package proyecto_final.inicio;

// Importa la representacion de una celda y la lista de segmentos a consultar.
import proyecto_final.inicio.Serpiente.Celda;
import proyecto_final.inicio.Serpiente.Direccion;
import java.util.List;
import java.util.Objects;

// Representa la manzana que intenta alejarse de la cabeza de la serpiente.
final class ManzanaHuidiza {
    // Intervalo de manzanas comidas necesario para crear una fruta huidiza.
    private static final int MANZANAS_POR_APARICION = 3;

    // Posicion actual de la manzana dentro del tablero.
    private Celda posicion;

    // Guarda la posicion inicial y evita valores nulos.
    ManzanaHuidiza(Celda posicionInicial) {
        posicion = Objects.requireNonNull(posicionInicial, "La posición es obligatoria");
    }

    // Expone la posicion actual sin permitir modificar directamente el objeto.
    Celda posicion() {
        return posicion;
    }

    // Indica si la cantidad de manzanas comidas es un multiplo positivo de tres.
    static boolean debeAparecer(int manzanasComidas) {
        return manzanasComidas > 0 && manzanasComidas % MANZANAS_POR_APARICION == 0;
    }

    // Mueve la manzana a la celda vecina libre mas alejada de la cabeza.
    void huir(List<Celda> segmentosSerpiente, Celda otraManzana, int columnas, int filas) {
        // Valida la lista y las dimensiones antes de calcular movimientos.
        Objects.requireNonNull(segmentosSerpiente, "Los segmentos de la serpiente son obligatorios");
        if (columnas <= 0 || filas <= 0) {
            throw new IllegalArgumentException("El tablero debe tener dimensiones positivas");
        }
        if (segmentosSerpiente.isEmpty()) {
            throw new IllegalArgumentException("La serpiente debe tener al menos un segmento");
        }

        // Usa el primer segmento como cabeza y prepara la mejor posicion encontrada.
        Celda cabeza = segmentosSerpiente.get(0);
        Celda mejorPosicion = posicion;
        int mayorDistancia = -1;

        // Revisa las cuatro direcciones y descarta bordes, cuerpo y la otra manzana.
        for (Direccion direccion : Direccion.values()) {
            Celda candidata = new Celda(
                    posicion.columna() + direccion.cambioColumna(),
                    posicion.fila() + direccion.cambioFila());
            if (candidata.columna() < 0 || candidata.columna() >= columnas
                    || candidata.fila() < 0 || candidata.fila() >= filas
                    || segmentosSerpiente.contains(candidata)
                    || candidata.equals(otraManzana)) {
                continue;
            }

            // Conserva el paso que deja mayor separación respecto a la cabeza.
            int distancia = Math.abs(candidata.columna() - cabeza.columna())
                    + Math.abs(candidata.fila() - cabeza.fila());
            if (distancia > mayorDistancia) {
                mayorDistancia = distancia;
                mejorPosicion = candidata;
            }
        }
        posicion = mejorPosicion;
    }
}
