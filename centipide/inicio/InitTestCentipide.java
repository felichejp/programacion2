package inicio;

import gamelab.geometry.Circle;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Input;
import gamelab.input.Key;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Verificaciones autocontenidas del modelo del juego Centipide. */
public final class InitTestCentipide {
    private static final GameImage IMAGEN = new ImagenPrueba();
    private static int aprobadas;
    private static int ejecutadas;

    private InitTestCentipide() { }

    public static void main(String[] args) {
        probar("EntidadMovil: posición, radio e hitbox", InitTestCentipide::entidadMovil);
        probar("Player: constructor y vidas iniciales", InitTestCentipide::playerConstructor);
        probar("Player: velocidad y movimiento", InitTestCentipide::playerMovimiento);
        probar("Player: update toma Input y reduce temporizadores", InitTestCentipide::playerUpdate);
        probar("Player: crear disparo y cadencia", InitTestCentipide::playerDisparo);
        probar("Player: recibir impacto e invulnerabilidad", InitTestCentipide::playerImpacto);
        probar("Player: límite de vidas", InitTestCentipide::playerGanarVida);
        probar("Player: draw", InitTestCentipide::playerDraw);
        probar("Bala: movimiento vertical y borde", InitTestCentipide::balaMovimiento);
        probar("Bala: draw", InitTestCentipide::balaDraw);
        probar("Hongo: update y draw", InitTestCentipide::hongo);
        probar("CabezaGuzano: constructor y dirección inicial", InitTestCentipide::cabezaConstructor);
        probar("CabezaGuzano: fijar velocidad y dirección", InitTestCentipide::cabezaDirecciones);
        probar("CabezaGuzano: centro de celda", InitTestCentipide::cabezaCentroCelda);
        probar("CabezaGuzano: giro, descenso y hongos", InitTestCentipide::cabezaEsquivaObstaculos);
        probar("CabezaGuzano: crear fila enlazada", InitTestCentipide::cabezaCrearFila);
        probar("CabezaGuzano: movimiento por update", InitTestCentipide::cabezaUpdate);
        probar("CabezaGuzano: dividir cadena", InitTestCentipide::cabezaDividir);
        probar("Guzano: enlaces y líder", InitTestCentipide::guzanoEnlaces);
        probar("CuerpoGuzano: update", InitTestCentipide::cuerpoUpdate);
        probar("InsectoSaltarin: elegir y recorrer salto", InitTestCentipide::saltarinSalto);
        probar("InsectoSaltarin: intangibilidad en trayecto", InitTestCentipide::saltarinIntangible);
        probar("BuscadorColisiones: hongos y celda", InitTestCentipide::buscadorHongos);
        probar("BuscadorColisiones: gusanos", InitTestCentipide::buscadorGusanos);
        probar("GeneradorEnemigos: hongos", InitTestCentipide::generadorHongos);
        probar("GeneradorEnemigos: saltarines", InitTestCentipide::generadorSaltarines);
        probar("GeneradorEnemigos: gusano", InitTestCentipide::generadorGusano);
        probar("Player: límites de pantalla", InitTestCentipide::playerLimitesPantalla);
        probar("CabezaGuzano: dividir cabeza y segundo segmento", InitTestCentipide::cabezaDividirExtremos);
        probar("CabezaGuzano: congelada en fila inferior sin salida", InitTestCentipide::cabezaCongeladaFondo);
        probar("CargadorSprites: rechaza rutas inválidas", InitTestCentipide::cargadorSpritesValidacion);
        probar("BuscadorColisiones: impacto de enemigos al jugador", InitTestCentipide::buscadorJugadorImpactado);

        System.out.println("=== INIT-TEST Centipide: " + aprobadas + "/" + ejecutadas + " aprobadas ===");
        if (aprobadas != ejecutadas) throw new AssertionError("Hay verificaciones fallidas.");
    }

    private static void probar(String nombre, Runnable prueba) {
        ejecutadas++;
        try {
            prueba.run();
            aprobadas++;
            System.out.println("[VERDE] " + nombre);
        } catch (Throwable error) {
            System.out.println("[ROJO] " + nombre + " -> " + error.getMessage());
        }
    }

