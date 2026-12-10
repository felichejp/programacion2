package juego;

import gamelab.core.Game;
import gamelab.errors.ResourceException;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Key;
import gamelab.resources.Images;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Ventana principal del juego usando el motor gamelab y 2 hilos independientes:
 * - Hilo 1 (HiloFondo): desplaza continuamente el fondo.
 * - Hilo 2 (HiloEnemigo): mueve continuamente la pelota enemiga roja.
 * - Hilo principal de gamelab (update/draw): lee teclado, mueve jugador y
 * objetivo, y dibuja.
 */
public final class AtrapaGame extends Game {

    private static final String NOMBRE_JUGADOR = "HOMERO";
    private static final Path ARCHIVO_ESTADO = Path.of("estado_juego.txt");
    private static final Path ARCHIVO_PUNTAJES = Path.of("puntajes.csv");
    private static final long INTERVALO_FONDO_MS = 25L;
    private static final long INTERVALO_ENEMIGO_MS = 16L;

    private static final Color COLOR_FONDO = new Color(20, 28, 44);
    private static final Color COLOR_CUADRICULA = new Color(32, 45, 70);
    private static final Color COLOR_BARRA_HUD = new Color(14, 19, 30);
    private static final Color COLOR_JUGADOR = new Color(72, 199, 142);

    private final RepositorioEstado repositorio = new RepositorioEstado();
    private EstadoJuego estado = new EstadoJuego();
    private TablaPuntajes tablaPuntajes = new TablaPuntajes();

    // private GameImage spriteFondo;//
    private GameImage spriteJugador;
    private GameImage spriteObjetivo;
    private GameImage spriteEnemigo;

    // Los 2 hilos secundarios que controlan 2 cosas distintas (fondo y enemigo).
    private HiloFondo tareaFondo;
    private Thread hiloFondo;
    private HiloEnemigo tareaEnemigo;
    private Thread hiloEnemigo;

    private int framesAvisoGuardado;
    private boolean gameOverYaRegistrado;
    private boolean mostrarTabla;

    public AtrapaGame() {
        super("Atrapa la rosquilla", EstadoJuego.ANCHO, EstadoJuego.ALTO);
    }

    /**
     * Se ejecuta al abrir la ventana: carga sprites, estado, puntajes y arranca los
     * 2 hilos.
     */
    @Override
    public void start() {
        cargarSprites();
        cargarEstado();
        cargarPuntajes();
        gameOverYaRegistrado = estado.gameOver();
        iniciarHilos();
    }

    private void iniciarHilos() {
        detenerHilos();

        tareaFondo = new HiloFondo(estado, INTERVALO_FONDO_MS);
        hiloFondo = new Thread(tareaFondo, "hilo-fondo");
        hiloFondo.setDaemon(true);
        hiloFondo.start();

        tareaEnemigo = new HiloEnemigo(estado, INTERVALO_ENEMIGO_MS);
        hiloEnemigo = new Thread(tareaEnemigo, "hilo-enemigo");
        hiloEnemigo.setDaemon(true);
        hiloEnemigo.start();
    }

    private void detenerHilos() {
        if (tareaFondo != null) {
            tareaFondo.detener();
        }
        if (tareaEnemigo != null) {
            tareaEnemigo.detener();
        }
        detenerThread(hiloFondo);
        detenerThread(hiloEnemigo);
    }

