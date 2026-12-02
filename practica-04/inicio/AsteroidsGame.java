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
 * Práctica 4: uso de genéricos acotados (<T extends PowerUp>), vida extra y ametralladora.
 */
public final class AsteroidsGame extends Game {

    private final CargadorDeSprites cargador = new CargadorDeSprites();
    private final List<Disparo> disparos = new ArrayList<>();
    private final List<Asteroide> asteroides = new ArrayList<>();
    private final ContenedorPowerUps<PowerUp> powerUps = new ContenedorPowerUps<>();
    private final Map<TamanoAsteroide, GameImage> spritesAsteroide = new EnumMap<>(TamanoAsteroide.class);
    private final Map<TamanoAsteroide, Integer> destruidosPorTamano = new EnumMap<>(TamanoAsteroide.class);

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
        cargarRecursos();
        nave = new Nave(EntidadMovil.ANCHO * 0.5, EntidadMovil.ALTO * 0.5,
                cargador.cargarEsencial("/sprites/nave.png", "nave"));
        nave.fijarInput(input());
        poblarEscenarioInicial();
    }

    private void cargarRecursos() {
        fondo = cargador.cargarDecorativo("/sprites/fondo.png");
        spriteDisparo = cargador.cargarEsencial("/sprites/disparo.png", "disparo");
        spriteDisparoAmetralladora = cargador.cargarEsencial(
                "/sprites/disparo-ametralladora.png", "disparo ametralladora");
        spriteEstrella = cargador.cargarEsencial("/sprites/estrella.png", "estrella de vida");
        spriteArmaEspecial = cargador.cargarEsencial("/sprites/arma-especial.png", "caja ametralladora");

        spritesAsteroide.put(TamanoAsteroide.GRANDE,
                cargador.cargarEsencial("/sprites/asteroide-grande.png", "asteroide grande"));
        spritesAsteroide.put(TamanoAsteroide.MEDIANO,
                cargador.cargarEsencial("/sprites/asteroide-mediano.png", "asteroide mediano"));
        spritesAsteroide.put(TamanoAsteroide.PEQUENO,
                cargador.cargarEsencial("/sprites/asteroide-pequeno.png", "asteroide pequeno"));
    }

    private void poblarEscenarioInicial() {
        asteroides.add(new Asteroide(160, 180, 1.8, 0.9, TamanoAsteroide.GRANDE,
                spritesAsteroide.get(TamanoAsteroide.GRANDE)));
        asteroides.add(new Asteroide(320, 210, -1.6, -0.7, TamanoAsteroide.MEDIANO,
                spritesAsteroide.get(TamanoAsteroide.MEDIANO)));
        asteroides.add(new Asteroide(620, 420, -1.5, 1.4, TamanoAsteroide.GRANDE,
                spritesAsteroide.get(TamanoAsteroide.GRANDE)));
        asteroides.add(new Asteroide(540, 440, 2.2, -1.8, TamanoAsteroide.PEQUENO,
                spritesAsteroide.get(TamanoAsteroide.PEQUENO)));

        powerUps.agregar(new EstrellaVida(220.0, 320.0, spriteEstrella));
        powerUps.agregar(new CajaAmetralladora(580.0, 280.0, spriteArmaEspecial));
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

        Disparo proyectil = nave.intentarDisparar(
                input().isKeyPressed(Key.SPACE),
                input().isKeyDown(Key.SPACE),
                spriteDisparo,
                spriteDisparoAmetralladora);
        if (proyectil != null) {
            disparos.add(proyectil);
        }

        actualizarDisparos();
        asteroides.forEach(Asteroide::update);
        actualizarPowerUps();
        procesarRebotesEntreAsteroides();
        procesarColisionNaveAsteroides();
        procesarImpactosDisparos();
    }

    private void actualizarDisparos() {
        Iterator<Disparo> it = disparos.iterator();
        while (it.hasNext()) {
            Disparo d = it.next();
            d.update();
            if (d.debeDesaparecer()) {
                it.remove();
            }
        }
    }

    private void actualizarPowerUps() {
        powerUps.updateAll();
        powerUps.recolectarColisiones(nave);
        framesSinAmetralladora = CajaAmetralladora.actualizarReaparicion(
                framesSinAmetralladora, nave, powerUps, 580.0, 280.0, spriteArmaEspecial);
    }

    private void procesarRebotesEntreAsteroides() {
        int total = asteroides.size();
        for (int i = 0; i < total; i++) {
            for (int j = i + 1; j < total; j++) {
                Asteroide a = asteroides.get(i);
                Asteroide b = asteroides.get(j);
                if (Collision.overlaps(a.circulo(), b.circulo())) {
                    FisicaEspacial.rebotarAsteroides(a, b);
                }
            }
        }
    }

    private void procesarColisionNaveAsteroides() {
        if (nave.tieneEscudo()) {
            return;
        }
        for (Asteroide a : asteroides) {
            if (Collision.overlaps(nave.circulo(), a.circulo())) {
                nave.recibirImpacto();
                break;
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
        Iterator<Asteroide> it = asteroides.iterator();
        while (it.hasNext()) {
            Asteroide a = it.next();
            if (Collision.overlaps(disparo.circulo(), a.circulo())) {
                it.remove();
                return a;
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
        powerUps.drawAll(canvas);
        disparos.forEach(d -> d.draw(canvas));
        asteroides.forEach(a -> a.draw(canvas));
        if (nave.vidas() > 0) {
            nave.draw(canvas);
        }
        canvas.setColor(Color.WHITE);
        canvas.drawText(
                String.format("VIDAS: %d | MUNICION: %d | ASTEROIDES: %d",
                        nave.vidas(), nave.municionEspecial(), asteroides.size()),
                16, 28, 16);
    }

    public static void main(String[] args) {
        new AsteroidsGame().run();
    }
}
