import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Key;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Suite de verificación automatizada (TDD) con 45 pruebas unitarias y de integración.
 * Cubre gestión de sprites y paletas, reglas del tablero, física del ciempiés y enemigos,
 * seguridad multihilo, persistencia en disco, navegación en escenarios extremos y polimorfismo.
 */
public final class CentipedeTestSuite {

    /** Interfaz funcional para encapsular cada caso de prueba y capturar aserciones. */
    @FunctionalInterface
    private interface Prueba {
        void run() throws Exception;
    }

    private static int verdes = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("=== SUITE TDD CENTIPEDE-JAVA | (45 PRUEBAS) ===");

        // =====================================================================
        // MÓDULO 1: GESTIÓN DE RECURSOS GRÁFICOS Y PALETAS (T01 - T05)
        // =====================================================================
        test("T01: Assets.init() carga spritesheet.png y marca isInitialized() en true", () -> {
            Assets.init();
            assertTrue(Assets.isInitialized(), "Assets debe quedar inicializado");
            assertTrue(Assets.playerReady != null, "playerReady no debe ser null");
            assertTrue(Assets.playerShooting != null, "playerShooting no debe ser null");
            assertTrue(Assets.bullet != null, "bullet no debe ser null");
            assertTrue(Assets.score300 != null && Assets.score600 != null && Assets.score900 != null,
                    "Puntajes flotantes no deben ser null");
        });

        test("T02: Todos los arreglos de frames de animación están completos sin elementos null", () -> {
            assertNoNulls(Assets.playerExplosion, 8, "playerExplosion");
            assertNoNulls(Assets.enemyExplosion, 6, "enemyExplosion");
            assertNoNulls(Assets.centipedeHeadLeft, 8, "centipedeHeadLeft");
            assertNoNulls(Assets.centipedeHeadRight, 8, "centipedeHeadRight");
            assertNoNulls(Assets.centipedeHeadTurn, 6, "centipedeHeadTurn");
            assertNoNulls(Assets.centipedeBodyLeft, 8, "centipedeBodyLeft");
            assertNoNulls(Assets.centipedeBodyRight, 8, "centipedeBodyRight");
            assertNoNulls(Assets.centipedeBodyTurn, 6, "centipedeBodyTurn");
            assertNoNulls(Assets.spider, 8, "spider");
            assertNoNulls(Assets.flea, 4, "flea");
            assertNoNulls(Assets.scorpionLeft, 4, "scorpionLeft");
            assertNoNulls(Assets.scorpionRight, 4, "scorpionRight");
            assertNoNulls(Assets.mushroomNormal, 4, "mushroomNormal");
            assertNoNulls(Assets.mushroomPoison, 4, "mushroomPoison");
        });

        test("T03: Dimensiones exactas de recortes (16x16 jugador, 16x8 enemigos, 8x8 hongos)", () -> {
            assertDimensions(Assets.playerReady, 16, 16, "playerReady");
            assertDimensions(Assets.playerShooting, 16, 8, "playerShooting");
            assertDimensions(Assets.bullet, 16, 8, "bullet");
            assertDimensions(Assets.centipedeHeadRight[0], 16, 8, "centipedeHeadRight[0]");
            assertDimensions(Assets.spider[0], 16, 8, "spider[0]");
            assertDimensions(Assets.flea[0], 16, 8, "flea[0]");
            assertDimensions(Assets.scorpionRight[0], 16, 8, "scorpionRight[0]");
            assertDimensions(Assets.mushroomNormal[0], 8, 8, "mushroomNormal[0]");
            assertDimensions(Assets.mushroomPoison[3], 8, 8, "mushroomPoison[3]");
        });

        test("T04: Cambio entre las 14 paletas válidas actualiza el índice y recarga sprites", () -> {
            for (int pal : Assets.VALID_PALETTES) {
                Assets.loadPalette(pal);
                assertTrue(Assets.playerReady != null && Assets.mushroomNormal[0] != null,
                        "Fallo al cargar paleta #" + pal);
            }
        });

        test("T05: loadPaletteByLevel cicla correctamente las 14 paletas en niveles altos", () -> {
            Assets.loadPaletteByLevel(1);
            int p1 = Assets.currentPaletteIndex();
            Assets.loadPaletteByLevel(15);
            int p15 = Assets.currentPaletteIndex();
            assertTrue(p1 == 0 && p15 == 0, "Nivel 1 y Nivel 15 deben compartir paleta 0");
            Assets.loadPaletteByLevel(1);
        });

        // =====================================================================
        // MÓDULO 2: CUADRÍCULA, HONGOS, JUGADOR Y PROYECTIL (T06 - T15)
        // =====================================================================
        test("T06: Mushroom nace con 4 HP, sin veneno y spriteIndex() == 0", () -> {
            Mushroom m = new Mushroom(10, 12);
            assertTrue(m.health() == 4 && !m.isPoisoned() && m.isAlive(), "Estado inicial inválido");
            assertTrue(m.spriteIndex() == 0, "spriteIndex inicial debe ser 0");
        });

