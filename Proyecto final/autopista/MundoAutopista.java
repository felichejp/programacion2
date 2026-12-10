package autopista;

import gamelab.geometry.Collision;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Modelo completo de la partida de Autopista 2D: coordina el scroll constante,
 * el carro del jugador, el reciclaje de tráfico, la pausa y las instantáneas persistentes.
 */
public final class MundoAutopista {

    public static final double Y_JUGADOR = 468.0;
    public static final double VELOCIDAD_INICIAL = 4.6;
    public static final double VELOCIDAD_MAXIMA = 10.5;

    private final GameImage spriteJugador;
    private final GameImage spriteEnemigo;
    private final GameImage spriteCono;

    private final CarroJugador carro;
    private final List<ObstaculoTrafico> obstaculos = new ArrayList<>();

    private int puntos;
    private double velocidadBase = VELOCIDAD_INICIAL;
    private double offsetFondo;
    private boolean pausado;
    private int contadorReciclaje;

    public MundoAutopista(GameImage spriteJugador, GameImage spriteEnemigo, GameImage spriteCono) {
        this.spriteJugador = spriteJugador;
        this.spriteEnemigo = spriteEnemigo;
        this.spriteCono = spriteCono;
        double xInicial = AutopistaScroller.xCentradoEnCarril(1, CarroJugador.ANCHO);
        this.carro = new CarroJugador(xInicial, Y_JUGADOR, spriteJugador);
        reiniciarPartida();
    }

    public void reiniciarPartida() {
        this.puntos = 0;
        this.velocidadBase = VELOCIDAD_INICIAL;
        this.offsetFondo = 0.0;
        this.pausado = false;
        this.contadorReciclaje = 0;
        carro.fijarEstado(
                AutopistaScroller.xCentradoEnCarril(1, CarroJugador.ANCHO),
                CarroJugador.VIDAS_INICIALES);

        obstaculos.clear();
        // 4 obstáculos escalonados verticalmente para flujo constante y siempre esquivable
        obstaculos.add(crearObstaculoEnCarril(0, -40.0, VELOCIDAD_INICIAL + 0.4, TipoObstaculo.CARRO_ENEMIGO));
        obstaculos.add(crearObstaculoEnCarril(2, -210.0, VELOCIDAD_INICIAL + 0.8, TipoObstaculo.CARRO_ENEMIGO));
        obstaculos.add(crearObstaculoEnCarril(3, -370.0, VELOCIDAD_INICIAL, TipoObstaculo.CONO));
        obstaculos.add(crearObstaculoEnCarril(1, -520.0, VELOCIDAD_INICIAL + 0.6, TipoObstaculo.CARRO_ENEMIGO));
    }

    private ObstaculoTrafico crearObstaculoEnCarril(int carril, double y, double velocidad, TipoObstaculo tipo) {
        double x = AutopistaScroller.xCentradoEnCarril(carril, tipo.ancho());
        GameImage img = (tipo == TipoObstaculo.CARRO_ENEMIGO) ? spriteEnemigo : spriteCono;
        return new ObstaculoTrafico(x, y, velocidad, tipo, img);
    }

    public CarroJugador carro() {
        return carro;
    }

    public List<ObstaculoTrafico> obstaculos() {
        return List.copyOf(obstaculos);
    }

    public int puntos() {
        return puntos;
    }

    public double velocidadBase() {
        return velocidadBase;
    }

    public double offsetFondo() {
        return offsetFondo;
    }

    public boolean pausado() {
        return pausado;
    }

    public void alternarPausa() {
        if (!carro.estaDestruido()) {
            pausado = !pausado;
        }
    }

    public void fijarPausado(boolean valor) {
        this.pausado = !carro.estaDestruido() && valor;
    }

