package autopista;

import gamelab.core.Game;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Key;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Ventana principal (800x600) del Proyecto Final: Autopista / Esquiva Tráfico.
 *
 * <p>
 * Integra movimiento constante de fondo y tráfico, teclado, pausa con
 * persistencia
 * en disco ({@code partida_guardada.txt}) y sincronización TCP con
 * {@link ServidorAutopista}.
 */
public final class AutopistaGame extends Game {

    // Nombre del archivo donde se guarda y restaura la partida al pausar o salir
    private static final Path ARCHIVO_PARTIDA = Path.of("partida_guardada.txt");

    private final String piloto;
    private final String hostServidor;
    private final int puertoServidor;

    private final CargadorDeSprites cargador = new CargadorDeSprites();
    private final RepositorioEstadoJuego repositorio = new RepositorioEstadoJuego();

    private GameImage fondo;
    private MundoAutopista mundo;
    private ClienteRedAutopista clienteRed;
    private Thread hiloRed;
    private int framesAviso;
    private String mensajeAviso = "";

    public AutopistaGame(String piloto, String hostServidor, int puertoServidor) {
        super("Autopista F1 2D - Proyecto Final (" + piloto + ")", 800, 600);
        this.piloto = piloto;
        this.hostServidor = hostServidor;
        this.puertoServidor = puertoServidor;
    }

    @Override
    public void start() {
        // 1. Cargar sprites: el fondo es decorativo (puede ser null) y los
        // vehículos/conos son esenciales
        fondo = cargador.cargarDecorativo("/sprites/fondo-autopista.png");
        GameImage spriteJugador = cargador.cargarEsencial("/sprites/carro-jugador.png", "carro jugador");
        GameImage spriteEnemigo = cargador.cargarEsencial("/sprites/carro-enemigo.png", "carro enemigo");
        GameImage spriteCono = cargador.cargarEsencial("/sprites/cono.png", "cono de trafico");

        // 2. Crear el mundo y conectar el teclado al carro del jugador
        mundo = new MundoAutopista(spriteJugador, spriteEnemigo, spriteCono);
        mundo.carro().fijarInput(input());

        // 3. Si existe una partida guardada con vidas disponibles, reanudarla
        // automáticamente
        try {
            EstadoPartida previa = repositorio.cargar(ARCHIVO_PARTIDA);
            if (previa != null && previa.vidas() > 0) {
                mundo.restaurarEstado(previa);
                mostrarAviso("PARTIDA REANUDADA DESDE DISCO", 180);
            }
        } catch (IOException e) {
            mostrarAviso("Iniciando partida nueva", 120);
        }

        // 4. Iniciar el cliente TCP en segundo plano (daemon) para no bloquear los 60
        // FPS
        clienteRed = new ClienteRedAutopista(hostServidor, puertoServidor, piloto, 1000L);
        clienteRed.actualizarEstadoLocal(mundo.puntos(), mundo.carro().vidas());
        hiloRed = new Thread(clienteRed, "cliente-red-autopista");
        hiloRed.setDaemon(true);
        hiloRed.start();
    }

    private void mostrarAviso(String texto, int duracionFrames) {
        this.mensajeAviso = texto;
        this.framesAviso = duracionFrames;
    }

    private void guardarEstadoActual() {
        try {
            repositorio.guardar(ARCHIVO_PARTIDA, mundo.exportarEstado());
        } catch (IOException e) {
            mostrarAviso("No se pudo guardar partida: " + e.getMessage(), 150);
        }
    }