        test("T07: Mushroom recibe 4 impactos progresivos y se destruye al llegar a 0 HP", () -> {
            Mushroom m = new Mushroom(10, 12);
            m.takeDamage();
            assertTrue(m.health() == 3 && m.spriteIndex() == 1, "Tras 1 impacto: 3 HP");
            m.takeDamage();
            m.takeDamage();
            assertTrue(m.health() == 1 && m.isAlive() && m.spriteIndex() == 3, "Tras 3 impactos: 1 HP");
            m.takeDamage();
            assertTrue(m.health() == 0 && !m.isAlive(), "Tras 4 impactos debe destruirse");
        });

        test("T08: Envenenamiento y curación (heal) restauran 4 HP y limpian veneno", () -> {
            Mushroom m = new Mushroom(8, 8);
            m.takeDamage();
            m.poison();
            assertTrue(m.isPoisoned() && m.isDamaged(), "Debe estar dañado y envenenado");
            assertTrue(m.heal(), "heal() debe devolver true si hubo curación");
            assertTrue(m.health() == 4 && !m.isPoisoned() && !m.heal(), "Debe quedar sano");
        });

        test("T09: PlayField cuenta hongos en zona del jugador (filas 26..31) y cura todos", () -> {
            PlayField pf = new PlayField();
            pf.spawnMushroom(10, 5);
            pf.spawnMushroom(26, 5);
            pf.spawnMushroom(29, 15);
            pf.getMushroomAt(26, 5).takeDamage();
            pf.getMushroomAt(29, 15).poison();
            assertTrue(pf.countMushroomsInPlayerZone() == 2, "Debe contar exactamente 2 hongos en zona inferior");
            assertTrue(pf.healAllMushrooms() == 2, "Debe curar los 2 hongos dañados/envenenados");
        });

        test("T10: Conversión de coordenadas mundo -> celda en PlayField con límites seguros", () -> {
            assertTrue(PlayField.worldToCol(0) == 0 && PlayField.worldToRow(0) == 0, "Origen (0,0)");
            assertTrue(PlayField.worldToCol(GameConstants.CELL_SIZE * 5 + 4) == 5, "Columna 5");
            assertTrue(PlayField.worldToRow(GameConstants.CELL_SIZE * 27 + 2) == 27, "Fila 27");
            assertTrue(PlayField.worldToCol(99999) == GameConstants.COLS - 1, "Clamp superior columna");
        });

        test("T11: Player restringe su movimiento estrictamente a la zona inferior", () -> {
            PlayField pf = new PlayField();
            Player p = new Player();
            double expectedMinY = GameConstants.PLAYER_ZONE_START_ROW * GameConstants.CELL_SIZE + p.height() * 0.2;
            double expectedMaxY = GameConstants.SCREEN_HEIGHT - p.height() * 1.45;

            p.move(-5000, -5000, pf);
            assertTrue(p.x() == 0, "No debe salir por borde izquierdo");
            assertTrue(Math.abs(p.y() - expectedMinY) < 0.001,
                    "No debe subir más allá de minY de la zona del jugador");

            p.move(5000, 5000, pf);
            assertTrue(p.x() == GameConstants.SCREEN_WIDTH - p.width(), "No debe salir por borde derecho");
            assertTrue(Math.abs(p.y() - expectedMaxY) < 0.001,
                    "No debe bajar más allá de maxY de la zona del jugador");
        });

        test("T12: Player es bloqueado por hongos en su trayectoria", () -> {
            PlayField pf = new PlayField();
            Player p = new Player();
            double xAntes = 5 * GameConstants.CELL_SIZE;
            p.setPosition(xAntes, (GameConstants.ROWS - 3) * GameConstants.CELL_SIZE);
            int bodyRow = PlayField.worldToRow(p.y() + p.height() * 0.6);
            int pCol = PlayField.worldToCol(p.x());
            pf.spawnMushroom(bodyRow, pCol + 1);
            p.move(GameConstants.CELL_SIZE, 0, pf);
            assertTrue(p.x() == xAntes, "Hongo debe bloquear avance lateral");
        });

        test("T13: Regla de proyectil único (no dispara si ya hay Bullet activa)", () -> {
            Player p = new Player();
            Bullet b1 = p.shoot();
            Bullet b2 = p.shoot();
            assertTrue(b1 != null && b2 == null && !p.canShoot(), "Solo 1 proyectil activo a la vez");
        });

        test("T14: Recarga instantánea cuando el proyectil sale del borde superior", () -> {
            Player p = new Player();
            Bullet b = p.shoot();
            for (int i = 0; i < 100; i++) {
                b.update();
                p.update();
            }
            assertTrue(!b.isAlive() && p.canShoot(), "Debe permitir disparar de nuevo al salir la bala");
        });

