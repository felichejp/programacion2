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
import java.util.Locale;
import java.util.Map;

/**
 * Práctica 6: formato regional con Locale, validación regex, productor en hilo separado
 * y buzón sincronizado para power-ups.
 */
public final class AsteroidsGame extends Game {

    private static final String CALLSIGN_JUGADOR = "JUG-01";
    private static final long INTERVALO_GENERADOR_MS = 4000L;

    private final CargadorDeSprites cargador = new CargadorDeSprites();
    private final List<Disparo> disparos = new ArrayList<>();
    private final List<Asteroide> asteroides = new ArrayList<>();
    private final ContenedorPowerUps<PowerUp> powerUps = new ContenedorPowerUps<>();
    private final Map<TamanoAsteroide, GameImage> spritesAsteroide = new EnumMap<>(TamanoAsteroide.class);
    private final TablaRanking ranking = new TablaRanking();
    private final BuzonEspacial buzon = new BuzonEspacial(5);

    private GameImage fondo;
    private GameImage spriteNave;
    private GameImage spriteDisparo;
    private GameImage spriteDisparoAmetralladora;
    private GameImage spriteEstrella;
    private GameImage spriteArmaEspecial;
    private Nave nave;
    private GeneradorPowerUps generador;
    private Thread hiloGenerador;

    private int puntos;
    private int asteroidesDestruidos;
    private int disparosRealizados;
    private int oleada = 1;
    private boolean recordRegistrado;

    public AsteroidsGame() {
        super("Asteroids 2D - Practica 6", 800, 600);
    }

    @Override
    public void start() {
        cargarRecursos();
        cargarMarcadoresBase();

        nave = new Nave(EntidadMovil.ANCHO * 0.5, EntidadMovil.ALTO * 0.5, spriteNave);
        nave.fijarInput(input());
        iniciarOleada(oleada);
        iniciarHiloGenerador();
    }

    private void cargarRecursos() {
        fondo = cargador.cargarDecorativo("/sprites/fondo.png");
        spriteNave = cargador.cargarEsencial("/sprites/nave.png", "nave");
        spriteDisparo = cargador.cargarEsencial("/sprites/disparo.png", "disparo");
        spriteDisparoAmetralladora = cargador.cargarEsencial(
                "/sprites/disparo-ametralladora.png", "disparo ametralladora");
        spriteEstrella = cargador.cargarEsencial("/sprites/estrella.png", "estrella");
        spriteArmaEspecial = cargador.cargarEsencial("/sprites/arma-especial.png", "arma especial");

        spritesAsteroide.put(TamanoAsteroide.GRANDE,
                cargador.cargarEsencial("/sprites/asteroide-grande.png", "asteroide grande"));
        spritesAsteroide.put(TamanoAsteroide.MEDIANO,
                cargador.cargarEsencial("/sprites/asteroide-mediano.png", "asteroide mediano"));
        spritesAsteroide.put(TamanoAsteroide.PEQUENO,
                cargador.cargarEsencial("/sprites/asteroide-pequeno.png", "asteroide pequeno"));
    }

    private void cargarMarcadoresBase() {
        ranking.registrar(new RegistroPuntuacion("ACE-01", 600, 12));
        ranking.registrar(new RegistroPuntuacion("NEO-02", 350, 7));
    }

    private void iniciarHiloGenerador() {
        detenerGenerador();
        generador = new GeneradorPowerUps(buzon, spriteEstrella, spriteArmaEspecial, INTERVALO_GENERADOR_MS);
        hiloGenerador = new Thread(generador, "generador-powerups");
        hiloGenerador.setDaemon(true);
        hiloGenerador.start();
    }

    private void iniciarOleada(int numeroOleada) {
        asteroides.addAll(Asteroide.crearOleada(numeroOleada, spritesAsteroide.get(TamanoAsteroide.GRANDE)));
        powerUps.agregar(new EstrellaVida(220.0, 300.0, spriteEstrella));
        powerUps.agregar(new CajaAmetralladora(580.0, 300.0, spriteArmaEspecial));
    }

