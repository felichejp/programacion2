package soulknight;

import gamelab.core.Game;
import gamelab.graphics.GameCanvas;
import gamelab.input.Input;
import gamelab.input.Key;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class SoulKnightGame extends Game {

    private final Path rutaGuardado;
    private final GestorPersistencia gestorPersistencia;
    private final RenderizadorHud renderizadorHud;
    private final FondoMazmorra fondo;

    private SpritesJuego sprites;
    private Caballero caballero;
    private MapaPiso mapaPiso;
    private EstadoJuego estado;
    private String mensajeEstado;
    private long contadorSemillas;

    public SoulKnightGame() {
        this(Paths.get("partida_guardada.txt"));
    }

    public SoulKnightGame(Path rutaGuardado) {
        super(
                "Soul Knight Dungeon - GameLab",
                ConstantesJuego.ANCHO_PANTALLA,
                ConstantesJuego.ALTO_PANTALLA);
        this.rutaGuardado = (rutaGuardado != null) ? rutaGuardado : Paths.get("partida_guardada.txt");
        this.gestorPersistencia = new GestorPersistencia();
        this.renderizadorHud = new RenderizadorHud();
        this.fondo = new FondoMazmorra();
        this.sprites = SpritesJuego.vacio();
        this.contadorSemillas = System.nanoTime();
        this.mapaPiso = GeneradorMazmorra.generarPiso(1, contadorSemillas);
        this.caballero = new Caballero(
                ConstantesJuego.ANCHO_PANTALLA / 2.0,
                ConstantesJuego.ALTO_PANTALLA / 2.0);
        this.estado = EstadoJuego.MENU_INICIO;
        actualizarMensajeMenuInicial();
    }

    public static void main(String[] args) {
        new SoulKnightGame().run();
    }

    @Override
    public void start() {
        SpritesJuego cargados = CargadorRecursos.cargarSprites();
        this.sprites = (cargados != null) ? cargados : SpritesJuego.vacio();
        if (this.estado == EstadoJuego.MENU_INICIO) {
            actualizarMensajeMenuInicial();
        }
    }

    @Override
    public void update() {
        procesarEntradaYActualizar(input());
    }

    public void iniciarNuevaPartida(long semilla) {
        this.mapaPiso = GeneradorMazmorra.generarPiso(1, semilla);
        this.caballero = new Caballero(
                ConstantesJuego.ANCHO_PANTALLA / 2.0,
                ConstantesJuego.ALTO_PANTALLA / 2.0);
        this.estado = EstadoJuego.JUGANDO;
        this.mensajeEstado = "Piso 1-1: Explora las salas conectadas.";
    }

    public void procesarEntradaYActualizar(Input entrada) {
        if (entrada == null) {
            return;
        }

        switch (estado) {
            case MENU_INICIO -> procesarMenuInicio(entrada);
            case JUGANDO -> procesarJugando(entrada);
            case PAUSADO -> procesarPausado(entrada);
            case GAME_OVER, VICTORIA -> procesarPantallaFin(entrada);
        }
    }

    private void procesarMenuInicio(Input in) {
        fondo.update();

        if (in.isKeyPressed(Key.X)) {
            cerrarJuegoSeguro();
            return;
        }
        if (in.isKeyPressed(Key.N) || in.isKeyPressed(Key.SPACE)) {
            iniciarNuevaPartida(siguienteSemilla());
            return;
        }
        if (in.isKeyPressed(Key.C)) {
            if (cargarPartidaGuardada()) {
                this.estado = EstadoJuego.JUGANDO;
            }
            return;
        }
        if (in.isKeyPressed(Key.ENTER)) {
            if (tienePartidaGuardada()) {
                if (cargarPartidaGuardada()) {
                    this.estado = EstadoJuego.JUGANDO;
                }
            } else {
                iniciarNuevaPartida(siguienteSemilla());
            }
        }
    }

    private void procesarJugando(Input in) {
        if (in.isKeyPressed(Key.P) || in.isKeyPressed(Key.ESCAPE)) {
            this.estado = EstadoJuego.PAUSADO;
            guardarPartidaActual();
            return;
        }

        if (!caballero.estaVivo()) {
            this.estado = EstadoJuego.GAME_OVER;
            this.mensajeEstado = "Has caido en la mazmorra. Pulsa N para reiniciar.";
            return;
        }

        fondo.update();
        caballero.actualizarTimers();

        SalaMazmorra sala = mapaPiso.salaActual();
        if (sala == null) {
            return;
        }

        int ejeX = 0;
        int ejeY = 0;
        if (in.isKeyDown(Key.A) || in.isKeyDown(Key.LEFT)) {
            ejeX--;
        }
        if (in.isKeyDown(Key.D) || in.isKeyDown(Key.RIGHT)) {
            ejeX++;
        }
        if (in.isKeyDown(Key.W) || in.isKeyDown(Key.UP)) {
            ejeY--;
        }
        if (in.isKeyDown(Key.S) || in.isKeyDown(Key.DOWN)) {
            ejeY++;
        }
        caballero.mover(ejeX, ejeY, sala.murosPerimetralesYObstaculos());

        if (in.isKeyPressed(Key.Q)) {
            caballero.alternarArma();
            this.mensajeEstado = "Arma equipada: " + caballero.armaActiva().nombreVisible();
        }

        if (in.isKeyPressed(Key.E) || in.isKeyPressed(Key.SHIFT)) {
            if (caballero.activarDobleArma()) {
                this.mensajeEstado = "Habilidad Doble Arma activada!";
            }
        }

        if (!sala.enemigos().isEmpty()) {
            double[] vectorAuto = SistemaAutoAim.calcularVectorDisparo(
                    caballero, sala.enemigos(), sala.obstaculosInteriores());
            caballero.fijarApuntado(vectorAuto[0], vectorAuto[1]);
        }

        if (in.isKeyDown(Key.SPACE) || in.isKeyPressed(Key.SPACE)) {
            double[] vectorDisparo = SistemaAutoAim.calcularVectorDisparo(
                    caballero, sala.enemigos(), sala.obstaculosInteriores());
            sala.proyectiles().addAll(
                    caballero.intentarDisparar(vectorDisparo[0], vectorDisparo[1], sprites));
        }

        if (in.isKeyPressed(Key.F) || in.isKeyPressed(Key.ENTER)) {
            boolean activarTransicionPiso = sala.intentarInteractuar(caballero);
            if (activarTransicionPiso) {
                avanzarSiguientePisoOVictoria();
                return;
            }
        }

        sala.actualizarCombateYSala(caballero, sprites);

        if (!caballero.estaVivo()) {
            this.estado = EstadoJuego.GAME_OVER;
            this.mensajeEstado = "Has caido en la mazmorra. Pulsa N para reiniciar.";
            return;
        }

        mapaPiso.actualizarTransicionPuertas(caballero);
    }

    private void procesarPausado(Input in) {
        if (in.isKeyPressed(Key.P) || in.isKeyPressed(Key.ESCAPE)) {
            this.estado = EstadoJuego.JUGANDO;
            this.mensajeEstado = "Partida reanudada.";
            return;
        }
        if (in.isKeyPressed(Key.G)) {
            guardarPartidaActual();
            return;
        }
        if (in.isKeyPressed(Key.C)) {
            if (cargarPartidaGuardada()) {
                this.estado = EstadoJuego.JUGANDO;
            }
            return;
        }
        if (in.isKeyPressed(Key.N)) {
            iniciarNuevaPartida(siguienteSemilla());
            return;
        }
        if (in.isKeyPressed(Key.X)) {
            cerrarJuegoSeguro();
        }
    }

    private void procesarPantallaFin(Input in) {
        fondo.update();

        if (in.isKeyPressed(Key.N) || in.isKeyPressed(Key.ENTER)) {
            iniciarNuevaPartida(siguienteSemilla());
            return;
        }
        if (in.isKeyPressed(Key.C)) {
            if (cargarPartidaGuardada()) {
                this.estado = EstadoJuego.JUGANDO;
            }
            return;
        }
        if (in.isKeyPressed(Key.X)) {
            cerrarJuegoSeguro();
        }
    }

    private void avanzarSiguientePisoOVictoria() {
        if (mapaPiso.numeroPiso() >= ConstantesJuego.PISOS_TOTALES) {
            this.estado = EstadoJuego.VICTORIA;
            this.mensajeEstado = "VICTORIA! Has derrotado al Guardian Runico.";
            return;
        }

        int siguientePiso = mapaPiso.numeroPiso() + 1;
        this.mapaPiso = GeneradorMazmorra.generarPiso(siguientePiso, mapaPiso.semilla());
        caballero.restaurarEstado(
                ConstantesJuego.ANCHO_PANTALLA / 2.0,
                ConstantesJuego.ALTO_PANTALLA / 2.0,
                caballero.dirMiradaX(),
                caballero.dirMiradaY(),
                caballero.hp(),
                caballero.escudo(),
                caballero.framesSinDano(),
                caballero.energia(),
                caballero.oro(),
                caballero.armaPrimaria(),
                caballero.armaSecundaria(),
                caballero.indiceArmaActiva(),
                caballero.framesDobleArma(),
                caballero.enfriamientoHabilidad(),
                caballero.enemigosDerrotados());
        this.mensajeEstado = "Descendiste al Piso 1-" + siguientePiso + "!";
    }

    public EstadoPartidaSnapshot capturarSnapshot() {
        EstadoPartidaSnapshot.DatosJugador datosJugador = new EstadoPartidaSnapshot.DatosJugador(
                caballero.x(),
                caballero.y(),
                caballero.dirMiradaX(),
                caballero.dirMiradaY(),
                caballero.hp(),
                caballero.escudo(),
                caballero.framesSinDano(),
                caballero.energia(),
                caballero.oro(),
                caballero.armaPrimaria(),
                caballero.armaSecundaria(),
                caballero.indiceArmaActiva(),
                caballero.framesDobleArma(),
                caballero.enfriamientoHabilidad(),
                caballero.enemigosDerrotados());

        List<EstadoPartidaSnapshot.DatosSala> datosSalas = new ArrayList<>();
        for (SalaMazmorra s : mapaPiso.todasLasSalas()) {
            Cofre cofre = s.cofre();
            boolean cofreAbierto = (cofre != null) && cofre.abierto();
            TipoArma armaCofre = (cofre != null) ? cofre.armaContenido() : null;
            datosSalas.add(new EstadoPartidaSnapshot.DatosSala(
                    s.col(),
                    s.fila(),
                    s.tipo(),
                    s.visitada(),
                    s.limpia(),
                    cofreAbierto,
                    armaCofre,
                    s.puertasConectadas()));
        }

        List<EstadoPartidaSnapshot.DatosEnemigo> datosEnemigos = new ArrayList<>();
        List<EstadoPartidaSnapshot.DatosSierra> datosSierras = new ArrayList<>();
        List<EstadoPartidaSnapshot.DatosBotin> datosBotines = new ArrayList<>();

        SalaMazmorra actual = mapaPiso.salaActual();
        if (actual != null) {
            for (Enemigo e : actual.enemigos()) {
                if (e != null && e.estaVivo()) {
                    datosEnemigos.add(new EstadoPartidaSnapshot.DatosEnemigo(
                            e.tipo(), e.x(), e.y(), e.hp()));
                }
            }
            for (SierraMovil s : actual.sierras()) {
                datosSierras.add(new EstadoPartidaSnapshot.DatosSierra(
                        s.x1(), s.y1(), s.x2(), s.y2(),
                        s.x(), s.y(), s.haciaExtremo2(), s.rapidez()));
            }
            for (OrbeBotin o : actual.orbes()) {
                if (o != null && !o.recolectado()) {
                    datosBotines.add(new EstadoPartidaSnapshot.DatosBotin(
                            o.tipo(), o.x(), o.y()));
                }
            }
        }

        return new EstadoPartidaSnapshot(
                datosJugador,
                mapaPiso.numeroPiso(),
                mapaPiso.semilla(),
                mapaPiso.colActual(),
                mapaPiso.filaActual(),
                datosSalas,
                datosEnemigos,
                datosSierras,
                datosBotines);
    }

    public void aplicarSnapshot(EstadoPartidaSnapshot snap) {
        Objects.requireNonNull(snap, "El snapshot a aplicar no puede ser nulo.");

        MapaPiso reconstruido = GeneradorMazmorra.generarPiso(snap.numeroPiso(), snap.semilla());

        for (EstadoPartidaSnapshot.DatosSala ds : snap.salas()) {
            SalaMazmorra sala = reconstruido.obtenerSala(ds.col(), ds.fila());
            if (sala == null) {
                continue;
            }
            sala.marcarVisitada(ds.visitada());
            sala.marcarLimpia(ds.limpia());
            if (ds.armaCofre() != null) {
                sala.fijarCofre(new Cofre(
                        ConstantesJuego.ANCHO_PANTALLA / 2.0,
                        ConstantesJuego.ALTO_PANTALLA / 2.0,
                        ds.armaCofre(),
                        ds.cofreAbierto()));
            } else if (sala.cofre() != null && ds.cofreAbierto()) {
                sala.cofre().abrir();
            }
        }

        reconstruido.fijarSalaActual(snap.colActual(), snap.filaActual());
        SalaMazmorra salaActiva = reconstruido.salaActual();
        if (salaActiva != null) {
            salaActiva.proyectiles().clear();

            salaActiva.enemigos().clear();
            for (EstadoPartidaSnapshot.DatosEnemigo de : snap.enemigosSalaActual()) {
                if (de.hpActual() > 0) {
                    salaActiva.enemigos().add(new Enemigo(
                            de.tipo(), de.x(), de.y(), de.hpActual()));
                }
            }

            salaActiva.sierras().clear();
            for (EstadoPartidaSnapshot.DatosSierra ds : snap.sierrasSalaActual()) {
                salaActiva.sierras().add(new SierraMovil(
                        ds.x1(), ds.y1(), ds.x2(), ds.y2(),
                        ds.xActual(), ds.yActual(), ds.haciaExtremo2(), ds.rapidez()));
            }

            salaActiva.orbes().clear();
            for (EstadoPartidaSnapshot.DatosBotin db : snap.botinesSalaActual()) {
                salaActiva.orbes().add(new OrbeBotin(db.tipo(), db.x(), db.y()));
            }

            salaActiva.entrarSala();
        }

        EstadoPartidaSnapshot.DatosJugador j = snap.jugador();
        caballero.restaurarEstado(
                j.x(),
                j.y(),
                j.dirX(),
                j.dirY(),
                j.hp(),
                j.escudo(),
                j.framesSinDano(),
                j.energia(),
                j.oro(),
                j.armaPrimaria(),
                j.armaSecundaria(),
                j.indiceArmaActiva(),
                j.framesDobleArma(),
                j.enfriamientoHabilidad(),
                j.enemigosDerrotados());

        this.mapaPiso = reconstruido;
    }

    public boolean guardarPartidaActual() {
        try {
            gestorPersistencia.guardar(rutaGuardado, capturarSnapshot());
            this.mensajeEstado = "PARTIDA GUARDADA EN DISCO (UTF-8)";
            return true;
        } catch (PersistenciaPartidaException e) {
            this.mensajeEstado = "Error al guardar partida: " + e.getMessage();
            return false;
        }
    }

    public boolean cargarPartidaGuardada() {
        try {
            Optional<EstadoPartidaSnapshot> cargado = gestorPersistencia.cargar(rutaGuardado);
            if (cargado.isEmpty()) {
                this.mensajeEstado = "No se encontro partida guardada en disco.";
                return false;
            }
            aplicarSnapshot(cargado.get());
            this.mensajeEstado = "Partida restaurada (Piso 1-" + mapaPiso.numeroPiso() + ").";
            return true;
        } catch (PersistenciaPartidaException e) {
            this.mensajeEstado = "Archivo de partida invalido: " + e.getMessage();
            return false;
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (canvas == null) {
            return;
        }

        int pisoDibujo = (mapaPiso != null) ? mapaPiso.numeroPiso() : 1;
        fondo.draw(canvas, pisoDibujo);

        if (estado == EstadoJuego.MENU_INICIO) {
            renderizadorHud.drawMenuInicio(
                    canvas, sprites, tienePartidaGuardada(), mensajeEstado);
            return;
        }

        SalaMazmorra sala = (mapaPiso != null) ? mapaPiso.salaActual() : null;
        if (sala != null) {
            sala.drawContenido(canvas, sprites, caballero);
        }
        caballero.draw(canvas, sprites);
        renderizadorHud.drawHudJuego(canvas, caballero, mapaPiso, sprites, mensajeEstado);

        if (estado == EstadoJuego.PAUSADO) {
            renderizadorHud.drawSuperposicionPausa(canvas, mapaPiso, caballero, mensajeEstado);
        } else if (estado == EstadoJuego.GAME_OVER || estado == EstadoJuego.VICTORIA) {
            renderizadorHud.drawPantallaFin(
                    canvas, estado, mapaPiso, caballero, tienePartidaGuardada(), mensajeEstado);
        }
    }

    public EstadoJuego estado() {
        return estado;
    }

    public Caballero caballero() {
        return caballero;
    }

    public MapaPiso mapaPiso() {
        return mapaPiso;
    }

    public FondoMazmorra fondo() {
        return fondo;
    }

    public String mensajeEstado() {
        return mensajeEstado;
    }

    public boolean tienePartidaGuardada() {
        return rutaGuardado != null
                && Files.exists(rutaGuardado)
                && !Files.isDirectory(rutaGuardado);
    }

    private void actualizarMensajeMenuInicial() {
        if (tienePartidaGuardada()) {
            this.mensajeEstado = "Partida guardada detectada. Pulsa ENTER para continuar.";
        } else {
            this.mensajeEstado = "Listo para jugar. Pulsa ENTER o N para nueva partida.";
        }
    }

    private long siguienteSemilla() {
        contadorSemillas = contadorSemillas * 6364136223846793005L + 1442695040888963407L;
        return contadorSemillas ^ System.nanoTime();
    }

    private void cerrarJuegoSeguro() {
        try {
            stop();
        } catch (RuntimeException ignored) {
        }
    }
}