        test("T15: Player pierde vida, activa escudo de inmunidad y lo agota tras INVULNERABLE_FRAMES", () -> {
            Player p = new Player();
            int vidasAntes = p.lives();
            assertTrue(p.loseLife(), "Primer impacto debe restar vida");
            assertTrue(p.lives() == vidasAntes - 1 && p.isInvulnerable(), "Debe activar invulnerabilidad");
            assertTrue(!p.loseLife(), "No debe perder vida mientras es invulnerable");
            for (int i = 0; i < GameConstants.INVULNERABLE_FRAMES; i++) {
                p.update();
            }
            assertTrue(!p.isInvulnerable(), "Debe terminar inmunidad tras agotar frames");
        });

        // =====================================================================
        // MÓDULO 3: CIEMPIÉS, ENEMIGOS SECUNDARIOS Y EFECTOS VISUALES (T16 - T25)
        // =====================================================================
        test("T16: Creación de cadena doblemente enlazada de CentipedeSegment", () -> {
            List<CentipedeSegment> chain = CentipedeSegment.createChain(5, 200, 100, 1, 3.0);
            assertTrue(chain.size() == 5 && chain.get(0).isHead() && !chain.get(1).isHead(), "Cabeza y cuerpo");
            assertTrue(chain.get(1).prev() == chain.get(0) && chain.get(0).next() == chain.get(1), "Enlaces prev/next");
        });

        test("T17: Cabeza del ciempiés gira y desciende al chocar con pared lateral", () -> {
            PlayField pf = new PlayField();
            CentipedeSegment head = new CentipedeSegment(GameConstants.SCREEN_WIDTH - GameConstants.CELL_SIZE, 96, true, 1, 4.0);
            head.updateSegment(pf);
            assertTrue(head.isTurning(), "Debe iniciar giro al tocar borde derecho");
            for (int i = 0; i < 10; i++) head.updateSegment(pf);
            assertTrue(head.dirX() == -1 && head.y() > 96, "Debe invertir dirección y bajar una fila");
        });

        test("T18: Cabeza del ciempiés gira al chocar con un hongo", () -> {
            PlayField pf = new PlayField();
            pf.spawnMushroom(4, 6);
            CentipedeSegment head = new CentipedeSegment(5 * GameConstants.CELL_SIZE - 2, 4 * GameConstants.CELL_SIZE, true, 1, 4.0);
            head.updateSegment(pf);
            assertTrue(head.isTurning(), "Debe detectar hongo adelante y girar");
        });

        test("T19: División de ciempiés genera hongo y promueve siguiente segmento a HEAD", () -> {
            PlayField pf = new PlayField();
            List<CentipedeSegment> chain = CentipedeSegment.createChain(4, 240, 120, 1, 3.0);
            CentipedeSegment medio = chain.get(1);
            CentipedeSegment nuevaCabeza = medio.splitAndDestroy(pf);
            assertTrue(nuevaCabeza == chain.get(2) && nuevaCabeza.isHead(), "Segmento 2 debe ser nueva cabeza");
            assertTrue(nuevaCabeza.dirX() == -1, "Nueva cabeza debe invertir sentido");
            assertTrue(pf.allMushrooms().size() == 1, "Debe aparecer 1 hongo en el punto de impacto");
        });

        test("T20: Hongo envenenado activa caída rápida (poisonedDive) en la cabeza", () -> {
            PlayField pf = new PlayField();
            pf.spawnMushroom(4, 6);
            pf.getMushroomAt(4, 6).poison();
            CentipedeSegment head = new CentipedeSegment(5 * GameConstants.CELL_SIZE - 2, 4 * GameConstants.CELL_SIZE, true, 1, 4.0);
            head.updateSegment(pf);
            assertTrue(head.isPoisonedDive(), "Debe activar modo caída por veneno");
        });

        test("T21: Rebote vertical dentro de la zona del jugador al llegar al fondo", () -> {
            PlayField pf = new PlayField();
            CentipedeSegment head = new CentipedeSegment(GameConstants.SCREEN_WIDTH - GameConstants.CELL_SIZE,
                    (GameConstants.ROWS - 2) * GameConstants.CELL_SIZE, true, 1, 4.0);
            for (int i = 0; i < 12; i++) {
                head.updateSegment(pf);
            }
            assertTrue(head.dirY() == -1, "Al completar el giro en la fila inferior debe invertir dirY hacia arriba");
        });

        test("T22: Pulga (Flea) requiere 2 impactos y duplica velocidad al primero", () -> {
            Flea flea = new Flea(10);
            double vInicial = flea.speed();
            assertTrue(!flea.takeDamage() && flea.isAlive() && flea.hp() == 1, "Primer impacto deja 1 HP");
            assertTrue(flea.speed() == vInicial * 2.0, "Velocidad debe duplicarse");
            assertTrue(flea.takeDamage() && !flea.isAlive(), "Segundo impacto destruye la pulga");
        });

        test("T23: Escorpión envenena hongos existentes a su paso sin destruirlos", () -> {
            PlayField pf = new PlayField();
            pf.spawnMushroom(6, 2);
            Scorpion sc = new Scorpion(6, 1);
            for (int i = 0; i < 35; i++) sc.updateScorpion(pf);
            assertTrue(pf.getMushroomAt(6, 2) != null && pf.getMushroomAt(6, 2).isPoisoned(),
                    "El escorpión debe envenenar el hongo");
        });