    @Override
    public void update() {
        if (input().isKeyPressed(Key.ESCAPE)) {
            detenerGenerador();
            stop();
            return;
        }
        drenarBuzonPowerUps();

        if (nave.vidas() <= 0) {
            registrarFinDePartida();
            if (input().isKeyPressed(Key.R)) {
                reiniciarPartida();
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
            disparosRealizados++;
        }

        powerUps.updateAll();
        powerUps.recolectarColisiones(nave);
        actualizarDisparos();
        asteroides.forEach(Asteroide::update);
        procesarRebotesEntreAsteroides();
        procesarColisionNaveAsteroides();
        procesarImpactosDisparos();

        if (asteroides.isEmpty()) {
            oleada++;
            iniciarOleada(oleada);
        }
    }

    private void detenerGenerador() {
        if (generador != null) {
            generador.detener();
        }
        if (hiloGenerador != null && hiloGenerador.isAlive()) {
            hiloGenerador.interrupt();
            try {
                hiloGenerador.join(100L);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void reiniciarPartida() {
        detenerGenerador();
        disparos.clear();
        asteroides.clear();
        powerUps.limpiar();
        buzon.extraerPendientes();

        puntos = 0;
        asteroidesDestruidos = 0;
        disparosRealizados = 0;
        oleada = 1;
        recordRegistrado = false;

        nave = new Nave(EntidadMovil.ANCHO * 0.5, EntidadMovil.ALTO * 0.5, spriteNave);
        nave.fijarInput(input());
        iniciarOleada(oleada);
        iniciarHiloGenerador();
    }

    private void drenarBuzonPowerUps() {
        for (PowerUp item : buzon.extraerPendientes()) {
            powerUps.agregar(item);
        }
    }

    private void registrarFinDePartida() {
        if (recordRegistrado) {
            return;
        }
        detenerGenerador();
        String callsign = ValidadorPiloto.esCallsignValido(CALLSIGN_JUGADOR)
                ? CALLSIGN_JUGADOR
                : "JUG-01";
        ranking.registrar(new RegistroPuntuacion(callsign, puntos, asteroidesDestruidos));
        recordRegistrado = true;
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
                puntos += impactado.puntos();
                asteroidesDestruidos++;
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

    private double calcularPrecision() {
        if (disparosRealizados <= 0) {
            return 0.0;
        }
        return Math.min(100.0, (asteroidesDestruidos * 100.0) / disparosRealizados);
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
                String.format("PUNTOS: %d | VIDAS: %d | MUNICION: %d | OLEADA: %d",
                        puntos, nave.vidas(), nave.municionEspecial(), oleada),
                16, 28, 16);

        String resumen = FormateadorMarcador.formatearResumen(
                Locale.US, CALLSIGN_JUGADOR, puntos, calcularPrecision());
        if (resumen != null && !resumen.isBlank()) {
            canvas.drawText(resumen, 16, 50, 14);
        }

        canvas.drawText(
                String.format("BUZON | Depositados: %d | Descartados: %d",
                        buzon.totalDepositados(), buzon.totalDescartados()),
                16, 70, 14);

        if (nave.vidas() <= 0) {
            dibujarGameOver(canvas);
        }
    }

    private void dibujarGameOver(GameCanvas canvas) {
        canvas.setColor(Color.YELLOW);
        canvas.drawText("GAME OVER - TOP RANKING:", 260, 220, 22);
        List<RegistroPuntuacion> mejores = ranking.top(5);
        for (int i = 0; i < mejores.size(); i++) {
            canvas.drawText((i + 1) + ". " + mejores.get(i), 260, 260 + i * 28, 16);
        }
        canvas.setColor(Color.WHITE);
        canvas.drawText("Presiona R para reiniciar", 260, 270 + mejores.size() * 28, 16);
    }

    public static void main(String[] args) {
        new AsteroidsGame().run();
    }
}
