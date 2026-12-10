package juego;

import java.util.Random;

/**
 * Contiene toda la logica del juego "Atrapa la rosquilla", separada de la
 * ventana.
 * Sus metodos principales son synchronized para que 2 hilos secundarios (fondo
 * y enemigo)
 * y el hilo principal del motor gamelab puedan actualizar y leer el estado sin
 * choques.
 */
public final class EstadoJuego {

    public static final int ANCHO = 800;
    public static final int ALTO = 600;
    // Margen superior reservado para el marcador (puntos, record, velocidad y
    // controles).
    public static final int MIN_Y = 60;

    public static final double RADIO_JUGADOR = 22.0; // jugador.png = 44x44
    public static final double RADIO_OBJETIVO = 18.0; // objetivo.png = 36x36
    public static final double RADIO_ENEMIGO = 24.0; // enemigo.png = 48x48

    public static final double VELOCIDAD_JUGADOR = 4.0;
    public static final double VELOCIDAD_OBJETIVO = 3.0;
    public static final double VELOCIDAD_ENEMIGO_BASE = 2.5;
    public static final double VELOCIDAD_FONDO = 2.0;

    // VELOCIDAD DEL ENEMIGO.
    public static final double INCREMENTO_VELOCIDAD_POR_ACIERTO = 0.50;
    public static final double TOPE_FACTOR_VELOCIDAD = 6;
    public static final int PUNTOS_POR_OBJETIVO = 10;

    private final Random random = new Random();

    // Datos del Objeto 1 (Jugador) -> Movimiento constante 1
    private double jugadorX;
    private double jugadorY;
    private double jugVx;
    private double jugVy;

    // Datos del Objeto 2 (Objetivo) -> Movimiento constante 2
    private double objetivoX;
    private double objetivoY;
    private double objVx;
    private double objVy;

    // Datos del Objeto 3 (Pelota enemiga, controlada por HiloEnemigo) -> Movimiento
    // constante 3
    private double enemigoX;
    private double enemigoY;
    private double enemVx;
    private double enemVy;

    // Desplazamiento vertical del fondo en movimiento (controlado por HiloFondo)
    private double fondoOffsetY;

    private int puntos;
    private boolean pausado;
    private boolean gameOver;

    /** Crea una partida nueva en sus posiciones y velocidades iniciales. */
    public EstadoJuego() {
        reiniciar();
    }

    /**
     * Reconstruye un estado guardado desde archivo o prepara un escenario para
     * pruebas.
     * Valida que todos los numeros sean reales, esten dentro del area jugable y
     * tengan movimiento.
     */
    public EstadoJuego(
            double jugadorX, double jugadorY, double jugVx, double jugVy,
            double objetivoX, double objetivoY, double objVx, double objVy,
            double enemigoX, double enemigoY, double enemVx, double enemVy,
            int puntos, boolean pausado, boolean gameOver) {
        validarNumero(jugadorX, "jugadorX");
        validarNumero(jugadorY, "jugadorY");
        validarNumero(jugVx, "jugVx");
        validarNumero(jugVy, "jugVy");
        validarNumero(objetivoX, "objetivoX");
        validarNumero(objetivoY, "objetivoY");
        validarNumero(objVx, "objVx");
        validarNumero(objVy, "objVy");
        validarNumero(enemigoX, "enemigoX");
        validarNumero(enemigoY, "enemigoY");
        validarNumero(enemVx, "enemVx");
        validarNumero(enemVy, "enemVy");

        if (puntos < 0) {
            throw new IllegalArgumentException("Los puntos no pueden ser negativos");
        }
        if (jugVx == 0 && jugVy == 0) {
            throw new IllegalArgumentException("El jugador debe mantener movimiento constante");
        }
        if (objVx == 0 && objVy == 0) {
            throw new IllegalArgumentException("El objetivo debe mantener movimiento constante");
        }
        if (enemVx == 0 && enemVy == 0) {
            throw new IllegalArgumentException("El enemigo debe mantener movimiento constante");
        }
        validarDentroDeLimites(jugadorX, jugadorY, RADIO_JUGADOR, "jugador");
        validarDentroDeLimites(objetivoX, objetivoY, RADIO_OBJETIVO, "objetivo");
        validarDentroDeLimites(enemigoX, enemigoY, RADIO_ENEMIGO, "enemigo");

        this.jugadorX = jugadorX;
        this.jugadorY = jugadorY;
        this.jugVx = jugVx;
        this.jugVy = jugVy;
        this.objetivoX = objetivoX;
        this.objetivoY = objetivoY;
        this.objVx = objVx;
        this.objVy = objVy;
        this.enemigoX = enemigoX;
        this.enemigoY = enemigoY;
        this.enemVx = enemVx;
        this.enemVy = enemVy;
        this.fondoOffsetY = 0;
        this.puntos = puntos;
        this.pausado = pausado;
        this.gameOver = gameOver;
    }

