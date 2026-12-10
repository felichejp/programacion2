package inicio;

import gamelab.geometry.Collision;
import gamelab.geometry.Rectangle;
import gamelab.graphics.GameImage;
import gamelab.input.Input;
import gamelab.input.Key;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Suite TDD con 32 pruebas automatizadas para el Proyecto Final: Autopista / Esquiva Tráfico (modo local).
 */
public final class TestProyectoFinal {

    @FunctionalInterface
    private interface Prueba {
        void ejecutar() throws Exception;
    }

    private static int verdes = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("=== SUITE AUTOMATIZADA PROYECTO FINAL: AUTOPISTA 2D (32 PRUEBAS) ===");

        // =====================================================================
        // BLOQUE A: Carga de Sprites y Política de Excepciones (Pruebas 01 - 04)
        // =====================================================================
        probar("01. CargadorDeSprites.cargarDecorativo devuelve null si falta imagen sin lanzar excepción", () -> {
            CargadorDeSprites cargador = new CargadorDeSprites();
            GameImage img = cargador.cargarDecorativo("/sprites/no-existe-fondo.png");
            asegurar(img == null, "Debía devolver null ante recurso decorativo inexistente");
            asegurar(cargador.ultimoFalloDecorativo() != null, "Debía registrar el mensaje del fallo decorativo");
        });

        probar("02. CargadorDeSprites.cargarEsencial lanza RecursoEsencialException si falta sprite", () -> {
            CargadorDeSprites cargador = new CargadorDeSprites();
            try {
                cargador.cargarEsencial("/sprites/inexistente.png", "carro jugador");
                throw new AssertionError("Debía lanzar RecursoEsencialException");
            } catch (RecursoEsencialException ex) {
                asegurar("/sprites/inexistente.png".equals(ex.ruta()), "Ruta incorrecta en excepción: " + ex.ruta());
                asegurar(ex.getMessage().contains("carro jugador"), "Mensaje debía mencionar el propósito");
            }
        });

        probar("03. CargadorDeSprites carga exitosamente los sprites esenciales (jugador, enemigo, cono)", () -> {
            CargadorDeSprites cargador = new CargadorDeSprites();
            GameImage jugador = cargador.cargarEsencial("/sprites/carro-jugador.png", "jugador");
            GameImage enemigo = cargador.cargarEsencial("/sprites/carro-enemigo.png", "enemigo");
            GameImage cono = cargador.cargarEsencial("/sprites/cono.png", "cono");
            asegurar(jugador != null && enemigo != null && cono != null, "Los 3 sprites esenciales deben existir");
        });

        probar("04. CargadorDeSprites carga exitosamente el fondo de autopista y limpia fallo previo", () -> {
            CargadorDeSprites cargador = new CargadorDeSprites();
            cargador.cargarDecorativo("/sprites/fantasma.png");
            GameImage fondo = cargador.cargarDecorativo("/sprites/fondo-autopista.png");
            asegurar(fondo != null, "El sprite /sprites/fondo-autopista.png debe cargarse");
            asegurar(cargador.ultimoFalloDecorativo() == null, "El fallo previo debía limpiarse tras carga exitosa");
        });

        // =====================================================================
        // BLOQUE B: CarroJugador - Movimiento, Teclado y Límites (Pruebas 05 - 11)
        // =====================================================================
        probar("05. CarroJugador inicia con 3 vidas, sin invulnerabilidad y en coordenadas válidas", () -> {
            CarroJugador carro = new CarroJugador(376.0, 460.0, null);
            asegurar(carro.x() == 376.0 && carro.y() == 460.0, "Posición inicial inesperada");
            asegurar(carro.vidas() == CarroJugador.VIDAS_INICIALES, "Debía iniciar con 3 vidas");
            asegurar(!carro.esInvulnerable() && !carro.estaDestruido(), "No debía iniciar invulnerable ni destruido");
        });

