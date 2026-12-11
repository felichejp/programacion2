import gamelab.core.Game;
import gamelab.geometry.Collision;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.input.Key;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Juego Centipede Arcade.
 * Administra la máquina de estados, el bucle polimórfico de entidades (updateAll/drawAll),
 * la recepción de eventos concurrentes y el HUD arcade.
 */
public final class CentipedeGame extends Game {

    private static final Path RUTA_CONFIG  = Path.of("data/config.properties");
    private static final Path RUTA_PARTIDA = Path.of("data/savegame.dat");
    private static final Path RUTA_RANKING = Path.of("data/ranking.csv");

    private ConfiguracionJuego config;
    private final RepositorioPartida repoPartida = new RepositorioPartida();
    private final RepositorioRankingArchivo repoRanking = new RepositorioRankingArchivo();
    private TablaRanking ranking = new TablaRanking();

    private final PlayField playField = new PlayField();
    private final Player player = new Player();

    /** Colección polimórfica única para enemigos dinámicos y efectos visuales. */
    private final List<EntidadCentipede> entidades = new ArrayList<>();

    private final BuzonEventos buzon = new BuzonEventos();
    private GeneradorEnemigosTask generadorTask;
    private AutoGuardadoTask autoGuardadoTask;

    private GameState state = GameState.MENU;
    private int score = 0;
    private int level = 1;
    private int enemiesDefeated = 0;
    private int stateTimer = 0;

    // Estado para captura de iniciales Arcade Top 5
    private boolean scoreSaved = false;
    private boolean enteringInitials = false;
    private final char[] arcadeInitials = {'A', 'A', 'A'};
    private int initialCursor = 0;

    private String mensajeEstado = "";
    private int mensajeTimer = 0;

    public CentipedeGame() {
        super("Centipede Arcade - Progra II", GameConstants.SCREEN_WIDTH, GameConstants.SCREEN_HEIGHT);
    }

    // =========================================================================
    // 1. CICLO DE INICIO Y PERSISTENCIA
    // =========================================================================

    @Override
    public void start() {
        Assets.init();
        config = ConfiguracionJuego.cargar(RUTA_CONFIG);
        try {
            if (!Files.exists(RUTA_CONFIG)) config.guardar(RUTA_CONFIG);
            ranking = repoRanking.cargar(RUTA_RANKING);
        } catch (IOException e) {
            System.err.println("Aviso inicializando datos: " + e.getMessage());
        }

        // Hilo productor de enemigos secundarios (daemon para cierre limpio)
        generadorTask = new GeneradorEnemigosTask(buzon, playField, 4500L);
        generadorTask.setPausado(true);
        Thread hiloGenerador = new Thread(generadorTask, "Centipede-EnemySpawner");
        hiloGenerador.setDaemon(true);
        hiloGenerador.start();

        // Hilo consumidor de autoguardado asíncrono en disco
        autoGuardadoTask = new AutoGuardadoTask(repoPartida, RUTA_PARTIDA, buzon);
        Thread hiloGuardado = new Thread(autoGuardadoTask, "Centipede-AsyncSaver");
        hiloGuardado.setDaemon(true);
        hiloGuardado.start();
    }

    private void iniciarNuevaPartida() {
        score = 0;
        level = 1;
        enemiesDefeated = 0;
        scoreSaved = false;
        enteringInitials = false;

        player.setLives(config.vidasIniciales());
        player.resetPosition();
        Assets.loadPaletteByLevel(level);
        playField.generateInitialField(42);
        spawnWave(level);

        state = GameState.PLAYING;
        generadorTask.setPausado(false);
    }

    private boolean continuarPartidaGuardada() {
        try {
            EstadoPartida saved = repoPartida.cargar(RUTA_PARTIDA);
            if (saved == null) return false;

            level = saved.nivel();
            score = saved.puntos();
            enemiesDefeated = saved.enemigosEliminados();
            scoreSaved = false;
            enteringInitials = false;

            player.setLives(saved.vidas());
            player.setPosition(saved.playerX(), saved.playerY());
            Assets.loadPaletteByLevel(level);

            playField.clear();
            for (EstadoPartida.DatoHongo h : saved.hongos()) {
                Mushroom m = new Mushroom(h.row(), h.col());
                m.restoreState(h.health(), h.poisoned());
                playField.setMushroom(m);
            }

            entidades.clear();
            for (EstadoPartida.DatoSegmento s : saved.segmentos()) {
                CentipedeSegment seg = new CentipedeSegment(s.x(), s.y(), s.isHead(), s.dirX(), s.speed());
                seg.setPoisonedDive(s.poisonedDive());
                entidades.add(seg);
            }

            state = GameState.PLAYING;
            generadorTask.setPausado(false);
            mostrarAviso("PARTIDA RESTAURADA (NV." + level + ")");
            return true;
        } catch (Exception e) {
            mostrarAviso("ERROR AL CARGAR PARTIDA");
            return false;
        }
    }

