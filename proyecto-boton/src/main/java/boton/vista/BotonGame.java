package boton.vista;

import boton.hilos.AnimadorFondo;
import boton.hilos.BuzonObjetos;
import boton.hilos.GeneradorItems;
import boton.modelo.Auto;
import boton.modelo.Entidad;
import boton.modelo.EstadoJuego;
import boton.modelo.ItemRecolectable;
import boton.modelo.MotorJuego;
import boton.modelo.Nivel;
import boton.modelo.Pato;
import boton.persistencia.RepositorioPartida;
import boton.persistencia.RepositorioRecords;
import gamelab.core.Game;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Key;
import java.io.IOException;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Ventana principal de El Camino de BOTÓN sobre GameLab.
 */
public final class BotonGame extends Game {

    private static final Path ARCHIVO_PAUSA = Path.of("partida_pato.csv");
    private static final Path ARCHIVO_RECORDS = Path.of("records_boton.csv");
    private static final String[] NOMBRES_JUGADOR = {"boton", "foca", "pato", "pez"};
    private static final double VELOCIDAD_SCROLL_FONDO = 1.5;
    private static final long INTERVALO_FONDO_MS = 16L;
    private static final long INTERVALO_ITEMS_MS = 3500L;

    private final CargadorSprites cargador = new CargadorSprites();
    private final BuzonObjetos buzonItems = new BuzonObjetos();
    private final RepositorioPartida repositorioPartida = new RepositorioPartida();
    private final RepositorioRecords repositorioRecords = new RepositorioRecords();
    private final Map<Nivel, GameImage> fondos = new EnumMap<>(Nivel.class);

    private int indiceNombre = 0;
    private boolean seleccionandoNombre = true;
    private boolean recordGuardado = false;
    private List<RepositorioRecords.Registro> mejoresRecords = List.of();

    private MotorJuego motor = new MotorJuego();
    private AnimadorFondo animadorFondo;
    private GeneradorItems generadorItems;

    private GameImage spritePato;
    private GameImage spriteMoneda;
    private GameImage spriteBotiquin;
    private GameImage[] spritesAutoDia;
    private GameImage[] spritesAutoTarde;
    private GameImage[] spritesAutoNoche;

    public BotonGame() {
        super("El Camino de BOTÓN", (int) Entidad.ANCHO_PANTALLA, (int) Entidad.ALTO_PANTALLA);
    }

    @Override
    public void start() {
        cargarRecursos();
        restaurarSiExistePartida();

        animadorFondo = new AnimadorFondo(VELOCIDAD_SCROLL_FONDO, INTERVALO_FONDO_MS);
        animadorFondo.fijarOffsetX(motor.offsetFondoX());
        animadorFondo.fijarEnMovimiento(motor.estado() == EstadoJuego.JUGANDO);

        generadorItems = new GeneradorItems(buzonItems, INTERVALO_ITEMS_MS);
        generadorItems.fijarActivoGenerando(motor.estado() == EstadoJuego.JUGANDO);

        Thread hiloFondo = new Thread(animadorFondo, "hilo-animador-fondo");
        hiloFondo.setDaemon(true);
        hiloFondo.start();

        Thread hiloItems = new Thread(generadorItems, "hilo-generador-items");
        hiloItems.setDaemon(true);
        hiloItems.start();
    }

    private void cargarRecursos() {
        spritePato = cargador.cargarOpcional("/sprites/pato.png");
        spriteMoneda = cargador.cargarOpcional("/sprites/moneda.png");
        spriteBotiquin = cargador.cargarOpcional("/sprites/botiquin.png");

        for (Nivel nivel : Nivel.values()) {
            fondos.put(nivel, cargador.cargarOpcional(nivel.rutaFondo()));
        }

        spritesAutoDia = new GameImage[]{
            cargador.cargarOpcional("/sprites/auto_dia_1.png"),
            cargador.cargarOpcional("/sprites/auto_dia_2.png")
        };
        spritesAutoTarde = new GameImage[]{
            cargador.cargarOpcional("/sprites/auto_tarde_1.png"),
            cargador.cargarOpcional("/sprites/auto_tarde_2.png")
        };
        spritesAutoNoche = new GameImage[]{
            cargador.cargarOpcional("/sprites/auto_noche_1.png"),
            cargador.cargarOpcional("/sprites/auto_noche_2.png")
        };
    }

    private void restaurarSiExistePartida() {
        try {
            repositorioPartida.cargar(ARCHIVO_PAUSA).ifPresent(restaurado -> motor = restaurado);
        } catch (IOException | RuntimeException e) {
            motor = new MotorJuego();
        }
    }