    /**
     * Reinicia el juego: 0 puntos, sin pausa ni gameOver, y todos los objetos en
     * movimiento.
     */
    public synchronized void reiniciar() {
        jugadorX = ANCHO * 0.25;
        jugadorY = (MIN_Y + ALTO) * 0.5;
        jugVx = VELOCIDAD_JUGADOR;
        jugVy = 0;

        objetivoX = ANCHO * 0.75;
        objetivoY = (MIN_Y + ALTO) * 0.4;
        objVx = VELOCIDAD_OBJETIVO;
        objVy = VELOCIDAD_OBJETIVO * 0.8;

        // El enemigo inicia lejos del jugador (esquina inferior derecha).
        enemigoX = ANCHO * 0.8;
        enemigoY = ALTO - 70;
        enemVx = -VELOCIDAD_ENEMIGO_BASE;
        enemVy = -VELOCIDAD_ENEMIGO_BASE * 0.85;

        fondoOffsetY = 0;
        puntos = 0;
        pausado = false;
        gameOver = false;
    }

    /**
     * Cambia la direccion del movimiento constante del jugador segun la tecla
     * presionada.
     * Si esta en pausa o en gameOver, ignora el cambio.
     */
    public synchronized void cambiarDireccion(Direccion dir) {
        if (dir == null || pausado || gameOver) {
            return;
        }
        jugVx = dir.dx() * VELOCIDAD_JUGADOR;
        jugVy = dir.dy() * VELOCIDAD_JUGADOR;
    }

    /** Activa o desactiva la pausa. Si ya perdio (gameOver), no hace nada. */
    public synchronized void alternarPausa() {
        if (gameOver) {
            return;
        }
        pausado = !pausado;
    }

    /**
     * Calcula el multiplicador de velocidad del enemigo segun el puntaje actual.
     * Empieza en 1.0x y sube +0.50x cada 10 puntos hasta el tope configurado.
     */
    public synchronized double factorVelocidadEnemigo() {
        int aciertos = puntos / PUNTOS_POR_OBJETIVO;
        double extra = aciertos * INCREMENTO_VELOCIDAD_POR_ACIERTO;
        return 1.0 + Math.min(TOPE_FACTOR_VELOCIDAD - 1.0, extra);
    }

    /**
     * Avanza un paso completo sincrono (util para pruebas unitarias en un solo
     * hilo).
     */
    public synchronized void actualizar() {
        avanzarJugador();
        avanzarObjetivo();
        avanzarEnemigo();
        avanzarFondo();
    }

    /**
     * Mueve al jugador un paso, aplica rebote y revisa colisiones con enemigo y
     * objetivo.
     */
    public synchronized void avanzarJugador() {
        if (pausado || gameOver) {
            return;
        }
        double[] reboteJug = moverYRebotar(jugadorX, jugadorY, jugVx, jugVy, 1.0, RADIO_JUGADOR);
        jugadorX = reboteJug[0];
        jugadorY = reboteJug[1];
        jugVx = reboteJug[2];
        jugVy = reboteJug[3];
        revisarColisiones();
    }

    /**
     * Mueve al objetivo amarillo un paso, aplica rebote y revisa si el jugador lo
     * atrapo.
     */
    public synchronized void avanzarObjetivo() {
        if (pausado || gameOver) {
            return;
        }
        double[] reboteObj = moverYRebotar(objetivoX, objetivoY, objVx, objVy, 1.0, RADIO_OBJETIVO);
        objetivoX = reboteObj[0];
        objetivoY = reboteObj[1];
        objVx = reboteObj[2];
        objVy = reboteObj[3];
        revisarColisiones();
    }

    /**
     * Mueve la pelota enemiga roja (usado por HiloEnemigo) acelerando segun el
     * puntaje.
     */
    public synchronized void avanzarEnemigo() {
        if (pausado || gameOver) {
            return;
        }
        double factor = factorVelocidadEnemigo();
        double[] reboteEnem = moverYRebotar(enemigoX, enemigoY, enemVx, enemVy, factor, RADIO_ENEMIGO);
        enemigoX = reboteEnem[0];
        enemigoY = reboteEnem[1];
        enemVx = reboteEnem[2];
        enemVy = reboteEnem[3];
        revisarColisiones();
    }

    /**
     * Desplaza el fondo continuamente en bucle (usado por HiloFondo).
     * Al llegar a ALTO (600 px) vuelve a 0 para un movimiento infinito sin cortes.
     */
    public synchronized void avanzarFondo() {
        if (pausado || gameOver) {
            return;
        }
        fondoOffsetY = (fondoOffsetY + VELOCIDAD_FONDO) % ALTO;
    }