        probar("06. CarroJugador se desplaza a la izquierda al mantener Key.LEFT", () -> {
            CarroJugador carro = new CarroJugador(380.0, 460.0, null);
            carro.fijarInput(crearInput(EnumSet.of(Key.LEFT)));
            carro.update();
            asegurar(carro.x() < 380.0, "Key.LEFT debía disminuir x | actual=" + carro.x());
        });

        probar("07. CarroJugador se desplaza a la izquierda al mantener Key.A", () -> {
            CarroJugador carro = new CarroJugador(380.0, 460.0, null);
            carro.fijarInput(crearInput(EnumSet.of(Key.A)));
            carro.update();
            asegurar(Math.abs(carro.x() - (380.0 - CarroJugador.VELOCIDAD_LATERAL)) < 1e-6,
                    "Key.A debía restar VELOCIDAD_LATERAL");
        });

        probar("08. CarroJugador se desplaza a la derecha con Key.RIGHT y con Key.D", () -> {
            CarroJugador carro1 = new CarroJugador(380.0, 460.0, null);
            carro1.fijarInput(crearInput(EnumSet.of(Key.RIGHT)));
            carro1.update();

            CarroJugador carro2 = new CarroJugador(380.0, 460.0, null);
            carro2.fijarInput(crearInput(EnumSet.of(Key.D)));
            carro2.update();

            asegurar(carro1.x() > 380.0 && carro1.x() == carro2.x(), "RIGHT y D debían mover igual a la derecha");
        });

        probar("09. Presionar izquierda y derecha simultáneamente mantiene estable la posición x", () -> {
            CarroJugador carro = new CarroJugador(380.0, 460.0, null);
            carro.fijarInput(crearInput(EnumSet.of(Key.LEFT, Key.RIGHT)));
            carro.update();
            asegurar(Math.abs(carro.x() - 380.0) < 1e-6, "Entradas opuestas debían cancelarse");
        });

        probar("10. CarroJugador respeta el borde izquierdo de la carretera (LIMITE_IZQUIERDO)", () -> {
            CarroJugador carro = new CarroJugador(CarroJugador.LIMITE_IZQUIERDO + 2.0, 460.0, null);
            carro.fijarInput(crearInput(EnumSet.of(Key.LEFT)));
            for (int i = 0; i < 10; i++) {
                carro.update();
            }
            asegurar(Math.abs(carro.x() - CarroJugador.LIMITE_IZQUIERDO) < 1e-6,
                    "No debía salir por el borde izquierdo | x=" + carro.x());
        });

        probar("11. CarroJugador respeta el borde derecho de la carretera (LIMITE_DERECHO - ANCHO)", () -> {
            double maxX = CarroJugador.LIMITE_DERECHO - CarroJugador.ANCHO;
            CarroJugador carro = new CarroJugador(maxX - 2.0, 460.0, null);
            carro.fijarInput(crearInput(EnumSet.of(Key.RIGHT)));
            for (int i = 0; i < 10; i++) {
                carro.update();
            }
            asegurar(Math.abs(carro.x() - maxX) < 1e-6,
                    "No debía salir por el borde derecho | x=" + carro.x() + ", max=" + maxX);
        });

        // =====================================================================
        // BLOQUE C: CarroJugador - Vidas, Choques e Invulnerabilidad (Pruebas 12 - 16)
        // =====================================================================
        probar("12. CarroJugador.recibirChoque resta 1 vida y activa invulnerabilidad temporal", () -> {
            CarroJugador carro = new CarroJugador(380.0, 460.0, null);
            boolean aplicado = carro.recibirChoque();
            asegurar(aplicado, "El primer choque debía aplicarse");
            asegurar(carro.vidas() == 2, "Vidas esperadas=2 | actual=" + carro.vidas());
            asegurar(carro.esInvulnerable() && carro.framesInvulnerable() == CarroJugador.DURACION_INVULNERABLE,
                    "Debía activar DURACION_INVULNERABLE");
        });

