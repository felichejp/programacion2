package proyecto.inicio;

import gamelab.core.Game;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Key;
import java.lang.reflect.InvocationTargetException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class Snake extends Game {

    private static final int ANCHO = 800;
    private static final int ALTO = 600;
    private static final int TAMANO_CELDA = 35;
    private static final int COLUMNAS = ANCHO / TAMANO_CELDA;
    private static final int FILAS = ALTO / TAMANO_CELDA;
    private static final Path ARCHIVO_RECORDS = Path.of("records-snake.csv");

    private final CargadorDeSprites cargador = new CargadorDeSprites();
    private final RepositorioRecords repositorioRecords = new RepositorioRecords();
    private final Random aleatorio = new Random();
    private final List<Bomba> bombas = new ArrayList<>();
    private final Map<Viborita.Direccion, GameImage> spritesCabeza =
            new EnumMap<>(Viborita.Direccion.class);
    private Viborita viborita;
    private TablaRecords records = new TablaRecords();
    private GameImage spriteFondo;
    private GameImage spriteCuerpo;
    private GameImage spriteCuerpoVertical;
    private GameImage spriteComida;
    private GameImage spriteBomba;
    private Comida comida;
    private int framesDesdeMovimiento;
    private int framesHastaBomba;
    private boolean juegoTerminado;
    private boolean recordRegistrado;
    private boolean temporizadorBombasIniciado;

    public Snake() {
        super("Snake", ANCHO, ALTO);
    }

    @Override
    public void start() {
        spriteFondo = cargador.cargarEsencial("/fondo.png", "fondo");
        for (Viborita.Direccion direccion : Viborita.Direccion.values()) {
            spritesCabeza.put(direccion, cargador.cargarEsencial(
                    direccion.recursoSprite(), "cabeza de la serpiente hacia " + direccion));
        }
        spriteCuerpo = cargador.cargarEsencial("/cuerpo.png", "cuerpo de la serpiente");
        spriteCuerpoVertical = cargador.cargarEsencial("/cuerpovertical.png", "cuerpo vertical de la serpiente");
        spriteComida = cargador.cargarEsencial("/manzana.png", "comida");
        spriteBomba = cargador.cargarEsencial("/bombita.png", "bomba");
        viborita = new Viborita(COLUMNAS, FILAS);
        bombas.clear();
        framesDesdeMovimiento = 0;
        framesHastaBomba = 0;
        juegoTerminado = false;
        recordRegistrado = false;
        temporizadorBombasIniciado = false;
        cargarRecords();
        comida = new Comida(COLUMNAS, FILAS, posicionesSerpienteYBombas(), aleatorio);
    }

    @Override
    public void update() {
        if (input().isKeyPressed(Key.ESCAPE)) {
            stop();
            return;
        }
        if (juegoTerminado) {
            return;
        }
        actualizarComida();
        actualizarBombas();
        leerDireccion();
        framesDesdeMovimiento++;
        int framesPorMovimiento = Math.max(1, viborita.intervaloMovimientoMillis() / 16);
        if (framesDesdeMovimiento < framesPorMovimiento) {
            return;
        }
        framesDesdeMovimiento = 0;

        if (!viborita.avanzar()) {
            perderVida();
            return;
        }
        Bomba bombaGolpeada = bombaEn(viborita.cabeza());
        if (bombaGolpeada != null) {
            bombas.remove(bombaGolpeada);
            perderVida();
            return;
        }
        if (comida.visible() && viborita.cabeza().equals(comida.posicion())) {
            viborita.comer();
            comida.recoger();
            if (viborita.longitud() + 1 >= COLUMNAS * FILAS) {
                terminarPartida();
            }
        }
    }

    private void leerDireccion() {
        if (input().isKeyPressed(Key.UP) || input().isKeyPressed(Key.W)) {
            viborita.cambiarDireccion(Viborita.Direccion.ARRIBA);
        } else if (input().isKeyPressed(Key.DOWN) || input().isKeyPressed(Key.S)) {
            viborita.cambiarDireccion(Viborita.Direccion.ABAJO);
        } else if (input().isKeyPressed(Key.LEFT) || input().isKeyPressed(Key.A)) {
            viborita.cambiarDireccion(Viborita.Direccion.IZQUIERDA);
        } else if (input().isKeyPressed(Key.RIGHT) || input().isKeyPressed(Key.D)) {
            viborita.cambiarDireccion(Viborita.Direccion.DERECHA);
        }
    }

    private List<Posicion> posicionesSerpienteYBombas() {
        List<Posicion> ocupadas = new ArrayList<>(viborita.posiciones());
        for (Bomba bomba : bombas) {
            ocupadas.add(bomba.posicion());
        }
        return ocupadas;
    }

    private void actualizarComida() {
        comida.actualizar(posicionesSerpienteYBombas());
    }

    private void actualizarBombas() {
        Iterator<Bomba> iterador = bombas.iterator();
        while (iterador.hasNext()) {
            if (!iterador.next().actualizar()) {
                iterador.remove();
            }
        }
        if (!Bomba.seActivaEnNivel(viborita.nivel())) {
            return;
        }
        if (!temporizadorBombasIniciado) {
            framesHastaBomba = Bomba.siguienteIntervalo(aleatorio);
            temporizadorBombasIniciado = true;
            return;
        }
        if (framesHastaBomba > 0) {
            framesHastaBomba--;
            return;
        }

        List<Posicion> ocupadas = posicionesSerpienteYBombas();
        if (comida.visible()) {
            ocupadas.add(comida.posicion());
        }
        if (ocupadas.size() < COLUMNAS * FILAS) {
            bombas.add(Bomba.generar(COLUMNAS, FILAS, ocupadas, aleatorio));
        }
        framesHastaBomba = Bomba.siguienteIntervalo(aleatorio);
    }

    private Bomba bombaEn(Posicion posicion) {
        for (Bomba bomba : bombas) {
            if (bomba.colisiona(posicion)) {
                return bomba;
            }
        }
        return null;
    }

    private void perderVida() {
        viborita.perderVidaYReiniciar();
        bombas.clear();
        temporizadorBombasIniciado = false;
        if (viborita.vidas() == 0) {
            terminarPartida();
        }
    }

    private void cargarRecords() {
        if (!Files.exists(ARCHIVO_RECORDS)) {
            records = new TablaRecords();
            return;
        }
        try {
            records = repositorioRecords.cargar(ARCHIVO_RECORDS);
        } catch (IOException error) {
            System.err.println("No se pudo cargar records-snake.csv: " + error.getMessage());
        }
    }

    private void terminarPartida() {
        juegoTerminado = true;
        if (recordRegistrado) {
            return;
        }
        String jugador = solicitarNombreJugador();
        records.registrar(new RegistroRecord(jugador, viborita.puntos(), viborita.nivel()));
        try {
            repositorioRecords.guardar(ARCHIVO_RECORDS, records);
        } catch (IOException error) {
            System.err.println("No se pudo guardar records-snake.csv: " + error.getMessage());
        }
        recordRegistrado = true;
    }

    private String solicitarNombreJugador() {
        while (true) {
            String ingresado = mostrarDialogoNombre();
            if (ingresado == null) {
                return "ANONIMO";
            }
            try {
                return RegistroRecord.normalizarNombre(ingresado);
            } catch (IllegalArgumentException nombreInvalido) {
                mostrarAviso("Ingresa un nombre de 1 a 20 caracteres, sin comas ni saltos de línea.");
            }
        }
    }

    private String mostrarDialogoNombre() {
        AtomicReference<String> respuesta = new AtomicReference<>();
        ejecutarEnHiloSwing(() -> respuesta.set((String) JOptionPane.showInputDialog(
                null,
                "Escribe tu nombre para la tabla de records:",
                "Nuevo record",
                JOptionPane.PLAIN_MESSAGE)));
        return respuesta.get();
    }

    private void mostrarAviso(String mensaje) {
        ejecutarEnHiloSwing(() ->
                JOptionPane.showMessageDialog(null, mensaje, "Nombre no válido", JOptionPane.WARNING_MESSAGE));
    }

    private void ejecutarEnHiloSwing(Runnable accion) {
        if (SwingUtilities.isEventDispatchThread()) {
            accion.run();
            return;
        }
        try {
            SwingUtilities.invokeAndWait(accion);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la ventana de records.", error);
        } catch (InvocationTargetException error) {
            throw new IllegalStateException("No se pudo mostrar la ventana de records.", error.getCause());
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        canvas.drawImage(spriteFondo, 0, 0, canvas.width(), canvas.height());
        if (viborita == null) {
            return;
        }
        List<Posicion> segmentos = viborita.posiciones();
        for (int i = segmentos.size() - 1; i >= 0; i--) {
            Posicion segmento = segmentos.get(i);
            GameImage sprite;
            if (i == 0) {
                sprite = spritesCabeza.get(viborita.direccion());
            } else {
                Posicion siguiente = segmentos.get(i - 1);
                sprite = segmento.x() == siguiente.x() ? spriteCuerpoVertical : spriteCuerpo;
            }
            canvas.drawImage(sprite,
                    segmento.x() * TAMANO_CELDA,
                    segmento.y() * TAMANO_CELDA,
                    TAMANO_CELDA,
                    TAMANO_CELDA);
        }
        for (Bomba bomba : bombas) {
            canvas.drawImage(spriteBomba,
                    bomba.posicion().x() * TAMANO_CELDA,
                    bomba.posicion().y() * TAMANO_CELDA,
                    TAMANO_CELDA,
                    TAMANO_CELDA);
        }
        if (comida.visible()) {
            canvas.drawImage(spriteComida,
                    comida.posicion().x() * TAMANO_CELDA,
                    comida.posicion().y() * TAMANO_CELDA,
                    TAMANO_CELDA,
                    TAMANO_CELDA);
        }

        canvas.setColor(Color.WHITE);
        canvas.drawText("PUNTOS: " + viborita.puntos()+ "   VIDAS: " + viborita.vidas(), 16, 28, 18);

        if (juegoTerminado) {
            canvas.setColor(Color.BLACK);
            canvas.drawText("GAME OVER - RECORDS", 280, 220, 24);
            List<RegistroRecord> mejores = records.top(5);
            for (int i = 0; i < mejores.size(); i++) {
                canvas.drawText((i + 1) + ". " + mejores.get(i), 280, 260 + i * 30, 18);
            }
            canvas.drawText("Presiona ESC para salir", 280, 450, 16);
        }
    }

    public static void main(String[] args) {
        new Snake().run();
    }
}