    private void guardarSnapshotActual() {
        EstadoPartida snapshot = EstadoPartida.capturar(
                level, score, enemiesDefeated, player, playField, filtrarSegmentosVivos());
        autoGuardadoTask.solicitarGuardado(snapshot);
    }

    private void registrarRecordFinal(String iniciales) {
        if (scoreSaved) return;
        scoreSaved = true;
        try {
            ranking.registrarTop(new RegistroPuntuacion(iniciales, score, level, enemiesDefeated), 5);
            repoRanking.guardar(RUTA_RANKING, ranking);
        } catch (IOException e) {
            System.err.println("Error guardando récord: " + e.getMessage());
        }
    }

    private void cerrarHilosYSalir() {
        if (generadorTask != null) generadorTask.detener();
        if (autoGuardadoTask != null) autoGuardadoTask.detener();
        stop();
    }

    // =========================================================================
    // 2. GENERACIÓN DE OLEADAS Y CONSULTAS POLIMÓRFICAS
    // =========================================================================

    public static int extraHeadsForLevel(int nivel) {
        if (nivel <= 1) return 0;
        return Math.min(16, 1 << (nivel - 1));
    }

    private void spawnWave(int nivel) {
        entidades.clear();
        double speed = Math.min(6.5, 2.5 + (nivel - 1) * 0.45);
        int length = Math.max(6, 12 - (nivel - 1));
        int extraHeads = extraHeadsForLevel(nivel);
        double topY = GameConstants.HUD_ROWS * GameConstants.CELL_SIZE;

        // Ciempiés principal
        entidades.addAll(CentipedeSegment.createChain(
                length, GameConstants.SCREEN_WIDTH / 2.0, topY, 1, speed));

        // Cabezas independientes adicionales según nivel
        if (extraHeads > 0) {
            double spacing = (double) (GameConstants.SCREEN_WIDTH - GameConstants.CELL_SIZE * 2) / (extraHeads + 1);
            for (int i = 0; i < extraHeads; i++) {
                int dir = (i % 2 == 0) ? 1 : -1;
                double sx = GameConstants.CELL_SIZE + spacing * (i + 1);
                entidades.add(new CentipedeSegment(sx, topY, true, dir, speed * 1.1));
            }
        }
    }

    private boolean hayEntidadDeTipo(Class<? extends EntidadCentipede> tipo) {
        for (EntidadCentipede e : entidades) {
            if (e.isAlive() && tipo.isInstance(e)) return true;
        }
        return false;
    }

    private List<CentipedeSegment> filtrarSegmentosVivos() {
        List<CentipedeSegment> vivos = new ArrayList<>();
        for (EntidadCentipede e : entidades) {
            if (e.isAlive() && e instanceof CentipedeSegment seg) vivos.add(seg);
        }
        return vivos;
    }

    // =========================================================================
    // 3. BUCLE PRINCIPAL Y ACTUALIZACIÓN POLIMÓRFICA (updateAll)
    // =========================================================================

    @Override
    public void update() {
        if (mensajeTimer > 0) mensajeTimer--;
        procesarEventosBuzon();

        switch (state) {
            case MENU         -> updateMenu();
            case PLAYING      -> updatePlaying();
            case PAUSED       -> updatePaused();
            case PLAYER_DYING -> updatePlayerDying();
            case LEVEL_CLEAR  -> updateLevelClear();
            case GAME_OVER    -> updateGameOver();
        }
    }

    /**
     * Despacha polimórficamente el update(playField) de todas las entidades activas,
     * verifica colisiones mortales contra el jugador y purga entidades destruidas.
     */
    private void updateAll() {
        for (EntidadCentipede e : entidades) {
            if (!e.isAlive()) continue;
            e.update(playField);

            // Solo las entidades hostiles (todas excepto efectos visuales) dañan al jugador
            if (e.isAlive() && !(e instanceof VisualEffect) && !player.isInvulnerable()
                    && Collision.overlaps(player.hitboxCircle(), e.hitboxCircle())) {
                activarMuerteJugador();
                return;
            }
        }
        entidades.removeIf(e -> !e.isAlive());
    }

