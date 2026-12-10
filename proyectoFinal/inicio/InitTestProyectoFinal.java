package inicio;

import gamelab.geometry.Collision;
import gamelab.graphics.GameImage;
import gamelab.resources.Images;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Verificador TDD para el Proyecto Final (Breakout Galáctico).
 */
public final class InitTestProyectoFinal {

    @FunctionalInterface
    private interface PasoConExcepcion {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        System.out.println("=== Tablero INIT-TEST - Proyecto Final (Breakout Galáctico) ===");
        int verdes = 0;
        int total = 7;

        GameImage imgNave = Images.load("/sprites/nave.png");
        GameImage imgDisp = Images.load("/sprites/disparo.png");
        GameImage imgDispEsp = Images.load("/sprites/disparo-ametralladora.png");
        GameImage imgEstrella = Images.load("/sprites/estrella.png");
        GameImage imgArma = Images.load("/sprites/arma-especial.png");

        if (ejecutarPaso("Paso 1: NaveJugador movimiento horizontal acotado a los bordes", () -> {
            NaveJugador nave = new NaveJugador(400.0, NaveJugador.Y_INICIAL, imgNave);
            for (int i = 0; i < 200; i++) {
                nave.moverHorizontal(true, false);
            }
            if (Math.abs(nave.x() - NaveJugador.ANCHO_NAVE / 2.0) > 1e-4) {
                throw new AssertionError("Debe detenerse en el borde izquierdo | x=" + nave.x());
            }
            for (int i = 0; i < 300; i++) {
                nave.moverHorizontal(false, true);
            }
            if (Math.abs(nave.x() - (EntidadMovil.ANCHO - NaveJugador.ANCHO_NAVE / 2.0)) > 1e-4) {
                throw new AssertionError("Debe detenerse en el borde derecho | x=" + nave.x());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 2: GrupoEnemigos forma grupos y escala dificultad entre niveles", () -> {
            GrupoEnemigos nivel1 = GrupoEnemigos.crearParaNivel(1, 6);
            GrupoEnemigos nivel3 = GrupoEnemigos.crearParaNivel(3, 6);
            if (nivel1.activos().size() != 24) {
                throw new AssertionError("Nivel 1 con 6 columnas debía tener 24 enemigos (4x6) | obtenido: "
                        + nivel1.activos().size());
            }
            if (nivel3.activos().size() <= nivel1.activos().size()
                    || nivel3.velocidadHorizontal() <= nivel1.velocidadHorizontal()
                    || GrupoEnemigos.intervaloDisparoParaNivel(3) >= GrupoEnemigos.intervaloDisparoParaNivel(1)) {
                throw new AssertionError("El nivel 3 debe tener más enemigos, más rapidez y mayor cadencia");
            }
            double yInicial = nivel1.activos().get(0).y();
            for (int f = 0; f < 300; f++) {
                nivel1.actualizarMovimiento();
            }
            if (nivel1.activos().get(0).y() <= yInicial) {
                throw new AssertionError("La formación debe descender al rebotar con los bordes");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 3: Disparos del jugador dañan y destruyen bloques enemigos", () -> {
            NaveJugador nave = new NaveJugador(400.0, NaveJugador.Y_INICIAL, imgNave);
            Disparo normal = nave.intentarDisparar(true, false, imgDisp, imgDispEsp);
            if (normal == null || !normal.esDelJugador() || normal.velocidadY() >= 0) {
                throw new AssertionError("El disparo del jugador debe subir (vy < 0)");
            }
            Enemigo explorador = new Enemigo(400.0, normal.y(), TipoEnemigo.EXPLORADOR);
            if (!Collision.overlaps(normal.circulo(), explorador.rectangulo())
                    || !explorador.recibirDano(normal.dano())) {
                throw new AssertionError("El impacto debe destruir al enemigo EXPLORADOR de 1 vida");
            }
            Enemigo comandante = new Enemigo(400.0, 200.0, TipoEnemigo.COMANDANTE);
            if (comandante.recibirDano(1) || comandante.recibirDano(1)
                    || comandante.recibirDano(1) || !comandante.recibirDano(1)) {
                throw new AssertionError("COMANDANTE debe resistir 4 puntos de daño");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 4: Enemigos disparan en ráfagas, nave pierde vidas y el escudo protege", () -> {
            GrupoEnemigos grupo = GrupoEnemigos.crearParaNivel(2, 5);
            List<Disparo> rafagaEnemiga = List.of();
            for (int f = 0; f < 100 && rafagaEnemiga.isEmpty(); f++) {
                rafagaEnemiga = grupo.intentarDisparosEnemigos(2, 400.0, NaveJugador.Y_INICIAL, imgDisp);
            }
            if (rafagaEnemiga.size() < 2
                    || rafagaEnemiga.get(0).esDelJugador()
                    || rafagaEnemiga.get(0).velocidadY() <= 0) {
                throw new AssertionError("Nivel 2 debe disparar ráfagas descendentes de múltiples enemigos");
            }
            NaveJugador nave = new NaveJugador(400.0, NaveJugador.Y_INICIAL, imgNave);
            if (!nave.recibirImpacto() || nave.vidas() != 2 || !nave.tieneEscudo()) {
                throw new AssertionError("Primer impacto debe restar 1 vida y activar escudo");
            }
            if (nave.recibirImpacto() || nave.vidas() != 2) {
                throw new AssertionError("El escudo debe proteger contra impactos consecutivos");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 5: PowerUps descendentes y recolección polimórfica", () -> {
            NaveJugador nave = new NaveJugador(400.0, NaveJugador.Y_INICIAL, imgNave);
            ContenedorPowerUps<PowerUp> cont = new ContenedorPowerUps<>();
            cont.agregar(new EstrellaVida(400.0, NaveJugador.Y_INICIAL, imgEstrella));
            cont.agregar(new CajaAmetralladora(405.0, NaveJugador.Y_INICIAL, imgArma, 120));
            cont.agregar(new MejoraEscudo(395.0, NaveJugador.Y_INICIAL, null));

            List<PowerUp> recogidos = cont.recolectarColisiones(nave);
            if (recogidos.size() != 3
                    || nave.vidas() != 4
                    || nave.municionEspecial() != 120
                    || !nave.tieneEscudo()) {
                throw new AssertionError("Debían aplicarse las 3 mejoras sobre la nave | recogidos="
                        + recogidos.size());
            }
            Disparo rafaga = nave.intentarDisparar(false, true, imgDisp, imgDispEsp);
            if (rafaga == null || rafaga.dano() != 2 || nave.municionEspecial() != 119) {
                throw new AssertionError("La ametralladora debe disparar en modo automático y gastar munición");
            }
            if (PowerUp.RAPIDEZ_CAIDA_DEFECTO < 3.0) {
                throw new AssertionError("La caída de PowerUps debe ser rápida (>= 3.0 px/frame)");
            }
            EstrellaVida pruebaRebote = new EstrellaVida(15.0, 100.0, imgEstrella);
            pruebaRebote.fijarVelocidad(-4.0, PowerUp.RAPIDEZ_CAIDA_DEFECTO);
            pruebaRebote.update();
            if (pruebaRebote.velocidadX() <= 0.0 || pruebaRebote.y() <= 100.0) {
                throw new AssertionError("PowerUp debe descender y rebotar en los bordes laterales");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 6: Concurrencia BuzonEspacial (1000 items) y GeneradorPowerUps", () -> {
            BuzonEspacial buzon = new BuzonEspacial();
            List<Thread> hilos = new ArrayList<>();
            for (int h = 0; h < 4; h++) {
                Thread t = new Thread(() -> {
                    for (int i = 0; i < 250; i++) {
                        buzon.depositar(new EstrellaVida(200.0, 45.0, imgEstrella));
                    }
                });
                hilos.add(t);
                t.start();
            }
            for (Thread t : hilos) {
                t.join();
            }
            int consumidos = buzon.extraerPendientes().size();
            if (buzon.totalDepositados() != 1000 || consumidos != 1000 || !buzon.extraerPendientes().isEmpty()) {
                throw new AssertionError("Fallo de sincronización en BuzonEspacial | consumidos=" + consumidos);
            }

            BuzonEspacial buzonGen = new BuzonEspacial();
            GeneradorPowerUps gen = new GeneradorPowerUps(buzonGen, imgEstrella, imgArma, 10L, 100);
            Thread hiloGen = new Thread(gen);
            hiloGen.start();
            Thread.sleep(55L);
            gen.detener();
            hiloGen.join(500L);
            if (buzonGen.extraerPendientes().isEmpty() || hiloGen.isAlive()) {
                throw new AssertionError("GeneradorPowerUps debía depositar mejoras y detenerse limpiamente");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 7: ConfiguracionJuego, ValidadorPiloto, FormateadorMarcador y Ranking CSV", () -> {
            ConfiguracionJuego def = ConfiguracionJuego.cargar(Path.of("inexistente-xyz.txt"));
            if (def.vidasIniciales() != 3 || def.columnasIniciales() != 6 || def.municionAmetralladora() != 100) {
                throw new AssertionError("Configuración por defecto inesperada: " + def);
            }
            if (!ValidadorPiloto.esCallsignValido("JUG-01") || ValidadorPiloto.esCallsignValido("bad")) {
                throw new AssertionError("ValidadorPiloto.esCallsignValido falló");
            }
            String hud = FormateadorMarcador.formatearResumen(Locale.US, "JUG-01", 12500, 87.5);
            if (!hud.contains("12,500") || !hud.contains("87.5%")) {
                throw new AssertionError("FormateadorMarcador inesperado: " + hud);
            }

            Path tempCsv = Files.createTempFile("breakout-ranking-", ".csv");
            try {
                TablaRanking ranking = new TablaRanking();
                ranking.registrar(new RegistroPuntuacion("ACE-01", 900, 18));
                ranking.registrar(new RegistroPuntuacion("JUG-01", 1500, 30));
                RepositorioRankingArchivo repo = new RepositorioRankingArchivo();
                repo.guardar(tempCsv, ranking);
                TablaRanking cargado = repo.cargar(tempCsv);
                if (cargado.top(2).size() != 2 || !cargado.top(1).get(0).callsign().equals("JUG-01")) {
                    throw new AssertionError("Persistencia CSV de TablaRanking falló");
                }
            } finally {
                Files.deleteIfExists(tempCsv);
            }
        })) {
            verdes++;
        }

        System.out.println("----------------------------------------");
        System.out.println("Resumen TDD: " + verdes + "/" + total + " pasos en VERDE.");
        if (verdes == total) {
            System.out.println("PASS: Proyecto Final (Breakout Galáctico) verificado.");
        } else {
            System.out.println("FAIL: Revisa el primer paso en [ROJO].");
            System.exit(1);
        }
    }

    private static boolean ejecutarPaso(String titulo, PasoConExcepcion prueba) {
        try {
            prueba.run();
            System.out.println("[VERDE] " + titulo);
            return true;
        } catch (Throwable e) {
            System.out.println("[ROJO]  " + titulo);
            System.out.println("        -> " + e.getMessage());
            return false;
        }
    }
}
