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

    /**
     * Paso 4: Genera la oleada inicial de asteroides de tamaño GRANDE para poblar el juego.
     * Requisitos:
     * - Generar exactamente 'cantidad' asteroides de tamaño GRANDE.
     * - Cada asteroide debe nacer a una distancia segura del centro (400, 300) donde inicia la nave
     *   (al menos a 150 px de distancia).
     * - Cada asteroide debe tener una velocidad inicial no nula.
     */
    public static List<Asteroide> crearOleadaInicial(int cantidad, Map<TamanoAsteroide, GameImage> sprites) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad inicial de asteroides no puede ser negativa: " + cantidad);
        }

        // Puntos iniciales distribuidos en los 4 cuadrantes, fuera de la zona de seguridad del centro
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

            // Garantiza el invariante de distancia segura respecto a la nave en el centro
            double distanciaAlCentro = Math.hypot(pos[0] - centroX, pos[1] - centroY);
            if (distanciaAlCentro < DISTANCIA_SEGURA_SPAWN) {
                throw new IllegalStateException("Posición inicial dentro de zona segura: " + distanciaAlCentro);
            }

            oleada.add(new Asteroide(pos[0], pos[1], vel[0], vel[1], TamanoAsteroide.GRANDE, spriteGrande));
        }
        return oleada;
    }

    /**
     * Paso 5 y 6: Divide el asteroide según el ángulo de avance del disparo:
     * - GRANDE -> 3 MEDIANO en +45, +180 y -45 grados.
     * - MEDIANO -> 2 PEQUENO en +60 y -60 grados.
     * - PEQUENO -> lista vacía (se destruye por completo).
     */
    public List<Asteroide> dividirPorImpacto(Disparo disparo, Map<TamanoAsteroide, GameImage> sprites) {
        TamanoAsteroide hijo = tamano.siguienteTamano();
        if (hijo == null) {
            return List.of();
        }

        double anguloImpacto = FisicaEspacial.anguloDeVector(disparo.velocidadX(), disparo.velocidadY());
        double rapidezPadre = Math.hypot(velocidadX(), velocidadY());
        double rapidezHijo = Math.max(RAPIDEZ_MINIMA_FRAGMENTO, rapidezPadre * FACTOR_RAPIDEZ_FRAGMENTO);
        // Desplazamiento radial para evitar que los fragmentos nazcan traslapados en el centro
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
        // Paso 3: Envuelve toroidalmente usando el radio propio de este asteroide
        envolverEnPantalla(radio());
        anguloVisual = FisicaEspacial.normalizarAngulo(anguloVisual + VELOCIDAD_ROTACION_VISUAL);
    }

    @Override
    public void draw(GameCanvas canvas) {
        canvas.drawImageRotated(sprite, x(), y(), anguloVisual);
    }
}