    /** Actualiza únicamente efectos visuales durante transiciones de muerte o fin de ronda. */
    private void updateEffectsOnly() {
        for (EntidadCentipede e : entidades) {
            if (e.isAlive() && e instanceof VisualEffect) {
                e.update();
            }
        }
        entidades.removeIf(e -> !e.isAlive());
    }

    private void procesarEventosBuzon() {
        for (BuzonEventos.EventoJuego ev : buzon.extraerPendientes()) {
            if (ev.tipo() == BuzonEventos.TipoEvento.AUTOSAVE_COMPLETADO) {
                mostrarAviso("PROGRESO GUARDADO EN DISCO");
                continue;
            }
            if (state != GameState.PLAYING) continue;

            switch (ev.tipo()) {
                case SPAWN_SPIDER -> {
                    if (!hayEntidadDeTipo(Spider.class)) {
                        int dir = ev.param1();
                        double sx = (dir > 0) ? 0 : GameConstants.SCREEN_WIDTH - GameConstants.CELL_SIZE * 1.5;
                        int row = ThreadLocalRandom.current().nextInt(
                                GameConstants.HUD_ROWS + 7, GameConstants.PLAYER_ZONE_START_ROW);
                        entidades.add(new Spider(sx, row * GameConstants.CELL_SIZE, dir, level));
                    }
                }
                case SPAWN_FLEA -> {
                    if (!hayEntidadDeTipo(Flea.class)) {
                        entidades.add(new Flea(ev.param1(), level));
                    }
                }
                case SPAWN_SCORPION -> {
                    if (!hayEntidadDeTipo(Scorpion.class)) {
                        entidades.add(new Scorpion(ev.param1(), ev.param2(), level));
                    }
                }
                default -> {}
            }
        }
    }

    private void updatePlaying() {
        if (input().isKeyPressed(config.teclaPausa()) || input().isKeyPressed(Key.ESCAPE)) {
            state = GameState.PAUSED;
            generadorTask.setPausado(true);
            guardarSnapshotActual();
            return;
        }

        // Control y disparo del jugador
        double dx = 0, dy = 0;
        if (input().isKeyDown(config.teclaIzquierda()) || input().isKeyDown(Key.A)) dx -= GameConstants.PLAYER_SPEED;
        if (input().isKeyDown(config.teclaDerecha())   || input().isKeyDown(Key.D)) dx += GameConstants.PLAYER_SPEED;
        if (input().isKeyDown(config.teclaArriba())    || input().isKeyDown(Key.W)) dy -= GameConstants.PLAYER_SPEED;
        if (input().isKeyDown(config.teclaAbajo())     || input().isKeyDown(Key.S)) dy += GameConstants.PLAYER_SPEED;

        player.move(dx, dy, playField);
        if (input().isKeyDown(config.teclaDisparo())) player.shoot();
        player.update();

        // Proyectil activo
        Bullet bullet = player.activeBullet();
        if (bullet != null && bullet.isAlive()) {
            bullet.update();
            procesarColisionesBala(bullet);
        }

        // Actualización unificada de todas las entidades en escena
        updateAll();

        if (state == GameState.PLAYING && !hayEntidadDeTipo(CentipedeSegment.class)) {
            state = GameState.LEVEL_CLEAR;
            stateTimer = 75;
            generadorTask.setPausado(true);
        }
    }

    private void updateMenu() {
        if (input().isKeyPressed(Key.ESCAPE)) {
            cerrarHilosYSalir();
        } else if (input().isKeyPressed(Key.ENTER) || input().isKeyPressed(Key.SPACE)) {
            iniciarNuevaPartida();
        } else if (input().isKeyPressed(Key.C) && repoPartida.existePartidaGuardada(RUTA_PARTIDA)) {
            continuarPartidaGuardada();
        }
    }

    private void updatePaused() {
        if (input().isKeyPressed(config.teclaPausa()) || input().isKeyPressed(Key.ENTER)) {
            state = GameState.PLAYING;
            generadorTask.setPausado(false);
        } else if (input().isKeyPressed(Key.G)) {
            guardarSnapshotActual();
        } else if (input().isKeyPressed(Key.ESCAPE)) {
            guardarSnapshotActual();
            cerrarHilosYSalir();
        }
    }

