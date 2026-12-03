package inicio;

import gamelab.core.Game;
import gamelab.geometry.Collision;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Key;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Práctica 5 (Sesiones 20, 22 y 23): Puntuación diferencial, Comparable, Comparator,
 * persistencia CSV con try-con-recursos, oleadas progresivas y ConfiguracionJuego.
 */
public final class AsteroidsGame extends Game {

    private static final Path ARCHIVO_RECORDS = Path.of("records.csv");
    private static final Path ARCHIVO_CONFIG = Path.of("config.txt");

    private final CargadorDeSprites cargador = new CargadorDeSprites();
    private final RepositorioRankingArchivo repositorioRanking = new RepositorioRankingArchivo();
    private final List<Disparo> disparos = new ArrayList<>();
    private final List<Asteroide> asteroides = new ArrayList<>();
    private final ContenedorPowerUps<PowerUp> powerUps = new ContenedorPowerUps<>();
    private final Map<TamanoAsteroide, GameImage> spritesAsteroide = new EnumMap<>(TamanoAsteroide.class);
    private final Map<TamanoAsteroide, Integer> destruidosPorTamano = new EnumMap<>(TamanoAsteroide.class);

    private TablaRanking ranking = new TablaRanking();
    private ConfiguracionJuego config = ConfiguracionJuego.porDefecto();
    private GameImage fondo;
    private GameImage spriteDisparo;
    private GameImage spriteDisparoAmetralladora;
    private GameImage spriteEstrella;
    private GameImage spriteArmaEspecial;
    private Nave nave;

    private String callsignJugador = "HAL-01";
    private int puntuacionActual;
    private int totalAsteroidesDestruidos;
    private int oleadaActual = 1;
    private int framesSinAmetralladora;
    private boolean recordGuardadoEnGameOver;

    public AsteroidsGame() {
        super("Asteroids 2D - Practica 5", 800, 600);
    }

    @Override
    public void start() {
        fondo = cargador.cargarDecorativo("/sprites/fondo.png");
        GameImage spriteNave = cargador.cargarEsencial("/sprites/nave.png", "nave");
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

        // =========================================================================
        // === RETO PARA CASA: Integración de ConfiguracionJuego desde config.txt ===
        // =========================================================================
        config = ConfiguracionJuego.cargar(ARCHIVO_CONFIG);

        nave = new Nave(EntidadMovil.ANCHO / 2.0, EntidadMovil.ALTO / 2.0, spriteNave);
        nave.fijarVidas(config.vidasIniciales());
        nave.fijarInput(input());

        asteroides.clear();
        asteroides.addAll(Asteroide.crearOleadaInicial(config.asteroidesIniciales(), spritesAsteroide));

        powerUps.agregar(new EstrellaVida(220.0, 320.0, spriteEstrella));
        powerUps.agregar(new CajaAmetralladora(
                580.0, 280.0, spriteArmaEspecial, PowerUp.DURACION_EN_PANTALLA, config.municionAmetralladora()));
        // =========================================================================

        try {
            ranking = repositorioRanking.cargar(ARCHIVO_RECORDS);
        } catch (IOException e) {
            ranking = new TablaRanking();
        }
    }

    @Override
    public void update() {
        if (input().isKeyPressed(Key.ESCAPE)) {
            stop();
            return;
        }
        if (nave.vidas() <= 0) {
            if (!recordGuardadoEnGameOver) {
                guardarRecordFinal();
                recordGuardadoEnGameOver = true;
            }
            return;
        }

        nave.fijarInput(input());
        nave.update();

        Disparo nuevo = nave.intentarDisparar(
                input().isKeyPressed(Key.SPACE),
                input().isKeyDown(Key.SPACE),
                spriteDisparo,
                spriteDisparoAmetralladora);
        if (nuevo != null) {
            disparos.add(nuevo);
        }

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

        powerUps.updateAll();
        powerUps.recolectarColisiones(nave);
        framesSinAmetralladora = CajaAmetralladora.actualizarReaparicion(
                framesSinAmetralladora, nave, powerUps, 580.0, 280.0, spriteArmaEspecial);

        procesarRebotesEntreAsteroides();
        procesarColisionNaveAsteroides();
        procesarImpactosDisparos();

        // Paso 7: Avance automático a la siguiente oleada progresiva si se despeja la pantalla
        oleadaActual = Asteroide.avanzarOleadaSiVacia(
                oleadaActual, asteroides, spritesAsteroide.get(TamanoAsteroide.GRANDE));
    }

    private void guardarRecordFinal() {
        ranking.registrar(new RegistroPuntuacion(callsignJugador, puntuacionActual, totalAsteroidesDestruidos));
        try {
            repositorioRanking.guardar(ARCHIVO_RECORDS, ranking);
        } catch (IOException ignorado) {
            // Si no se puede escribir en disco, el récord se conserva en memoria
        }
    }

    private void procesarRebotesEntreAsteroides() {
        for (int i = 0; i < asteroides.size(); i++) {
            for (int j = i + 1; j < asteroides.size(); j++) {
                Asteroide a = asteroides.get(i);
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
                    puntuacionActual += a.puntos(); // GRANDE=20, MEDIANO=50, PEQUENO=100
                    totalAsteroidesDestruidos++;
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
                String.format("PUNTOS: %d | VIDAS: %d | OLEADA: %d | MUNICION: %d",
                        puntuacionActual, nave.vidas(), oleadaActual, nave.municionEspecial()),
                16, 28, 16);

        if (nave.vidas() <= 0) {
            canvas.setColor(Color.RED);
            canvas.drawText("GAME OVER - TOP RECORDS (records.csv)", 230, 220, 22);
            canvas.setColor(Color.WHITE);
            List<RegistroPuntuacion> mejores = ranking.top(5);
            for (int i = 0; i < mejores.size(); i++) {
                RegistroPuntuacion r = mejores.get(i);
                canvas.drawText(
                        String.format("%d. %-8s  %5d pts  (%d ast.)",
                                i + 1, r.callsign(), r.puntos(), r.asteroidesDestruidos()),
                        260, 260 + i * 28, 16);
            }
        }
    }

    public static void main(String[] args) {
        new AsteroidsGame().run();
    }
}