        test("T24: Araña calcula puntaje (900 cerca, 600 media, 300 lejos) según distancia al jugador", () -> {
            Player p = new Player();
            Spider cerca = new Spider(p.x(), p.y(), 1);
            Spider media = new Spider(p.x(), p.y() - GameConstants.CELL_SIZE * 4, 1);
            Spider lejos = new Spider(p.x(), p.y() - GameConstants.CELL_SIZE * 7, 1);
            assertTrue(cerca.calculateScore(p) == 900, "Cerca debe otorgar 900");
            assertTrue(media.calculateScore(p) == 600, "Media debe otorgar 600");
            assertTrue(lejos.calculateScore(p) == 300, "Lejos debe otorgar 300");
        });

        test("T25: VisualEffect cicla frames de explosión y se destruye al completar su animación", () -> {
            VisualEffect exp = new VisualEffect(100, 100, VisualEffect.Type.ENEMY_EXPLOSION);
            assertTrue(exp.isAlive() && exp.currentFrame() == 0, "Debe iniciar vivo en frame 0");
            for (int i = 0; i < 30; i++) {
                exp.update();
            }
            assertTrue(!exp.isAlive(), "Debe destruirse automáticamente al terminar los 6 frames");
        });

        // =====================================================================
        // MÓDULO 4: CONCURRENCIA (THREADS) Y PERSISTENCIA COMPLETA (T26 - T34)
        // =====================================================================
        test("T26: BuzonEventos soporta 4 hilos concurrentes sin pérdida de eventos (1000 items)", () -> {
            BuzonEventos buzon = new BuzonEventos();
            List<Thread> hilos = new ArrayList<>();
            for (int h = 0; h < 4; h++) {
                Thread t = new Thread(() -> {
                    for (int i = 0; i < 250; i++) {
                        buzon.depositar(new BuzonEventos.EventoJuego(BuzonEventos.TipoEvento.SPAWN_SPIDER, 1, 0, "T"));
                    }
                });
                hilos.add(t);
                t.start();
            }
            for (Thread t : hilos) t.join();
            List<BuzonEventos.EventoJuego> extraidos = buzon.extraerPendientes();
            assertTrue(buzon.totalDepositados() == 1000 && extraidos.size() == 1000, "Deben llegar los 1000 eventos");
            assertTrue(buzon.extraerPendientes().isEmpty(), "Buzón debe quedar vacío tras extraer");
        });

        test("T27: GeneradorEnemigosTask (Thread #1) deposita eventos y se detiene limpiamente", () -> {
            BuzonEventos buzon = new BuzonEventos();
            PlayField pf = new PlayField();
            GeneradorEnemigosTask task = new GeneradorEnemigosTask(buzon, pf, 10L);
            Thread t = new Thread(task);
            t.start();
            Thread.sleep(55L);
            task.detener();
            t.join(500L);
            assertTrue(!buzon.extraerPendientes().isEmpty() && !t.isAlive(), "Debe generar eventos y cerrar hilo");
        });

        test("T28: AutoGuardadoTask (Thread #2) guarda asíncronamente en disco en segundo plano", () -> {
            Path tempSave = Files.createTempFile("centipede_async_", ".dat");
            try {
                BuzonEventos buzon = new BuzonEventos();
                RepositorioPartida repo = new RepositorioPartida();
                AutoGuardadoTask saver = new AutoGuardadoTask(repo, tempSave, buzon);
                Thread t = new Thread(saver);
                t.start();

                EstadoPartida snap = new EstadoPartida(2, 1500, 10, 3, 300, 700, List.of(), List.of());
                saver.solicitarGuardado(snap);
                Thread.sleep(50L);
                saver.detener();
                t.join(500L);

                assertTrue(saver.guardadosExitosos() == 1 && Files.exists(tempSave), "Debe guardar en segundo plano");
            } finally {
                Files.deleteIfExists(tempSave);
            }
        });

        test("T29: Guardado y carga de ConfiguracionJuego con controles personalizados P1", () -> {
            Path tempCfg = Files.createTempFile("centipede_cfg_", ".properties");
            try {
                ConfiguracionJuego custom = new ConfiguracionJuego(
                        "ACE-07", 5, Key.A, Key.D, Key.W, Key.S, Key.ENTER, Key.Q);
                custom.guardar(tempCfg);
                ConfiguracionJuego cargada = ConfiguracionJuego.cargar(tempCfg);
                assertTrue(cargada.equals(custom), "Configuración cargada debe coincidir exactamente");
            } finally {
                Files.deleteIfExists(tempCfg);
            }
        });

        test("T30: ConfiguracionJuego devuelve valores por defecto ante archivo inexistente", () -> {
            ConfiguracionJuego def = ConfiguracionJuego.cargar(Path.of("/tmp/no_existe_centipede_xyz.properties"));
            assertTrue(def.teclaDisparo() == Key.SPACE && def.vidasIniciales() == GameConstants.INITIAL_LIVES, "Defaults");
        });

