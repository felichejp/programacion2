package inicio;

import gamelab.geometry.Circle;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Asteroide espacial con rotación visual, escala física y fragmentación tras recibir impactos.
 */
public final class Asteroide extends EntidadMovil {

    private static final double RADIO_SEGURO_INICIAL = 220.0;
    private static final double RAPIDEZ_MINIMA_HIJO = 1.8;
    private static final double FACTOR_ACELERACION_HIJO = 1.2;
    private static final double FACTOR_SEPARACION_NACIMIENTO = 1.15;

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
     * Genera una oleada de asteroides GRANDES distribuidos en anillo alrededor del centro
     * para garantizar distancia segura respecto a la posición inicial de la nave.
     */
    public static List<Asteroide> crearOleadaInicial(int cantidad, Map<TamanoAsteroide, GameImage> sprites) {
        List<Asteroide> oleada = new ArrayList<>(Math.max(0, cantidad));
        if (cantidad <= 0) {
            return oleada;
        }
        GameImage spriteGrande = sprites.get(TamanoAsteroide.GRANDE);
        double centroX = ANCHO * 0.5;
        double centroY = ALTO * 0.5;
        double pasoAngular = 360.0 / cantidad;

        for (int i = 0; i < cantidad; i++) {
            double anguloPos = 35.0 + i * pasoAngular;
            double[] dirPos = FisicaEspacial.vectorDireccion(anguloPos);
            double posX = centroX + dirPos[0] * RADIO_SEGURO_INICIAL;
            double posY = centroY + dirPos[1] * RADIO_SEGURO_INICIAL;

            double rapidez = 1.5 + (i % 3) * 0.25;
            double anguloVel = anguloPos + 115.0;
            double[] vel = FisicaEspacial.velocidadEnAngulo(rapidez, anguloVel);
            oleada.add(new Asteroide(posX, posY, vel[0], vel[1], TamanoAsteroide.GRANDE, spriteGrande));
        }
        return oleada;
    }

    /**
     * Fragmenta el asteroide al ser golpeado por un proyectil según las reglas de su tamaño.
     */
    public List<Asteroide> dividirPorImpacto(Disparo disparo, Map<TamanoAsteroide, GameImage> sprites) {
        TamanoAsteroide tamanoSiguiente = tamano.siguienteTamano();
        if (tamanoSiguiente == null) {
            return List.of();
        }
        double anguloProyectil = FisicaEspacial.anguloDeVector(disparo.velocidadX(), disparo.velocidadY());
        double rapidezActual = Math.hypot(velocidadX(), velocidadY());
        double rapidezFragmento = Math.max(RAPIDEZ_MINIMA_HIJO, rapidezActual * FACTOR_ACELERACION_HIJO);
        double radioSeparacion = tamanoSiguiente.radio() * FACTOR_SEPARACION_NACIMIENTO;
        GameImage spriteFragmento = sprites.get(tamanoSiguiente);

        double[] desvios = tamano.angulosFragmentacion();
        List<Asteroide> fragmentos = new ArrayList<>(desvios.length);
        for (double desvio : desvios) {
            double orientacion = FisicaEspacial.normalizarAngulo(anguloProyectil + desvio);
            fragmentos.add(crearFragmento(orientacion, rapidezFragmento, radioSeparacion, tamanoSiguiente, spriteFragmento));
        }
        return fragmentos;
    }

    private Asteroide crearFragmento(
            double orientacion,
            double rapidez,
            double radioSeparacion,
            TamanoAsteroide escala,
            GameImage imagen) {
        double[] offset = FisicaEspacial.velocidadEnAngulo(radioSeparacion, orientacion);
        double[] velocidad = FisicaEspacial.velocidadEnAngulo(rapidez, orientacion);
        return new Asteroide(
                x() + offset[0],
                y() + offset[1],
                velocidad[0],
                velocidad[1],
                escala,
                imagen);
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