    public void update() {
        // Si está en pausa o sin vidas, toda la física del juego queda congelada
        if (pausado || carro.estaDestruido()) {
            return;
        }
        // Desplazamiento constante del fondo hacia abajo
        offsetFondo = AutopistaScroller.avanzarOffset(
                offsetFondo, velocidadBase, AutopistaScroller.ALTO_PANTALLA);
        carro.update();

        // Mover cada obstáculo hacia abajo, comprobar choque y reciclarlo al salir por abajo
        for (ObstaculoTrafico obs : obstaculos) {
            obs.update();
            if (Collision.overlaps(carro.hitbox(), obs.hitbox())) {
                carro.recibirChoque();
            }
            if (obs.fueraDePantalla(AutopistaScroller.ALTO_PANTALLA)) {
                puntos += obs.tipo().puntosPorEsquivar();
                // Aumentar progresivamente la velocidad conforme sube el puntaje
                velocidadBase = Math.min(VELOCIDAD_MAXIMA, VELOCIDAD_INICIAL + (puntos / 100.0) * 0.45);
                reciclarObstaculo(obs);
            }
        }
    }

    private void reciclarObstaculo(ObstaculoTrafico obs) {
        contadorReciclaje++;
        int carrilElegido = elegirCarrilDespejadoArriba(obs);
        double nuevoX = AutopistaScroller.xCentradoEnCarril(carrilElegido, obs.tipo().ancho());
        double variacion = (obs.tipo() == TipoObstaculo.CONO)
                ? 0.0
                : 0.3 + (contadorReciclaje % 3) * 0.35;
        obs.reposicionarArriba(nuevoX, velocidadBase + variacion);
    }

    private int elegirCarrilDespejadoArriba(ObstaculoTrafico actual) {
        int base = ThreadLocalRandom.current().nextInt(AutopistaScroller.CENTROS_CARRILES.length);
        for (int intento = 0; intento < AutopistaScroller.CENTROS_CARRILES.length; intento++) {
            int carril = (base + intento) % AutopistaScroller.CENTROS_CARRILES.length;
            double xCandidato = AutopistaScroller.xCentradoEnCarril(carril, actual.tipo().ancho());
            boolean ocupadoArriba = false;
            for (ObstaculoTrafico otro : obstaculos) {
                if (otro != actual && otro.y() < 110.0 && Math.abs(otro.x() - xCandidato) < 40.0) {
                    ocupadoArriba = true;
                    break;
                }
            }
            if (!ocupadoArriba) {
                return carril;
            }
        }
        return base;
    }

    /**
     * Genera una copia inmutable del estado actual para guardarlo en disco.
     */
    public EstadoPartida exportarEstado() {
        List<EstadoPartida.ObstaculoGuardado> guardados = new ArrayList<>();
        for (ObstaculoTrafico obs : obstaculos) {
            guardados.add(new EstadoPartida.ObstaculoGuardado(
                    obs.x(), obs.y(), obs.velocidad(), obs.tipo()));
        }
        return new EstadoPartida(carro.x(), carro.vidas(), puntos, velocidadBase, guardados);
    }

    /**
     * Restaura las coordenadas, vidas, puntos, velocidad y tráfico desde un guardado previo.
     */
    public void restaurarEstado(EstadoPartida estado) {
        if (estado == null) {
            return;
        }
        carro.fijarEstado(estado.carroX(), estado.vidas());
        this.puntos = estado.puntos();
        this.velocidadBase = estado.velocidadBase();
        if (!estado.obstaculos().isEmpty()) {
            obstaculos.clear();
            for (EstadoPartida.ObstaculoGuardado g : estado.obstaculos()) {
                GameImage img = (g.tipo() == TipoObstaculo.CARRO_ENEMIGO) ? spriteEnemigo : spriteCono;
                obstaculos.add(new ObstaculoTrafico(g.x(), g.y(), g.velocidad(), g.tipo(), img));
            }
        }
    }

    public void draw(GameCanvas canvas, GameImage fondo) {
        AutopistaScroller.dibujarFondoEnMovimiento(canvas, fondo, offsetFondo);
        for (ObstaculoTrafico obs : obstaculos) {
            obs.draw(canvas);
        }
        if (!carro.estaDestruido()) {
            carro.draw(canvas);
        }
    }
}
