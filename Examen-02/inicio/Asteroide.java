package inicio;

import gamelab.geometry.Circle;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Asteroide con tamaño, masa y división angular al ser impactado por un disparo.
 */
public final class Asteroide extends EntidadMovil {

    private static final Random AZAR = new Random();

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

    public Circle circulo() {
        return new Circle(x(), y(), tamano.radio());
    }

    /**
     * Genera la oleada inicial de asteroides GRANDE en zonas seguras
     * (al menos a 150 px del centro) y con velocidad no nula.
     */
    public static List<Asteroide> crearOleadaInicial(int cantidad, Map<TamanoAsteroide, GameImage> sprites) {
        List<Asteroide> oleada = new ArrayList<>();
        GameImage spriteGrande = sprites.get(TamanoAsteroide.GRANDE);

        while (oleada.size() < cantidad) {
            double x = AZAR.nextDouble() * ANCHO;
            double y = AZAR.nextDouble() * ALTO;

            if (Math.hypot(x - ANCHO / 2.0, y - ALTO / 2.0) < 150.0) {
                continue;
            }

            double rapidez = 0.6 + AZAR.nextDouble() * 1.2;
            double angulo = AZAR.nextDouble() * 360.0;
            double[] v = FisicaEspacial.velocidadEnAngulo(rapidez, angulo);

            oleada.add(new Asteroide(x, y, v[0], v[1], TamanoAsteroide.GRANDE, spriteGrande));
        }
        return oleada;
    }

    /**
     * Divide el asteroide según el ángulo de avance del disparo.
     * PEQUENO -> lista vacía (se destruye por completo).
     */
    public List<Asteroide> dividirPorImpacto(Disparo disparo, Map<TamanoAsteroide, GameImage> sprites) {
        TamanoAsteroide hijo = tamano.siguienteTamano();
        if (hijo == null) {
            return List.of();
        }

        double anguloImpacto = FisicaEspacial.anguloDeVector(disparo.velocidadX(), disparo.velocidadY());
        double rapidezPadre = Math.hypot(velocidadX(), velocidadY());
        double rapidezHijo = Math.max(1.8, rapidezPadre * 1.2);
        double separacion = hijo.radio() * 1.15;

        List<Asteroide> fragmentos = new ArrayList<>();
        for (double desvio : tamano.angulosFragmentacion()) {
            double anguloSalida = FisicaEspacial.normalizarAngulo(anguloImpacto + desvio);
            double[] u = FisicaEspacial.vectorDireccion(anguloSalida);
            double[] v = FisicaEspacial.velocidadEnAngulo(rapidezHijo, anguloSalida);

            fragmentos.add(new Asteroide(
                    x() + u[0] * separacion,
                    y() + u[1] * separacion,
                    v[0], v[1],
                    hijo,
                    sprites.get(hijo)));
        }
        return fragmentos;
    }

    /** Crea los (2 + numeroOleada) asteroides GRANDES de una oleada. */
    public static List<Asteroide> crearOleada(int numeroOleada, GameImage spriteGrande) {
        return crearOleadaConCantidad(2 + Math.max(1, numeroOleada), spriteGrande);
    }

    /** Crea exactamente 'cantidad' asteroides GRANDES (usado por la configuración). */
    public static List<Asteroide> crearOleadaConCantidad(int cantidad, GameImage spriteGrande) {
        List<Asteroide> generados = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            double x = (i % 2 == 0) ? 100.0 + i * 40.0 : 700.0 - i * 40.0;
            double y = 90.0 + (i * 110.0) % 420.0;
            double vx = (i % 2 == 0 ? 1.4 : -1.4);
            double vy = (i % 3 == 0 ? 1.2 : -1.1);
            generados.add(new Asteroide(x, y, vx, vy, TamanoAsteroide.GRANDE, spriteGrande));
        }
        return generados;
    }

    /**
     * Si la lista está vacía, avanza a la siguiente oleada, agrega los nuevos asteroides
     * y devuelve el nuevo número de oleada. Si aún quedan asteroides, devuelve oleadaActual.
     */
    public static int avanzarOleadaSiVacia(
            int oleadaActual,
            List<Asteroide> asteroides,
            GameImage spriteGrande) {
        if (!asteroides.isEmpty()) {
            return oleadaActual;
        }
        int siguiente = oleadaActual + 1;
        asteroides.addAll(crearOleada(siguiente, spriteGrande));
        return siguiente;
    }

    @Override
    public void update() {
        avanzarSegunVelocidad();
        envolverEnPantalla(radio());
        anguloVisual = FisicaEspacial.normalizarAngulo(anguloVisual + 0.8);
    }

    @Override
    public void draw(GameCanvas canvas) {
        canvas.drawImageRotated(sprite, x(), y(), anguloVisual);
    }
}