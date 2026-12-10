package inicio;

import gamelab.geometry.Circle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Input;
import gamelab.input.Key;

/**
 * Barca del pescador: se mueve en la superficie con las flechas izquierda/derecha y baja o sube
 * el anzuelo con abajo/arriba. Puede llevar un único elemento marino enganchado.
 *
 * <p>La lógica de movimiento está separada de la lectura del teclado ({@link #mover}) para
 * poder probarla sin abrir ninguna ventana.
 */
public final class Barca extends EntidadMovil {

    public static final double ANCHO_SPRITE = 135.0;
    public static final double VELOCIDAD_BARCA = 3.5;
    public static final double VELOCIDAD_ANZUELO = 3.0;
    public static final double RADIO_ANZUELO = 7.0;
    public static final double FPS = 60.0;
    public static final int FRAMES_BLOQUEO = (int) (Basura.SEGUNDOS_BLOQUEO * FPS);

    /** Y mínima del anzuelo (en la línea de agua) y máxima (cerca del fondo). */
    public static final double ANZUELO_Y_MIN = LINEA_AGUA;
    public static final double ANZUELO_Y_MAX = ALTO - 10.0;

    /** Posición de la punta de la caña respecto al centro de la barca (alineada con barca.png). */
    private static final double PUNTA_DX = ANCHO_SPRITE * 0.459;
    private static final double PUNTA_DY = -60.0;

    private final GameImage sprite;
    private final double minX;
    private final double maxX;
    private Input input;
    private double anzueloY = ANZUELO_Y_MIN;
    private ElementoMarino enganchado;
    private int framesBloqueo;

    public Barca(double x, GameImage sprite) {
        super(x, LINEA_AGUA);
        this.sprite = sprite;
        this.minX = ANCHO_SPRITE / 2.0;
        this.maxX = ANCHO - ANCHO_SPRITE / 2.0 - PUNTA_DX;
        fijarPosicion(limitar(x, minX, maxX), LINEA_AGUA);
    }

    public void fijarInput(Input input) {
        this.input = input;
    }

    // ---------------------------------------------------------------- consultas

    public double anzueloX() {
        return x() + PUNTA_DX;
    }

    public double anzueloY() {
        return anzueloY;
    }

    public double puntaCanaX() {
        return x() + PUNTA_DX;
    }

    public double puntaCanaY() {
        return LINEA_AGUA + PUNTA_DY;
    }

    public Circle circuloAnzuelo() {
        return new Circle(anzueloX(), anzueloY, RADIO_ANZUELO);
    }

    public boolean tieneEnganchado() {
        return enganchado != null;
    }

    public ElementoMarino enganchado() {
        return enganchado;
    }

    public boolean anzueloArriba() {
        return anzueloY <= ANZUELO_Y_MIN;
    }

    public int framesBloqueo() {
        return framesBloqueo;
    }

    public boolean estaBloqueada() {
        return framesBloqueo > 0;
    }

    public double segundosBloqueoRestantes() {
        return framesBloqueo / FPS;
    }

    // ---------------------------------------------------------------- acciones

    /**
     * Mueve la barca y el anzuelo según las teclas indicadas.
     * Reglas: no se puede bajar el anzuelo si la caña está bloqueada o si ya hay algo enganchado
     * (hay que subirlo primero).
     */
    public void mover(boolean izquierda, boolean derecha, boolean bajar, boolean subir) {
        if (izquierda != derecha) {
            double dx = izquierda ? -VELOCIDAD_BARCA : VELOCIDAD_BARCA;
            fijarPosicion(limitar(x() + dx, minX, maxX), y());
        }
        boolean puedeBajar = !estaBloqueada() && enganchado == null;
        if (bajar && !subir && puedeBajar) {
            anzueloY = limitar(anzueloY + VELOCIDAD_ANZUELO, ANZUELO_Y_MIN, ANZUELO_Y_MAX);
        } else if (subir && !bajar) {
            anzueloY = limitar(anzueloY - VELOCIDAD_ANZUELO, ANZUELO_Y_MIN, ANZUELO_Y_MAX);
        }
        if (enganchado != null) {
            enganchado.fijarPosicion(anzueloX(), anzueloY);
        }
    }

    /**
     * Si el anzuelo está libre y toca el elemento, lo engancha.
     *
     * @return true si lo enganchó
     */
    public boolean intentarEngancharElemento(ElementoMarino elemento) {
        if (enganchado != null || elemento == null || elemento.estaEnganchado()) {
            return false;
        }
        if (!gamelab.geometry.Collision.overlaps(circuloAnzuelo(), elemento.cajaColision())) {
            return false;
        }
        elemento.engancharse();
        elemento.fijarPosicion(anzueloX(), anzueloY);
        enganchado = elemento;
        return true;
    }

    /**
     * Si hay algo enganchado y el anzuelo ya llegó a la superficie, lo entrega y libera el anzuelo.
     * Si era Basura, bloquea la caña {@link Basura#SEGUNDOS_BLOQUEO} segundos.
     *
     * @return el elemento recogido, o null si todavía no hay nada que recoger
     */
    public ElementoMarino recogerSiLlegoArriba() {
        if (enganchado == null || !anzueloArriba()) {
            return null;
        }
        ElementoMarino recogido = enganchado;
        enganchado = null;
        if (recogido instanceof Basura) {
            framesBloqueo = FRAMES_BLOQUEO;
        }
        return recogido;
    }

    /** Suelta lo enganchado sin recogerlo (por ejemplo al reiniciar). */
    public void soltar() {
        enganchado = null;
    }

    @Override
    public void update() {
        if (framesBloqueo > 0) {
            framesBloqueo--;
        }
        if (input != null) {
            mover(
                    input.isKeyDown(Key.LEFT) || input.isKeyDown(Key.A),
                    input.isKeyDown(Key.RIGHT) || input.isKeyDown(Key.D),
                    input.isKeyDown(Key.DOWN) || input.isKeyDown(Key.S),
                    input.isKeyDown(Key.UP) || input.isKeyDown(Key.W));
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        // Cuerda
        canvas.setColor(Color.WHITE);
        canvas.drawLine(puntaCanaX(), puntaCanaY(), anzueloX(), anzueloY);

        // Barca
        if (sprite == null) {
            canvas.setColor(new Color(139, 90, 43));
            canvas.fillRectangle(x() - ANCHO_SPRITE / 2.0, LINEA_AGUA - 20.0, ANCHO_SPRITE, 30.0);
            canvas.setColor(Color.WHITE);
            canvas.drawLine(x() + PUNTA_DX - 20.0, LINEA_AGUA - 10.0, puntaCanaX(), puntaCanaY());
        } else {
            double alto = ANCHO_SPRITE * sprite.height() / sprite.width();
            // La parte inferior del casco queda ligeramente sumergida bajo la línea de agua.
            canvas.drawImage(sprite, x() - ANCHO_SPRITE / 2.0, LINEA_AGUA - alto + 14.0, ANCHO_SPRITE, alto);
        }

        // Anzuelo
        canvas.setColor(estaBloqueada() ? Color.RED : Color.YELLOW);
        canvas.fillCircle(anzueloX(), anzueloY, RADIO_ANZUELO - 2.0);
    }

    private static double limitar(double valor, double min, double max) {
        return Math.max(min, Math.min(max, valor));
    }
}
