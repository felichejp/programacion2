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
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.EnumMap;
import java.util.Map;

/**
 * Proyecto Final: Breakout Galáctico con nave horizontal, grupos de enemigos
 * que disparan,
 * niveles de dificultad creciente, mejoras polimórficas, hilos sincronizados y
 * ranking CSV.
 */
public final class BreakoutGalacticoGame extends Game {

    private static final String CALLSIGN_JUGADOR = "JUG-01";
    private static final Path ARCHIVO_CONFIG = Path.of("config.txt");
    private static final Path ARCHIVO_RECORDS = Path.of("records_breakout.csv");
    private static final long INTERVALO_GENERADOR_MS = 18000L;
    private static final double PROBABILIDAD_DROP_BLINDADO = 0.06;
    private static final double PROBABILIDAD_DROP_COMANDANTE = 0.14;
    private static final int BAJAS_MINIMAS_ENTRE_MEJORAS = 5;
    private static final int COOLDOWN_ENTRE_MEJORAS_FRAMES = 480; // 8 segundos a 60 FPS

    private final CargadorDeSprites cargador = new CargadorDeSprites();
    private final List<Disparo> disparos = new ArrayList<>();
    private final ContenedorPowerUps<PowerUp> powerUps = new ContenedorPowerUps<>();
    private final Map<TipoEnemigo, GameImage> spritesEnemigo = new EnumMap<>(TipoEnemigo.class);
    private final RepositorioRankingArchivo repositorioRanking = new RepositorioRankingArchivo();
    private final BuzonEspacial buzon = new BuzonEspacial();

    private TablaRanking ranking = new TablaRanking();
    private ConfiguracionJuego config = ConfiguracionJuego.porDefecto();

    private GameImage fondo;
    private GameImage spriteDisparo;
    private GameImage spriteDisparoAmetralladora;
    private GameImage spriteEstrella;
    private GameImage spriteArmaEspecial;

    private NaveJugador nave;
    private GrupoEnemigos grupoEnemigos;
    private GeneradorPowerUps generador;
    private Thread hiloGenerador;

    private int puntos;
    private int enemigosEliminados;
    private int disparosRealizados;
    private int nivel = 1;
    private int bajasDesdeUltimaMejora;
    private int cooldownMejoraFrames;
    private boolean pausado;
    private boolean recordRegistrado;

    public BreakoutGalacticoGame() {
        super("Breakout Galactico - Proyecto Final", 800, 600);
    }

    @Override
    public void start() {
        config = ConfiguracionJuego.cargar(ARCHIVO_CONFIG);

        fondo = cargador.cargarDecorativo("/sprites/fondo.png");
        GameImage spriteNave = cargador.cargarEsencial("/sprites/nave.png", "nave");
        spriteDisparo = cargador.cargarEsencial("/sprites/disparo.png", "disparo");
        spriteDisparoAmetralladora = cargador.cargarEsencial(
                "/sprites/disparo-ametralladora.png", "disparo ametralladora");
        spriteEstrella = cargador.cargarEsencial("/sprites/estrella.png", "estrella");
        spriteArmaEspecial = cargador.cargarEsencial("/sprites/arma-especial.png", "arma especial");
        spritesEnemigo.put(TipoEnemigo.EXPLORADOR,
                cargador.cargarEsencial("/sprites/enemigo-explorador.png", "enemigo explorador"));
        spritesEnemigo.put(TipoEnemigo.BLINDADO,
                cargador.cargarEsencial("/sprites/enemigo-blindado.png", "enemigo blindado"));
        spritesEnemigo.put(TipoEnemigo.COMANDANTE,
                cargador.cargarEsencial("/sprites/enemigo-comandante.png", "enemigo comandante"));

        try {
            ranking = repositorioRanking.cargar(ARCHIVO_RECORDS);
        } catch (IOException e) {
            ranking = new TablaRanking();
        }
        if (ranking.top(1).isEmpty()) {
            ranking.registrar(new RegistroPuntuacion("ACE-01", 1200, 24));
            ranking.registrar(new RegistroPuntuacion("NEO-02", 750, 15));
        }

        nave = new NaveJugador(EntidadMovil.ANCHO / 2.0, NaveJugador.Y_INICIAL, spriteNave);
        nave.fijarVidas(config.vidasIniciales());
        nave.fijarInput(input());

        iniciarNivel(nivel);

        generador = new GeneradorPowerUps(
                buzon, spriteEstrella, spriteArmaEspecial, INTERVALO_GENERADOR_MS,
                config.municionAmetralladora());
        hiloGenerador = new Thread(generador, "GeneradorPowerUps");
        hiloGenerador.setDaemon(true);
        hiloGenerador.start();
    }

