package juegozombies;

import gamelab.core.Game;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Input;
import gamelab.input.Key;
import gamelab.resources.Images;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public final class JuegoZombies extends Game {

    public static final int ANCHO = 800;
    public static final int ALTO = 600;
    public static final int PUNTOS_POR_BAJA = Zombie.PUNTOS_POR_BAJA;
    public static final String ARCHIVO_ESTADO = "estado_zombie.csv";
    public static final String ARCHIVO_RANKING = "ranking_zombies.csv";

    private static final Color COLOR_FONDO = new Color(18, 22, 30);
    private static final Color COLOR_TEXTO = new Color(235, 240, 245);
    private static final Color COLOR_AVISO = new Color(255, 210, 80);

    private final Random rng = new Random();
    private final List<Muro> muros = new ArrayList<>();
    private final List<Zombie> zombies = new ArrayList<>();
    private final List<Bala> balas = new ArrayList<>();
    private final List<ObjetoEspecial> objetos = new ArrayList<>();
    private final GestorPersistenciaEstado gestorEstado = new GestorPersistenciaEstado();
    private final GestorRankingZombies gestorRanking = new GestorRankingZombies();

    private Input input;
    private Jugador jugador;
    private EstadoJuego estado;

    private GameImage fondo;
    private GameImage spriteJugador;
    private GameImage spriteZombie;
    private GameImage spriteBala;

    private boolean teclaPPrevia;
    private boolean teclaGPrevia;
    private boolean teclaCPrevia;
    private boolean juegoTerminado;
    private boolean recordGuardado;
    private String mensajeEstado = "";
    private int framesMensaje;

    public JuegoZombies() {
        super("Supervivencia Zombie - gamelab", ANCHO, ALTO);
    }

    private Input entradaActual() {
        Input actual = input();
        if (actual != null) {
            this.input = actual;
        }
        return this.input;
    }

    @Override
    public void start() {
        this.input = input();

        fondo = cargarSeguro("/sprites/fondo.png");
        spriteJugador = cargarSeguro("/sprites/jugador.png");
        spriteZombie = cargarSeguro("/sprites/zombie.png");
        spriteBala = cargarSeguro("/sprites/bala.png");

        try {
            gestorRanking.cargar(Path.of(ARCHIVO_RANKING));
        } catch (Exception ex) {
            mostrarMensaje("Aviso al cargar ranking: " + ex.getMessage(), 180);
        }
        if (gestorRanking.top(1).isEmpty()) {
            gestorRanking.registrar(new RegistroRecordZombie("SUR-01", 300, 2));
            gestorRanking.registrar(new RegistroRecordZombie("MUN-02", 150, 1));
        }

        iniciarNuevaPartida();
    }

    private GameImage cargarSeguro(String ruta) {
        try {
            return Images.load(ruta);
        } catch (Exception ex) {
            return null;
        }
    }

    private void iniciarNuevaPartida() {
        muros.clear();
        zombies.clear();
        balas.clear();
        objetos.clear();
        construirCalles();

        jugador = new Jugador(ANCHO / 2.0, ALTO / 2.0, spriteJugador);
        jugador.fijarInput(entradaActual());

        estado = new EstadoJuego(
                1,
                0,
                Jugador.VIDAS_INICIALES,
                jugador.x(),
                jugador.y(),
                jugador.anguloGrados(),
                false);

        juegoTerminado = false;
        recordGuardado = false;
        generarOleada(estado.oleada());
        mostrarMensaje("WASD/Flechas: mover | ESPACIO: disparar | P: pausa | G: guardar | C: cargar | ESC: salir", 240);
    }

    private void construirCalles() {
        muros.add(new Muro(150.0, 140.0, 180.0, 26.0));
        muros.add(new Muro(470.0, 140.0, 180.0, 26.0));
        muros.add(new Muro(150.0, 434.0, 180.0, 26.0));
        muros.add(new Muro(470.0, 434.0, 180.0, 26.0));
        muros.add(new Muro(240.0, 230.0, 26.0, 140.0));
        muros.add(new Muro(534.0, 230.0, 26.0, 140.0));
    }

    public EstadoJuego exportarEstado() {
        return estado;
    }

    public boolean estaPausado() {
        return estado != null && estado.pausado();
    }

    public void generarOleada(int numeroOleada) {
        if (jugador == null) {
            jugador = new Jugador(ANCHO / 2.0, ALTO / 2.0, spriteJugador);
        }
        if (estado == null) {
            estado = new EstadoJuego(
                    1,
                    0,
                    Jugador.VIDAS_INICIALES,
                    jugador.x(),
                    jugador.y(),
                    jugador.anguloGrados(),
                    false);
        }

        int oleadaSegura = Math.max(1, numeroOleada);
        estado = new EstadoJuego(
                oleadaSegura,
                estado.puntos(),
                jugador.vidas(),
                jugador.x(),
                jugador.y(),
                jugador.anguloGrados(),
                estado.pausado());
        zombies.clear();

        int cantidad = 5 + (oleadaSegura - 1) * 3;
        double rapidezBase = 1.15 + (oleadaSegura - 1) * 0.18;

        for (int i = 0; i < cantidad; i++) {
            double[] pos = buscarPosicionSpawnSegura();
            double rapidez = rapidezBase + rng.nextDouble() * 0.35;
            zombies.add(new Zombie(pos[0], pos[1], rapidez, spriteZombie));
        }

        if (oleadaSegura % 2 == 1) {
            double[] posBotiquin = buscarPosicionSpawnSegura();
            objetos.add(new ObjetoEspecial(
                    posBotiquin[0],
                    posBotiquin[1],
                    ObjetoEspecial.Tipo.BOTIQUIN,
                    900));
        }
        double[] posRafaga = buscarPosicionSpawnSegura();
        objetos.add(new ObjetoEspecial(
                posRafaga[0],
                posRafaga[1],
                ObjetoEspecial.Tipo.MUNICION_RAFAGA,
                900));
    }

    private double[] buscarPosicionSpawnSegura() {
        for (int intento = 0; intento < 40; intento++) {
            int borde = rng.nextInt(4);
            double sx;
            double sy;
            if (borde == 0) {
                sx = 28.0 + rng.nextDouble() * (ANCHO - 56.0);
                sy = 28.0;
            } else if (borde == 1) {
                sx = 28.0 + rng.nextDouble() * (ANCHO - 56.0);
                sy = ALTO - 28.0;
            } else if (borde == 2) {
                sx = 28.0;
                sy = 28.0 + rng.nextDouble() * (ALTO - 56.0);
            } else {
                sx = ANCHO - 28.0;
                sy = 28.0 + rng.nextDouble() * (ALTO - 56.0);
            }

            if (!colisionaConMuro(sx, sy, Zombie.RADIO + 6.0)) {
                return new double[]{sx, sy};
            }
        }
        return new double[]{40.0, 40.0};
    }

    public boolean alternarPausa() {
        if (estado == null) {
            estado = new EstadoJuego(1, 0, Jugador.VIDAS_INICIALES, ANCHO / 2.0, ALTO / 2.0, 0.0, false);
        }
        double jx = jugador != null ? jugador.x() : estado.jugadorX();
        double jy = jugador != null ? jugador.y() : estado.jugadorY();
        double jAng = jugador != null ? jugador.anguloGrados() : estado.anguloGrados();
        int jVidas = jugador != null ? jugador.vidas() : estado.vidas();

        boolean nuevaPausa = !estado.pausado();
        estado = new EstadoJuego(
                estado.oleada(),
                estado.puntos(),
                jVidas,
                jx,
                jy,
                jAng,
                nuevaPausa);
        mostrarMensaje(nuevaPausa ? "Juego en pausa (pulsa P para continuar)" : "Juego reanudado", 120);
        return nuevaPausa;
    }

    public void guardarPartida() {
        estado = new EstadoJuego(
                estado.oleada(),
                estado.puntos(),
                jugador.vidas(),
                jugador.x(),
                jugador.y(),
                jugador.anguloGrados(),
                estado.pausado());
        try {
            gestorEstado.guardar(Path.of(ARCHIVO_ESTADO), estado);
            mostrarMensaje("Partida guardada en " + ARCHIVO_ESTADO, 150);
        } catch (Exception ex) {
            mostrarMensaje("Error al guardar: " + ex.getMessage(), 180);
        }
    }

    public void cargarPartida() {
        try {
            EstadoJuego cargado = gestorEstado.cargar(Path.of(ARCHIVO_ESTADO));
            this.estado = cargado;
            jugador.fijarPosicion(cargado.jugadorX(), cargado.jugadorY());
            jugador.fijarAngulo(cargado.anguloGrados());
            jugador.fijarVidas(cargado.vidas());
            limitarEnPantalla(jugador, Jugador.RADIO);
            zombies.clear();
            balas.clear();
            objetos.clear();
            generarOleada(cargado.oleada());
            juegoTerminado = jugador.vidas() <= 0;
            recordGuardado = false;
            mostrarMensaje("Partida cargada (Oleada " + estado.oleada() + ")", 150);
        } catch (Exception ex) {
            mostrarMensaje("Error al cargar: " + ex.getMessage(), 180);
        }
    }

    private void mostrarMensaje(String texto, int duracionFrames) {
        this.mensajeEstado = texto;
        this.framesMensaje = Math.max(1, duracionFrames);
    }

    @Override
    public void update() {
        Input actual = entradaActual();
        if (jugador != null && actual != null) {
            jugador.fijarInput(actual);
        }

        boolean escActual = actual != null && (actual.isKeyPressed(Key.ESCAPE) || actual.isKeyDown(Key.ESCAPE));
        if (escActual) {
            stop();
            return;
        }

        if (framesMensaje > 0) {
            framesMensaje--;
            if (framesMensaje == 0) {
                mensajeEstado = "";
            }
        }

        boolean pActual = actual != null && (actual.isKeyPressed(Key.P) || actual.isKeyDown(Key.P));
        if (pActual && !teclaPPrevia && !juegoTerminado) {
            alternarPausa();
        }
        teclaPPrevia = pActual;

        boolean gActual = actual != null && (actual.isKeyPressed(Key.G) || actual.isKeyDown(Key.G));
        if (gActual && !teclaGPrevia && !juegoTerminado) {
            guardarPartida();
        }
        teclaGPrevia = gActual;

        boolean cActual = actual != null && (actual.isKeyPressed(Key.C) || actual.isKeyDown(Key.C));
        if (cActual && !teclaCPrevia) {
            cargarPartida();
        }
        teclaCPrevia = cActual;

        if (juegoTerminado) {
            boolean rReiniciar = actual != null && (actual.isKeyPressed(Key.R) || actual.isKeyDown(Key.R)
                    || actual.isKeyPressed(Key.ENTER) || actual.isKeyDown(Key.ENTER));
            if (rReiniciar) {
                iniciarNuevaPartida();
            }
            return;
        }

        if (estado.pausado()) {
            return;
        }

        actualizarJugador(actual);
        actualizarBalas();
        actualizarZombies();
        actualizarObjetos();

        estado = new EstadoJuego(
                estado.oleada(),
                estado.puntos(),
                jugador.vidas(),
                jugador.x(),
                jugador.y(),
                jugador.anguloGrados(),
                estado.pausado());

        if (jugador.vidas() <= 0) {
            juegoTerminado = true;
            registrarRecordFinal();
            return;
        }

        if (zombies.isEmpty()) {
            generarOleada(estado.oleada() + 1);
            mostrarMensaje("¡Oleada " + estado.oleada() + "!", 150);
        }
    }

    private void actualizarJugador(Input actual) {
        boolean izq = actual != null && (actual.isKeyDown(Key.A) || actual.isKeyDown(Key.LEFT)
                || actual.isKeyPressed(Key.A) || actual.isKeyPressed(Key.LEFT));
        boolean der = actual != null && (actual.isKeyDown(Key.D) || actual.isKeyDown(Key.RIGHT)
                || actual.isKeyPressed(Key.D) || actual.isKeyPressed(Key.RIGHT));
        boolean arr = actual != null && (actual.isKeyDown(Key.W) || actual.isKeyDown(Key.UP)
                || actual.isKeyPressed(Key.W) || actual.isKeyPressed(Key.UP));
        boolean aba = actual != null && (actual.isKeyDown(Key.S) || actual.isKeyDown(Key.DOWN)
                || actual.isKeyPressed(Key.S) || actual.isKeyPressed(Key.DOWN));
        boolean disparo = actual != null && (actual.isKeyDown(Key.SPACE) || actual.isKeyPressed(Key.SPACE));

        double prevX = jugador.x();
        double prevY = jugador.y();

        jugador.aplicarControles(izq, der, arr, aba);
        jugador.avanzar();
        resolverColisionMuros(jugador, Jugador.RADIO, prevX, prevY);
        limitarEnPantalla(jugador, Jugador.RADIO);
        jugador.update();

        Bala nuevaBala = jugador.intentarDisparar(disparo, spriteBala);
        if (nuevaBala != null) {
            balas.add(nuevaBala);
        }
    }

    private void actualizarBalas() {
        Iterator<Bala> itBala = balas.iterator();
        while (itBala.hasNext()) {
            Bala bala = itBala.next();
            bala.update();

            if (bala.fueraDePantalla() || colisionaConMuro(bala.x(), bala.y(), Bala.RADIO)) {
                itBala.remove();
                continue;
            }

            boolean impacto = false;
            Iterator<Zombie> itZombie = zombies.iterator();
            while (itZombie.hasNext()) {
                Zombie z = itZombie.next();
                double dist = Math.hypot(bala.x() - z.x(), bala.y() - z.y());
                if (dist <= Bala.RADIO + Zombie.RADIO) {
                    itZombie.remove();
                    estado = new EstadoJuego(
                            estado.oleada(),
                            estado.puntos() + PUNTOS_POR_BAJA,
                            jugador.vidas(),
                            jugador.x(),
                            jugador.y(),
                            jugador.anguloGrados(),
                            estado.pausado());
                    impacto = true;
                    break;
                }
            }

            if (impacto) {
                itBala.remove();
            }
        }
    }

    private void actualizarZombies() {
        for (Zombie z : zombies) {
            double prevX = z.x();
            double prevY = z.y();
            z.perseguirYAvanzar(jugador.x(), jugador.y());
            resolverColisionMuros(z, Zombie.RADIO, prevX, prevY);
            limitarEnPantalla(z, Zombie.RADIO);

            double distJugador = Math.hypot(z.x() - jugador.x(), z.y() - jugador.y());
            if (distJugador <= Zombie.RADIO + Jugador.RADIO) {
                if (jugador.recibirGolpe()) {
                    mostrarMensaje("¡Golpe recibido! Vidas restantes: " + jugador.vidas(), 110);
                }
            }
        }
    }

    private void actualizarObjetos() {
        Iterator<ObjetoEspecial> it = objetos.iterator();
        while (it.hasNext()) {
            ObjetoEspecial obj = it.next();
            obj.update();
            if (obj.expirado()) {
                it.remove();
                continue;
            }
            double dist = Math.hypot(obj.x() - jugador.x(), obj.y() - jugador.y());
            if (dist <= ObjetoEspecial.RADIO + Jugador.RADIO) {
                obj.aplicarA(jugador);
                if (obj.tipo() == ObjetoEspecial.Tipo.BOTIQUIN) {
                    mostrarMensaje("Botiquín recogido: vida restaurada", 120);
                } else if (obj.tipo() == ObjetoEspecial.Tipo.MUNICION_RAFAGA) {
                    mostrarMensaje("Cargador de ráfaga recogido: disparos rápidos", 120);
                }
                it.remove();
            }
        }
    }

    private void resolverColisionMuros(EntidadMovil entidad, double radio, double prevX, double prevY) {
        if (!colisionaConMuro(entidad.x(), entidad.y(), radio)) {
            return;
        }
        double actualX = entidad.x();
        entidad.fijarPosicion(prevX, entidad.y());
        if (colisionaConMuro(entidad.x(), entidad.y(), radio)) {
            entidad.fijarPosicion(actualX, prevY);
            if (colisionaConMuro(entidad.x(), entidad.y(), radio)) {
                entidad.fijarPosicion(prevX, prevY);
            }
        }
    }

    private boolean colisionaConMuro(double cx, double cy, double radio) {
        for (Muro muro : muros) {
            if (muro.colisionaConCirculo(cx, cy, radio)) {
                return true;
            }
        }
        return false;
    }

    private void limitarEnPantalla(EntidadMovil entidad, double radio) {
        double nx = Math.max(radio, Math.min(ANCHO - radio, entidad.x()));
        double ny = Math.max(radio, Math.min(ALTO - radio, entidad.y()));
        entidad.fijarPosicion(nx, ny);
    }

    private void registrarRecordFinal() {
        if (recordGuardado) {
            return;
        }
        recordGuardado = true;
        String etiqueta = "JUG-O" + estado.oleada();
        gestorRanking.registrar(new RegistroRecordZombie(etiqueta, estado.puntos(), estado.oleada()));
        try {
            gestorRanking.guardar(Path.of(ARCHIVO_RANKING));
        } catch (Exception ex) {
            mostrarMensaje("Aviso al guardar ranking: " + ex.getMessage(), 180);
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (fondo != null) {
            canvas.drawImage(fondo, 0.0, 0.0, ANCHO, ALTO);
        } else {
            canvas.clear(COLOR_FONDO);
        }

        for (Muro muro : muros) {
            muro.draw(canvas);
        }
        for (ObjetoEspecial obj : objetos) {
            obj.draw(canvas);
        }
        for (Bala bala : balas) {
            bala.draw(canvas);
        }
        for (Zombie z : zombies) {
            z.draw(canvas);
        }
        if (jugador != null) {
            jugador.draw(canvas);
        }

        dibujarHud(canvas);

        if (estado != null && estado.pausado() && !juegoTerminado) {
            canvas.setColor(COLOR_AVISO);
            canvas.drawText("PAUSA - Pulsa P para reanudar", ANCHO / 2.0 - 115.0, ALTO / 2.0 - 10.0, 18);
        }

        if (juegoTerminado) {
            dibujarGameOver(canvas);
        }
    }

    private void dibujarHud(GameCanvas canvas) {
        canvas.setColor(COLOR_TEXTO);
        String hud = "PUNTOS: " + estado.puntos()
                + " | VIDAS: " + jugador.vidas()
                + " | RAFAGA: " + jugador.municionRafaga()
                + " | OLEADA: " + estado.oleada()
                + " | ZOMBIES: " + zombies.size();
        canvas.drawText(hud, 16.0, 24.0, 14);

        if (!mensajeEstado.isEmpty()) {
            canvas.setColor(COLOR_AVISO);
            canvas.drawText(mensajeEstado, 16.0, ALTO - 18.0, 13);
        }
    }

    private void dibujarGameOver(GameCanvas canvas) {
        canvas.setColor(COLOR_AVISO);
        canvas.drawText("GAME OVER - Puntaje final: " + estado.puntos() + " (R para reiniciar)", 180.0, 170.0, 16);

        canvas.setColor(COLOR_TEXTO);
        canvas.drawText("TOP RANKING:", 180.0, 205.0, 14);

        List<RegistroRecordZombie> top = gestorRanking.top(5);
        int y = 230;
        int pos = 1;
        for (RegistroRecordZombie r : top) {
            canvas.drawText(pos + ". " + r.callsign() + " - " + r.puntos() + " pts (Oleada " + r.oleada() + ")", 180.0, y, 13);
            y += 22;
            pos++;
        }
    }

    public static void main(String[] args) {
        new JuegoZombies().run();
    }
}