    private static void entidadMovil() {
        Player entidad = new Player(50, 70, IMAGEN);
        comprobar(entidad.x() == 50 && entidad.y() == 70, "Posición inicial incorrecta");
        entidad.fijarPosicion(100, 110);
        comprobar(entidad.x() == 100 && entidad.y() == 110, "fijarPosicion no actualizó coordenadas");
        comprobar(entidad.radio() == Configuraciones.Entidad.RADIO, "Radio incorrecto");
        comprobar(entidad.circulo().centerX() == 100 && entidad.circulo().centerY() == 110,
                "Hitbox no sigue la posición");
    }

    private static void playerConstructor() {
        Player player = jugador(new ArrayList<>(), new ArrayList<>());
        comprobar(player.vidas() == Configuraciones.Jugador.VIDAS_INICIALES, "Vidas iniciales incorrectas");
        comprobar(player.invulnerabilidad() == 0, "No debe iniciar invulnerable");
    }

    private static void playerMovimiento() {
        Player player = jugador(new ArrayList<>(), new ArrayList<>());
        player.fijarVelocidad(4);
        player.actualizarMovimiento(true, false, false, false);
        comprobar(player.x() == 404, "No aplicó la velocidad horizontal configurada");
        player.actualizarMovimiento(true, false, true, false);
        comprobar(Math.abs(player.x() - 406.8284271247462) < 0.001
                && Math.abs(player.y() - 581.1715728752538) < 0.001,
                "El movimiento diagonal no fue normalizado");
    }

    private static void playerUpdate() {
        Player player = jugador(new ArrayList<>(), new ArrayList<>());
        player.fijarVelocidad(3);
        player.fijarInput(new Input(Set.of(Key.RIGHT), Set.of()));
        player.update();
        comprobar(player.x() == 403, "update no aplicó la entrada");
        player.recibirImpacto();
        for (int i = 0; i < 10; i++) player.update();
        comprobar(player.invulnerabilidad() == Configuraciones.Jugador.INVULNERABILIDAD_FRAMES - 10,
                "El contador de invulnerabilidad no avanza por update");
    }

    private static void playerDisparo() {
        Player player = jugador(new ArrayList<>(), new ArrayList<>());
        Bala bala = player.crearDisparo(IMAGEN);
        comprobar(bala != null && bala.y() < player.y(), "El disparo debe nacer arriba del jugador");
        comprobar(player.crearDisparo(IMAGEN) == null, "La cadencia debe impedir disparos consecutivos");
    }

    private static void playerImpacto() {
        Player player = jugador(new ArrayList<>(), new ArrayList<>());
        comprobar(player.recibirImpacto(), "Debe aceptar el primer impacto");
        comprobar(player.vidas() == 2, "Debe restar una vida");
        comprobar(!player.recibirImpacto(), "Debe ignorar impacto durante invulnerabilidad");
    }

    private static void playerGanarVida() {
        Player player = jugador(new ArrayList<>(), new ArrayList<>());
        player.ganarVida();
        comprobar(player.vidas() == 4, "No sumó una vida");
        player.ganarVida();
        player.ganarVida();
        comprobar(player.vidas() == Configuraciones.Jugador.VIDAS_MAXIMAS, "Superó el máximo de vidas");
    }

    private static void playerDraw() {
        jugador(new ArrayList<>(), new ArrayList<>()).draw(canvasPrueba());
    }

    private static void balaMovimiento() {
        Bala bala = new Bala(20, 10, IMAGEN);
        bala.update();
        comprobar(bala.y() == 10 - Configuraciones.Bala.VELOCIDAD, "La bala no avanzó hacia arriba");
        Bala fuera = new Bala(10, -5, IMAGEN);
        comprobar(fuera.fueraDePantalla(), "No detectó bala fuera del borde");
    }

    private static void balaDraw() {
        new Bala(10, 10, IMAGEN).draw(canvasPrueba());
    }