    private void iniciarNivel(int numeroNivel) {
        disparos.clear();
        grupoEnemigos = GrupoEnemigos.crearParaNivel(
                numeroNivel, config.columnasIniciales(), spritesEnemigo);
    }

    @Override
    public void update() {
        if (input().isKeyPressed(Key.ESCAPE)) {
            detenerGenerador();
            stop();
            return;
        }

        if (nave.vidas() <= 0) {
            if (!recordRegistrado) {
                detenerGenerador();
                String callsign = ValidadorPiloto.esCallsignValido(CALLSIGN_JUGADOR)
                        ? CALLSIGN_JUGADOR
                        : "JUG-01";
                ranking.registrar(new RegistroPuntuacion(callsign, puntos, enemigosEliminados));
                try {
                    repositorioRanking.guardar(ARCHIVO_RECORDS, ranking);
                } catch (IOException ignored) {
                }
                recordRegistrado = true;
            }
            return;
        }

        if (input().isKeyPressed(Key.P)) {
            pausado = !pausado;
        }

        if (pausado) {
            buzon.extraerPendientes();
            return;
        }

        for (PowerUp recibido : buzon.extraerPendientes()) {
            powerUps.agregar(recibido);
        }

        nave.fijarInput(input());
        nave.update();

        Disparo disparoJugador = nave.intentarDisparar(
                input().isKeyPressed(Key.SPACE),
                input().isKeyDown(Key.SPACE),
                spriteDisparo,
                spriteDisparoAmetralladora);
        if (disparoJugador != null) {
            disparos.add(disparoJugador);
            disparosRealizados++;
        }

        grupoEnemigos.actualizarMovimiento();
        disparos.addAll(grupoEnemigos.intentarDisparosEnemigos(
                nivel, nave.x(), nave.y(), spriteDisparo));

        powerUps.updateAll();
        powerUps.recolectarColisiones(nave);
        if (cooldownMejoraFrames > 0) {
            cooldownMejoraFrames--;
        }

        actualizarDisparos();
        procesarColisionesDisparos();
        procesarColisionFormacionConNave();

        if (grupoEnemigos.estaVacio()) {
            nivel++;
            iniciarNivel(nivel);
        }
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

    private void procesarColisionesDisparos() {
        Iterator<Disparo> itDisparo = disparos.iterator();
        while (itDisparo.hasNext()) {
            Disparo d = itDisparo.next();
            if (d.esDelJugador()) {
                Iterator<Enemigo> itEnemigo = grupoEnemigos.iterator();
                while (itEnemigo.hasNext()) {
                    Enemigo enemigo = itEnemigo.next();
                    if (Collision.overlaps(d.circulo(), enemigo.rectangulo())) {
                        itDisparo.remove();
                        if (enemigo.recibirDano(d.dano())) {
                            itEnemigo.remove();
                            puntos += enemigo.tipo().puntos() * nivel;
                            enemigosEliminados++;
                            bajasDesdeUltimaMejora++;
                            soltarMejoraOpcional(enemigo);
                        }
                        break;
                    }
                }
            } else if (Collision.overlaps(d.circulo(), nave.rectangulo())) {
                itDisparo.remove();
                nave.recibirImpacto();
            }
        }
    }

    private void procesarColisionFormacionConNave() {
        double limiteInvasion = nave.y() - NaveJugador.ALTO_NAVE / 2.0;
        if (grupoEnemigos.alcanzoLinea(limiteInvasion)) {
            nave.recibirImpacto();
            grupoEnemigos.subirFormacion(60.0);
        }
    }

    private void soltarMejoraOpcional(Enemigo enemigo) {
        if (cooldownMejoraFrames > 0 || bajasDesdeUltimaMejora < BAJAS_MINIMAS_ENTRE_MEJORAS) {
            return;
        }
        double probabilidad = switch (enemigo.tipo()) {
            case EXPLORADOR -> 0.0;
            case BLINDADO -> PROBABILIDAD_DROP_BLINDADO;
            case COMANDANTE -> PROBABILIDAD_DROP_COMANDANTE;
        };
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        if (rng.nextDouble() >= probabilidad) {
            return;
        }
        double roll = rng.nextDouble();
        PowerUp mejora;
        if (roll < 0.15) {
            mejora = new EstrellaVida(enemigo.x(), enemigo.y(), spriteEstrella);
        } else if (roll < 0.50) {
            mejora = new CajaAmetralladora(
                    enemigo.x(), enemigo.y(), spriteArmaEspecial, config.municionAmetralladora());
        } else {
            mejora = new MejoraEscudo(enemigo.x(), enemigo.y(), null);
        }
        mejora.fijarVelocidad(rng.nextDouble(-1.4, 1.4), PowerUp.RAPIDEZ_CAIDA_DEFECTO);
        powerUps.agregar(mejora);
        bajasDesdeUltimaMejora = 0;
        cooldownMejoraFrames = COOLDOWN_ENTRE_MEJORAS_FRAMES;
    }

    private void detenerGenerador() {
        if (generador != null) {
            generador.detener();
        }
    }

    private double calcularPrecision() {
        if (disparosRealizados <= 0) {
            return 0.0;
        }
        return Math.min(100.0, (enemigosEliminados * 100.0) / disparosRealizados);
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (fondo != null) {
            canvas.drawImage(fondo, 0, 0, canvas.width(), canvas.height());
        } else {
            canvas.clear(Color.BLACK);
        }

        powerUps.drawAll(canvas);
        grupoEnemigos.drawAll(canvas);
        for (Disparo d : disparos) {
            d.draw(canvas);
        }
        if (nave.vidas() > 0) {
            nave.draw(canvas);
        }

        canvas.setColor(Color.WHITE);
        canvas.drawText(
                String.format("NIVEL: %d | PUNTOS: %d | VIDAS: %d | MUNICION: %d | ENEMIGOS: %d",
                        nivel, puntos, nave.vidas(), nave.municionEspecial(),
                        grupoEnemigos.activos().size()),
                16, 28, 16);

        String resumen = FormateadorMarcador.formatearResumen(
                Locale.US, CALLSIGN_JUGADOR, puntos, calcularPrecision());
        canvas.drawText(resumen, 16, 50, 14);

        if (pausado && nave.vidas() > 0) {
            canvas.setColor(Color.YELLOW);
            canvas.drawText("PAUSA (Pulsa P para continuar)", 240, 310, 22);
        }

        if (nave.vidas() <= 0) {
            canvas.setColor(Color.YELLOW);
            canvas.drawText("GAME OVER - TOP RANKING:", 250, 220, 22);
            List<RegistroPuntuacion> mejores = ranking.top(5);
            for (int i = 0; i < mejores.size(); i++) {
                canvas.drawText((i + 1) + ". " + mejores.get(i), 250, 260 + i * 28, 16);
            }
        }
    }

    public static void main(String[] args) {
        new BreakoutGalacticoGame().run();
    }
}