    private static void detenerThread(Thread hilo) {
        if (hilo != null && hilo.isAlive()) {
            hilo.interrupt();
            try {
                hilo.join(100L);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void cargarSprites() {
        spriteFondo = cargarSpriteOpcional("/sprites/fondo.png");
        spriteJugador = cargarSpriteOpcional("/sprites/jugador.png");
        spriteObjetivo = cargarSpriteOpcional("/sprites/objetivo.png");
        spriteEnemigo = cargarSpriteOpcional("/sprites/enemigo.png");
    }

    private GameImage cargarSpriteOpcional(String ruta) {
        try {
            return Images.load(ruta);
        } catch (ResourceException ex) {
            return null;
        }
    }

    private void cargarEstado() {
        try {
            estado = repositorio.cargar(ARCHIVO_ESTADO);
        } catch (IOException | IllegalArgumentException ex) {
            System.err.println("No se pudo cargar estado previo, iniciando partida nueva: " + ex.getMessage());
            estado = new EstadoJuego();
        }
    }

    private void cargarPuntajes() {
        try {
            tablaPuntajes = TablaPuntajes.cargar(ARCHIVO_PUNTAJES);
        } catch (IOException | IllegalArgumentException ex) {
            System.err.println("No se pudo cargar tabla de puntajes, iniciando vacia: " + ex.getMessage());
            tablaPuntajes = new TablaPuntajes();
        }
    }

    /**
     * Ciclo principal del motor (~60 FPS):
     * lee el teclado y mueve jugador y objetivo (el fondo y el enemigo corren en
     * sus propios hilos).
     */
    @Override
    public void update() {
        if (input().isKeyPressed(Key.ESCAPE)) {
            detenerHilos();
            guardarEstado();
            stop();
            return;
        }

        if (input().isKeyPressed(Key.P) && !estado.gameOver()) {
            estado.alternarPausa();
            guardarEstado();
        }

        if (input().isKeyPressed(Key.T)) {
            mostrarTabla = !mostrarTabla;
        }

        if (input().isKeyPressed(Key.G)) {
            guardarEstado();
        }

        if (input().isKeyPressed(Key.R)) {
            estado.reiniciar();
            gameOverYaRegistrado = false;
            mostrarTabla = false;
            guardarEstado();
            return;
        }

        leerDireccionDelTeclado();

        if (framesAvisoGuardado > 0) {
            framesAvisoGuardado--;
        }

        // El hilo principal mueve al jugador y al objetivo;
        // HiloFondo y HiloEnemigo mueven el fondo y el enemigo en paralelo.
        estado.avanzarJugador();
        estado.avanzarObjetivo();

        if (estado.gameOver() && !gameOverYaRegistrado) {
            registrarFinDePartida();
            gameOverYaRegistrado = true;
        }
    }

    private void registrarFinDePartida() {
        tablaPuntajes.registrar(NOMBRE_JUGADOR, estado.puntos());
        try {
            tablaPuntajes.guardar(ARCHIVO_PUNTAJES);
        } catch (IOException ex) {
            System.err.println("Error al guardar puntajes.csv: " + ex.getMessage());
        }
        guardarEstado();
    }

    private void leerDireccionDelTeclado() {
        if (input().isKeyPressed(Key.UP) || input().isKeyPressed(Key.W)) {
            estado.cambiarDireccion(Direccion.ARRIBA);
        } else if (input().isKeyPressed(Key.DOWN) || input().isKeyPressed(Key.S)) {
            estado.cambiarDireccion(Direccion.ABAJO);
        } else if (input().isKeyPressed(Key.LEFT) || input().isKeyPressed(Key.A)) {
            estado.cambiarDireccion(Direccion.IZQUIERDA);
        } else if (input().isKeyPressed(Key.RIGHT) || input().isKeyPressed(Key.D)) {
            estado.cambiarDireccion(Direccion.DERECHA);
        }
    }

    private void guardarEstado() {
        try {
            repositorio.guardar(ARCHIVO_ESTADO, estado);
            framesAvisoGuardado = 90;
        } catch (IOException ex) {
            System.err.println("Error al guardar estado_juego.txt: " + ex.getMessage());
        }
    }

    /**
     * Dibuja un cuadro completo sincronizando sobre 'estado' para evitar lecturas
     * inconsistentes mientras HiloFondo y HiloEnemigo actualizan sus valores.
     */
    @Override
    public void draw(GameCanvas canvas) {
        synchronized (estado) {
            dibujarFondo(canvas);
            dibujarObjetivo(canvas);
            dibujarEnemigo(canvas);
            dibujarJugador(canvas);
            dibujarMarcador(canvas);

            if (estado.gameOver()) {
                dibujarPanelTabla(canvas, "GAME OVER - TOP PUNTAJES", "Presiona R para reiniciar", Color.RED);
            } else if (mostrarTabla) {
                dibujarPanelTabla(canvas, "TABLA DE PUNTAJES (TOP 5)", "Presiona T para cerrar", Color.YELLOW);
            } else if (estado.pausado()) {
                dibujarBannerPausa(canvas);
            }
        }
    }

    /**
     * Dibuja el fondo en movimiento continuo: dibuja fondo.png dos veces seguidas
     * usando fondoOffsetY para lograr un desplazamiento vertical infinito sin
     * cortes.
     */
    private void dibujarFondo(GameCanvas canvas) {
        double offset = estado.fondoOffsetY();
        if (spriteFondo != null) {
            canvas.drawImage(spriteFondo, 0, offset, canvas.width(), canvas.height());
            canvas.drawImage(spriteFondo, 0, offset - canvas.height(), canvas.width(), canvas.height());
        } else {
            canvas.clear(COLOR_FONDO);
            canvas.setColor(COLOR_CUADRICULA);
            for (int x = 40; x < EstadoJuego.ANCHO; x += 40) {
                canvas.drawLine(x, EstadoJuego.MIN_Y, x, EstadoJuego.ALTO);
            }
            int desplazamientoGrid = (int) (offset % 40);
            for (int y = EstadoJuego.MIN_Y + desplazamientoGrid; y < EstadoJuego.ALTO; y += 40) {
                canvas.drawLine(0, y, EstadoJuego.ANCHO, y);
            }
        }

        canvas.setColor(COLOR_BARRA_HUD);
        canvas.fillRectangle(0, 0, EstadoJuego.ANCHO, EstadoJuego.MIN_Y);

        canvas.setColor(Color.GRAY);
        canvas.drawRectangle(0, EstadoJuego.MIN_Y, EstadoJuego.ANCHO - 1, EstadoJuego.ALTO - EstadoJuego.MIN_Y - 1);
    }

    private void dibujarObjetivo(GameCanvas canvas) {
        if (spriteObjetivo != null) {
            canvas.drawImage(spriteObjetivo,
                    estado.objetivoX() - spriteObjetivo.width() * 0.5,
                    estado.objetivoY() - spriteObjetivo.height() * 0.5);
        } else {
            canvas.setColor(Color.YELLOW);
            canvas.fillCircle(estado.objetivoX(), estado.objetivoY(), EstadoJuego.RADIO_OBJETIVO);
        }
    }

    private void dibujarEnemigo(GameCanvas canvas) {
        if (spriteEnemigo != null) {
            canvas.drawImage(spriteEnemigo,
                    estado.enemigoX() - spriteEnemigo.width() * 0.5,
                    estado.enemigoY() - spriteEnemigo.height() * 0.5);
        } else {
            canvas.setColor(Color.RED);
            canvas.fillCircle(estado.enemigoX(), estado.enemigoY(), EstadoJuego.RADIO_ENEMIGO);
        }
    }

    private void dibujarJugador(GameCanvas canvas) {
        if (spriteJugador != null) {
            canvas.drawImage(spriteJugador,
                    estado.jugadorX() - spriteJugador.width() * 0.5,
                    estado.jugadorY() - spriteJugador.height() * 0.5);
        } else {
            double radio = EstadoJuego.RADIO_JUGADOR;
            canvas.setColor(COLOR_JUGADOR);
            canvas.fillRectangle(
                    estado.jugadorX() - radio,
                    estado.jugadorY() - radio,
                    radio * 2,
                    radio * 2);
        }
    }

    private void dibujarMarcador(GameCanvas canvas) {
        String textoEstado = estado.gameOver() ? "GAME OVER" : (estado.pausado() ? "PAUSA" : "JUGANDO");
        int record = Math.max(estado.puntos(), tablaPuntajes.mejorPuntaje());
        canvas.setColor(Color.WHITE);
        canvas.drawText(
                String.format("PUNTOS: %d  |  RECORD: %d  |  ESTADO: %s  |  ENEMIGO: %.2fx",
                        estado.puntos(), record, textoEstado, estado.factorVelocidadEnemigo()),
                14, 24, 15);
        canvas.drawText(
                "Flechas/WASD: Mover | P: Pausa | T: Tabla | G: Guardar | R: Reiniciar | ESC: Salir",
                14, 46, 12);

        if (framesAvisoGuardado > 0) {
            canvas.setColor(Color.YELLOW);
            canvas.drawText("GUARDADO", EstadoJuego.ANCHO - 105, 24, 13);
        }
    }

    private void dibujarBannerPausa(GameCanvas canvas) {
        canvas.setColor(Color.BLACK);
        canvas.fillRectangle(170, 270, 460, 70);
        canvas.setColor(Color.YELLOW);
        canvas.drawRectangle(170, 270, 460, 70);
        canvas.drawText("PAUSA (Presiona P para continuar)", 215, 312, 18);
    }

    private void dibujarPanelTabla(GameCanvas canvas, String titulo, String pie, Color colorBorde) {
        canvas.setColor(Color.BLACK);
        canvas.fillRectangle(180, 175, 440, 270);
        canvas.setColor(colorBorde);
        canvas.drawRectangle(180, 175, 440, 270);
        canvas.drawText(titulo, 220, 210, 18);

        List<TablaPuntajes.Registro> mejores = tablaPuntajes.top(5);
        canvas.setColor(Color.WHITE);
        if (mejores.isEmpty()) {
            canvas.drawText("Sin puntajes registrados todavia.", 240, 260, 15);
        } else {
            for (int i = 0; i < mejores.size(); i++) {
                TablaPuntajes.Registro reg = mejores.get(i);
                String fila = String.format("%d. %s  -  %d pts", i + 1, reg.jugador(), reg.puntos());
                canvas.drawText(fila, 245, 250 + i * 28, 16);
            }
        }

        canvas.setColor(Color.YELLOW);
        canvas.drawText(pie, 245, 420, 15);
    }

    public static void main(String[] args) {
        new AtrapaGame().run();
    }
}