        probar("13. CarroJugador ignora choques adicionales mientras es invulnerable", () -> {
            CarroJugador carro = new CarroJugador(380.0, 460.0, null);
            carro.recibirChoque();
            boolean segundo = carro.recibirChoque();
            asegurar(!segundo && carro.vidas() == 2, "No debía perder otra vida durante invulnerabilidad");
        });

        probar("14. La invulnerabilidad de CarroJugador expira tras DURACION_INVULNERABLE actualizaciones", () -> {
            CarroJugador carro = new CarroJugador(380.0, 460.0, null);
            carro.recibirChoque();
            for (int i = 0; i < CarroJugador.DURACION_INVULNERABLE; i++) {
                carro.update();
            }
            asegurar(!carro.esInvulnerable() && carro.framesInvulnerable() == 0,
                    "La invulnerabilidad debía terminar exactamente tras DURACION_INVULNERABLE frames");
        });

        probar("15. CarroJugador.fijarEstado acota coordenadas/vidas y detecta estaDestruido()", () -> {
            CarroJugador carro = new CarroJugador(380.0, 460.0, null);
            carro.fijarEstado(-500.0, 0);
            asegurar(carro.x() == CarroJugador.LIMITE_IZQUIERDO, "Debía acotar x mínimo al límite izquierdo");
            asegurar(carro.vidas() == 0 && carro.estaDestruido(), "Con 0 vidas debía marcarse como destruido");
        });

        probar("16. CarroJugador.hitbox devuelve un Rectangle ajustado con márgenes de colisión justos", () -> {
            CarroJugador carro = new CarroJugador(300.0, 450.0, null);
            Rectangle hb = carro.hitbox();
            asegurar(hb.x() > 300.0 && hb.width() < CarroJugador.ANCHO, "Hitbox horizontal debía aplicar margen");
            asegurar(hb.y() > 450.0 && hb.height() < CarroJugador.ALTO, "Hitbox vertical debía aplicar margen");
        });

        // =====================================================================
        // BLOQUE D: ObstaculoTrafico y Movimiento Constante (Pruebas 17 - 22)
        // =====================================================================
        probar("17. ObstaculoTrafico mantiene movimiento constante vertical hacia abajo en cada update()", () -> {
            ObstaculoTrafico obs = new ObstaculoTrafico(230.0, 50.0, 4.5, TipoObstaculo.CARRO_ENEMIGO, null);
            obs.update();
            obs.update();
            asegurar(Math.abs(obs.y() - 59.0) < 1e-6, "Tras 2 frames a vel 4.5 debía estar en y=59.0 | y=" + obs.y());
        });

        probar("18. TipoObstaculo define dimensiones y puntos distintos para CARRO_ENEMIGO y CONO", () -> {
            asegurar(TipoObstaculo.CARRO_ENEMIGO.puntosPorEsquivar() > TipoObstaculo.CONO.puntosPorEsquivar(),
                    "Esquivar un carro enemigo debía otorgar más puntos que un cono");
            asegurar(TipoObstaculo.CARRO_ENEMIGO.alto() > TipoObstaculo.CONO.alto(),
                    "El carro enemigo debía tener mayor altura que el cono");
        });

        probar("19. ObstaculoTrafico.fueraDePantalla detecta cruce del borde inferior", () -> {
            ObstaculoTrafico obs = new ObstaculoTrafico(230.0, 595.0, 10.0, TipoObstaculo.CONO, null);
            asegurar(!obs.fueraDePantalla(600.0), "En y=595 aún no está fuera de pantalla (600)");
            obs.update();
            asegurar(obs.fueraDePantalla(600.0), "En y=605 debía reportar fueraDePantalla(600)");
        });

