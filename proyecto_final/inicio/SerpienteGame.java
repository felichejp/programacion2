package proyecto_final.inicio;

// Clases necesarias para construir la ventana, dibujar y leer teclas.
import gamelab.core.Game;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Key;
import proyecto_final.inicio.LectorTeclas.DireccionConteo;
import proyecto_final.inicio.Serpiente.Celda;
import proyecto_final.inicio.Serpiente.Direccion;
import proyecto_final.inicio.Serpiente.ResultadoMovimiento;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Clase principal: configura el tablero, ejecuta el ciclo y dibuja el juego.
public final class SerpienteGame extends Game {
    // Dimensiones de la ventana, celdas y frecuencia de movimiento.
    private static final int ANCHO = 800;
    private static final int ALTO = 600;
    private static final int TAMANO_CELDA = 20;
    private static final int INICIO_TABLERO_Y = 80;
    private static final int COLUMNAS = ANCHO / TAMANO_CELDA;
    private static final int FILAS = (ALTO - INICIO_TABLERO_Y) / TAMANO_CELDA;
    private static final int FRAMES_POR_MOVIMIENTO = 8;

    // Generador aleatorio usado para colocar frutas en celdas libres.
    private final Random random = new Random();
    // Persistencia del récord en la carpeta datos del proyecto.
    private final RecordPersistencia persistencia =
            new RecordPersistencia(Path.of("proyecto_final", "datos", "record.txt"));
    // Cuenta y persiste las pulsaciones de las cuatro teclas direccionales.
    private final LectorTeclas lectorTeclas;
    // Texturas cargadas una sola vez al crear el juego.
    private final GameImage texturaFondo;
    private final GameImage texturaCuerpo;
    private final GameImage texturaCabeza;
    private final GameImage texturaManzana;
    private final GameImage texturaManzanaHuidiza;
    // Estado actual de la serpiente y las frutas.
    private Serpiente serpiente;
    private Celda manzana;
    private ManzanaHuidiza manzanaHuidiza;
    // Puntuación, récord, temporizador y banderas de estado.
    private int puntos;
    private int record;
    private int framesDesdeMovimiento;
    private boolean terminado;
    private boolean victoria;
    private String errorPersistencia;

    // Inicializa la ventana, carga el récord y prepara todas las texturas.
    public SerpienteGame() throws IOException {
        super("Snake - Proyecto final", ANCHO, ALTO);
        record = persistencia.leer();
        lectorTeclas = new LectorTeclas(
                Path.of("proyecto_final", "datos", "teclas.txt"));
        CargadorDeTexturas cargador = new CargadorDeTexturas();
        texturaFondo = cargador.cargar("/fondo.png");
        texturaCuerpo = cargador.cargar("/cuerpo.png");
        texturaCabeza = cargador.cargar("/cabeza.png");
        texturaManzana = cargador.cargar("/manzana.png");
        texturaManzanaHuidiza = cargador.cargarManzanaHuidiza();
    }

    @Override
    public void start() {
        // Coloca la serpiente y las frutas al comenzar o reiniciar.
        reiniciar();
    }