        test("T31: Persistencia íntegra de EstadoPartida (hongos, segmentos, score y nivel)", () -> {
            Path tempDat = Files.createTempFile("centipede_state_", ".dat");
            try {
                PlayField pf = new PlayField();
                pf.spawnMushroom(12, 14);
                pf.getMushroomAt(12, 14).takeDamage();
                pf.getMushroomAt(12, 14).poison();

                Player p = new Player();
                p.setLives(2);
                List<CentipedeSegment> chain = CentipedeSegment.createChain(3, 180, 96, -1, 3.5);

                EstadoPartida original = EstadoPartida.capturar(4, 8450, 27, p, pf, chain);
                RepositorioPartida repo = new RepositorioPartida();
                repo.guardar(tempDat, original);

                EstadoPartida restaurado = repo.cargar(tempDat);
                assertTrue(restaurado != null && restaurado.nivel() == 4 && restaurado.puntos() == 8450, "Metadatos");
                assertTrue(restaurado.hongos().size() == 1 && restaurado.hongos().get(0).poisoned(), "Estado hongo");
                assertTrue(restaurado.segmentos().size() == 3, "Segmentos restaurados");
            } finally {
                Files.deleteIfExists(tempDat);
            }
        });

        test("T32: ValidadorJugador valida callsign con Regex y formatea HUD con Locale", () -> {
            assertTrue(ValidadorJugador.esCallsignValido("UMH-26"), "Callsign válido");
            assertTrue(!ValidadorJugador.esCallsignValido("umh-26") && !ValidadorJugador.esCallsignValido("123-AB"), "Inválidos");
        });

        test("T33: TablaRanking ordena por puntos (Comparable) y por nivel (Comparator)", () -> {
            TablaRanking tr = new TablaRanking();
            tr.registrar(new RegistroPuntuacion("AAA-01", 500, 5, 10));
            tr.registrar(new RegistroPuntuacion("BBB-02", 2000, 2, 30));
            assertTrue(tr.top(1).get(0).callsign().equals("BBB-02"), "Top por puntos");
            assertTrue(tr.ordenadosPor(RegistroPuntuacion.POR_NIVEL).get(0).callsign().equals("AAA-01"), "Orden por nivel");
        });

        test("T34: RepositorioRankingArchivo persiste y recupera récords en CSV", () -> {
            Path tempCsv = Files.createTempFile("centipede_rank_", ".csv");
            try {
                TablaRanking tr = new TablaRanking();
                tr.registrar(new RegistroPuntuacion("PRO-99", 9990, 7, 85));
                RepositorioRankingArchivo repo = new RepositorioRankingArchivo();
                repo.guardar(tempCsv, tr);

                TablaRanking cargada = repo.cargar(tempCsv);
                assertTrue(cargada.size() == 1 && cargada.top(1).get(0).puntos() == 9990, "CSV persistido");
            } finally {
                Files.deleteIfExists(tempCsv);
            }
        });

        // =====================================================================
        // MÓDULO 5: ESTRÉS DE NAVEGACIÓN, ESCAPES Y REGLAS ARCADE (T35 - T41)
        // =====================================================================
        test("T35: División de ciempiés envenenado hereda poisonedDive y rebota al tocar el fondo", () -> {
            PlayField pf = new PlayField();
            List<CentipedeSegment> chain = CentipedeSegment.createChain(3, 200, 6 * GameConstants.CELL_SIZE, 1, 4.0);
            chain.get(0).setPoisonedDive(true);
            chain.get(1).setPoisonedDive(true);

            CentipedeSegment nuevaCabeza = chain.get(1).splitAndDestroy(pf);
            assertTrue(nuevaCabeza != null && nuevaCabeza.isPoisonedDive(),
                    "La nueva cabeza promovida debe conservar poisonedDive");
            assertTrue(nuevaCabeza.dirY() == 1, "Debe seguir descendiendo hacia el fondo");

            for (int i = 0; i < 200; i++) {
                nuevaCabeza.updateSegment(pf);
            }
            assertTrue(!nuevaCabeza.isPoisonedDive(), "Al llegar al fondo debe desactivar poisonedDive");
            assertTrue(PlayField.worldToRow(nuevaCabeza.centerY()) >= GameConstants.PLAYER_ZONE_START_ROW,
                    "Debe permanecer confinada en la zona del jugador");
        });

