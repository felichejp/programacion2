package soulknight;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Input;
import gamelab.input.Key;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

public final class TestSoulKnight {

    private TestSoulKnight() {
    }

    public static void main(String[] args) {
        try {
            int total = ejecutarTodas();
            if (total != 42) {
                throw new AssertionError("Se esperaban exactamente 42 pruebas pero pasaron " + total);
            }
            System.out.println("====================================================");
            System.out.println("Resumen: " + total + "/42 pruebas en VERDE.");
            System.out.println("====================================================");
        } catch (AssertionError | RuntimeException e) {
            System.err.println("[ROJO] Fallo en la suite TestSoulKnight: " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }

    public static int ejecutarTodas() {
        int pasadas = 0;

        pasadas += PruebasNucleo.ejecutarTodas();
        pasadas += PruebasCombate.ejecutarTodas();
        pasadas += PruebasMazmorra.ejecutarTodas();
        pasadas += PruebasPersistencia.ejecutarTodas();

        Path dirTemp = null;
        try {
            dirTemp = Files.createTempDirectory("soulknight_test_integracion_");

            prueba36IniciarNuevaPartidaPosicionaEnInicioJugando(dirTemp);
            System.out.println("[VERDE] #36 iniciarNuevaPartida posiciona al caballero en INICIO y estado JUGANDO");
            pasadas++;

            prueba37PulsarPCambiaAPausadoYAutoGuardaEnDisco(dirTemp);
            System.out.println("[VERDE] #37 Pulsar P cambia JUGANDO -> PAUSADO y escribe auto-guardado UTF-8");
            pasadas++;

            prueba38PausaCongelaCaballeroEnemigosSierrasYFondo(dirTemp);
            System.out.println("[VERDE] #38 En PAUSADO multiples ticks no mueven caballero, enemigos, sierras ni fondo");
            pasadas++;

            prueba39ReanudarConPYAntiFlickerAlMantenerPulsada(dirTemp);
            System.out.println("[VERDE] #39 Pulsar P en PAUSADO reanuda a JUGANDO sin re-pausar por mantener isKeyDown");
            pasadas++;

            prueba40RecargarConCEnPausaRestauraEstadoPrevio(dirTemp);
            System.out.println("[VERDE] #40 En PAUSADO pulsar C recarga snapshot restaurando posicion, vida y sala");
            pasadas++;

            prueba41MenuInicioDetectaPartidaPreviaYReanudaConEnter(dirTemp);
            System.out.println("[VERDE] #41 Nueva instancia detecta guardado en MENU_INICIO y reanuda con ENTER");
            pasadas++;

            prueba42ProgresionCompletaJefeVictoriaYGameOverReiniciable(dirTemp);
            System.out.println("[VERDE] #42 Progresion hasta derrotar jefe en 1-3 activa VICTORIA y HP 0 activa GAME_OVER");
            pasadas++;

            return pasadas;
        } catch (IOException e) {
            throw new AssertionError("No se pudo crear carpeta temporal para integracion: " + e.getMessage(), e);
        } finally {
            limpiarDirectorioSilencioso(dirTemp);
        }
    }

    private static void prueba36IniciarNuevaPartidaPosicionaEnInicioJugando(Path dirTemp) {
        Path rutaGuardado = dirTemp.resolve("save36.txt");
        SoulKnightGame juego = new SoulKnightGame(rutaGuardado);
        juego.start();
        asegurar(juego.estado() == EstadoJuego.MENU_INICIO, "Al arrancar debe iniciar en MENU_INICIO");

        CanvasContador lienzo = new CanvasContador();
        juego.draw(lienzo);
        asegurar(lienzo.operaciones > 0, "draw en MENU_INICIO debe dibujar primitivas");

        juego.iniciarNuevaPartida(20261203L);
        asegurar(juego.estado() == EstadoJuego.JUGANDO, "iniciarNuevaPartida debe pasar a JUGANDO");
        asegurar(juego.mapaPiso().numeroPiso() == 1, "Debe iniciar en piso 1");
        asegurar(juego.mapaPiso().colActual() == 0 && juego.mapaPiso().filaActual() == 0,
                "Debe iniciar en coordenadas (0, 0)");
        asegurar(juego.mapaPiso().salaActual().tipo() == TipoSala.INICIO,
                "Sala inicial debe ser TipoSala.INICIO");
        asegurar(Math.abs(juego.caballero().x() - ConstantesJuego.ANCHO_PANTALLA / 2.0) < 1e-6
                && Math.abs(juego.caballero().y() - ConstantesJuego.ALTO_PANTALLA / 2.0) < 1e-6,
                "Caballero debe aparecer centrado en (480, 320)");

        int antes = lienzo.operaciones;
        juego.draw(lienzo);
        asegurar(lienzo.operaciones > antes, "draw en JUGANDO debe renderizar escena y HUD");
    }

    private static void prueba37PulsarPCambiaAPausadoYAutoGuardaEnDisco(Path dirTemp) {
        Path rutaGuardado = dirTemp.resolve("save37.txt");
        SoulKnightGame juego = new SoulKnightGame(rutaGuardado);
        juego.start();
        juego.iniciarNuevaPartida(445566L);

        asegurar(!Files.exists(rutaGuardado), "Antes de pausar no debe existir archivo de guardado");

        juego.procesarEntradaYActualizar(new Input(Set.of(Key.P), Set.of(Key.P)));

        asegurar(juego.estado() == EstadoJuego.PAUSADO, "Pulsar P debe cambiar estado a PAUSADO");
        asegurar(Files.exists(rutaGuardado), "Entrar en PAUSADO debe disparar auto-guardado en disco");
        asegurar(juego.mensajeEstado() != null && !juego.mensajeEstado().isBlank(),
                "Debe registrar mensaje de estado de guardado");

        try {
            List<String> lineas = Files.readAllLines(rutaGuardado, StandardCharsets.UTF_8);
            asegurar(!lineas.isEmpty() && GestorPersistencia.CABECERA.equals(lineas.get(0)),
                    "El auto-guardado debe tener cabecera SOULKNIGHT_SAVE_V1 en UTF-8");
        } catch (IOException e) {
            throw new AssertionError("Error leyendo auto-guardado: " + e.getMessage(), e);
        }

        CanvasContador lienzo = new CanvasContador();
        juego.draw(lienzo);
        asegurar(lienzo.operaciones > 0, "draw en PAUSADO debe renderizar superposicion de pausa");
    }

    private static void prueba38PausaCongelaCaballeroEnemigosSierrasYFondo(Path dirTemp) {
        Path rutaGuardado = dirTemp.resolve("save38.txt");
        SoulKnightGame juego = new SoulKnightGame(rutaGuardado);
        juego.start();
        juego.iniciarNuevaPartida(998877L);

        juego.mapaPiso().fijarSalaActual(1, 0);
        SalaMazmorra salaCombate = juego.mapaPiso().salaActual();
        salaCombate.entrarSala();
        asegurar(!salaCombate.enemigos().isEmpty(), "Sala (1,0) debe tener enemigos vivos");
        asegurar(!salaCombate.sierras().isEmpty(), "Sala (1,0) debe tener sierras moviles");

        juego.procesarEntradaYActualizar(new Input(Set.of(Key.P), Set.of(Key.P)));
        asegurar(juego.estado() == EstadoJuego.PAUSADO, "Debe estar en PAUSADO");

        double cabX = juego.caballero().x();
        double cabY = juego.caballero().y();
        double enemX = salaCombate.enemigos().get(0).x();
        double enemY = salaCombate.enemigos().get(0).y();
        double sierraX = salaCombate.sierras().get(0).x();
        double sierraY = salaCombate.sierras().get(0).y();
        double offsetFondo = juego.fondo().offsetCorriente();
        double faseAntorcha = juego.fondo().faseAntorcha();

        Input intentoMoverYDisparar = new Input(
                Set.of(Key.D, Key.W, Key.SPACE),
                Set.of(Key.SPACE, Key.E, Key.Q));

        for (int tick = 0; tick < 20; tick++) {
            juego.procesarEntradaYActualizar(intentoMoverYDisparar);
        }

        asegurar(juego.estado() == EstadoJuego.PAUSADO, "Debe permanecer en PAUSADO");
        asegurar(Math.abs(juego.caballero().x() - cabX) < 1e-12
                && Math.abs(juego.caballero().y() - cabY) < 1e-12,
                "Posicion del caballero no debe cambiar durante PAUSADO");
        asegurar(Math.abs(salaCombate.enemigos().get(0).x() - enemX) < 1e-12
                && Math.abs(salaCombate.enemigos().get(0).y() - enemY) < 1e-12,
                "Posicion de los enemigos no debe cambiar durante PAUSADO");
        asegurar(Math.abs(salaCombate.sierras().get(0).x() - sierraX) < 1e-12
                && Math.abs(salaCombate.sierras().get(0).y() - sierraY) < 1e-12,
                "Posicion de las sierras no debe cambiar durante PAUSADO");
        asegurar(Math.abs(juego.fondo().offsetCorriente() - offsetFondo) < 1e-12
                && Math.abs(juego.fondo().faseAntorcha() - faseAntorcha) < 1e-12,
                "FondoMazmorra no debe avanzar mientras esta en PAUSADO");
        asegurar(salaCombate.proyectiles().isEmpty(), "No deben dispararse proyectiles durante PAUSADO");
    }

    private static void prueba39ReanudarConPYAntiFlickerAlMantenerPulsada(Path dirTemp) {
        Path rutaGuardado = dirTemp.resolve("save39.txt");
        SoulKnightGame juego = new SoulKnightGame(rutaGuardado);
        juego.start();
        juego.iniciarNuevaPartida(112233L);

        juego.procesarEntradaYActualizar(new Input(Set.of(Key.P), Set.of(Key.P)));
        asegurar(juego.estado() == EstadoJuego.PAUSADO, "Primer pulso P debe pausar");

        for (int i = 0; i < 5; i++) {
            juego.procesarEntradaYActualizar(new Input(Set.of(Key.P), Set.of()));
            asegurar(juego.estado() == EstadoJuego.PAUSADO,
                    "Mantener P en isKeyDown sin nuevo isKeyPressed no debe sacar de PAUSADO");
        }

        juego.procesarEntradaYActualizar(new Input(Set.of(Key.P), Set.of(Key.P)));
        asegurar(juego.estado() == EstadoJuego.JUGANDO, "Nuevo pulso P en PAUSADO debe reanudar a JUGANDO");

        double offsetAntes = juego.fondo().offsetCorriente();
        for (int i = 0; i < 6; i++) {
            juego.procesarEntradaYActualizar(new Input(Set.of(Key.P), Set.of()));
            asegurar(juego.estado() == EstadoJuego.JUGANDO,
                    "Mantener P en isKeyDown sin isKeyPressed NO debe volver a pausar (anti-flicker)");
        }
        asegurar(juego.fondo().offsetCorriente() > offsetAntes,
                "Al reanudar JUGANDO el fondo debe volver a animarse continuamente");
    }

    private static void prueba40RecargarConCEnPausaRestauraEstadoPrevio(Path dirTemp) {
        Path rutaGuardado = dirTemp.resolve("save40.txt");
        SoulKnightGame juego = new SoulKnightGame(rutaGuardado);
        juego.start();
        juego.iniciarNuevaPartida(777888L);

        juego.caballero().aplicarBotin(TipoBotin.ORO);
        juego.caballero().recogerArma(TipoArma.BASTON_ARCANO);
        double xGuardado = juego.caballero().x();
        double yGuardado = juego.caballero().y();
        int hpGuardado = juego.caballero().hp();
        int escudoGuardado = juego.caballero().escudo();

        juego.procesarEntradaYActualizar(new Input(Set.of(Key.P), Set.of(Key.P)));
        asegurar(juego.estado() == EstadoJuego.PAUSADO, "Debe estar en PAUSADO con snapshot en disco");

        juego.mapaPiso().fijarSalaActual(2, 0);
        juego.caballero().mover(1, 1, List.of());
        juego.caballero().recibirDano(7);
        asegurar(juego.caballero().hp() < hpGuardado, "El caballero debio sufrir dano posterior");
        asegurar(juego.mapaPiso().colActual() == 2, "La sala actual debio cambiar antes de recargar");

        juego.procesarEntradaYActualizar(new Input(Set.of(Key.C), Set.of(Key.C)));

        asegurar(Math.abs(juego.caballero().x() - xGuardado) < 1e-9
                && Math.abs(juego.caballero().y() - yGuardado) < 1e-9,
                "Pulsar C debe restaurar la posicion exacta guardada");
        asegurar(juego.caballero().hp() == hpGuardado && juego.caballero().escudo() == escudoGuardado,
                "Pulsar C debe restaurar HP y escudo exactos");
        asegurar(juego.mapaPiso().colActual() == 0 && juego.mapaPiso().filaActual() == 0,
                "Pulsar C debe restaurar la sala (0, 0) guardada");
        asegurar(juego.caballero().armaSecundaria() == TipoArma.BASTON_ARCANO,
                "Pulsar C debe restaurar el arsenal guardado");
    }

    private static void prueba41MenuInicioDetectaPartidaPreviaYReanudaConEnter(Path dirTemp) {
        Path rutaGuardado = dirTemp.resolve("save41.txt");

        SoulKnightGame sesion1 = new SoulKnightGame(rutaGuardado);
        sesion1.start();
        sesion1.iniciarNuevaPartida(314159L);

        SalaMazmorra portalPiso1 = sesion1.mapaPiso().obtenerSala(3, 0);
        portalPiso1.marcarLimpia(true);
        sesion1.mapaPiso().fijarSalaActual(3, 0);
        portalPiso1.entrarSala();
        sesion1.caballero().restaurarEstado(
                480.0, 320.0, 1.0, 0.0,
                5, 4, 30, 150, 25,
                TipoArma.PISTOLA_GUARDIA, TipoArma.ESCOPETA_RUNICA,
                1, 0, 0, 6);
        sesion1.procesarEntradaYActualizar(new Input(Set.of(Key.F), Set.of(Key.F)));
        asegurar(sesion1.mapaPiso().numeroPiso() == 2, "Sesion 1 debe haber avanzado al piso 1-2");

        sesion1.mapaPiso().fijarSalaActual(1, -1);
        sesion1.mapaPiso().salaActual().entrarSala();
        sesion1.procesarEntradaYActualizar(new Input(Set.of(Key.P), Set.of(Key.P)));
        asegurar(Files.exists(rutaGuardado), "Sesion 1 debe haber guardado partida en disco");

        SoulKnightGame sesion2 = new SoulKnightGame(rutaGuardado);
        sesion2.start();
        asegurar(sesion2.estado() == EstadoJuego.MENU_INICIO, "Nueva instancia debe iniciar en MENU_INICIO");
        asegurar(sesion2.tienePartidaGuardada(), "Nueva instancia debe detectar partida previa en disco");

        sesion2.procesarEntradaYActualizar(new Input(Set.of(Key.ENTER), Set.of(Key.ENTER)));

        asegurar(sesion2.estado() == EstadoJuego.JUGANDO, "Pulsar ENTER en MENU_INICIO debe reanudar a JUGANDO");
        asegurar(sesion2.mapaPiso().numeroPiso() == 2, "Debe reanudar exactamente en piso 1-2");
        asegurar(sesion2.mapaPiso().colActual() == 1 && sesion2.mapaPiso().filaActual() == -1,
                "Debe reanudar exactamente en la sala de cofre (1, -1)");
        asegurar(sesion2.caballero().hp() == 5 && sesion2.caballero().oro() == 25,
                "Debe conservar HP=5 y oro=25 de la sesion previa");
        asegurar(sesion2.caballero().armaSecundaria() == TipoArma.ESCOPETA_RUNICA,
                "Debe conservar ESCOPETA_RUNICA equipada");
    }

    private static void prueba42ProgresionCompletaJefeVictoriaYGameOverReiniciable(Path dirTemp) {
        Path rutaGuardado = dirTemp.resolve("save42.txt");
        SoulKnightGame juego = new SoulKnightGame(rutaGuardado);
        juego.start();
        juego.iniciarNuevaPartida(271828L);

        for (int pisoEsperado = 1; pisoEsperado <= 2; pisoEsperado++) {
            asegurar(juego.mapaPiso().numeroPiso() == pisoEsperado, "Debe estar en piso " + pisoEsperado);
            juego.mapaPiso().fijarSalaActual(3, 0);
            SalaMazmorra salaPortal = juego.mapaPiso().salaActual();
            asegurar(salaPortal.tipo() == TipoSala.PORTAL, "Sala (3,0) en pisos 1-2 debe ser PORTAL");
            salaPortal.marcarLimpia(true);
            salaPortal.entrarSala();
            asegurar(salaPortal.portalActivo(), "Portal debe activarse al limpiar la sala");

            posicionarCaballeroEnCentro(juego);
            juego.procesarEntradaYActualizar(new Input(Set.of(Key.F), Set.of(Key.F)));
        }

        asegurar(juego.mapaPiso().numeroPiso() == 3, "Tras cruzar 2 portales debe llegar al piso 1-3");
        juego.mapaPiso().fijarSalaActual(3, 0);
        SalaMazmorra salaJefe = juego.mapaPiso().salaActual();
        asegurar(salaJefe.tipo() == TipoSala.JEFE, "Sala final en piso 1-3 debe ser JEFE");
        salaJefe.entrarSala();
        asegurar(salaJefe.bloqueada() && !salaJefe.portalActivo(),
                "Sala JEFE con el Guardian vivo debe sellar puertas y ocultar portal");

        CanvasContador lienzo = new CanvasContador();
        juego.draw(lienzo);
        asegurar(lienzo.operaciones > 0, "draw durante pelea con jefe debe dibujar barra de jefe");

        for (Enemigo e : salaJefe.enemigos()) {
            e.recibirDano(1000);
        }
        salaJefe.actualizarCombateYSala(juego.caballero(), SpritesJuego.vacio());
        asegurar(salaJefe.limpia() && !salaJefe.bloqueada() && salaJefe.portalActivo(),
                "Derrotar al jefe debe desbloquear la sala y activar el portal final");

        posicionarCaballeroEnCentro(juego);
        juego.procesarEntradaYActualizar(new Input(Set.of(Key.F), Set.of(Key.F)));
        asegurar(juego.estado() == EstadoJuego.VICTORIA,
                "Activar portal final en piso 1-3 debe cambiar estado a VICTORIA");

        juego.draw(lienzo);

        juego.procesarEntradaYActualizar(new Input(Set.of(Key.N), Set.of(Key.N)));
        asegurar(juego.estado() == EstadoJuego.JUGANDO && juego.mapaPiso().numeroPiso() == 1,
                "Pulsar N en VICTORIA debe iniciar nueva campana en piso 1-1");

        juego.caballero().recibirDano(100);
        asegurar(!juego.caballero().estaVivo(), "Dano letal debe dejar HP en 0");
        juego.procesarEntradaYActualizar(new Input(Set.of(), Set.of()));
        asegurar(juego.estado() == EstadoJuego.GAME_OVER,
                "Perder todo el HP debe cambiar estado a GAME_OVER");

        juego.draw(lienzo);

        juego.procesarEntradaYActualizar(new Input(Set.of(Key.N), Set.of(Key.N)));
        asegurar(juego.estado() == EstadoJuego.JUGANDO
                && juego.caballero().hp() == ConstantesJuego.HP_MAX_CABALLERO,
                "Pulsar N en GAME_OVER debe reiniciar con HP completo");
    }

    private static void posicionarCaballeroEnCentro(SoulKnightGame juego) {
        Caballero c = juego.caballero();
        c.restaurarEstado(
                ConstantesJuego.ANCHO_PANTALLA / 2.0,
                ConstantesJuego.ALTO_PANTALLA / 2.0,
                c.dirMiradaX(),
                c.dirMiradaY(),
                c.hp(),
                c.escudo(),
                c.framesSinDano(),
                c.energia(),
                c.oro(),
                c.armaPrimaria(),
                c.armaSecundaria(),
                c.indiceArmaActiva(),
                c.framesDobleArma(),
                c.enfriamientoHabilidad(),
                c.enemigosDerrotados());
    }

    private static void limpiarDirectorioSilencioso(Path dir) {
        if (dir == null || !Files.exists(dir)) {
            return;
        }
        try {
            Files.walk(dir)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException ignored) {
        }
    }

    private static void asegurar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    private static final class CanvasContador implements GameCanvas {

        int operaciones = 0;

        @Override
        public void clear(Color color) {
            operaciones++;
        }

        @Override
        public void setColor(Color color) {
            operaciones++;
        }

        @Override
        public void drawRectangle(double x, double y, double width, double height) {
            operaciones++;
        }

        @Override
        public void fillRectangle(double x, double y, double width, double height) {
            operaciones++;
        }

        @Override
        public void drawCircle(double x, double y, double radius) {
            operaciones++;
        }

        @Override
        public void fillCircle(double x, double y, double radius) {
            operaciones++;
        }

        @Override
        public void drawLine(double x1, double y1, double x2, double y2) {
            operaciones++;
        }

        @Override
        public void drawText(String text, double x, double y, int fontSize) {
            operaciones++;
        }

        @Override
        public void drawImage(GameImage image, double x, double y) {
            operaciones++;
        }

        @Override
        public void drawImage(GameImage image, double x, double y, double width, double height) {
            operaciones++;
        }

        @Override
        public void drawImageRotated(GameImage image, double x, double y, double angleDegrees) {
            operaciones++;
        }

        @Override
        public int width() {
            return ConstantesJuego.ANCHO_PANTALLA;
        }

        @Override
        public int height() {
            return ConstantesJuego.ALTO_PANTALLA;
        }
    }
}
