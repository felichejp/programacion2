/** 
 * practica2/inicio/Asteroide.java
 */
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
     */
    public static List<Asteroide> crearOleadaInicial(
            int cantidad, Map<TamanoAsteroide, GameImage> sprites) {
        List<Asteroide> oleada = new ArrayList<>();
        if (cantidad <= 0 || sprites == null) {
            return oleada;
        }
        GameImage spriteGrande = sprites.get(TamanoAsteroide.GRANDE);
        double[][] puntosSeguros = {
            {150.0, 120.0},
            {650.0, 160.0},
            {200.0, 480.0},
            {620.0, 460.0}
        };
        double[] angulos = {35.0, 140.0, 225.0, 310.0};
        double centroX = EntidadMovil.ANCHO / 2.0;
        double centroY = EntidadMovil.ALTO / 2.0;

        for (int i = 0; i < cantidad; i++) {
            double[] base = puntosSeguros[i % puntosSeguros.length];
            double x = base[0];
            double y = base[1];
            if (Math.hypot(x - centroX, y - centroY) < 150.0) {
                x = 120.0;
                y = 100.0;
            }
            double rapidez = 1.1 + (i % 4) * 0.2;
            double[] vel = FisicaEspacial.velocidadEnAngulo(rapidez, angulos[i % angulos.length]);
            oleada.add(new Asteroide(x, y, vel[0], vel[1], TamanoAsteroide.GRANDE, spriteGrande));
        }
        return oleada;
    }

    /**
     * Pasos 5 y 6: Divide el asteroide según el ángulo de avance del disparo.
     */
    public List<Asteroide> dividirPorImpacto(
            Disparo disparo, Map<TamanoAsteroide, GameImage> sprites) {
        TamanoAsteroide hijo = tamano.siguienteTamano();
        if (hijo == null) {
            return List.of();
        }

        double anguloImpacto = FisicaEspacial.anguloDeVector(
                disparo.velocidadX(), disparo.velocidadY());
        double rapidezPadre = Math.hypot(velocidadX(), velocidadY());
        double rapidezHijo = Math.max(1.8, rapidezPadre * 1.2);
        double distanciaSeparacion = hijo.radio() * 1.15;
        GameImage spriteHijo = sprites != null ? sprites.get(hijo) : null;

        List<Asteroide> fragmentos = new ArrayList<>();
        for (double desvio : tamano.angulosFragmentacion()) {
            double anguloSalida = FisicaEspacial.normalizarAngulo(anguloImpacto + desvio);
            double[] dir = FisicaEspacial.vectorDireccion(anguloSalida);
            double hx = x() + dir[0] * distanciaSeparacion;
            double hy = y() + dir[1] * distanciaSeparacion;
            double[] velHijo = FisicaEspacial.velocidadEnAngulo(rapidezHijo, anguloSalida);
            fragmentos.add(new Asteroide(hx, hy, velHijo[0], velHijo[1], hijo, spriteHijo));
        }
        return fragmentos;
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