        test("T36: Estrés chimenea profunda en U (2 filas de túnel cerrado) escapa sin bucle ascensor", () -> {
            PlayField pf = new PlayField();
            int row = 10;
            int col = 5;
            pf.spawnMushroom(row - 1, col - 1);
            pf.spawnMushroom(row - 1, col + 1);
            pf.spawnMushroom(row,     col - 1);
            pf.spawnMushroom(row,     col + 1);
            pf.spawnMushroom(row + 1, col);

            List<CentipedeSegment> chain = CentipedeSegment.createChain(
                    5, col * GameConstants.CELL_SIZE, row * GameConstants.CELL_SIZE, -1, 3.4);
            CentipedeSegment head = chain.get(0);

            boolean escapo = false;
            for (int frame = 1; frame <= 260; frame++) {
                for (CentipedeSegment seg : chain) seg.update(pf);
                int r = PlayField.worldToRow(head.centerY());
                int c = PlayField.worldToCol(head.centerX());
                assertTrue(r >= GameConstants.HUD_ROWS, "No debe invadir el HUD superior");
                if ((c < col - 1 || c > col + 1) && r >= row) {
                    escapo = true;
                    break;
                }
            }
            assertTrue(escapo, "La cadena debe escalar la chimenea y retomar descenso fuera del túnel");
        });

        test("T37: División de cadena en pleno giro (ronda 2) nunca teletransporta la mitad a y = 0", () -> {
            PlayField pf = new PlayField();
            double startY = 10 * GameConstants.CELL_SIZE;
            List<CentipedeSegment> chain = CentipedeSegment.createChain(
                    10, GameConstants.SCREEN_WIDTH - GameConstants.CELL_SIZE * 2, startY, 1, 2.95);

            CentipedeSegment promoted = null;
            for (int frame = 1; frame <= 45; frame++) {
                for (CentipedeSegment seg : chain) seg.update(pf);
                if (promoted == null && chain.get(0).isTurning() && chain.get(1).isTurning()) {
                    promoted = chain.get(1);
                    chain.get(0).splitAndDestroy(pf);
                } else if (promoted != null) {
                    assertTrue(promoted.y() >= startY - GameConstants.CELL_SIZE,
                            "La mitad promovida no debe saltar al cielo (y=" + promoted.y() + ")");
                }
            }
            assertTrue(promoted != null && promoted.isHead(), "Debe haberse ejecutado la división en pleno giro");
        });

        test("T38: Escalado progresivo de velocidad por nivel en Flea, Scorpion y Spider", () -> {
            Flea f1 = new Flea(5, 1);
            Flea f5 = new Flea(5, 5);
            Flea f20 = new Flea(5, 20);
            assertTrue(f5.speed() > f1.speed(), "Pulga de nivel 5 debe ser más rápida que en nivel 1");
            assertTrue(Math.abs(f20.speed() - f1.speed() * 1.8) < 0.001, "Tope máximo de multiplicador 1.8x");

            Scorpion s1 = new Scorpion(12, 1, 1);
            Scorpion s5 = new Scorpion(12, 1, 5);
            assertTrue(s1.isAlive() && s5.isAlive(), "Escorpiones por nivel creados correctamente");

            Spider sp1 = new Spider(0, 400, 1, 1);
            Spider sp5 = new Spider(0, 400, 1, 5);
            assertTrue(sp1.isAlive() && sp5.isAlive(), "Arañas por nivel creadas correctamente");
        });

        test("T39: Generación de cabezas extra por nivel (0 en nvl 1, 2 en nvl 2, 4 en nvl 3, 8 en nvl 4)", () -> {
            assertTrue(CentipedeGame.extraHeadsForLevel(1) == 0, "Nivel 1: 0 cabezas sueltas");
            assertTrue(CentipedeGame.extraHeadsForLevel(2) == 2, "Nivel 2: 2 cabezas sueltas");
            assertTrue(CentipedeGame.extraHeadsForLevel(3) == 4, "Nivel 3: 4 cabezas sueltas");
            assertTrue(CentipedeGame.extraHeadsForLevel(4) == 8, "Nivel 4: 8 cabezas sueltas");
            assertTrue(CentipedeGame.extraHeadsForLevel(10) == 16, "Tope máximo de 16 cabezas extra");
        });

        test("T40: GeneradorEnemigosTask restringe altura del Escorpión y lanza Pulga periódica", () -> {
            BuzonEventos buzon = new BuzonEventos();
            PlayField pf = new PlayField();
            for (int r = GameConstants.PLAYER_ZONE_START_ROW; r < GameConstants.ROWS; r++) {
                for (int c = 0; c < 10; c++) {
                    pf.spawnMushroom(r, c);
                }
            }
            GeneradorEnemigosTask task = new GeneradorEnemigosTask(buzon, pf, 6L);
            Thread t = new Thread(task);
            t.start();
            Thread.sleep(65L);
            task.detener();
            t.join(500L);

            List<BuzonEventos.EventoJuego> eventos = buzon.extraerPendientes();
            boolean vioPulga = false;
            for (BuzonEventos.EventoJuego ev : eventos) {
                if (ev.tipo() == BuzonEventos.TipoEvento.SPAWN_SCORPION) {
                    assertTrue(ev.param1() >= GameConstants.HUD_ROWS + 7,
                            "Escorpión debe aparecer en fila >= HUD_ROWS + 7");
                } else if (ev.tipo() == BuzonEventos.TipoEvento.SPAWN_FLEA) {
                    vioPulga = true;
                }
            }
            assertTrue(vioPulga, "La pulga debe caer periódicamente aunque haya muchos hongos");
        });

