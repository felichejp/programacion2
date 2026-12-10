package inicio;

import gamelab.core.Game;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Key;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Juego de pesca: entra directo a jugar, descubre peces con tu caña, evita la basura y
 * sobrevive a los peligros que jalan la caña.
 */
public final class PescaGame extends Game {

    private static final int PECES_INICIALES = 4;
    private static final int FRAMES_AVISO = 180;
    private static final String NOMBRE_JUGADOR = "JUG-01";
    private static final Color AZUL_GAME_OVER = new Color(14, 52, 106);

    private final CargadorDeSprites sprites = new CargadorDeSprites();
    private final RankingPesca ranking = new RankingPesca();
    private final List<ElementoMarino> elementos = new ArrayList<>();
    private final Set<TipoPez> descubiertos = EnumSet.noneOf(TipoPez.class);
    private final Random azar = new Random();

    private boolean enGameOver;
    private Barca barca;
    private BuzonMarino buzon;
    private GeneradorMarino generador;
    private Thread hiloGenerador;
    private long frames;
    private String avisoDescubrimiento = "";
    private int framesAviso;
    private String mensajeDerrota = "";
    private RegistroPesca ultimoRegistro;

    public PescaGame() {
        super("pesca", 800, 600);
    }

    @Override
    public void start() {
        sprites.cargarTodo();
        if (!sprites.rutasFaltantes().isEmpty()) {
            System.out.println("Sprites faltantes (se usan figuras de respaldo): " + sprites.rutasFaltantes());
        }
        iniciarPartida();
    }

    private void iniciarPartida() {
        detenerGenerador();
        elementos.clear();
        descubiertos.clear();
        frames = 0;
        framesAviso = 0;
        mensajeDerrota = "";
        enGameOver = false;

        barca = new Barca(EntidadMovil.ANCHO / 2.0 - 50.0, sprites.barca());
        barca.fijarInput(input());
        buzon = new BuzonMarino();
        generador = new GeneradorMarino(buzon, sprites, GeneradorMarino.INTERVALO_POR_DEFECTO_MS, azar);
        for (int i = 0; i < PECES_INICIALES; i++) {
            Pez p = generador.crearPez();
            p.fijarPosicion(80.0 + azar.nextDouble() * (EntidadMovil.ANCHO - 160.0), p.y());
            elementos.add(p);
        }
        hiloGenerador = new Thread(generador, "generador-marino");
        hiloGenerador.setDaemon(true);
        hiloGenerador.start();
    }

    private void detenerGenerador() {
        if (generador != null) {
            generador.detener();
        }
    }

    private double segundosJugados() {
        return frames / Barca.FPS;
    }

    @Override
    public void update() {
        if (input().isKeyPressed(Key.ESCAPE)) {
            detenerGenerador();
            stop();
            return;
        }
        if (enGameOver) {
            if (input().isKeyPressed(Key.R) || input().isKeyPressed(Key.ENTER)) {
                iniciarPartida();
            }
            return;
        }
        actualizarPartida();
    }

    private void actualizarPartida() {
        frames++;
        barca.fijarInput(input());
        barca.update();

        for (ElementoMarino e : buzon.extraerPendientes()) {
            elementos.add(e);
        }

        Iterator<ElementoMarino> it = elementos.iterator();
        while (it.hasNext()) {
            ElementoMarino e = it.next();
            e.update();
            if (e.haSalido()) {
                it.remove();
            }
        }

        for (ElementoMarino e : elementos) {
            if (barca.intentarEngancharElemento(e)) {
                if (e instanceof Peligro p) {
                    terminarPartida(p.mensajeDerrota());
                    return;
                }
                break;
            }
        }

        ElementoMarino recogido = barca.recogerSiLlegoArriba();
        if (recogido != null) {
            elementos.remove(recogido);
            if (recogido instanceof Pez pez && descubiertos.add(pez.tipo())) {
                avisoDescubrimiento = "Nuevo hallazgo: " + pez.nombre();
                framesAviso = FRAMES_AVISO;
            }
        }
        if (framesAviso > 0) {
            framesAviso--;
        }
    }

