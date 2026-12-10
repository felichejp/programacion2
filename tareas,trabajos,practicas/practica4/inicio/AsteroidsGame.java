

/**
 * Práctica 1: Ventana espacial con imagen de fondo y nave controlada con física 2D sin gravedad.
 */

/**
 * Práctica 2 (Sesiones 17 y 18): Disparos, List, Map, Iterator y fragmentación de asteroides.
 */

/**
 * Práctica 3: Choque elástico 2D entre asteroides con masa, vidas de la nave y escudo de reinicio.
 * Punto de partida que hereda la nave, disparos, asteroides y fragmentación completados en la Práctica 2.
 */

package inicio;

import gamelab.core.Game;
import gamelab.geometry.Collision;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Key;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Práctica 4: Genéricos (<T extends PowerUp>), Estrella de Vida y Ametralladora de 100 disparos.
 */
public final class AsteroidsGame extends Game {

    private final CargadorDeSprites cargador = new CargadorDeSprites();
    private final List<Disparo> disparos = new ArrayList<>();
    private final List<Asteroide> asteroides = new ArrayList<>();
    private final Map<TamanoAsteroide, GameImage> spritesAsteroide = new EnumMap<>(TamanoAsteroide.class);
    private final Map<TamanoAsteroide, Integer> destruidosPorTamano = new EnumMap<>(TamanoAsteroide.class);
    private final ContenedorPowerUps<PowerUp> powerUps = new ContenedorPowerUps<>();

    private GameImage fondo;
    private GameImage spriteDisparo;
    private GameImage spriteDisparoAmetralladora;
    private GameImage spriteEstrella;
    private GameImage spriteArmaEspecial;
    private Nave nave;
    private int framesSinAmetralladora;

    public AsteroidsGame() {
        super("Asteroids 2D - Practica 4", 800, 600);
    }

    @Override
    public void start() {
        fondo = cargador.cargarDecorativo("/sprites/fondo.png");
        GameImage spriteNave = cargador.cargarEsencial("/sprites/nave.png", "nave");
        spriteDisparo = cargador.cargarEsencial("/sprites/disparo.png", "disparo");
        spriteDisparoAmetralladora = cargador.cargarEsencial(
                "/sprites/disparo-ametralladora.png", "disparo ametralladora");
        spriteEstrella = cargador.cargarEsencial("/sprites/estrella.png", "estrella de vida");
        spriteArmaEspecial = cargador.cargarEsencial(
                "/sprites/arma-especial.png", "caja ametralladora");

        spritesAsteroide.put(
                TamanoAsteroide.GRANDE,
                cargador.cargarEsencial("/sprites/asteroide-grande.png", "asteroide grande"));
        spritesAsteroide.put(
                TamanoAsteroide.MEDIANO,
                cargador.cargarEsencial("/sprites/asteroide-mediano.png", "asteroide mediano"));
        spritesAsteroide.put(
                TamanoAsteroide.PEQUENO,
                cargador.cargarEsencial("/sprites/asteroide-pequeno.png", "asteroide pequeno"));

        nave = new Nave(EntidadMovil.ANCHO / 2.0, EntidadMovil.ALTO / 2.0, spriteNave);
        nave.fijarInput(input());

        asteroides.addAll(Asteroide.crearOleadaInicial(4, spritesAsteroide));
        powerUps.agregar(new EstrellaVida(240.0, 180.0, spriteEstrella));
        powerUps.agregar(new CajaAmetralladora(560.0, 200.0, spriteArmaEspecial));
    }

    @Override
    public void update() {
        if (input().isKeyPressed(Key.ESCAPE)) {
            stop();
            return;
        }
        if (nave.vidas() <= 0) {
            return;
        }
        nave.fijarInput(input());
        nave.update();

        Disparo disparo = nave.intentarDisparar(
                input().isKeyPressed(Key.SPACE),
                input().isKeyDown(Key.SPACE),
                spriteDisparo,
                spriteDisparoAmetralladora);
        if (disparo != null) {
            disparos.add(disparo);
        }

        // Actualiza power-ups, recolecta colisiones y controla reaparición de CajaAmetralladora
        powerUps.updateAll();
        powerUps.recolectarColisiones(nave);
        framesSinAmetralladora = CajaAmetralladora.actualizarReaparicion(
                framesSinAmetralladora, nave, powerUps, 620.0, 440.0, spriteArmaEspecial);

        Iterator<Disparo> itDisparo = disparos.iterator();
        while (itDisparo.hasNext()) {
            Disparo d = itDisparo.next();
            d.update();
            if (d.debeDesaparecer()) {
                itDisparo.remove();
            }
        }

        for (Asteroide a : asteroides) {
            a.update();
        }

        procesarRebotesEntreAsteroides();
        procesarColisionNaveAsteroides();
        procesarImpactosDisparos();
    }

    private void procesarRebotesEntreAsteroides() {
        for (int i = 0; i < asteroides.size(); i++) {
            Asteroide a = asteroides.get(i);
            for (int j = i + 1; j < asteroides.size(); j++) {
                Asteroide b = asteroides.get(j);
                if (Collision.overlaps(a.circulo(), b.circulo())) {
                    FisicaEspacial.rebotarAsteroides(a, b);
                }
            }
        }
    }

    private void procesarColisionNaveAsteroides() {
        if (!nave.tieneEscudo()) {
            for (Asteroide a : asteroides) {
                if (Collision.overlaps(nave.circulo(), a.circulo())) {
                    nave.recibirImpacto();
                    break;
                }
            }
        }
    }

    private void procesarImpactosDisparos() {
        List<Asteroide> nuevosFragmentos = new ArrayList<>();
        Iterator<Disparo> itDisparo = disparos.iterator();

        while (itDisparo.hasNext()) {
            Disparo d = itDisparo.next();
            Iterator<Asteroide> itAsteroide = asteroides.iterator();

            while (itAsteroide.hasNext()) {
                Asteroide a = itAsteroide.next();
                if (Collision.overlaps(d.circulo(), a.circulo())) {
                    itDisparo.remove();
                    itAsteroide.remove();
                    destruidosPorTamano.merge(a.tamano(), 1, Integer::sum);
                    nuevosFragmentos.addAll(a.dividirPorImpacto(d, spritesAsteroide));
                    break;
                }
            }
        }

        asteroides.addAll(nuevosFragmentos);
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (fondo != null) {
            canvas.drawImage(fondo, 0, 0, canvas.width(), canvas.height());
        } else {
            canvas.clear(Color.BLACK);
        }
        powerUps.drawAll(canvas);
        for (Disparo d : disparos) {
            d.draw(canvas);
        }
        for (Asteroide a : asteroides) {
            a.draw(canvas);
        }
        if (nave.vidas() > 0) {
            nave.draw(canvas);
        }
        canvas.setColor(Color.WHITE);
        canvas.drawText(
                String.format(
                        "VIDAS: %d | AMETRALLADORA: %d | ASTEROIDES: %d",
                        nave.vidas(), nave.municionEspecial(), asteroides.size()),
                16, 28, 16);
    }

    public static void main(String[] args) {
        new AsteroidsGame().run();
    }
}