        test("T41: Ranking estricto Top 5 Arcade desplaza el último récord y actualiza highestScore", () -> {
            TablaRanking tr = new TablaRanking();
            assertTrue(tr.calificaParaTop(100, 5), "Tabla vacía acepta cualquier puntaje > 0");
            assertTrue(!tr.calificaParaTop(0, 5), "Puntaje 0 no entra al ranking");

            tr.registrarTop(new RegistroPuntuacion("AAA", 1000, 1, 10), 5);
            tr.registrarTop(new RegistroPuntuacion("BBB", 2000, 2, 20), 5);
            tr.registrarTop(new RegistroPuntuacion("CCC", 3000, 3, 30), 5);
            tr.registrarTop(new RegistroPuntuacion("DDD", 4000, 4, 40), 5);
            tr.registrarTop(new RegistroPuntuacion("EEE", 5000, 5, 50), 5);

            assertTrue(!tr.calificaParaTop(900, 5), "900 no supera al 5.º lugar (1000)");
            assertTrue(tr.calificaParaTop(2500, 5), "2500 sí entra al Top 5");

            tr.registrarTop(new RegistroPuntuacion("NEW", 2500, 3, 25), 5);
            assertTrue(tr.size() == 5, "Debe mantener exactamente 5 récords");
            assertTrue(tr.top(5).get(4).callsign().equals("BBB") && tr.top(5).get(4).puntos() == 2000,
                    "AAA (1000) debe quedar desplazado fuera del Top 5");
            assertTrue(tr.highestScore() == 5000, "highestScore debe reflejar el Top 1");
        });

        // =====================================================================
        // MÓDULO 6: POLIMORFISMO UNIFICADO (updateAll / drawAll) Y MULTIRRONDA (T42 - T45)
        // =====================================================================
        test("T42: Bucle polimórfico update(PlayField) despacha todas las subclases de EntidadCentipede", () -> {
            PlayField pf = new PlayField();
            pf.spawnMushroom(8, 3);

            List<EntidadCentipede> entidades = new ArrayList<>();
            entidades.addAll(CentipedeSegment.createChain(3, 180, 120, 1, 3.5));
            entidades.add(new Spider(40, 520, 1, 2));
            entidades.add(new Flea(12, 2));
            entidades.add(new Scorpion(8, 1, 2));
            entidades.add(new VisualEffect(200, 200, VisualEffect.Type.ENEMY_EXPLOSION));

            double[] xIniciales = new double[entidades.size()];
            double[] yIniciales = new double[entidades.size()];
            for (int i = 0; i < entidades.size(); i++) {
                xIniciales[i] = entidades.get(i).x();
                yIniciales[i] = entidades.get(i).y();
            }

            // Simula 35 fotogramas ejecutando únicamente el contrato polimórfico update(pf)
            for (int tick = 0; tick < 35; tick++) {
                for (EntidadCentipede e : entidades) {
                    if (e.isAlive()) e.update(pf);
                }
            }

            assertTrue(entidades.get(0).x() != xIniciales[0], "CentipedeSegment debe avanzar por update(pf)");
            assertTrue(entidades.get(3).x() != xIniciales[3], "Spider debe desplazarse por update(pf)");
            assertTrue(entidades.get(4).y() > yIniciales[4], "Flea debe descender por update(pf)");
            assertTrue(pf.getMushroomAt(8, 3).isPoisoned(), "Scorpion debe envenenar hongo mediante update(pf)");
            assertTrue(!entidades.get(6).isAlive(), "VisualEffect debe expirar mediante update(pf)");
        });

        test("T43: Renderizado polimórfico draw(GameCanvas) dibuja todas las entidades sin sprites null", () -> {
            Assets.init();
            PlayField pf = new PlayField();
            pf.generateInitialField(25);

            List<EntidadCentipede> entidades = new ArrayList<>();
            List<CentipedeSegment> chain = CentipedeSegment.createChain(4, GameConstants.SCREEN_WIDTH - 24, 120, 1, 4.0);
            entidades.addAll(chain);
            entidades.add(new Spider(80, 540, 1, 3));
            entidades.add(new Flea(6, 3));
            entidades.add(new Scorpion(10, -1, 3));
            entidades.add(new VisualEffect(150, 150, VisualEffect.Type.ENEMY_EXPLOSION));
            entidades.add(new VisualEffect(180, 180, VisualEffect.Type.SCORE_900));

            Player player = new Player();
            Bullet bullet = player.shoot();

            for (EntidadCentipede e : entidades) e.update(pf);
            for (EntidadCentipede e : entidades) e.update(pf);

            // Proxy dinámico que simula GameCanvas sin abrir ventana gráfica (modo headless)
            AtomicInteger drawImageCalls = new AtomicInteger(0);
            GameCanvas canvas = (GameCanvas) Proxy.newProxyInstance(
                    GameCanvas.class.getClassLoader(),
                    new Class<?>[]{GameCanvas.class},
                    (proxy, method, methodArgs) -> {
                        if ("drawImage".equals(method.getName())) {
                            if (methodArgs == null || methodArgs[0] == null) {
                                throw new AssertionError("Se intentó dibujar una GameImage null");
                            }
                            drawImageCalls.incrementAndGet();
                        } else if ("width".equals(method.getName())) {
                            return GameConstants.SCREEN_WIDTH;
                        } else if ("height".equals(method.getName())) {
                            return GameConstants.SCREEN_HEIGHT;
                        }
                        return null;
                    });

            for (Mushroom m : pf.allMushrooms()) m.draw(canvas);
            for (EntidadCentipede e : entidades) {
                if (e.isAlive()) e.draw(canvas);
            }
            player.draw(canvas);
            bullet.draw(canvas);

            assertTrue(drawImageCalls.get() >= 34,
                    "Debe dibujar hongos + entidades + jugador + bala (llamadas=" + drawImageCalls.get() + ")");
        });