    private void terminarPartida(String mensaje) {
        detenerGenerador();
        mensajeDerrota = mensaje;
        ultimoRegistro = new RegistroPesca(NOMBRE_JUGADOR, segundosJugados(), descubiertos.size());
        ranking.registrar(ultimoRegistro);
        enGameOver = true;
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (enGameOver) {
            dibujarGameOver(canvas);
            return;
        }
        Ambiente ambiente = Ambiente.segunTiempo(segundosJugados());
        dibujarFondo(canvas, ambiente);
        for (ElementoMarino e : elementos) {
            e.draw(canvas);
        }
        barca.draw(canvas);
        dibujarMarcador(canvas, ambiente);
    }

    private void dibujarFondo(GameCanvas canvas, Ambiente ambiente) {
        GameImage fondo = sprites.fondo(ambiente);
        if (fondo != null) {
            canvas.drawImage(fondo, 0, 0, canvas.width(), canvas.height());
            return;
        }
        boolean dia = ambiente == Ambiente.DIA;
        double agua = EntidadMovil.LINEA_AGUA;
        canvas.setColor(dia ? new Color(135, 206, 235) : new Color(15, 20, 50));
        canvas.fillRectangle(0, 0, canvas.width(), agua);
        canvas.setColor(dia ? Color.YELLOW : new Color(230, 230, 210));
        canvas.fillCircle(680, 70, 36);
        canvas.setColor(dia ? new Color(70, 170, 230) : new Color(20, 50, 100));
        canvas.fillRectangle(0, agua, canvas.width(), 30);
        canvas.setColor(dia ? new Color(25, 95, 170) : new Color(8, 25, 60));
        canvas.fillRectangle(0, agua + 30, canvas.width(), canvas.height() - agua - 30);
    }

    private static void dibujarTexto(GameCanvas canvas, String texto, double x, double y, int tamano, Color color) {
        canvas.setColor(Color.BLACK);
        canvas.drawText(texto, x + 1.5, y + 1.5, tamano);
        canvas.setColor(color);
        canvas.drawText(texto, x, y, tamano);
    }

    private void dibujarMarcador(GameCanvas canvas, Ambiente ambiente) {
        dibujarTexto(canvas, String.format("Tiempo: %s   Peces: %d/%d   %s",
                RankingPesca.formatearTiempo(segundosJugados()),
                descubiertos.size(), TipoPez.values().length, ambiente.nombre()), 16, 28, 16, Color.WHITE);
        if (barca.estaBloqueada()) {
            dibujarTexto(canvas, String.format("Caña bloqueada por basura: %.1f s", barca.segundosBloqueoRestantes()),
                    16, 52, 16, Color.RED);
        }
        if (framesAviso > 0) {
            dibujarTexto(canvas, avisoDescubrimiento, 240, 105, 20, Color.YELLOW);
        }
    }

    private void dibujarGameOver(GameCanvas canvas) {
        canvas.clear(AZUL_GAME_OVER);
        dibujarTexto(canvas, "GAME OVER", 295, 140, 38, Color.YELLOW);
        dibujarTexto(canvas, mensajeDerrota, 175, 195, 18, Color.WHITE);
        dibujarTexto(canvas, "Resultado: " + ultimoRegistro, 235, 235, 18, Color.WHITE);

        dibujarTexto(canvas, "RANKING TOP 5", 320, 295, 20, Color.YELLOW);
        List<RegistroPesca> mejores = ranking.top(5);
        for (int i = 0; i < mejores.size(); i++) {
            dibujarTexto(canvas, (i + 1) + ". " + mejores.get(i), 245, 330 + i * 28, 17, Color.WHITE);
        }
        dibujarTexto(canvas, "R: jugar de nuevo   |   ESC: salir", 255, 535, 16, Color.WHITE);
    }

    public static void main(String[] args) {
        new PescaGame().run();
    }
}