    private void updatePlayerDying() {
        updateEffectsOnly();
        if (--stateTimer > 0) return;

        if (player.lives() <= 0) {
            state = GameState.GAME_OVER;
            generadorTask.setPausado(true);
            try { repoPartida.eliminarPartidaGuardada(RUTA_PARTIDA); } catch (IOException ignored) {}

            enteringInitials = ranking.calificaParaTop(score, 5);
            initialCursor = 0;
            arcadeInitials[0] = arcadeInitials[1] = arcadeInitials[2] = 'A';
        } else {
            score += playField.healAllMushrooms() * GameConstants.SCORE_MUSHROOM_HEAL;
            player.resetPosition();
            spawnWave(level);
            state = GameState.PLAYING;
            generadorTask.setPausado(false);
        }
    }

    private void updateLevelClear() {
        updateEffectsOnly();
        if (--stateTimer <= 0) {
            level++;
            Assets.loadPaletteByLevel(level);
            spawnWave(level);
            guardarSnapshotActual();
            state = GameState.PLAYING;
            generadorTask.setPausado(false);
        }
    }

    private void updateGameOver() {
        if (enteringInitials) {
            if (input().isKeyPressed(Key.UP) || input().isKeyPressed(Key.W)) {
                arcadeInitials[initialCursor] = (arcadeInitials[initialCursor] == 'Z')
                        ? 'A' : (char) (arcadeInitials[initialCursor] + 1);
            } else if (input().isKeyPressed(Key.DOWN) || input().isKeyPressed(Key.S)) {
                arcadeInitials[initialCursor] = (arcadeInitials[initialCursor] == 'A')
                        ? 'Z' : (char) (arcadeInitials[initialCursor] - 1);
            }
            if (input().isKeyPressed(Key.LEFT) || input().isKeyPressed(Key.A)) {
                initialCursor = (initialCursor + 2) % 3;
            } else if (input().isKeyPressed(Key.RIGHT) || input().isKeyPressed(Key.D)) {
                initialCursor = (initialCursor + 1) % 3;
            }
            if (input().isKeyPressed(Key.ENTER) || input().isKeyPressed(Key.SPACE)) {
                registrarRecordFinal(new String(arcadeInitials));
                enteringInitials = false;
            }
            return;
        }

        if (input().isKeyPressed(Key.ENTER) || input().isKeyPressed(Key.R)) {
            iniciarNuevaPartida();
        } else if (input().isKeyPressed(Key.ESCAPE)) {
            cerrarHilosYSalir();
        }
    }

    // =========================================================================
    // 4. RESOLUCIÓN DE IMPACTOS DEL PROYECTIL
    // =========================================================================

    private void procesarColisionesBala(Bullet bullet) {
        // 1. Impacto contra entidades activas en escena
        for (EntidadCentipede e : entidades) {
            if (!e.isAlive() || e instanceof VisualEffect) continue;
            if (!Collision.overlaps(bullet.hitboxCircle(), e.hitboxCircle())) continue;

            bullet.destroy();
            if (e instanceof CentipedeSegment seg) {
                score += seg.isHead() ? GameConstants.SCORE_CENTIPEDE_HEAD : GameConstants.SCORE_CENTIPEDE_BODY;
                enemiesDefeated++;
                entidades.add(new VisualEffect(seg.x(), seg.y(), VisualEffect.Type.ENEMY_EXPLOSION));
                seg.splitAndDestroy(playField);
            } else if (e instanceof Spider s) {
                s.destroy();
                enemiesDefeated++;
                int pts = s.calculateScore(player);
                score += pts;
                entidades.add(new VisualEffect(s.x(), s.y(), VisualEffect.Type.ENEMY_EXPLOSION));
                VisualEffect.Type tag = (pts == 900) ? VisualEffect.Type.SCORE_900
                        : (pts == 600) ? VisualEffect.Type.SCORE_600 : VisualEffect.Type.SCORE_300;
                entidades.add(new VisualEffect(s.x(), s.y() - 16, tag));
            } else if (e instanceof Flea f) {
                if (f.takeDamage()) {
                    score += GameConstants.SCORE_FLEA;
                    enemiesDefeated++;
                    entidades.add(new VisualEffect(f.x(), f.y(), VisualEffect.Type.ENEMY_EXPLOSION));
                }
            } else if (e instanceof Scorpion sc) {
                sc.destroy();
                score += GameConstants.SCORE_SCORPION;
                enemiesDefeated++;
                entidades.add(new VisualEffect(sc.x(), sc.y(), VisualEffect.Type.ENEMY_EXPLOSION));
            }
            return;
        }

        // 2. Impacto contra hongos de la cuadrícula
        int row = PlayField.worldToRow(bullet.centerY());
        int col = PlayField.worldToCol(bullet.centerX());
        Mushroom m = playField.getMushroomAt(row, col);
        if (m != null && m.isAlive()) {
            bullet.destroy();
            m.takeDamage();
            if (!m.isAlive()) {
                playField.removeMushroom(row, col);
                score += GameConstants.SCORE_MUSHROOM_DESTROY;
            }
        }
    }