    @Override
    public void update() {
        if (input().isKeyPressed(Key.ESCAPE)) {
            detenerHilos();
            stop();
            return;
        }

        if (seleccionandoNombre) {
            if (input().isKeyPressed(Key.LEFT) || input().isKeyPressed(Key.A)) {
                indiceNombre = (indiceNombre - 1 + NOMBRES_JUGADOR.length) % NOMBRES_JUGADOR.length;
            } else if (input().isKeyPressed(Key.RIGHT) || input().isKeyPressed(Key.D)) {
                indiceNombre = (indiceNombre + 1) % NOMBRES_JUGADOR.length;
            } else if (input().isKeyPressed(Key.ENTER)) {
                seleccionandoNombre = false;
                recordGuardado = false;
            }
            animadorFondo.fijarEnMovimiento(false);
            generadorItems.fijarActivoGenerando(false);
            return;
        }

        if (input().isKeyPressed(Key.P)) {
            motor.alternarPausa();
            motor.fijarOffsetFondoX(animadorFondo.offsetX());
            try {
                repositorioPartida.guardar(ARCHIVO_PAUSA, motor);
            } catch (IOException ignored) {
                // Mantiene la ventana activa si falla la escritura en disco
            }
        }

        if (input().isKeyPressed(Key.R)) {
            restaurarSiExistePartida();
            animadorFondo.fijarOffsetX(motor.offsetFondoX());
        }

        if (input().isKeyPressed(Key.ENTER)) {
            motor.reiniciarPartida();
            animadorFondo.fijarOffsetX(0.0);
            buzonItems.extraerPendientes();
            recordGuardado = false;
        }

        if ((motor.estado() == EstadoJuego.VICTORIA || motor.estado() == EstadoJuego.GAME_OVER) && !recordGuardado) {
            mejoresRecords = repositorioRecords.guardarYListar(
                    ARCHIVO_RECORDS, NOMBRES_JUGADOR[indiceNombre], motor.pato().puntos(), 5);
            recordGuardado = true;
        }

        boolean jugando = motor.estado() == EstadoJuego.JUGANDO;
        animadorFondo.fijarEnMovimiento(jugando);
        generadorItems.fijarActivoGenerando(jugando);

        if (!jugando) {
            return;
        }

        motor.fijarOffsetFondoX(animadorFondo.offsetX());
        double dx = leerDesplazamientoHorizontal();
        double dy = leerDesplazamientoVertical();
        List<ItemRecolectable> nuevos = buzonItems.extraerPendientes();
        motor.actualizarTick(dx, dy, nuevos);
    }

    private double leerDesplazamientoHorizontal() {
        double dx = 0.0;
        if (input().isKeyPressed(Key.LEFT) || input().isKeyPressed(Key.A)) {
            dx -= MotorJuego.PASO_HORIZONTAL;
        }
        if (input().isKeyPressed(Key.RIGHT) || input().isKeyPressed(Key.D)) {
            dx += MotorJuego.PASO_HORIZONTAL;
        }
        return dx;
    }

    private double leerDesplazamientoVertical() {
        int direccion = 0;
        if (input().isKeyPressed(Key.UP) || input().isKeyPressed(Key.W)) {
            direccion--;
        }
        if (input().isKeyPressed(Key.DOWN) || input().isKeyPressed(Key.S)) {
            direccion++;
        }
        return MotorJuego.calcularSaltoVertical(motor.pato().y(), direccion);
    }