    @Override
    public void update() {
        // Escape termina inmediatamente el proceso del juego.
        if (input().isKeyDown(Key.ESCAPE)) {
            stop();
            return;
        }

        // Mientras terminó, Enter reinicia la partida sin hacer movimientos.
        if (terminado) {
            if (input().isKeyPressed(Key.ENTER)) {
                reiniciar();
            }
            return;
        }

        // Lee flechas y limita el avance a una celda cada ocho frames.
        leerDireccion();
        framesDesdeMovimiento++;
        if (framesDesdeMovimiento < FRAMES_POR_MOVIMIENTO) {
            return;
        }
        framesDesdeMovimiento = 0;

        // Guarda las ubicaciones antes de avanzar para identificar cuál fruta fue comida.
        Celda posicionManzana = manzana;
        Celda posicionManzanaHuidiza =
                manzanaHuidiza == null ? null : manzanaHuidiza.posicion();
        ResultadoMovimiento resultado = serpiente.avanzar(
                COLUMNAS, FILAS, posicionManzana, posicionManzanaHuidiza);
        // Un choque termina la partida sin modificar el cuerpo.
        if (resultado == ResultadoMovimiento.CHOQUE) {
            terminado = true;
            return;
        }
        // Si la serpiente come, actualiza fruta, puntos, récord y victoria.
        if (resultado == ResultadoMovimiento.COMIO) {
            boolean comioManzana = serpiente.cabeza().equals(posicionManzana);
            boolean comioManzanaHuidiza =
                    serpiente.cabeza().equals(posicionManzanaHuidiza);
            // Retira solo la fruta alcanzada y conserva la otra en el tablero.
            if (comioManzanaHuidiza) {
                manzanaHuidiza = null;
            }
            if (comioManzana) {
                manzana = crearManzana();
            }
            puntos++;
            actualizarRecord();
            // En cada múltiplo de tres aparece una nueva manzana huidiza.
            if (ManzanaHuidiza.debeAparecer(puntos)) {
                Celda posicionNueva = crearPosicionManzanaHuidiza();
                manzanaHuidiza = posicionNueva == null
                        ? null : new ManzanaHuidiza(posicionNueva);
            }
            // Si no quedan celdas libres se considera victoria completa.
            if (manzana == null) {
                terminado = true;
                victoria = true;
            }
        }
        // La fruta huidiza se mueve después de la serpiente.
        if (manzanaHuidiza != null) {
            // La fruta se mueve después de la serpiente y evita también la fruta normal.
            manzanaHuidiza.huir(serpiente.segmentos(), manzana, COLUMNAS, FILAS);
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        // Limpia el fondo y dibuja título, puntuación y récord.
        canvas.clear(new Color(18, 30, 25));
        canvas.setColor(Color.WHITE);
        canvas.drawText("SNAKE", 20, 35, 24);
        canvas.drawText("Puntos: " + puntos, 20, 65, 16);
        canvas.drawText("Record: " + record, 150, 65, 16);
        canvas.drawText(
                "Teclas - Arriba:" + lectorTeclas.contar(DireccionConteo.ARRIBA)
                        + " Abajo:" + lectorTeclas.contar(DireccionConteo.ABAJO)
                        + " Izq:" + lectorTeclas.contar(DireccionConteo.IZQUIERDA)
                        + " Der:" + lectorTeclas.contar(DireccionConteo.DERECHA),
                280, 65, 12);

        // Dibuja las texturas del tablero y las frutas.
        canvas.drawImage(
                texturaFondo, 0, INICIO_TABLERO_Y, ANCHO, ALTO - INICIO_TABLERO_Y);

        if (manzana != null) {
            canvas.drawImage(
                    texturaManzana,
                    manzana.columna() * TAMANO_CELDA,
                    INICIO_TABLERO_Y + manzana.fila() * TAMANO_CELDA,
                    TAMANO_CELDA,
                    TAMANO_CELDA);
        }
        if (manzanaHuidiza != null) {
            Celda posicion = manzanaHuidiza.posicion();
            canvas.drawImage(
                    texturaManzanaHuidiza,
                    posicion.columna() * TAMANO_CELDA,
                    INICIO_TABLERO_Y + posicion.fila() * TAMANO_CELDA,
                    TAMANO_CELDA,
                    TAMANO_CELDA);
        }

        // Recorre el cuerpo desde la cola hasta la cabeza.
        List<Celda> segmentos = serpiente.segmentos();
        for (int indice = segmentos.size() - 1; indice >= 0; indice--) {
            Celda celda = segmentos.get(indice);
            double x = celda.columna() * TAMANO_CELDA;
            double y = INICIO_TABLERO_Y + celda.fila() * TAMANO_CELDA;
            // La cabeza usa una imagen girada según su dirección.
            if (indice == 0) {
                canvas.drawImageRotated(
                        texturaCabeza, x + TAMANO_CELDA / 2.0,
                        y + TAMANO_CELDA / 2.0, anguloCabeza());
            } else {
                canvas.drawImage(texturaCuerpo, x, y, TAMANO_CELDA, TAMANO_CELDA);
            }
        }

        // Muestra el mensaje de victoria o fin de partida.
        if (terminado) {
            canvas.setColor(Color.WHITE);
            canvas.drawText(
                    victoria ? "¡Ganaste! ENTER para jugar otra vez"
                            : "Fin del juego. ENTER para reiniciar",
                    190, ALTO / 2.0, 22);
        }
        // Muestra en pantalla si falló la escritura del récord.
        if (errorPersistencia != null) {
            canvas.setColor(Color.YELLOW);
            canvas.drawText(errorPersistencia, 20, ALTO - 12, 12);
        }
    }

    private void leerDireccion() {
        // Convierte cada tecla en una posible nueva dirección.
        if (input().isKeyPressed(Key.UP)) {
            registrarTecla(DireccionConteo.ARRIBA);
            serpiente.cambiarDireccion(Direccion.ARRIBA);
        } else if (input().isKeyPressed(Key.DOWN)) {
            registrarTecla(DireccionConteo.ABAJO);
            serpiente.cambiarDireccion(Direccion.ABAJO);
        } else if (input().isKeyPressed(Key.LEFT)) {
            registrarTecla(DireccionConteo.IZQUIERDA);
            serpiente.cambiarDireccion(Direccion.IZQUIERDA);
        } else if (input().isKeyPressed(Key.RIGHT)) {
            registrarTecla(DireccionConteo.DERECHA);
            serpiente.cambiarDireccion(Direccion.DERECHA);
        }
    }

    // Guarda cada pulsación y muestra explícitamente cualquier fallo de escritura.
    private void registrarTecla(DireccionConteo direccion) {
        try {
            lectorTeclas.registrar(direccion);
        } catch (IOException excepcion) {
            errorPersistencia = "No se pudo guardar el conteo de teclas: "
                    + excepcion.getMessage();
            System.err.println(errorPersistencia);
        }
    }

    private void reiniciar() {
        // Reinicia el estado completo de la partida.
        serpiente = new Serpiente(COLUMNAS / 2, FILAS / 2);
        manzanaHuidiza = null;
        manzana = crearManzana();
        puntos = 0;
        framesDesdeMovimiento = 0;
        terminado = false;
        victoria = false;
        errorPersistencia = null;
    }

    private Celda crearManzana() {
        // Evita colocar la manzana normal sobre la manzana huidiza.
        Celda posicionManzanaHuidiza =
                manzanaHuidiza == null ? null : manzanaHuidiza.posicion();
        return crearPosicionLibre(posicionManzanaHuidiza);
    }

    private Celda crearPosicionManzanaHuidiza() {
        // Busca una posición libre sin ocupar la manzana normal.
        return crearPosicionLibre(manzana);
    }

    private Celda crearPosicionLibre(Celda otraManzana) {
        // Reúne todas las celdas libres y elige una al azar.
        List<Celda> libres = new ArrayList<>();
        // Solo se consideran celdas que no estén ocupadas por la serpiente ni otra fruta.
        for (int fila = 0; fila < FILAS; fila++) {
            for (int columna = 0; columna < COLUMNAS; columna++) {
                Celda celda = new Celda(columna, fila);
                if (!serpiente.ocupa(celda) && !celda.equals(otraManzana)) {
                    libres.add(celda);
                }
            }
        }
        return libres.isEmpty() ? null : libres.get(random.nextInt(libres.size()));
    }

    private void actualizarRecord() {
        // Solo intenta guardar cuando la puntuación supera el récord.
        if (puntos <= record) {
            return;
        }
        try {
            persistencia.guardarSiEsRecord(puntos);
            record = puntos;
        } catch (IOException exception) {
            errorPersistencia = "No se pudo guardar el record: " + exception.getMessage();
            System.err.println(errorPersistencia);
        }
    }

    private double anguloCabeza() {
        // Convierte la dirección lógica en grados de giro de la textura.
        return switch (serpiente.direccion()) {
            case DERECHA -> 0;
            case ABAJO -> 90;
            case IZQUIERDA -> 180;
            case ARRIBA -> 270;
        };
    }

    public static void main(String[] args) throws IOException {
        // Crea la instancia y ejecuta el ciclo gráfico de Gamelab.
        new SerpienteGame().run();
    }
}