    private void activarMuerteJugador() {
        entidades.add(new VisualEffect(player.x(), player.y(), VisualEffect.Type.PLAYER_EXPLOSION));
        player.loseLife();
        state = GameState.PLAYER_DYING;
        stateTimer = 65;
        generadorTask.setPausado(true);
    }

    private void mostrarAviso(String texto) {
        this.mensajeEstado = texto;
        this.mensajeTimer = 120;
    }

    // =========================================================================
    // 5. RENDERIZADO POLIMÓRFICO (drawAll) Y PANTALLAS ARCADE
    // =========================================================================

    @Override
    public void draw(GameCanvas canvas) {
        canvas.clear(Color.BLACK);

        canvas.setColor(new Color(35, 35, 55));
        double zoneY = GameConstants.PLAYER_ZONE_START_ROW * GameConstants.CELL_SIZE;
        canvas.drawLine(0, zoneY, GameConstants.SCREEN_WIDTH, zoneY);

        if (state != GameState.MENU) {
            drawAll(canvas);
        }

        drawHud(canvas);
        if (mensajeTimer > 0) {
            drawWideArcadeText(canvas, mensajeEstado, 16, 48, 13, Color.YELLOW);
        }

        switch (state) {
            case MENU        -> drawMenuOverlay(canvas);
            case PAUSED      -> drawPauseOverlay(canvas);
            case LEVEL_CLEAR -> drawWideArcadeText(canvas, "OLEADA " + level + " COMPLETADA!", 195, 360, 24, Color.GREEN);
            case GAME_OVER   -> drawGameOverOverlay(canvas);
            default          -> {}
        }
    }

    /** Renderiza el campo de hongos, todas las entidades dinámicas y al jugador. */
    private void drawAll(GameCanvas canvas) {
        for (Mushroom m : playField.allMushrooms()) {
            m.draw(canvas);
        }
        for (EntidadCentipede e : entidades) {
            if (e.isAlive()) e.draw(canvas);
        }
        if (state != GameState.PLAYER_DYING && state != GameState.GAME_OVER) {
            player.draw(canvas);
            if (player.activeBullet() != null) {
                player.activeBullet().draw(canvas);
            }
        }
    }

    private Color getHudColorByLevel(int nivel) {
        return switch ((Math.max(1, nivel) - 1) % 6) {
            case 0  -> new Color(255, 55, 55);
            case 1  -> new Color(55, 255, 95);
            case 2  -> new Color(55, 225, 255);
            case 3  -> new Color(255, 230, 50);
            case 4  -> new Color(255, 75, 235);
            default -> new Color(255, 145, 40);
        };
    }

    private void drawWideArcadeText(GameCanvas canvas, String text, double x, double y, int size, Color color) {
        canvas.setColor(new Color(25, 25, 35));
        canvas.drawText(text, x + 2, y + 2, size);
        canvas.setColor(color);
        canvas.drawText(text, x, y, size);
        canvas.drawText(text, x + 1, y, size);
    }

    private void drawHud(GameCanvas canvas) {
        Color hudColor = getHudColorByLevel(level);
        int highScore = Math.max(score, ranking.highestScore());

        drawWideArcadeText(canvas, String.format(Locale.US, "%06d", score), 16, 28, 19, hudColor);

        if (Assets.playerReady != null) {
            int vidas = Math.max(0, player.lives());
            double iconSize = GameConstants.CELL_SIZE * 1.25;
            for (int i = 0; i < vidas; i++) {
                canvas.drawImage(Assets.playerReady, 118 + i * (iconSize + 2), 6, iconSize, iconSize);
            }
        }

        drawWideArcadeText(canvas, String.format(Locale.US, "HI %06d", highScore),
                (GameConstants.SCREEN_WIDTH / 2.0) - 58, 28, 19, hudColor);
        drawWideArcadeText(canvas, String.format(Locale.US, "NV.%02d", level),
                GameConstants.SCREEN_WIDTH - 110, 28, 19, hudColor);
    }