        probar("20. ObstaculoTrafico.reposicionarArriba recicla el objeto sobre el borde superior", () -> {
            ObstaculoTrafico obs = new ObstaculoTrafico(230.0, 620.0, 4.0, TipoObstaculo.CARRO_ENEMIGO, null);
            obs.reposicionarArriba(456.0, 6.0);
            asegurar(obs.x() == 456.0 && obs.y() == -TipoObstaculo.CARRO_ENEMIGO.alto() && obs.velocidad() == 6.0,
                    "Reciclaje superior incorrecto");
        });

        probar("21. Collision.overlaps detecta colisión entre CarroJugador y ObstaculoTrafico en mismo carril", () -> {
            CarroJugador carro = new CarroJugador(210.0, 450.0, null);
            ObstaculoTrafico mismoCarril = new ObstaculoTrafico(210.0, 460.0, 5.0, TipoObstaculo.CARRO_ENEMIGO, null);
            ObstaculoTrafico otroCarril = new ObstaculoTrafico(520.0, 460.0, 5.0, TipoObstaculo.CARRO_ENEMIGO, null);
            asegurar(Collision.overlaps(carro.hitbox(), mismoCarril.hitbox()), "Debía detectar choque en mismo carril");
            asegurar(!Collision.overlaps(carro.hitbox(), otroCarril.hitbox()), "No debía chocar con otro carril");
        });

        probar("22. AutopistaScroller.avanzarOffset produce scroll infinito cíclico en [0, alto)", () -> {
            double o1 = AutopistaScroller.avanzarOffset(590.0, 15.0, 600.0);
            asegurar(Math.abs(o1 - 5.0) < 1e-6, "590 + 15 mod 600 debía envolver a 5.0 | obtenido=" + o1);
        });

        // =====================================================================
        // BLOQUE E: Pausa y Persistencia del Estado del Juego (Pruebas 23 - 28)
        // =====================================================================
        probar("23. EstadoPartida es inmutable y protege su lista de obstáculos con copia defensiva", () -> {
            List<EstadoPartida.ObstaculoGuardado> lista = new ArrayList<>();
            lista.add(new EstadoPartida.ObstaculoGuardado(230.0, 120.0, 5.0, TipoObstaculo.CONO));
            EstadoPartida estado = new EstadoPartida(350.0, 3, 120, 5.5, lista);
            lista.clear();
            asegurar(estado.obstaculos().size() == 1, "Mutación externa no debía afectar EstadoPartida");
        });

        probar("24. RepositorioEstadoJuego.cargar devuelve null si el archivo aún no existe", () -> {
            RepositorioEstadoJuego repo = new RepositorioEstadoJuego();
            EstadoPartida cargado = repo.cargar(Path.of("partida-que-no-existe-test.txt"));
            asegurar(cargado == null, "Archivo inexistente debía devolver null sin lanzar excepción");
        });

        probar("25. RepositorioEstadoJuego guarda y carga EstadoPartida completo en UTF-8 (round-trip)", () -> {
            RepositorioEstadoJuego repo = new RepositorioEstadoJuego();
            Path temp = Files.createTempFile("autopista-save-", ".txt");
            try {
                List<EstadoPartida.ObstaculoGuardado> obs = List.of(
                        new EstadoPartida.ObstaculoGuardado(207.0, 140.5, 5.2, TipoObstaculo.CARRO_ENEMIGO),
                        new EstadoPartida.ObstaculoGuardado(437.0, 310.0, 4.8, TipoObstaculo.CONO));
                EstadoPartida original = new EstadoPartida(340.5, 2, 185, 5.4, obs);
                repo.guardar(temp, original);

                EstadoPartida restaurado = repo.cargar(temp);
                asegurar(restaurado != null, "Debía cargar el estado guardado");
                asegurar(Math.abs(restaurado.carroX() - 340.5) < 1e-6, "carroX no coincide");
                asegurar(restaurado.vidas() == 2 && restaurado.puntos() == 185, "vidas o puntos no coinciden");
                asegurar(Math.abs(restaurado.velocidadBase() - 5.4) < 1e-6, "velocidadBase no coincide");
                asegurar(restaurado.obstaculos().size() == 2, "Cantidad de obstáculos no coincide");
                asegurar(restaurado.obstaculos().get(0).tipo() == TipoObstaculo.CARRO_ENEMIGO
                        && restaurado.obstaculos().get(1).tipo() == TipoObstaculo.CONO, "Tipos de obstáculo no coinciden");
            } finally {
                Files.deleteIfExists(temp);
            }
        });

