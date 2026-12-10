package inicio;

import gamelab.geometry.Circle;
import gamelab.geometry.Collision;
import gamelab.core.GameObject;
import gamelab.graphics.GameImage;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class GeneradorEnemigos {
    private GeneradorEnemigos() { }

    public static void generarHongos(List<Hongo> hongos, Player jugador, GameImage spriteHongo) {
        int intentos = 0;
        while (hongos.size() < Configuraciones.Juego.HONGOS_INICIALES && intentos++ < 1200) {
            int columna = ThreadLocalRandom.current().nextInt(Configuraciones.Juego.COLUMNAS);
            int fila = ThreadLocalRandom.current().nextInt(2, Configuraciones.Juego.FILAS);
            double x = centroCelda(columna);
            double y = centroCelda(fila);
            Circle celda = new Circle(x, y, Configuraciones.Entidad.RADIO);
            if (Collision.overlaps(jugador.circulo(), celda)
                    || BuscadorColisiones.buscarHongoEnCelda(x, y, hongos) != null) continue;
            hongos.add(new Hongo(x, y, spriteHongo));
        }
    }

    public static void generarSaltarines(int cantidad, List<Hongo> hongos,
                                         List<InsectoSaltarin> saltarines,
                                         List<EntidadMovil> enemigos,
                                         List<GameObject> actualizaciones, GameImage sprite) {
        if (hongos.isEmpty()) return;
        for (int i = 0; i < cantidad; i++) {
            Hongo base = hongos.get(ThreadLocalRandom.current().nextInt(hongos.size()));
            InsectoSaltarin saltarin = new InsectoSaltarin(base, sprite, hongos);
            saltarines.add(saltarin);
            enemigos.add(saltarin);
            actualizaciones.add(saltarin);
        }
    }

    public static CabezaGuzano generarGusano(int oleada, List<Hongo> hongos,
                                              List<Guzano> nodos,
                                              GameImage spriteCabeza, GameImage spriteCuerpo) {
        int cantidad = Configuraciones.Juego.SEGMENTOS_INICIALES + Math.min(oleada - 1, 8);
        int columnas = Configuraciones.Juego.COLUMNAS;
        int columna = ThreadLocalRandom.current().nextInt(columnas);
        int direccion = CabezaGuzano.direccionInicialAleatoria();
        if (columna == 0) direccion = 1;
        if (columna == columnas - 1) direccion = -1;
        double x = centroCelda(columna);
        double y = Configuraciones.Entidad.RADIO;
        Hongo bloqueador = BuscadorColisiones.buscarHongoEnCelda(x, y, hongos);
        if (bloqueador != null) hongos.remove(bloqueador);
        return CabezaGuzano.crearFila(x, y, cantidad, spriteCabeza, spriteCuerpo,
                direccion, hongos, nodos);
    }

    private static double centroCelda(int celda) {
        return celda * Configuraciones.Entidad.DIAMETRO + Configuraciones.Entidad.RADIO;
    }
}