    private void drawMenuOverlay(GameCanvas canvas) {
        Color hudColor = getHudColorByLevel(level);
        drawWideArcadeText(canvas, "CENTIPEDE ARCADE", 190, 210, 32, Color.GREEN);
        drawWideArcadeText(canvas, "[ ENTER ]  NUEVA PARTIDA", 215, 295, 18, Color.WHITE);

        if (repoPartida.existePartidaGuardada(RUTA_PARTIDA)) {
            drawWideArcadeText(canvas, "[ C ]  CONTINUAR PARTIDA GUARDADA", 170, 335, 18, Color.YELLOW);
        }

        String controles = "CONTROLES: " + config.teclaIzquierda() + "/" + config.teclaDerecha() + "/"
                + config.teclaArriba() + "/" + config.teclaAbajo()
                + "  |  DISPARO: " + config.teclaDisparo() + "  |  PAUSA: " + config.teclaPausa();
        drawWideArcadeText(canvas, controles, 95, 415, 13, hudColor);
        drawWideArcadeText(canvas, "[ ESC ] SALIR", 285, 450, 14, Color.RED);
    }

    private void drawPauseOverlay(GameCanvas canvas) {
        drawWideArcadeText(canvas, "JUEGO EN PAUSA", 240, 290, 26, Color.YELLOW);
        drawWideArcadeText(canvas, "[ " + config.teclaPausa() + " / ENTER ]  REANUDAR", 220, 345, 16, Color.WHITE);
        drawWideArcadeText(canvas, "[ G ]  GUARDAR PARTIDA AHORA", 220, 380, 16, Color.GREEN);
        drawWideArcadeText(canvas, "[ ESC ]  GUARDAR Y SALIR", 220, 415, 16, Color.RED);
    }

    private void drawGameOverOverlay(GameCanvas canvas) {
        Color hudColor = getHudColorByLevel(level);
        drawWideArcadeText(canvas, "GAME OVER", 245, 135, 32, Color.RED);
        drawWideArcadeText(canvas, String.format(Locale.US, "SCORE FINAL: %06d", score), 220, 175, 18, Color.WHITE);

        if (enteringInitials) {
            drawWideArcadeText(canvas, "NUEVO HIGH SCORE! INGRESA TUS INICIALES", 125, 215, 16, Color.YELLOW);
            for (int i = 0; i < 3; i++) {
                Color letterColor = (i == initialCursor) ? Color.YELLOW : hudColor;
                drawWideArcadeText(canvas, String.valueOf(arcadeInitials[i]), 285 + i * 42, 265, 30, letterColor);
                if (i == initialCursor) {
                    canvas.setColor(Color.YELLOW);
                    canvas.fillRectangle(285 + i * 42, 271, 22, 3);
                }
            }
            drawWideArcadeText(canvas, "[ W/S ] LETRA   [ A/D ] MOVER   [ ENTER ] CONFIRMAR", 130, 302, 13, Color.WHITE);
        }

        int tableStartY = enteringInitials ? 345 : 230;
        drawWideArcadeText(canvas, "TOP 5 HIGH SCORES", 230, tableStartY, 18, hudColor);

        List<RegistroPuntuacion> top = ranking.top(5);
        for (int i = 0; i < top.size(); i++) {
            RegistroPuntuacion reg = top.get(i);
            String row = String.format(Locale.US, "%d.  %-3s   %06d   NV.%02d",
                    i + 1, reg.callsign(), reg.puntos(), reg.nivelAlcanzado());
            drawWideArcadeText(canvas, row, 200, tableStartY + 34 + i * 28, 16, (i == 0) ? Color.YELLOW : Color.WHITE);
        }

        if (!enteringInitials) {
            drawWideArcadeText(canvas, "[ ENTER ] JUGAR DE NUEVO    |    [ ESC ] SALIR", 145, tableStartY + 195, 15, Color.GREEN);
        }
    }

    public static void main(String[] args) {
        new CentipedeGame().run();
    }
}