        probar("26. RepositorioEstadoJuego tolera comentarios #, líneas vacías y registros corruptos", () -> {
            RepositorioEstadoJuego repo = new RepositorioEstadoJuego();
            Path temp = Files.createTempFile("autopista-corrupt-", ".txt");
            try {
                String texto = String.join(System.lineSeparator(),
                        "# Partida guardada con basura",
                        "",
                        "carroX=290.0",
                        "vidas=2",
                        "puntos=75",
                        "velocidadBase=4.8",
                        "LINEA_SIN_IGUAL",
                        "puntos=NO_NUMERICO",
                        "obstaculo=210.0,150.0,5.0,CARRO_ENEMIGO",
                        "obstaculo=corrupto,abc");
                Files.writeString(temp, texto, StandardCharsets.UTF_8);

                EstadoPartida cargado = repo.cargar(temp);
                asegurar(cargado != null && cargado.vidas() == 2 && cargado.puntos() == 75,
                        "Debía conservar valores válidos e ignorar corruptos");
                asegurar(cargado.obstaculos().size() == 1, "Debía cargar el obstáculo válido e ignorar el corrupto");
            } finally {
                Files.deleteIfExists(temp);
            }
        });

        probar("27. MundoAutopista en modo pausa congela fondo, carro y tráfico", () -> {
            MundoAutopista mundo = new MundoAutopista(null, null, null);
            mundo.carro().fijarInput(crearInput(EnumSet.of(Key.RIGHT)));
            double xAntes = mundo.carro().x();
            double yObsAntes = mundo.obstaculos().get(0).y();
            double offsetAntes = mundo.offsetFondo();

            mundo.alternarPausa();
            asegurar(mundo.pausado(), "Debía entrar en estado pausado");
            mundo.update();
            mundo.update();

            asegurar(mundo.carro().x() == xAntes, "El carro no debía moverse en pausa");
            asegurar(mundo.obstaculos().get(0).y() == yObsAntes, "Los obstáculos no debían moverse en pausa");
            asegurar(mundo.offsetFondo() == offsetAntes, "El fondo no debía desplazarse en pausa");
        });

        probar("28. MundoAutopista exporta y restaura EstadoPartida conservando la partida exacta", () -> {
            MundoAutopista mundo1 = new MundoAutopista(null, null, null);
            for (int i = 0; i < 20; i++) {
                mundo1.update();
            }
            mundo1.carro().fijarEstado(410.0, 2);
            EstadoPartida snapshot = mundo1.exportarEstado();

            MundoAutopista mundo2 = new MundoAutopista(null, null, null);
            mundo2.restaurarEstado(snapshot);

            asegurar(Math.abs(mundo2.carro().x() - 410.0) < 1e-6 && mundo2.carro().vidas() == 2,
                    "Carro no restaurado correctamente");
            asegurar(mundo2.obstaculos().size() == snapshot.obstaculos().size(),
                    "Lista de obstáculos no restaurada");
            asegurar(Math.abs(mundo2.obstaculos().get(0).y() - snapshot.obstaculos().get(0).y()) < 1e-6,
                    "Coordenada Y del primer obstáculo no restaurada");
        });

