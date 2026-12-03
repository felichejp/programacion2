package inicio;

import gamelab.geometry.Circle;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Asteroide con tamaño, masa, fragmentación angular y generación de oleadas progresivas (Práctica 5).
 */
public final class Asteroide extends EntidadMovil {

    private static final int BASE_ASTEROIDES_OLEADA = 2;
    private static final double FACTOR_SEPARACION_FRAGMENTO = 1.15;
    private static final double RAPIDEZ_MINIMA_FRAGMENTO = 1.8;
    private static final double FACTOR_RAPIDEZ_FRAGMENTO = 1.2;
    private static final double VELOCIDAD_ROTACION_VISUAL = 0.8;

    private final TamanoAsteroide tamano;
    private final GameImage sprite;
    private double anguloVisual;

    public Asteroide(
            double x,
            double y,
            double vx,
            double vy,
            TamanoAsteroide tamano,
            GameImage sprite) {
        super(x, y, vx, vy);
        this.tamano = tamano;
        this.sprite = sprite;
    }

    public TamanoAsteroide tamano() {
        return tamano;
    }

    public double radio() {
        return tamano.radio();
    }

    public double masa() {
        return tamano.masa();
    }

    public int puntos() {
        return tamano.puntos();
    }

    public Circle circulo() {
        return new Circle(x(), y(), tamano.radio());
    }

    public static List<Asteroide> crearOleadaInicial(int cantidad, Map<TamanoAsteroide, GameImage> sprites) {
        return crearOleadaPorCantidad(cantidad, sprites.get(TamanoAsteroide.GRANDE));
    }

    /**
     * Genera la oleada indicada con (2 + numeroOleada) asteroides GRANDE en zonas seguras.
     */
    public static List<Asteroide> crearOleada(int numeroOleada, GameImage spriteGrande) {
        int cantidad = BASE_ASTEROIDES_OLEADA + Math.max(1, numeroOleada);
        return crearOleadaPorCantidad(cantidad, spriteGrande);
    }

    private static List<Asteroide> crearOleadaPorCantidad(int cantidad, GameImage spriteGrande) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad de asteroides no puede ser negativa: " + cantidad);
        }

        List<Asteroide> oleada = new ArrayList<>();
        double[][] posiciones = {
            {120.0, 100.0},
            {680.0, 100.0},
            {120.0, 500.0},
            {680.0, 500.0},
            {400.0, 80.0},
            {400.0, 520.0},
            {100.0, 300.0},
            {700.0, 300.0}
        };
        double[][] velocidades = {
            {1.5, 1.1},
            {-1.4, 1.2},
            {1.3, -1.4},
            {-1.5, -1.1},
            {1.6, 0.9},
            {-1.6, -0.9},
            {1.2, 1.5},
            {-1.2, -1.5}
        };
        for (int i = 0; i < cantidad; i++) {
            double[] pos = posiciones[i % posiciones.length];
            double[] vel = velocidades[i % velocidades.length];
            oleada.add(new Asteroide(pos[0], pos[1], vel[0], vel[1], TamanoAsteroide.GRANDE, spriteGrande));
        }
        return oleada;
    }

    /**
     * Paso 7: Si la lista de asteroides está vacía, avanza a la siguiente oleada (oleadaActual + 1),
     * puebla la lista con crearOleada(siguiente, spriteGrande) (2 + siguiente asteroides GRANDE)
     * y devuelve el nuevo número de oleada. Si aún quedan asteroides, devuelve oleadaActual.
     */
    public static int avanzarOleadaSiVacia(
            int oleadaActual,
            List<Asteroide> asteroides,
            GameImage spriteGrande) {
        if (asteroides == null) {
            throw new IllegalArgumentException("La lista de asteroides no puede ser nula.");
        }
        if (!asteroides.isEmpty()) {
            return oleadaActual;
        }
        int siguiente = oleadaActual + 1;
        asteroides.addAll(crearOleada(siguiente, spriteGrande));
        return siguiente;
    }

    public List<Asteroide> dividirPorImpacto(Disparo disparo, Map<TamanoAsteroide, GameImage> sprites) {
        TamanoAsteroide hijo = tamano.siguienteTamano();
        if (hijo == null) {
            return List.of();
        }
        double anguloImpacto = FisicaEspacial.anguloDeVector(disparo.velocidadX(), disparo.velocidadY());
        double rapidezPadre = Math.hypot(velocidadX(), velocidadY());
        double rapidezHijo = Math.max(RAPIDEZ_MINIMA_FRAGMENTO, rapidezPadre * FACTOR_RAPIDEZ_FRAGMENTO);
        double distanciaSeparacion = hijo.radio() * FACTOR_SEPARACION_FRAGMENTO;
        GameImage spriteHijo = sprites.get(hijo);

        List<Asteroide> fragmentos = new ArrayList<>();
        for (double desvio : tamano.angulosFragmentacion()) {
            double anguloSalida = FisicaEspacial.normalizarAngulo(anguloImpacto + desvio);
            double[] direccion = FisicaEspacial.vectorDireccion(anguloSalida);
            double nuevoX = x() + direccion[0] * distanciaSeparacion;
            double nuevoY = y() + direccion[1] * distanciaSeparacion;
            double[] velocidadHijo = FisicaEspacial.velocidadEnAngulo(rapidezHijo, anguloSalida);
            fragmentos.add(new Asteroide(nuevoX, nuevoY, velocidadHijo[0], velocidadHijo[1], hijo, spriteHijo));
        }
        return fragmentos;
    }

    @Override
    public void update() {
        avanzarSegunVelocidad();
        envolverEnPantalla(radio());
        anguloVisual = FisicaEspacial.normalizarAngulo(anguloVisual + VELOCIDAD_ROTACION_VISUAL);
    }

    @Override
    public void draw(GameCanvas canvas) {
        canvas.drawImageRotated(sprite, x(), y(), anguloVisual);
    }
}
