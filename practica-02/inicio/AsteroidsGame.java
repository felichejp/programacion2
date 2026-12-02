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
 * Práctica 2: gestión de proyectiles, colecciones de asteroides y fragmentación por impacto.
 */
public final class AsteroidsGame extends Game {

    private final CargadorDeSprites cargador = new CargadorDeSprites();
    private final List<Disparo> disparos = new ArrayList<>();
    private final List<Asteroide> asteroides = new ArrayList<>();
    private final Map<TamanoAsteroide, GameImage> spritesAsteroide = new EnumMap<>(TamanoAsteroide.class);
    private final Map<TamanoAsteroide, Integer> destruidosPorTamano = new EnumMap<>(TamanoAsteroide.class);

    private GameImage fondo;
    private GameImage spriteDisparo;
    private Nave nave;

    public AsteroidsGame() {
        super("Asteroids 2D - Practica 2", 800, 600);
    }

    @Override
    public void start() {
        cargarRecursos();
        nave = new Nave(EntidadMovil.ANCHO * 0.5, EntidadMovil.ALTO * 0.5,
                cargador.cargarEsencial("/sprites/nave.png", "nave"));
        nave.fijarInput(input());
        asteroides.addAll(Asteroide.crearOleadaInicial(4, spritesAsteroide));
    }

    private void cargarRecursos() {
        fondo = cargador.cargarDecorativo("/sprites/fondo.png");
        spriteDisparo = cargador.cargarEsencial("/sprites/disparo.png", "disparo");
        spritesAsteroide.put(TamanoAsteroide.GRANDE,
                cargador.cargarEsencial("/sprites/asteroide-grande.png", "asteroide grande"));
        spritesAsteroide.put(TamanoAsteroide.MEDIANO,
                cargador.cargarEsencial("/sprites/asteroide-mediano.png", "asteroide mediano"));
        spritesAsteroide.put(TamanoAsteroide.PEQUENO,
                cargador.cargarEsencial("/sprites/asteroide-pequeno.png", "asteroide pequeno"));
    }

    @Override
    public void update() {
        if (input().isKeyPressed(Key.ESCAPE)) {
            stop();
            return;
        }
        nave.fijarInput(input());
        nave.update();
        if (input().isKeyPressed(Key.SPACE)) {
            Disparo proyectil = nave.crearDisparoDesdePunta(spriteDisparo);
            if (proyectil != null) {
                disparos.add(proyectil);
            }
        }
        actualizarDisparos();
        asteroides.forEach(Asteroide::update);
        procesarImpactosDisparos();
    }

    private void actualizarDisparos() {
        Iterator<Disparo> it = disparos.iterator();
        while (it.hasNext()) {
            Disparo disparo = it.next();
            disparo.update();
            if (disparo.debeDesaparecer()) {
                it.remove();
            }
        }
    }

    private void procesarImpactosDisparos() {
        List<Asteroide> fragmentos = new ArrayList<>();
        Iterator<Disparo> itDisparo = disparos.iterator();
        while (itDisparo.hasNext()) {
            Disparo disparo = itDisparo.next();
            Asteroide impactado = extraerAsteroideImpactado(disparo);
            if (impactado != null) {
                itDisparo.remove();
                destruidosPorTamano.merge(impactado.tamano(), 1, Integer::sum);
                fragmentos.addAll(impactado.dividirPorImpacto(disparo, spritesAsteroide));
            }
        }
        asteroides.addAll(fragmentos);
    }

    private Asteroide extraerAsteroideImpactado(Disparo disparo) {
        Iterator<Asteroide> itAsteroide = asteroides.iterator();
        while (itAsteroide.hasNext()) {
            Asteroide asteroide = itAsteroide.next();
            if (Collision.overlaps(disparo.circulo(), asteroide.circulo())) {
                itAsteroide.remove();
                return asteroide;
            }
        }
        return null;
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (fondo != null) {
            canvas.drawImage(fondo, 0, 0, canvas.width(), canvas.height());
        } else {
            canvas.clear(Color.BLACK);
        }
        disparos.forEach(d -> d.draw(canvas));
        asteroides.forEach(a -> a.draw(canvas));
        nave.draw(canvas);
        dibujarMarcador(canvas);
    }

    private void dibujarMarcador(GameCanvas canvas) {
        int grandes = destruidosPorTamano.getOrDefault(TamanoAsteroide.GRANDE, 0);
        int medianos = destruidosPorTamano.getOrDefault(TamanoAsteroide.MEDIANO, 0);
        int pequenos = destruidosPorTamano.getOrDefault(TamanoAsteroide.PEQUENO, 0);
        canvas.setColor(Color.WHITE);
        canvas.drawText(
                String.format("ASTEROIDES: %d | DESTRUIDOS G:%d M:%d P:%d",
                        asteroides.size(), grandes, medianos, pequenos),
                16, 28, 16);
    }

    public static void main(String[] args) {
        new AsteroidsGame().run();
    }
}