    private static void hongo() {
        Hongo hongo = new Hongo(20, 30, IMAGEN);
        hongo.update();
        comprobar(hongo.x() == 20 && hongo.y() == 30, "El hongo debe permanecer quieto");
        hongo.draw(canvasPrueba());
    }

    private static void cabezaConstructor() {
        CabezaGuzano cabeza = cabezaNueva(new ArrayList<>(), new ArrayList<>(), 48, 48);
        comprobar(cabeza.anterior() == null && cabeza.siguiente() == null, "Enlaces iniciales incorrectos");
        comprobar(cabeza.direccionVertical() == 0, "Debe iniciar en movimiento horizontal");
        comprobar(cabeza.direccionHorizontal() == -1 || cabeza.direccionHorizontal() == 1,
                "Dirección fuera de los valores permitidos");
        int direccion = CabezaGuzano.direccionInicialAleatoria();
        comprobar(direccion == -1 || direccion == 1,
                "Dirección aleatoria inválida");
    }

    private static void cabezaDirecciones() {
        CabezaGuzano cabeza = cabezaNueva(new ArrayList<>(), new ArrayList<>(), 48, 48);
        cabeza.fijarVelocidad(5);
        comprobar(cabeza.direccionHorizontal() == -1, "Setter de velocidad alteró dirección");
        cabeza.fijarDireccionHorizontal(1);
        comprobar(cabeza.direccionHorizontal() == 1, "No asignó dirección derecha");
        cabeza.fijarDireccionHorizontal();
        comprobar(cabeza.direccionHorizontal() == -1, "No invirtió dirección horizontal");
        cabeza.fijarDireccionVertical();
        comprobar(cabeza.direccionVertical() == 1, "No activó movimiento descendente");
    }

    private static void cabezaCentroCelda() {
        CabezaGuzano cabeza = cabezaNueva(new ArrayList<>(), new ArrayList<>(), 48, 80);
        comprobar(cabeza.centroCelda(), "Coordenadas centradas deben ser celda válida");
        cabeza.fijarPosicion(50, 80);
        comprobar(!cabeza.centroCelda(), "Coordenada desplazada debe quedar fuera del centro");
    }

        private static void cabezaEsquivaObstaculos() {
        List<Hongo> hongos = new ArrayList<>();
        hongos.add(new Hongo(16, 48, IMAGEN));
        CabezaGuzano cabeza = cabezaNueva(hongos, new ArrayList<>(), 48, 48);
        cabeza.fijarVelocidad(2);
        cabeza.update();
        comprobar(cabeza.direccionHorizontal() == 1 && cabeza.x() > 48,
            "No invirtió dirección al encontrar una seta");
        comprobar(hongos.size() == 1, "No debe quitar una seta que solo bloqueó el avance horizontal");

        List<Hongo> ambosLados = new ArrayList<>(List.of(
            new Hongo(16, 48, IMAGEN), new Hongo(80, 48, IMAGEN)));
        CabezaGuzano descendiendo = cabezaNueva(ambosLados, new ArrayList<>(), 48, 48);
        descendiendo.fijarVelocidad(2);
        descendiendo.update();
        comprobar(descendiendo.direccionVertical() == 1 && descendiendo.y() > 48,
            "No descendió al encontrar ambos sentidos horizontales bloqueados");
        for (int i = 0; i < 15; i++) descendiendo.update();
        descendiendo.update();
        comprobar(descendiendo.direccionVertical() == 0 && descendiendo.direccionHorizontal() == 1,
            "Después de bajar no continuó en el sentido contrario");
        }

    private static void cabezaCrearFila() {
        List<Guzano> nodos = new ArrayList<>();
        CabezaGuzano cabeza = cabezaNueva(new ArrayList<>(), nodos, 48, 48);
        cabeza.crearFila(3, IMAGEN);
        comprobar(nodos.size() == 4, "Debe incluir la cabeza y tres cuerpos en la lista compartida");
        comprobar(cabeza.siguiente().anterior() == cabeza, "El primer cuerpo no enlaza a su cabeza");
        comprobar(cabeza.siguiente().siguiente().y() == 48 - 2 * Configuraciones.Entidad.DIAMETRO,
                "Los cuerpos deben formarse en línea detrás de la cabeza");
        comprobar(cabeza.siguiente().lider() == cabeza, "El cuerpo no identifica a su cabeza");
    }