        // =====================================================================
        // BLOQUE F: Progresión, Reinicio, Carriles y Limpieza (Pruebas 29 - 32)
        // =====================================================================
        probar("29. MundoAutopista suma puntos y aumenta velocidad al esquivar un obstáculo", () -> {
            MundoAutopista mundo = new MundoAutopista(null, null, null);
            double velocidadInicial = mundo.velocidadBase();
            // Colocar un cono justo al borde inferior para que salga en el siguiente update()
            EstadoPartida estado = new EstadoPartida(
                    316.0, 3, 100, velocidadInicial,
                    List.of(new EstadoPartida.ObstaculoGuardado(196.0, 599.0, 5.0, TipoObstaculo.CONO)));
            mundo.restaurarEstado(estado);
            mundo.update();
            asegurar(mundo.puntos() == 105, "Debía sumar 5 puntos al esquivar el cono | puntos=" + mundo.puntos());
            asegurar(mundo.velocidadBase() > velocidadInicial, "La velocidad debía aumentar con el puntaje");
        });

        probar("30. MundoAutopista.reiniciarPartida restablece puntos, vidas, velocidad y 4 obstáculos", () -> {
            MundoAutopista mundo = new MundoAutopista(null, null, null);
            mundo.restaurarEstado(new EstadoPartida(400.0, 1, 250, 8.0, List.of()));
            mundo.alternarPausa();
            mundo.reiniciarPartida();
            asegurar(mundo.puntos() == 0 && mundo.carro().vidas() == CarroJugador.VIDAS_INICIALES,
                    "Debía reiniciar puntos a 0 y vidas a 3");
            asegurar(!mundo.pausado() && mundo.velocidadBase() == MundoAutopista.VELOCIDAD_INICIAL,
                    "Debía quitar pausa y volver a velocidad inicial");
            asegurar(mundo.obstaculos().size() == 4, "Debía restaurar los 4 obstáculos escalonados");
        });

        probar("31. AutopistaScroller.xCentradoEnCarril centra objetos en los 4 carriles disponibles", () -> {
            double x0 = AutopistaScroller.xCentradoEnCarril(0, 48.0);
            double x3 = AutopistaScroller.xCentradoEnCarril(3, 48.0);
            asegurar(Math.abs(x0 - (220.0 - 24.0)) < 1e-6, "Carril 0 centrado incorrecto: " + x0);
            asegurar(Math.abs(x3 - (580.0 - 24.0)) < 1e-6, "Carril 3 centrado incorrecto: " + x3);
        });

        probar("32. RepositorioEstadoJuego.eliminarSiExiste borra el archivo guardado sin fallar", () -> {
            RepositorioEstadoJuego repo = new RepositorioEstadoJuego();
            Path temp = Files.createTempFile("autopista-del-", ".txt");
            repo.guardar(temp, new EstadoPartida(316.0, 3, 50, 4.6, List.of()));
            asegurar(Files.exists(temp), "El archivo temporal debía existir antes de borrar");
            repo.eliminarSiExiste(temp);
            asegurar(!Files.exists(temp), "El archivo temporal debía quedar eliminado");
            repo.eliminarSiExiste(temp); // No debe fallar si ya no existe
        });

        // =====================================================================
        // RESUMEN FINAL
        // =====================================================================
        System.out.println("-------------------------------------------------------------------");
        System.out.println("Resumen TDD Proyecto Final: " + verdes + "/" + total + " pruebas en VERDE.");
        if (verdes == total) {
            System.out.println("PASS: Proyecto Final verificado con " + total + " pruebas automatizadas.");
        } else {
            System.out.println("FALLO: Revisa las pruebas marcadas en [ROJO].");
            System.exit(1);
        }
    }

    private static Input crearInput(Set<Key> teclasAbajo) {
        return new Input(teclasAbajo, EnumSet.noneOf(Key.class));
    }

    private static void asegurar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    private static void probar(String nombre, Prueba prueba) {
        total++;
        try {
            prueba.ejecutar();
            verdes++;
            System.out.println("[VERDE] " + nombre);
        } catch (Throwable t) {
            System.out.println("[ROJO]  " + nombre);
            System.out.println("        -> " + t.getMessage());
        }
    }
}