    @Override
    public void update() {
        // Salir con ESC guardando antes el progreso si el jugador sigue vivo
        if (input().isKeyPressed(Key.ESCAPE)) {
            if (!mundo.carro().estaDestruido()) {
                guardarEstadoActual();
            }
            if (clienteRed != null) {
                clienteRed.detener();
            }
            stop();
            return;
        }

        // Reiniciar partida desde cero con R y borrar el archivo guardado previo
        if (input().isKeyPressed(Key.R)) {
            mundo.reiniciarPartida();
            mundo.carro().fijarInput(input());
            repositorio.eliminarSiExiste(ARCHIVO_PARTIDA);
            mostrarAviso("NUEVA CARRERA INICIADA", 120);
        }

        // Alternar pausa con P y persistir el estado actual en disco al pausar
        if (!mundo.carro().estaDestruido() && input().isKeyPressed(Key.P)) {
            mundo.alternarPausa();
            if (mundo.pausado()) {
                guardarEstadoActual();
            }
        }

        if (framesAviso > 0) {
            framesAviso--;
        }

        // Actualizar física del mundo y limpiar el guardado solo en el instante de Game
        // Over
        boolean estabaDestruido = mundo.carro().estaDestruido();
        mundo.carro().fijarInput(input());
        mundo.update();

        if (!estabaDestruido && mundo.carro().estaDestruido()) {
            repositorio.eliminarSiExiste(ARCHIVO_PARTIDA);
        }

        // Enviar los puntos actuales al hilo cliente para sincronizar con el servidor
        if (clienteRed != null) {
            clienteRed.actualizarEstadoLocal(mundo.puntos(), mundo.carro().vidas());
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        mundo.draw(canvas, fondo);

        // Panel superior HUD
        canvas.setColor(Color.BLACK);
        canvas.fillRectangle(0, 0, 800, 56);
        canvas.setColor(Color.WHITE);
        canvas.drawText(
                String.format(Locale.US,
                        "PILOTO: %s | PUNTOS: %d | VIDAS: %d | VELOCIDAD: %.1f | [P] Pausa/Guardar [R] Reiniciar",
                        piloto, mundo.puntos(), mundo.carro().vidas(), mundo.velocidadBase() * 25.0),
                14, 22, 14);

        canvas.setColor(clienteRed != null && clienteRed.conectado() ? Color.GREEN : Color.YELLOW);
        String infoRed = (clienteRed != null) ? clienteRed.ultimoRankingTexto() : "MODO LOCAL";
        canvas.drawText(infoRed, 14, 44, 13);

        if (framesAviso > 0 && !mundo.pausado() && !mundo.carro().estaDestruido()) {
            canvas.setColor(Color.BLACK);
            canvas.fillRectangle(220, 70, 360, 34);
            canvas.setColor(Color.GREEN);
            canvas.drawRectangle(220, 70, 360, 34);
            canvas.drawText(mensajeAviso, 240, 93, 15);
        }

        if (mundo.pausado() && !mundo.carro().estaDestruido()) {
            canvas.setColor(Color.BLACK);
            canvas.fillRectangle(135, 250, 530, 84);
            canvas.setColor(Color.YELLOW);
            canvas.drawRectangle(135, 250, 530, 84);
            canvas.drawText("PAUSA - Presiona P para continuar", 215, 286, 22);
            canvas.setColor(Color.WHITE);
            canvas.drawText("Estado guardado automaticamente en partida_guardada.txt", 185, 316, 14);
        }

        if (mundo.carro().estaDestruido()) {
            canvas.setColor(Color.BLACK);
            canvas.fillRectangle(155, 240, 490, 96);
            canvas.setColor(Color.RED);
            canvas.drawRectangle(155, 240, 490, 96);
            canvas.drawText("GAME OVER - PUNTOS FINALES: " + mundo.puntos(), 205, 278, 20);
            canvas.setColor(Color.YELLOW);
            canvas.drawText("Presiona R para nueva carrera o ESC para salir", 215, 312, 15);
        }
    }

    public static void main(String[] args) {
        String piloto = (args.length >= 1) ? args[0] : "GUS-01";
        String host = (args.length >= 2) ? args[1] : "127.0.0.1";
        int puerto = (args.length >= 3) ? Integer.parseInt(args[2]) : ServidorAutopista.PUERTO_POR_DEFECTO;
        new AutopistaGame(piloto, host, puerto).run();
    }
}
