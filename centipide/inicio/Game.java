package inicio;

import gamelab.core.GameObject;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Key;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class Game extends gamelab.core.Game {
    private final CargadorSprites sprites = new CargadorSprites();
    private final List<Bala> balas = new ArrayList<>();
    private final List<Hongo> hongos = new ArrayList<>();
    private final List<GameObject> enemigosConMovimiento = new ArrayList<>();
    private final List<EntidadMovil> enemigosEnPantalla = new ArrayList<>();
    private final List<CabezaGuzano> cabezas = new ArrayList<>();
    private final List<InsectoSaltarin> saltarines = new ArrayList<>();
    private final List<Guzano> nodosGusano = new ArrayList<>();

    private GameImage fondo;
    private GameImage spritePlayer;
    private GameImage spriteBala;
    private GameImage spriteCabeza;
    private GameImage spriteCuerpo;
    private GameImage spriteHongo;
    private GameImage spriteSaltarin;
    private Player jugador;
    private int puntos;
    private int siguienteVida = Configuraciones.Juego.PUNTOS_POR_VIDA;
    private int oleada = 1;
    private int framesDesdeUltimaOleada = 0;

    public Game() {
        super("Centipide", Configuraciones.Juego.ANCHO, Configuraciones.Juego.ALTO);
    }

    @Override
    public void start() {
        fondo = sprites.cargar("/sprites/escenario.png", "fondo de escenario");
        spritePlayer = sprites.cargar("/sprites/player.png", "jugador");
        spriteBala = sprites.cargar("/sprites/disparo.png", "bala");
        spriteCabeza = sprites.cargar("/sprites/cabeza.png", "cabeza de gusano");
        spriteCuerpo = sprites.cargar("/sprites/cuerpo.png", "cuerpo de gusano");
        spriteHongo = sprites.cargar("/sprites/hongo.png", "hongo");
        spriteSaltarin = sprites.cargar("/sprites/saltarin.png", "insecto saltarín");

        jugador = new Player(Configuraciones.Juego.ANCHO / 2.0,
                Configuraciones.Juego.ALTO - Configuraciones.Entidad.RADIO * 1.5,
                spritePlayer, saltarines, hongos);
        generarHongosIniciales();
        generarSaltarinIniciales();
        generarGusano();
    }

    private void generarHongosIniciales() {
        GeneradorEnemigos.generarHongos(hongos, jugador, spriteHongo);
    }

    private void generarSaltarinIniciales() {
        GeneradorEnemigos.generarSaltarines(Configuraciones.Juego.SALTARINES_INICIALES,
                hongos, saltarines, enemigosEnPantalla, enemigosConMovimiento, spriteSaltarin);
    }

    private void generarGusano() {
        CabezaGuzano cabeza = GeneradorEnemigos.generarGusano(
                oleada, hongos, nodosGusano, spriteCabeza, spriteCuerpo);
        registrarCadena(cabeza);
    }

    private void registrarCadena(CabezaGuzano cabeza) {
        cabezas.add(cabeza);
        enemigosConMovimiento.add(cabeza);
        for (Guzano nodo = cabeza; nodo != null; nodo = nodo.siguiente()) {
            if (!enemigosEnPantalla.contains(nodo)) enemigosEnPantalla.add(nodo);
        }
    }

    @Override
    public void update() {
        if (input().isKeyPressed(Key.ESCAPE)) {
            stop();
            return;
        }
        if (jugador.vidas() <= 0) return;

        double progreso = Math.min(1.0, puntos / 5000.0);
        double velocidadGusano = Configuraciones.Guzano.VELOCIDAD_MINIMA
                + (Configuraciones.Guzano.VELOCIDAD_MAXIMA
                - Configuraciones.Guzano.VELOCIDAD_MINIMA) * progreso;
        double velocidadJugador = Math.min(Configuraciones.Jugador.VELOCIDAD_MAXIMA,
                Configuraciones.Jugador.VELOCIDAD_MINIMA + (velocidadGusano
                        - Configuraciones.Guzano.VELOCIDAD_MINIMA) * 0.75);
        jugador.fijarInput(input());
        jugador.fijarVelocidad(velocidadJugador);
        jugador.update();

        if (input().isKeyDown(Key.SPACE)) {
            Bala bala = jugador.crearDisparo(spriteBala);
            if (bala != null) balas.add(bala);
        }

        for (GameObject enemigo : List.copyOf(enemigosConMovimiento)) {
            if (enemigo instanceof CabezaGuzano cabeza) {
                cabeza.fijarVelocidad(velocidadGusano);
                cabeza.update();
            } else if (enemigo instanceof InsectoSaltarin saltarin) {
                saltarin.update();
            }
        }

        if (BuscadorColisiones.hayJugadorImpactado(jugador.circulo(), enemigosEnPantalla)) {
            jugador.recibirImpacto();
        }
        actualizarBalasYColisiones();
        Iterator<CabezaGuzano> iteradorCabezas = cabezas.iterator();
        while (iteradorCabezas.hasNext()) {
            CabezaGuzano cabeza = iteradorCabezas.next();
            if (cabeza.congelada()) {
                enemigosConMovimiento.remove(cabeza);
                iteradorCabezas.remove();
                cabezas.remove(cabeza);
            }
        }
        framesDesdeUltimaOleada++;
        actualizarVidasPorPuntuacion();
        if (cabezas.isEmpty() || framesDesdeUltimaOleada >= Configuraciones.Juego.FRAMES_ENTRE_OLEADAS) {
            oleada++;
            framesDesdeUltimaOleada = 0;
            for(int i = 0; i < oleada; i++) {
                GeneradorEnemigos.generarSaltarines(1, hongos, saltarines, enemigosEnPantalla,
                        enemigosConMovimiento, spriteSaltarin);
                generarGusano();
            }
            generarHongosIniciales();
        }
    }

    private void actualizarVidasPorPuntuacion() {
        while (puntos >= siguienteVida) {
            jugador.ganarVida();
            siguienteVida += Configuraciones.Juego.PUNTOS_POR_VIDA;
        }
    }

    private void actualizarBalasYColisiones() {
        Iterator<Bala> iterador = balas.iterator();
        while (iterador.hasNext()) {
            Bala bala = iterador.next();
            bala.update();
            if (bala.fueraDePantalla()) {
                iterador.remove();
                continue;
            }

            InsectoSaltarin saltarinImpactado = BuscadorColisiones.buscarInsecto(
                    bala.circulo(), enemigosEnPantalla);
            if (saltarinImpactado != null) {
                saltarines.remove(saltarinImpactado);
                enemigosEnPantalla.remove(saltarinImpactado);
                enemigosConMovimiento.remove(saltarinImpactado);
                puntos += Configuraciones.InsectoSaltarin.PUNTOS;
                iterador.remove();
                continue;
            }

            Hongo hongoImpactado = BuscadorColisiones.buscarHongo(bala.circulo(), hongos);
            if (hongoImpactado != null) {
                hongos.remove(hongoImpactado);
                puntos += Configuraciones.Hongo.PUNTOS;
                iterador.remove();
                continue;
            }

            Guzano gusanoImpactado = BuscadorColisiones.buscarGuzano(
                    bala.circulo(), enemigosEnPantalla);
            if (gusanoImpactado != null) {
                cortarGusano(gusanoImpactado);
                puntos += Configuraciones.Guzano.PUNTOS_POR_SEGMENTO;
                colocarHongoSiHayEspacio(gusanoImpactado.x(), gusanoImpactado.y());
                iterador.remove();
            }
        }
    }

    private void cortarGusano(Guzano impacto) {
        if (impacto == null) return;
        CabezaGuzano lider = impacto.lider();
        if (lider == null) return;
        boolean eraCabeza = impacto == lider;
        int direccion = lider.direccionHorizontal();
        Guzano promovido = lider.dividirGuzano(impacto);

        if (eraCabeza) {
            enemigosConMovimiento.remove(lider);
            cabezas.remove(lider);
            enemigosEnPantalla.remove(lider);
            nodosGusano.remove(lider);
        }
        enemigosEnPantalla.remove(impacto);
        nodosGusano.remove(impacto);

        if (promovido != null) {
            double x = promovido.x();
            double y = promovido.y();
            Guzano resto = promovido.siguiente();
            enemigosEnPantalla.remove(promovido);
            nodosGusano.remove(promovido);
            CabezaGuzano nuevaCabeza = new CabezaGuzano(x, y, hongos, nodosGusano, spriteCabeza);
            nuevaCabeza.fijarDireccionHorizontal(direccion);
            nuevaCabeza.adoptarCadena(resto);
            enemigosEnPantalla.add(nuevaCabeza);
            cabezas.add(nuevaCabeza);
            enemigosConMovimiento.add(nuevaCabeza);
        }
    }

    private void colocarHongoSiHayEspacio(double x, double y) {
        if (BuscadorColisiones.buscarHongoEnCelda(x, y, hongos) != null) return;
        gamelab.geometry.Circle celda = new gamelab.geometry.Circle(
                x, y, Configuraciones.Entidad.RADIO);
        for (EntidadMovil enemigo : enemigosEnPantalla) {
            double distancia = Math.hypot(x - enemigo.x(), y - enemigo.y());
            if (distancia < celda.radius() + enemigo.radio() - 0.01) return;
        }
        hongos.add(new Hongo(x, y, spriteHongo));
    }

    @Override
    public void draw(GameCanvas canvas) {
        canvas.drawImage(fondo, 0, 0, Configuraciones.Juego.ANCHO, Configuraciones.Juego.ALTO);
        for (Hongo hongo : hongos) hongo.draw(canvas);
        for (EntidadMovil enemigo : enemigosEnPantalla) enemigo.draw(canvas);
        for (Bala bala : balas) bala.draw(canvas);
        if (jugador.vidas() > 0) jugador.draw(canvas);

        canvas.setColor(Color.WHITE);
        double xHud = Configuraciones.Juego.ANCHO - (jugador.vidas() * 22.0 + 130.0);
        for (int vida = 0; vida < jugador.vidas(); vida++) {
            canvas.drawImage(spritePlayer, xHud + vida * 22.0, 8.0, 18.0, 18.0);
        }
        canvas.drawText("PUNTOS: " + puntos, xHud + jugador.vidas() * 22.0, 23, 17);
        if (jugador.vidas() <= 0) {
            canvas.setColor(Color.YELLOW);
            canvas.drawText("FIN DEL JUEGO", 315, 290, 28);
            canvas.drawText("Pulsa Escape para salir", 315, 322, 16);
        }
    }

    public static void main(String[] args) {
        new Game().run();
    }
}