    private static void cabezaUpdate() {
        CabezaGuzano cabeza = cabezaNueva(new ArrayList<>(), new ArrayList<>(), 48, 48);
        cabeza.fijarVelocidad(4);
        cabeza.fijarDireccionHorizontal(1);
        cabeza.update();
        comprobar(cabeza.x() == 52, "La cabeza no avanzó según su velocidad");
    }

    private static void cabezaDividir() {
        List<Guzano> nodos = new ArrayList<>();
        CabezaGuzano cabeza = cabezaNueva(new ArrayList<>(), nodos, 48, 48);
        cabeza.crearFila(3, IMAGEN);
        Guzano primero = cabeza.siguiente();
        Guzano impactado = primero.siguiente();
        Guzano tercero = impactado.siguiente();
        Guzano promovido = cabeza.dividirGuzano(impactado);
        comprobar(primero.siguiente() == tercero && tercero.anterior() == primero,
            "No reconectó la nueva cadena desde el segmento previo al impacto");
        comprobar(promovido == primero && cabeza.siguiente() == null,
            "El segmento anterior al impacto no quedó separado para ser cabeza");
        comprobar(!nodos.contains(impactado), "El segmento eliminado continúa en la lista de colisión");
    }

    private static void guzanoEnlaces() {
        List<Guzano> nodos = new ArrayList<>();
        CabezaGuzano cabeza = cabezaNueva(new ArrayList<>(), nodos, 48, 48);
        cabeza.crearFila(1, IMAGEN);
        Guzano cuerpo = cabeza.siguiente();
        comprobar(cuerpo.anterior() == cabeza, "El enlace anterior del cuerpo debe apuntar a la cabeza");
        comprobar(cuerpo.lider() == cabeza, "lider() no encontró la cabeza desde el cuerpo");
    }

    private static void cuerpoUpdate() {
        CuerpoGuzano cuerpo = new CuerpoGuzano(10, 10, cabezaNueva(new ArrayList<>(), new ArrayList<>(), 10, 10), IMAGEN);
        cuerpo.update();
        comprobar(cuerpo.x() == 10 && cuerpo.y() == 10, "El update del segmento no debe moverlo por separado");
    }

    private static void saltarinSalto() {
        List<Hongo> hongos = dosHongosCercanos();
        InsectoSaltarin saltarin = new InsectoSaltarin(hongos.get(0), IMAGEN, hongos);
        for (int i = 0; i < Configuraciones.InsectoSaltarin.INTERVALO_SALTO_FRAMES; i++) saltarin.update();
        comprobar(saltarin.estaSaltando(), "No seleccionó destino al terminar la espera");
        double xAntes = saltarin.x();
        saltarin.update();
        comprobar(saltarin.x() != xAntes || saltarin.y() != hongos.get(1).y(),
                "No continuó el trayecto en update");
        for (int i = 0; i < 100; i++) saltarin.update();
        comprobar(!saltarin.estaSaltando() && saltarin.hongoActual() == hongos.get(1),
                "No aterrizó sobre el hongo objetivo");
    }

    private static void saltarinIntangible() {
        List<Hongo> hongos = dosHongosCercanos();
        InsectoSaltarin saltarin = new InsectoSaltarin(hongos.get(0), IMAGEN, hongos);
        for (int i = 0; i < Configuraciones.InsectoSaltarin.INTERVALO_SALTO_FRAMES; i++) saltarin.update();
        comprobar(saltarin.estaSaltando(), "El insecto debe estar en trayecto para esta prueba");
        Circle hitboxActual = saltarin.circulo();
        comprobar(!BuscadorColisiones.hayInsectoTocando(hitboxActual, List.of(saltarin)),
                "El jugador debería atravesar al saltarín mientras está saltando");
        comprobar(BuscadorColisiones.buscarInsecto(hitboxActual, List.of(saltarin)) == null,
                "La bala no debe impactar al saltarín durante el salto");
        Player player = jugador(new ArrayList<>(List.of(saltarin)), hongos);
        player.fijarPosicion(saltarin.x(), saltarin.y());
        player.fijarVelocidad(0);
        player.actualizarMovimiento(false, false, false, false);
        comprobar(player.vidas() == Configuraciones.Jugador.VIDAS_INICIALES,
            "El contacto con saltarín durante el salto no debe quitar vida");
    }

