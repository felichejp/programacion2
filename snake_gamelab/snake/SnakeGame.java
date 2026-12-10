package snake;

import gamelab.core.Game;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Key;
import gamelab.resources.Images;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class SnakeGame extends Game {

    private static final int ANCHO = 800;
    private static final int ALTO = 600;
    private static final int HUD_ALTO = 60;
    private static final int TAMANO_CELDA = 20;
    private static final int COLUMNAS = ANCHO / TAMANO_CELDA;
    private static final int FILAS = (ALTO - HUD_ALTO) / TAMANO_CELDA;

    private static final int FRAMES_POR_PASO = 6;
    private static final int DURACION_SEGUNDOS = 60;
    private static final int PENALIZACION_COLA = 2;
    private static final int LONGITUD_MINIMA = 2;
    private static final int LONGITUD_INICIAL = 4;
    private static final int PUNTOS_MANZANA_ESPECIAL = 5;
    private static final int DURACION_ESPECIAL_FRAMES = 480;
    private static final int COOLDOWN_ESPECIAL_FRAMES = 540;
    private static final double VELOCIDAD_FONDO = 0.6;
    private static final Path ARCHIVO_PAUSA = Path.of("partida_pausada.txt");
    private static final Color J1_CABEZA = new Color(80, 255, 120);
    private static final Color J1_CUERPO = new Color(30, 180, 70);
    private static final Color CPU_CABEZA = new Color(90, 190, 255);
    private static final Color CPU_CUERPO = new Color(30, 110, 210);

    private GameImage fondo;
    private GameImage spriteManzana;
    private GameImage spriteManzanaEspecial;
    private double fondoOffsetX;

    private Serpiente jugador1;
    private Serpiente jugador2;
    private Celda manzana;
    private Celda manzanaEspecial;

    private int contadorFrames;
    private int framesManzanaEspecial;
    private int framesParaProximaEspecial;
    private long inicioNanos;
    private long pausaInicioNanos;
    private int segundosRestantes;
    private boolean pausado;
    private boolean terminado;
    private boolean hookRegistrado;
    private String eventoReciente = "Compite por las manzanas";
    private int framesEvento;

    public SnakeGame() {
        super("Snake Competitivo vs CPU - GameLab", ANCHO, ALTO);
    }

    @Override
    public void start() {
        try {
            fondo = Images.load("/fondo.png");
        } catch (RuntimeException ignored) {
            fondo = null;
        }
        try {
            spriteManzana = Images.load("/manzana.png");
        } catch (RuntimeException ignored) {
            spriteManzana = null;
        }
        try {
            spriteManzanaEspecial = Images.load("/manzana_especial.png");
        } catch (RuntimeException ignored) {
            spriteManzanaEspecial = null;
        }
        if (!hookRegistrado) {
            hookRegistrado = true;
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                if (pausado && !terminado) {
                    guardarEstadoPausa();
                } else {
                    borrarArchivoPausa();
                }
            }));
        }
        if (!cargarEstadoPausa()) {
            reiniciarPartida();
        }
    }

    private void reiniciarPartida() {
        borrarArchivoPausa();
        jugador1 = new Serpiente(
                "Jugador 1",
                8,
                FILAS / 2,
                LONGITUD_INICIAL,
                Direccion.DERECHA,
                J1_CABEZA,
                J1_CUERPO);

        jugador2 = new Serpiente(
                "CPU",
                COLUMNAS - 9,
                FILAS / 2,
                LONGITUD_INICIAL,
                Direccion.IZQUIERDA,
                CPU_CABEZA,
                CPU_CUERPO);

        contadorFrames = 0;
        fondoOffsetX = 0.0;
        manzanaEspecial = null;
        framesManzanaEspecial = 0;
        framesParaProximaEspecial = 300;
        inicioNanos = System.nanoTime();
        pausaInicioNanos = 0L;
        segundosRestantes = DURACION_SEGUNDOS;
        pausado = false;
        terminado = false;
        eventoReciente = "J1: WASD o Flechas | P: Pausa | Rival: CPU";
        framesEvento = 180;
        generarManzana();
    }

    private Celda buscarCeldaLibre() {
        List<Celda> libres = new ArrayList<>();
        for (int col = 0; col < COLUMNAS; col++) {
            for (int fila = 0; fila < FILAS; fila++) {
                Celda c = new Celda(col, fila);
                if (!jugador1.ocupa(c)
                        && !jugador2.ocupa(c)
                        && !c.equals(manzana)
                        && !c.equals(manzanaEspecial)) {
                    libres.add(c);
                }
            }
        }
        if (libres.isEmpty()) {
            return null;
        }
        return libres.get(ThreadLocalRandom.current().nextInt(libres.size()));
    }

    private void generarManzana() {
        Celda libre = buscarCeldaLibre();
        if (libre != null) {
            manzana = libre;
        }
    }

    private void generarManzanaEspecial() {
        Celda libre = buscarCeldaLibre();
        if (libre != null) {
            manzanaEspecial = libre;
            framesManzanaEspecial = DURACION_ESPECIAL_FRAMES;
            fijarEvento("Apareció MANZANA ESPECIAL (+5)");
        }
    }

    @Override
    public void update() {
        if (input().isKeyPressed(Key.ESCAPE)) {
            if (pausado && !terminado) {
                guardarEstadoPausa();
            } else {
                borrarArchivoPausa();
            }
            stop();
            return;
        }

        if (terminado) {
            if (input().isKeyPressed(Key.R)) {
                reiniciarPartida();
            }
            return;
        }

        if (input().isKeyPressed(Key.P)) {
            alternarPausa();
            return;
        }

        if (pausado) {
            return;
        }

        leerControles();

        long transcurridos = (System.nanoTime() - inicioNanos) / 1_000_000_000L;
        segundosRestantes = (int) Math.max(0L, DURACION_SEGUNDOS - transcurridos);
        if (segundosRestantes <= 0) {
            terminado = true;
            borrarArchivoPausa();
            return;
        }

        if (framesEvento > 0) {
            framesEvento--;
        }

        fondoOffsetX -= VELOCIDAD_FONDO;
        if (fondoOffsetX <= -ANCHO) {
            fondoOffsetX += ANCHO;
        }

        actualizarManzanaEspecial();

        contadorFrames++;
        if (contadorFrames < FRAMES_POR_PASO) {
            return;
        }
        contadorFrames = 0;

        decidirDireccionCpu();
        boolean j1ChocoBorde = jugador1.avanzar(COLUMNAS, FILAS);
        boolean j2ChocoBorde = jugador2.avanzar(COLUMNAS, FILAS);

        verificarManzana();
        verificarChoques(j1ChocoBorde, j2ChocoBorde);
    }

    private void actualizarManzanaEspecial() {
        if (manzanaEspecial != null) {
            framesManzanaEspecial--;
            if (framesManzanaEspecial <= 0) {
                manzanaEspecial = null;
                framesParaProximaEspecial = COOLDOWN_ESPECIAL_FRAMES;
            }
        } else {
            framesParaProximaEspecial--;
            if (framesParaProximaEspecial <= 0) {
                generarManzanaEspecial();
            }
        }
    }

    private void leerControles() {
        if (input().isKeyPressed(Key.W) || input().isKeyPressed(Key.UP)) {
            jugador1.cambiarDireccion(Direccion.ARRIBA);
        } else if (input().isKeyPressed(Key.S) || input().isKeyPressed(Key.DOWN)) {
            jugador1.cambiarDireccion(Direccion.ABAJO);
        } else if (input().isKeyPressed(Key.A) || input().isKeyPressed(Key.LEFT)) {
            jugador1.cambiarDireccion(Direccion.IZQUIERDA);
        } else if (input().isKeyPressed(Key.D) || input().isKeyPressed(Key.RIGHT)) {
            jugador1.cambiarDireccion(Direccion.DERECHA);
        }
    }

    private void decidirDireccionCpu() {
        Celda cabezaCpu = jugador2.cabeza();
        Direccion actual = jugador2.direccionActual();
        Direccion mejorDir = actual;
        int mejorPuntaje = Integer.MIN_VALUE;
        Celda objetivo = (manzanaEspecial != null) ? manzanaEspecial : manzana;

        for (Direccion dir : Direccion.values()) {
            if (actual.esOpuesta(dir)) {
                continue;
            }
            int col = cabezaCpu.col() + dir.dx;
            int fila = cabezaCpu.fila() + dir.dy;

            int puntaje = 0;
            if (col < 0 || col >= COLUMNAS || fila < 0 || fila >= FILAS) {
                puntaje -= 100_000;
            } else {
                Celda destino = new Celda(col, fila);
                if (jugador1.ocupa(destino) || jugador2.ocupaCuerpoSinCabeza(destino)) {
                    puntaje -= 10_000;
                }
            }
            if (objetivo != null) {
                int dist = Math.abs(col - objetivo.col()) + Math.abs(fila - objetivo.fila());
                puntaje -= dist * 10;
            }
            if (puntaje > mejorPuntaje) {
                mejorPuntaje = puntaje;
                mejorDir = dir;
            }
        }

        jugador2.cambiarDireccion(mejorDir);
    }

    private void verificarManzana() {
        if (manzana != null) {
            boolean comioJ1 = jugador1.cabeza().equals(manzana);
            boolean comioJ2 = jugador2.cabeza().equals(manzana);

            if (comioJ1) {
                jugador1.crecer(1);
                fijarEvento("J1 comió manzana (+1)");
            }
            if (comioJ2) {
                jugador2.crecer(1);
                fijarEvento("CPU comió manzana (+1)");
            }
            if (comioJ1 || comioJ2) {
                generarManzana();
            }
        }

        if (manzanaEspecial != null) {
            boolean espJ1 = jugador1.cabeza().equals(manzanaEspecial);
            boolean espJ2 = jugador2.cabeza().equals(manzanaEspecial);

            if (espJ1) {
                jugador1.crecer(PUNTOS_MANZANA_ESPECIAL);
                fijarEvento("J1 comió MANZANA ESPECIAL (+5)");
            }
            if (espJ2) {
                jugador2.crecer(PUNTOS_MANZANA_ESPECIAL);
                fijarEvento("CPU comió MANZANA ESPECIAL (+5)");
            }
            if (espJ1 || espJ2) {
                manzanaEspecial = null;
                framesManzanaEspecial = 0;
                framesParaProximaEspecial = COOLDOWN_ESPECIAL_FRAMES;
            }
        }
    }

    private void verificarChoques(boolean j1ChocoBorde, boolean j2ChocoBorde) {
        Celda c1 = jugador1.cabeza();
        Celda c2 = jugador2.cabeza();

        boolean choqueFrontal = c1.equals(c2);
        boolean j1ChocaConJ2 = choqueFrontal || jugador2.ocupaCuerpoSinCabeza(c1);
        boolean j2ChocaConJ1 = choqueFrontal || jugador1.ocupaCuerpoSinCabeza(c2);
        boolean j1AutoChoque = jugador1.ocupaCuerpoSinCabeza(c1);
        boolean j2AutoChoque = jugador2.ocupaCuerpoSinCabeza(c2);

        if (j1ChocoBorde || j1ChocaConJ2 || j1AutoChoque) {
            int perdidos = jugador1.perderCola(PENALIZACION_COLA, LONGITUD_MINIMA);
            if (perdidos > 0) {
                String motivo = j1ChocoBorde ? "con el borde" : "y perdió";
                fijarEvento("J1 chocó " + motivo + " (-" + perdidos + " de cola)");
            }
        }
        if (j2ChocoBorde || j2ChocaConJ1 || j2AutoChoque) {
            int perdidos = jugador2.perderCola(PENALIZACION_COLA, LONGITUD_MINIMA);
            if (perdidos > 0) {
                String motivo = j2ChocoBorde ? "con el borde" : "y perdió";
                fijarEvento("CPU chocó " + motivo + " (-" + perdidos + " de cola)");
            }
        }
    }

    private void fijarEvento(String texto) {
        this.eventoReciente = texto;
        this.framesEvento = 90;
    }

    private void alternarPausa() {
        if (!pausado) {
            pausado = true;
            pausaInicioNanos = System.nanoTime();
            guardarEstadoPausa();
            fijarEvento("Juego en pausa (estado guardado)");
        } else {
            long duracionPausa = System.nanoTime() - pausaInicioNanos;
            inicioNanos += duracionPausa;
            pausado = false;
            borrarArchivoPausa();
            fijarEvento("Partida reanudada");
        }
    }

    private void guardarEstadoPausa() {
        if (jugador1 == null || jugador2 == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("segundosRestantes=").append(segundosRestantes).append('\n');
        sb.append("framesParaProximaEspecial=").append(framesParaProximaEspecial).append('\n');
        sb.append("framesManzanaEspecial=").append(framesManzanaEspecial).append('\n');
        sb.append("manzana=").append(serializarCelda(manzana)).append('\n');
        sb.append("manzanaEspecial=").append(serializarCelda(manzanaEspecial)).append('\n');
        sb.append("j1=").append(serializarSerpiente(jugador1)).append('\n');
        sb.append("j2=").append(serializarSerpiente(jugador2)).append('\n');
        try {
            Files.writeString(ARCHIVO_PAUSA, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    private boolean cargarEstadoPausa() {
        if (!Files.exists(ARCHIVO_PAUSA)) {
            return false;
        }
        try {
            List<String> lineas = Files.readAllLines(ARCHIVO_PAUSA, StandardCharsets.UTF_8);
            int seg = DURACION_SEGUNDOS;
            int proxEsp = 300;
            int framesEsp = 0;
            Celda manz = null;
            Celda manzEsp = null;
            Serpiente j1 = null;
            Serpiente j2 = null;

            for (String linea : lineas) {
                int eq = linea.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                String clave = linea.substring(0, eq);
                String val = linea.substring(eq + 1);
                switch (clave) {
                    case "segundosRestantes" -> seg = Math.max(1, Integer.parseInt(val));
                    case "framesParaProximaEspecial" -> proxEsp = Integer.parseInt(val);
                    case "framesManzanaEspecial" -> framesEsp = Integer.parseInt(val);
                    case "manzana" -> manz = parsearCelda(val);
                    case "manzanaEspecial" -> manzEsp = parsearCelda(val);
                    case "j1" -> j1 = parsearSerpiente("Jugador 1", val, J1_CABEZA, J1_CUERPO);
                    case "j2" -> j2 = parsearSerpiente("CPU", val, CPU_CABEZA, CPU_CUERPO);
                    default -> {
                    }
                }
            }
            if (j1 == null || j2 == null) {
                return false;
            }
            this.jugador1 = j1;
            this.jugador2 = j2;
            this.manzana = manz;
            this.manzanaEspecial = manzEsp;
            this.segundosRestantes = seg;
            this.framesParaProximaEspecial = proxEsp;
            this.framesManzanaEspecial = framesEsp;
            this.contadorFrames = 0;
            this.fondoOffsetX = 0.0;
            long ahora = System.nanoTime();
            long transcurridos = (long) (DURACION_SEGUNDOS - seg) * 1_000_000_000L;
            this.inicioNanos = ahora - transcurridos;
            this.pausaInicioNanos = ahora;
            this.pausado = true;
            this.terminado = false;
            this.eventoReciente = "Partida guardada cargada - Presiona P para continuar";
            this.framesEvento = 240;
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void borrarArchivoPausa() {
        try {
            Files.deleteIfExists(ARCHIVO_PAUSA);
        } catch (IOException ignored) {
        }
    }

    private static String serializarCelda(Celda c) {
        return c == null ? "null" : (c.col() + "," + c.fila());
    }

    private static Celda parsearCelda(String texto) {
        if (texto == null || texto.equals("null")) {
            return null;
        }
        String[] p = texto.split(",");
        return new Celda(Integer.parseInt(p[0]), Integer.parseInt(p[1]));
    }

    private static String serializarSerpiente(Serpiente s) {
        StringBuilder segs = new StringBuilder();
        List<Celda> lista = s.segmentos();
        for (int i = 0; i < lista.size(); i++) {
            if (i > 0) {
                segs.append(';');
            }
            Celda c = lista.get(i);
            segs.append(c.col()).append(':').append(c.fila());
        }
        return s.direccionActual().name()
                + "|" + s.crecimientoPendiente()
                + "|" + s.ticksInvulnerable()
                + "|" + segs;
    }

    private static Serpiente parsearSerpiente(String nombre, String texto, Color cabeza, Color cuerpo) {
        String[] partes = texto.split("\\|");
        Direccion dir = Direccion.valueOf(partes[0]);
        int crec = Integer.parseInt(partes[1]);
        int invuln = Integer.parseInt(partes[2]);
        List<Celda> segs = new ArrayList<>();
        for (String item : partes[3].split(";")) {
            String[] xy = item.split(":");
            segs.add(new Celda(Integer.parseInt(xy[0]), Integer.parseInt(xy[1])));
        }
        return Serpiente.restaurar(nombre, segs, dir, crec, invuln, cabeza, cuerpo);
    }

    @Override
    public void draw(GameCanvas canvas) {
        canvas.clear(new Color(18, 22, 30));

        // Fondo en movimiento (dos copias continuas horizontalmente)
        if (fondo != null) {
            int x1 = (int) Math.round(fondoOffsetX);
            canvas.drawImage(fondo, x1, HUD_ALTO, ANCHO, ALTO - HUD_ALTO);
            canvas.drawImage(fondo, x1 + ANCHO, HUD_ALTO, ANCHO, ALTO - HUD_ALTO);
        }

        // Barra superior HUD
        canvas.setColor(new Color(30, 36, 48));
        canvas.fillRectangle(0, 0, ANCHO, HUD_ALTO);
        canvas.setColor(Color.GRAY);
        canvas.drawLine(0, HUD_ALTO, ANCHO, HUD_ALTO);

        // Cuadrícula sutil del tablero
        canvas.setColor(new Color(40, 48, 66));
        for (int col = 1; col < COLUMNAS; col++) {
            int x = col * TAMANO_CELDA;
            canvas.drawLine(x, HUD_ALTO, x, ALTO);
        }
        for (int fila = 1; fila < FILAS; fila++) {
            int y = HUD_ALTO + fila * TAMANO_CELDA;
            canvas.drawLine(0, y, ANCHO, y);
        }

        // Límites visibles del mapa
        canvas.setColor(new Color(220, 90, 70));
        canvas.drawRectangle(1, HUD_ALTO + 1, ANCHO - 2, ALTO - HUD_ALTO - 2);
        canvas.drawRectangle(2, HUD_ALTO + 2, ANCHO - 4, ALTO - HUD_ALTO - 4);

        // Manzana normal (+1)
        if (manzana != null) {
            if (spriteManzana != null) {
                int x = manzana.col() * TAMANO_CELDA;
                int y = HUD_ALTO + manzana.fila() * TAMANO_CELDA;
                canvas.drawImage(spriteManzana, x, y, TAMANO_CELDA, TAMANO_CELDA);
            } else {
                double cx = manzana.col() * TAMANO_CELDA + TAMANO_CELDA / 2.0;
                double cy = HUD_ALTO + manzana.fila() * TAMANO_CELDA + TAMANO_CELDA / 2.0;
                canvas.setColor(Color.RED);
                canvas.fillCircle(cx, cy, TAMANO_CELDA * 0.4);
            }
        }

        // Manzana especial (+5)
        if (manzanaEspecial != null) {
            double cx = manzanaEspecial.col() * TAMANO_CELDA + TAMANO_CELDA / 2.0;
            double cy = HUD_ALTO + manzanaEspecial.fila() * TAMANO_CELDA + TAMANO_CELDA / 2.0;
            if (spriteManzanaEspecial != null) {
                int x = manzanaEspecial.col() * TAMANO_CELDA - 2;
                int y = HUD_ALTO + manzanaEspecial.fila() * TAMANO_CELDA - 2;
                canvas.setColor(Color.YELLOW);
                canvas.drawCircle(cx, cy, TAMANO_CELDA * 0.62);
                canvas.drawImage(spriteManzanaEspecial, x, y, TAMANO_CELDA + 4, TAMANO_CELDA + 4);
            } else {
                canvas.setColor(Color.YELLOW);
                canvas.fillCircle(cx, cy, TAMANO_CELDA * 0.46);
                canvas.setColor(new Color(255, 165, 0));
                canvas.drawCircle(cx, cy, TAMANO_CELDA * 0.56);
                canvas.setColor(Color.BLACK);
                canvas.drawText("5", cx - 4, cy + 5, 12);
            }
        }

        // Serpientes
        jugador1.draw(canvas, TAMANO_CELDA, HUD_ALTO);
        jugador2.draw(canvas, TAMANO_CELDA, HUD_ALTO);

        // Textos del HUD
        canvas.setColor(new Color(80, 255, 120));
        canvas.drawText("J1 (WASD/Flechas): " + jugador1.longitud(), 20, 28, 18);

        canvas.setColor(Color.YELLOW);
        canvas.drawText("TIEMPO: " + segundosRestantes + "s", 340, 28, 20);

        canvas.setColor(new Color(90, 190, 255));
        canvas.drawText("CPU: " + jugador2.longitud(), 640, 28, 18);

        if (framesEvento > 0) {
            canvas.setColor(Color.WHITE);
            canvas.drawText(eventoReciente, 20, 50, 13);
        }

        if (pausado && !terminado) {
            canvas.setColor(new Color(15, 18, 25));
            canvas.fillRectangle(170, 210, 460, 170);
            canvas.setColor(Color.YELLOW);
            canvas.drawRectangle(170, 210, 460, 170);
            canvas.drawText("JUEGO EN PAUSA", 300, 260, 24);
            canvas.setColor(Color.WHITE);
            canvas.drawText("Estado guardado para continuar luego.", 245, 305, 16);
            canvas.drawText("Presiona P para reanudar | ESC para salir", 225, 345, 15);
        }

        if (terminado) {
            canvas.setColor(new Color(15, 18, 25));
            canvas.fillRectangle(170, 190, 460, 220);
            canvas.setColor(Color.YELLOW);
            canvas.drawRectangle(170, 190, 460, 220);

            canvas.drawText("TIEMPO TERMINADO", 285, 235, 24);

            String ganador;
            if (jugador1.longitud() > jugador2.longitud()) {
                ganador = "GANA JUGADOR 1 (Verde)";
                canvas.setColor(new Color(80, 255, 120));
            } else if (jugador2.longitud() > jugador1.longitud()) {
                ganador = "GANA CPU (Azul)";
                canvas.setColor(new Color(90, 190, 255));
            } else {
                ganador = "EMPATE";
                canvas.setColor(Color.WHITE);
            }
            canvas.drawText(ganador, 265, 280, 22);

            canvas.setColor(Color.WHITE);
            canvas.drawText(
                    "Longitud final -> J1: " + jugador1.longitud() + " | CPU: " + jugador2.longitud(),
                    245, 325, 16);
            canvas.drawText("Presiona R para jugar otra vez | ESC para salir", 205, 370, 15);
        }
    }

    public static void main(String[] args) {
        new SnakeGame().run();
    }
}