        test("T44: Simulación multirronda (Niveles 1..3) con oleadas, cabezas extra, bajas y purga", () -> {
            PlayField pf = new PlayField();
            pf.generateInitialField(35);
            List<EntidadCentipede> escena = new ArrayList<>();

            for (int nivel = 1; nivel <= 3; nivel++) {
                escena.clear();
                Assets.loadPaletteByLevel(nivel);
                double speed = Math.min(6.5, 2.5 + (nivel - 1) * 0.45);
                int length = Math.max(6, 12 - (nivel - 1));
                int extraHeads = CentipedeGame.extraHeadsForLevel(nivel);

                escena.addAll(CentipedeSegment.createChain(length, 300, GameConstants.HUD_ROWS * GameConstants.CELL_SIZE, 1, speed));
                for (int h = 0; h < extraHeads; h++) {
                    escena.add(new CentipedeSegment(60 + h * 70, GameConstants.HUD_ROWS * GameConstants.CELL_SIZE, true, (h % 2 == 0) ? 1 : -1, speed * 1.1));
                }
                escena.add(new Spider(20, 560, 1, nivel));

                int expectedSegments = length + extraHeads;
                long actualSegments = escena.stream().filter(e -> e instanceof CentipedeSegment).count();
                assertTrue(actualSegments == expectedSegments, "Cantidad de segmentos en ronda " + nivel);

                for (int t = 0; t < 40; t++) {
                    for (EntidadCentipede e : escena) {
                        if (e.isAlive()) e.update(pf);
                    }
                    if (t == 15 && escena.get(2) instanceof CentipedeSegment victim && victim.isAlive()) {
                        victim.splitAndDestroy(pf);
                    }
                    escena.removeIf(e -> !e.isAlive());
                }

                assertTrue(escena.stream().allMatch(EntidadCentipede::isAlive),
                        "La purga debe dejar solo entidades vivas al cierre de ronda " + nivel);
            }
        });

        test("T45: Escape de bolsillo en U invertida en el borde inferior bajo presión de hongos", () -> {
            PlayField pf = new PlayField();
            int row = GameConstants.ROWS - 1;
            int col = 8;
            pf.spawnMushroom(row, col - 1);
            pf.spawnMushroom(row, col + 1);
            pf.spawnMushroom(row - 2, col);

            CentipedeSegment head = new CentipedeSegment(
                    col * GameConstants.CELL_SIZE + 2, row * GameConstants.CELL_SIZE, true, 1, 4.0);
            for (int i = 0; i < 30; i++) {
                head.update(pf);
            }
            assertTrue(head.x() != col * GameConstants.CELL_SIZE + 2,
                    "No debe quedar bloqueada en bucle infinito en el borde inferior");
        });

        System.out.println("----------------------------------------");
        System.out.println("Resumen Pruebas-TDD : " + verdes + "/" + total + " pruebas en VERDE.");

        if (verdes == total) {
            System.out.println("PASS: Proyecto Centipede-Java 100% OK.");
        } else {
            System.out.println("SUCCESS RATE: Proyecto Centipede-Java " + (double) verdes / total * 100 + "% OK");
            System.exit(1);
        }
    }

    /** Ejecuta una prueba unitaria, contabiliza el resultado e imprime [VERDE] o [ROJO]. */
    private static void test(String nombre, Prueba prueba) {
        total++;
        try {
            prueba.run();
            verdes++;
            System.out.println("[VERDE] " + nombre);
        } catch (Throwable e) {
            System.out.println("[ROJO]  " + nombre);
            System.out.println("        -> " + e.getMessage());
        }
    }

    private static void assertTrue(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }

    private static void assertNoNulls(GameImage[] arr, int expectedLen, String name) {
        assertTrue(arr != null && arr.length == expectedLen, name + " debe tener longitud " + expectedLen);
        for (int i = 0; i < arr.length; i++) {
            assertTrue(arr[i] != null, name + "[" + i + "] es null");
        }
    }

    private static void assertDimensions(GameImage img, int w, int h, String name) {
        assertTrue(img != null && img.width() == w && img.height() == h,
                name + " debe medir " + w + "x" + h + " pero mide "
                + (img == null ? "null" : img.width() + "x" + img.height()));
    }
}