    private static void buscadorHongos() {
        Hongo hongo = new Hongo(32, 32, IMAGEN);
        comprobar(BuscadorColisiones.hayHongo(new Circle(32, 32, 1), List.of(hongo)),
                "No encontró hongo superpuesto");
        comprobar(BuscadorColisiones.buscarHongoEnCelda(32, 32, List.of(hongo)) == hongo,
                "No encontró hongo por celda");
        comprobar(BuscadorColisiones.buscarHongoEnCelda(64, 32, List.of(hongo)) == null,
                "Encontró hongo en una celda vacía");
    }

    private static void buscadorGusanos() {
        CabezaGuzano cabeza = cabezaNueva(new ArrayList<>(), new ArrayList<>(), 64, 64);
        comprobar(BuscadorColisiones.hayGuzanoEnCelda(64, 64, List.of(cabeza), null),
                "No detectó ocupación de celda por gusano");
        comprobar(!BuscadorColisiones.hayGuzanoEnCelda(64, 64, List.of(cabeza), cabeza),
                "No respetó el nodo excluido");
    }

    private static void generadorHongos() {
        List<Hongo> hongos = new ArrayList<>();
        Player player = jugador(new ArrayList<>(), hongos);
        GeneradorEnemigos.generarHongos(hongos, player, IMAGEN);
        comprobar(hongos.size() == Configuraciones.Juego.HONGOS_INICIALES,
                "No generó la cantidad solicitada de hongos");
    }

    private static void generadorSaltarines() {
        List<Hongo> hongos = dosHongosCercanos();
        List<InsectoSaltarin> saltarines = new ArrayList<>();
        List<EntidadMovil> enemigos = new ArrayList<>();
        List<gamelab.core.GameObject> actualizaciones = new ArrayList<>();
        GeneradorEnemigos.generarSaltarines(2, hongos, saltarines, enemigos, actualizaciones, IMAGEN);
        comprobar(saltarines.size() == 2 && enemigos.size() == 2 && actualizaciones.size() == 2,
                "No registró correctamente a los saltarines");
    }

    private static void generadorGusano() {
        List<Hongo> hongos = new ArrayList<>();
        List<Guzano> nodos = new ArrayList<>();
        CabezaGuzano cabeza = GeneradorEnemigos.generarGusano(1, hongos, nodos, IMAGEN, IMAGEN);
        comprobar(cabeza != null && cabeza.lider() == cabeza, "No generó cabeza válida");
        comprobar(nodos.size() == Configuraciones.Juego.SEGMENTOS_INICIALES,
                "La cantidad total de segmentos no coincide");
    }

    private static Player jugador(List<InsectoSaltarin> insectos, List<Hongo> hongos) {
        return new Player(400, 600 - Configuraciones.Entidad.RADIO, IMAGEN, insectos, hongos);
    }

    private static CabezaGuzano cabezaNueva(List<Hongo> hongos, List<Guzano> nodos, double x, double y) {
        return new CabezaGuzano(x, y, hongos, nodos, IMAGEN);
    }

    private static List<Hongo> dosHongosCercanos() {
        return new ArrayList<>(List.of(
                new Hongo(100, 100, IMAGEN),
                new Hongo(100 + Configuraciones.Entidad.DIAMETRO, 100, IMAGEN)));
    }

