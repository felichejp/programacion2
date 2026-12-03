package inicio;

import gamelab.geometry.Circle;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Asteroide con tamaño, masa y división angular al ser impactado por un disparo.
 */
public final class Asteroide extends EntidadMovil {

    public static final double DISTANCIA_SEGURA_SPAWN = 150.0;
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

    public Circle circulo() {
        return new Circle(x(), y(), tamano.radio());
    }

    public static List<Asteroide> crearOleadaInicial(int cantidad, Map<TamanoAsteroide, GameImage> sprites) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad inicial de asteroides no puede ser negativa: " + cantidad);
        }

        double[][] posicionesSeguras = {
            {150.0, 120.0},
            {650.0, 160.0},
            {200.0, 480.0},
            {620.0, 460.0}
        };
        double[][] velocidadesIniciales = {
            {1.5, 1.1},
            {-1.4, 1.2},
            {1.3, -1.4},
            {-1.5, -1.1}
        };

        double centroX = ANCHO / 2.0;
        double centroY = ALTO / 2.0;
        GameImage spriteGrande = sprites.get(TamanoAsteroide.GRANDE);
        List<Asteroide> oleada = new ArrayList<>();

        for (int i = 0; i < cantidad; i++) {
            double[] pos = posicionesSeguras[i % posicionesSeguras.length];
            double[] vel = velocidadesIniciales[i % velocidadesIniciales.length];

            double distanciaAlCentro = Math.hypot(pos[0] - centroX, pos[1] - centroY);
            if (distanciaAlCentro < DISTANCIA_SEGURA_SPAWN) {
                throw new IllegalStateException("Posición inicial dentro de zona segura: " + distanciaAlCentro);
            }

            oleada.add(new Asteroide(pos[0], pos[1], vel[0], vel[1], TamanoAsteroide.GRANDE, spriteGrande));
        }
        return oleada;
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