    private void revisarColisiones() {
        if (hayColision(jugadorX, jugadorY, RADIO_JUGADOR, enemigoX, enemigoY, RADIO_ENEMIGO)) {
            gameOver = true;
            return;
        }
        if (hayColision(jugadorX, jugadorY, RADIO_JUGADOR, objetivoX, objetivoY, RADIO_OBJETIVO)) {
            puntos += PUNTOS_POR_OBJETIVO;
            reubicarObjetivoLejosDelJugador();
        }
    }

    /**
     * Mueve un objeto segun su velocidad y un factor de escala, y si toca una
     * pared,
     * lo ajusta al borde exacto (clamp) e invierte su velocidad para que rebote sin
     * trabarse.
     */
    private double[] moverYRebotar(
            double x, double y, double vx, double vy, double factor, double radio) {
        x += vx * factor;
        y += vy * factor;

        double minX = radio;
        double maxX = ANCHO - radio;
        double minY = MIN_Y + radio;
        double maxY = ALTO - radio;

        if (x <= minX) {
            x = minX;
            vx = Math.abs(vx);
        } else if (x >= maxX) {
            x = maxX;
            vx = -Math.abs(vx);
        }

        if (y <= minY) {
            y = minY;
            vy = Math.abs(vy);
        } else if (y >= maxY) {
            y = maxY;
            vy = -Math.abs(vy);
        }
        return new double[] { x, y, vx, vy };
    }

    /**
     * Comprueba si dos objetos circulares se tocan comparando distancia contra suma
     * de radios.
     */
    private boolean hayColision(
            double x1, double y1, double r1,
            double x2, double y2, double r2) {
        double dx = x1 - x2;
        double dy = y1 - y2;
        double distanciaMinima = r1 + r2;
        return (dx * dx + dy * dy) <= (distanciaMinima * distanciaMinima);
    }

    /**
     * Coloca el objetivo en un punto libre del espacio alejado del jugador
     * para que no vuelva a atraparlo instantaneamente en el mismo cuadro.
     */
    private void reubicarObjetivoLejosDelJugador() {
        double minX = RADIO_OBJETIVO + 20;
        double maxX = ANCHO - RADIO_OBJETIVO - 20;
        double minY = MIN_Y + RADIO_OBJETIVO + 20;
        double maxY = ALTO - RADIO_OBJETIVO - 20;

        for (int intento = 0; intento < 30; intento++) {
            double candX = minX + random.nextDouble() * (maxX - minX);
            double candY = minY + random.nextDouble() * (maxY - minY);
            double dx = jugadorX - candX;
            double dy = jugadorY - candY;
            double separacionSegura = RADIO_JUGADOR + RADIO_OBJETIVO + 40;
            if ((dx * dx + dy * dy) > (separacionSegura * separacionSegura)) {
                objetivoX = candX;
                objetivoY = candY;
                return;
            }
        }
        objetivoX = (jugadorX < ANCHO * 0.5) ? maxX : minX;
        objetivoY = (jugadorY < (MIN_Y + ALTO) * 0.5) ? maxY : minY;
    }

    private static void validarNumero(double valor, String nombre) {
        if (Double.isNaN(valor) || Double.isInfinite(valor)) {
            throw new IllegalArgumentException("Valor numerico invalido en " + nombre);
        }
    }

    private static void validarDentroDeLimites(double x, double y, double radio, String nombre) {
        if (x < radio || x > ANCHO - radio || y < MIN_Y + radio || y > ALTO - radio) {
            throw new IllegalArgumentException("Coordenada fuera del area jugable para " + nombre);
        }
    }

    public synchronized double jugadorX() {
        return jugadorX;
    }

    public synchronized double jugadorY() {
        return jugadorY;
    }

    public synchronized double jugVx() {
        return jugVx;
    }

    public synchronized double jugVy() {
        return jugVy;
    }

    public synchronized double objetivoX() {
        return objetivoX;
    }

    public synchronized double objetivoY() {
        return objetivoY;
    }

    public synchronized double objVx() {
        return objVx;
    }

    public synchronized double objVy() {
        return objVy;
    }

    public synchronized double enemigoX() {
        return enemigoX;
    }

    public synchronized double enemigoY() {
        return enemigoY;
    }

    public synchronized double enemVx() {
        return enemVx;
    }

    public synchronized double enemVy() {
        return enemVy;
    }

    public synchronized double fondoOffsetY() {
        return fondoOffsetY;
    }

    public synchronized int puntos() {
        return puntos;
    }

    public synchronized boolean pausado() {
        return pausado;
    }

    public synchronized boolean gameOver() {
        return gameOver;
    }
}