    private static GameCanvas canvasPrueba() {
        return (GameCanvas) Proxy.newProxyInstance(GameCanvas.class.getClassLoader(),
                new Class<?>[]{GameCanvas.class}, (proxy, method, args) -> {
                    Class<?> tipo = method.getReturnType();
                    if (tipo == int.class) return 0;
                    if (tipo == double.class) return 0.0;
                    if (tipo == boolean.class) return false;
                    return null;
                });
    }

    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }

    private static void playerLimitesPantalla() {
        Player player = jugador(new ArrayList<>(), new ArrayList<>());
        player.fijarVelocidad(5000);
        player.actualizarMovimiento(false, true, true, false);
        comprobar(player.x() == Configuraciones.Entidad.RADIO
                && player.y() == Configuraciones.Entidad.RADIO,
                "El jugador salió del borde superior izquierdo");
        player.actualizarMovimiento(true, false, false, true);
        comprobar(player.x() == Configuraciones.Juego.ANCHO - Configuraciones.Entidad.RADIO
                && player.y() == Configuraciones.Juego.ALTO - Configuraciones.Entidad.RADIO,
                "El jugador salió del borde inferior derecho");
    }

    private static void cabezaDividirExtremos() {
        List<Guzano> nodos = new ArrayList<>();
        CabezaGuzano cabeza = cabezaNueva(new ArrayList<>(), nodos, 48, 48);
        cabeza.crearFila(2, IMAGEN); // cabeza -> c1 -> c2
        Guzano c1 = cabeza.siguiente();
        Guzano c2 = c1.siguiente();

        Guzano promovido1 = cabeza.dividirGuzano(c1);
        comprobar(promovido1 == null && cabeza.siguiente() == c2 && c2.anterior() == cabeza,
                "Al eliminar el segundo segmento, la cabeza debe enlazar directo al tercero");
        comprobar(!nodos.contains(c1), "El segmento eliminado debe salir de la lista de colisión");

        Guzano promovido2 = cabeza.dividirGuzano(cabeza);
        comprobar(promovido2 == c2 && c2.anterior() == null,
                "Al eliminar la cabeza, el siguiente segmento debe quedar listo para promoverse");
        comprobar(!nodos.contains(cabeza) && !nodos.contains(c2),
                "Ni la cabeza vieja ni el nodo a promover deben quedar duplicados");
    }

    private static void cabezaCongeladaFondo() {
        double r = Configuraciones.Entidad.RADIO;
        double ultimaFilaY = (Configuraciones.Juego.FILAS - 1) * Configuraciones.Entidad.DIAMETRO + r;
        List<Hongo> hongos = new ArrayList<>(List.of(
                new Hongo(r + Configuraciones.Entidad.DIAMETRO, ultimaFilaY, IMAGEN)));
        CabezaGuzano cabeza = cabezaNueva(hongos, new ArrayList<>(), r, ultimaFilaY);
        cabeza.update();
        comprobar(cabeza.congelada(),
                "La cabeza debe congelarse al llegar al fondo sin salida horizontal");
    }

    private static void cargadorSpritesValidacion() {
        CargadorSprites cargador = new CargadorSprites();
        boolean falloRuta = false;
        try {
            cargador.cargar("ruta/invalida.txt", "prueba");
        } catch (IllegalArgumentException esperado) {
            falloRuta = true;
        }
        comprobar(falloRuta, "Debe rechazar rutas que no inicien en /sprites/ o no sean .png");
    }

    private static void buscadorJugadorImpactado() {
        List<Hongo> hongos = dosHongosCercanos();
        InsectoSaltarin saltarin = new InsectoSaltarin(hongos.get(0), IMAGEN, hongos);
        CabezaGuzano gusano = cabezaNueva(new ArrayList<>(), new ArrayList<>(), 300, 300);
        List<EntidadMovil> enemigos = List.of(saltarin, gusano);

        comprobar(BuscadorColisiones.hayJugadorImpactado(new Circle(100, 100, 10), enemigos),
                "Debe detectar impacto con saltarín posado en un hongo");
        comprobar(BuscadorColisiones.hayJugadorImpactado(new Circle(300, 300, 10), enemigos),
                "Debe detectar impacto con segmento de gusano");
        comprobar(!BuscadorColisiones.hayJugadorImpactado(new Circle(500, 500, 10), enemigos),
                "No debe detectar impacto donde no hay enemigos");
    }

    private static final class ImagenPrueba implements GameImage {
        @Override public int width() { return 32; }
        @Override public int height() { return 32; }
    }
}