    private void detenerHilos() {
        if (animadorFondo != null) {
            animadorFondo.detener();
        }
        if (generadorItems != null) {
            generadorItems.detener();
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        dibujarFondoEnMovimiento(canvas);
        dibujarCarriles(canvas);
        dibujarItems(canvas);
        dibujarAutos(canvas);
        dibujarPato(canvas);
        dibujarHud(canvas);
    }

    private void dibujarFondoEnMovimiento(GameCanvas canvas) {
        GameImage fondo = fondos.get(motor.nivelActual());
        double offset = motor.offsetFondoX();
        if (fondo != null) {
            canvas.drawImage(fondo, -offset, 0, canvas.width(), canvas.height());
            canvas.drawImage(fondo, canvas.width() - offset, 0, canvas.width(), canvas.height());
            return;
        }
        Color colorBase = switch (motor.nivelActual()) {
            case CIUDAD_DIA -> new Color(90, 155, 220);
            case CIUDAD_ATARDECER -> new Color(210, 115, 70);
            case CIUDAD_NOCHE -> new Color(25, 30, 60);
            case ESTANQUE -> new Color(55, 165, 130);
        };
        canvas.clear(colorBase);
    }

    private void dibujarCarriles(GameCanvas canvas) {
        if (motor.nivelActual() == Nivel.ESTANQUE) {
            return;
        }
        canvas.setColor(new Color(55, 55, 60));
        canvas.fillRectangle(0, 105, canvas.width(), 375);

        // Líneas punteadas móviles para reforzar el movimiento constante del fondo
        canvas.setColor(Color.WHITE);
        double desplazamiento = motor.offsetFondoX() % 80;
        for (double carrilY : MotorJuego.CARRILES_Y) {
            for (double x = -desplazamiento; x < canvas.width(); x += 80) {
                canvas.fillRectangle(x, carrilY + 34, 40, 4);
            }
        }
    }

    private void dibujarItems(GameCanvas canvas) {
        for (ItemRecolectable item : motor.items()) {
            boolean esMoneda = "MONEDA".equals(item.tipo());
            GameImage sprite = esMoneda ? spriteMoneda : spriteBotiquin;
            if (sprite != null) {
                canvas.drawImage(sprite, item.x() - item.radio(), item.y() - item.radio(),
                        item.radio() * 2, item.radio() * 2);
            } else {
                canvas.setColor(esMoneda ? Color.YELLOW : Color.GREEN);
                canvas.fillCircle(item.x(), item.y(), item.radio());
            }
        }
    }

    private void dibujarAutos(GameCanvas canvas) {
        GameImage[] spritesNivel = switch (motor.nivelActual()) {
            case CIUDAD_DIA -> spritesAutoDia;
            case CIUDAD_ATARDECER -> spritesAutoTarde;
            case CIUDAD_NOCHE, ESTANQUE -> spritesAutoNoche;
        };
        for (Auto auto : motor.autos()) {
            int idx = Math.max(0, (auto.variante() - 1) % spritesNivel.length);
            GameImage sprite = spritesNivel[idx];
            if (sprite != null) {
                canvas.drawImage(sprite, auto.x() - auto.radio(), auto.y() - auto.radio(),
                        auto.radio() * 2, auto.radio() * 2);
            } else {
                canvas.setColor(auto.velocidadX() > 0 ? Color.RED : Color.BLUE);
                canvas.fillRectangle(auto.x() - auto.radio(), auto.y() - 14, auto.radio() * 2, 28);
            }
        }
    }

    private void dibujarPato(GameCanvas canvas) {
        Pato pato = motor.pato();
        if (pato.esInvulnerable() && (pato.framesInvulnerable() / 6) % 2 == 0) {
            return;
        }
        if (spritePato != null) {
            canvas.drawImage(spritePato, pato.x() - pato.radio(), pato.y() - pato.radio(),
                    pato.radio() * 2, pato.radio() * 2);
        } else {
            canvas.setColor(Color.YELLOW);
            canvas.fillCircle(pato.x(), pato.y(), pato.radio());
        }
    }

    private void dibujarHud(GameCanvas canvas) {
        canvas.setColor(Color.WHITE);
        canvas.drawText(
                String.format("%s | %s | VIDAS: %d | PTS: %d | [P] Pausa | [R] Cargar | [ENTER] Reiniciar",
                        NOMBRES_JUGADOR[indiceNombre].toUpperCase(),
                        motor.nivelActual().nombreVisible(),
                        motor.pato().vidas(),
                        motor.pato().puntos()),
                12, 26, 14);

        if (seleccionandoNombre) {
            canvas.setColor(Color.BLACK);
            canvas.fillRectangle(120, 170, 560, 240);
            canvas.setColor(Color.YELLOW);
            canvas.drawText("ELIGE TU NOMBRE DE JUGADOR", 220, 220, 22);
            canvas.setColor(Color.WHITE);
            canvas.drawText("<  " + NOMBRES_JUGADOR[indiceNombre].toUpperCase() + "  >", 325, 280, 28);
            canvas.drawText("Usa IZQUIERDA / DERECHA (o A / D) para cambiar", 185, 330, 16);
            canvas.setColor(Color.GREEN);
            canvas.drawText("Pulsa ENTER para comenzar", 265, 370, 18);
            return;
        }

        if (motor.estado() == EstadoJuego.PAUSADO) {
            canvas.setColor(Color.YELLOW);
            canvas.drawText("PAUSA (partida guardada) - Pulsa P para continuar", 180, 300, 22);
        } else if (motor.estado() == EstadoJuego.VICTORIA) {
            canvas.setColor(Color.GREEN);
            canvas.drawText("¡VICTORIA! " + NOMBRES_JUGADOR[indiceNombre].toUpperCase() + " llego al estanque", 190, 210, 24);
            canvas.setColor(Color.WHITE);
            canvas.drawText("Pulsa ENTER para volver a jugar o ESC para salir", 190, 245, 16);
            dibujarRecords(canvas, 285);
        } else if (motor.estado() == EstadoJuego.GAME_OVER) {
            canvas.setColor(Color.RED);
            canvas.drawText("GAME OVER", 330, 210, 28);
            canvas.setColor(Color.WHITE);
            canvas.drawText("Pulsa ENTER para reiniciar, R para cargar pausa o ESC", 160, 245, 16);
            dibujarRecords(canvas, 285);
        }
    }

    private void dibujarRecords(GameCanvas canvas, int yInicial) {
        canvas.setColor(Color.BLACK);
        canvas.fillRectangle(230, yInicial - 25, 340, 165);
        canvas.setColor(Color.YELLOW);
        canvas.drawText("MEJORES RECORDS", 315, yInicial, 18);
        canvas.setColor(Color.WHITE);
        int y = yInicial + 28;
        for (int i = 0; i < mejoresRecords.size(); i++) {
            RepositorioRecords.Registro r = mejoresRecords.get(i);
            canvas.drawText(String.format("%d. %-8s - %d pts", i + 1, r.nombre().toUpperCase(), r.puntos()), 285, y, 16);
            y += 24;
        }
    }

    public static void main(String[] args) {
        new BotonGame().run();
    }
}
