package soulknight;

import gamelab.geometry.Circle;
import gamelab.geometry.Collision;
import gamelab.geometry.Rectangle;
import gamelab.graphics.Color;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public final class PruebasMazmorra {

    private PruebasMazmorra() {
    }

    public static void main(String[] args) {
        try {
            int pasadas = ejecutarTodas();
            System.out.println("PruebasMazmorra: " + pasadas + "/9 pruebas en VERDE.");
        } catch (AssertionError | RuntimeException e) {
            System.err.println("[ROJO] Fallo en PruebasMazmorra: " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }

    public static int ejecutarTodas() {
        int pasadas = 0;

        prueba21FondoMazmorraMovimientoContinuo();
        System.out.println("[VERDE] #21 FondoMazmorra.update() avanza continuamente offsetCorriente y faseAntorcha");
        pasadas++;

        prueba22ParticulaAmbienteAscensoYReciclaje();
        System.out.println("[VERDE] #22 ParticulaAmbiente asciende en cada tick y se recicla dentro de pantalla");
        pasadas++;

        prueba23GeneradorMazmorraTiposYGrafoConexo();
        System.out.println("[VERDE] #23 GeneradorMazmorra crea tipos esperados por piso y grafo conexo BFS");
        pasadas++;

        prueba24SimetriaEstrictaDePuertas();
        System.out.println("[VERDE] #24 Toda conexion cardinal tiene su puerta opuesta en la sala vecina");
        pasadas++;

        prueba25BloqueoYDesbloqueoSalaCombate();
        System.out.println("[VERDE] #25 Sala COMBATE bloquea puertas al entrar y desbloquea al derrotar enemigos");
        pasadas++;

        prueba26TransicionPuertaSinBounceBack();
        System.out.println("[VERDE] #26 Cruzar puerta abierta cambia salaActual con margen seguro sin bounce-back");
        pasadas++;

        prueba27ZonasAparicionDespejadasDeObstaculosYSierras();
        System.out.println("[VERDE] #27 Ningun obstaculo ni SierraMovil invade puertas ni el centro (480, 320)");
        pasadas++;

        prueba28RetornoASalaLimpiaMantieneEstado();
        System.out.println("[VERDE] #28 Volver a una sala previamente limpia mantiene puertas abiertas y 0 enemigos");
        pasadas++;

        prueba29PortalActivoEnSalaPortalYJefe();
        System.out.println("[VERDE] #29 Interactuar con portalActivo() en sala PORTAL/JEFE limpia reporta transicion");
        pasadas++;

        return pasadas;
    }

    private static void prueba21FondoMazmorraMovimientoContinuo() {
        FondoMazmorra fondo = new FondoMazmorra();
        asegurar(fondo.particulas().size() == 30, "FondoMazmorra debe iniciar con 30 particulas");
        double offsetAntes = fondo.offsetCorriente();
        double faseAntes = fondo.faseAntorcha();

        fondo.update();
        asegurar(fondo.offsetCorriente() > offsetAntes, "offsetCorriente debe avanzar en update()");
        asegurar(fondo.faseAntorcha() > faseAntes, "faseAntorcha debe avanzar en update()");

        double offsetIntermedio = fondo.offsetCorriente();
        for (int i = 0; i < 60; i++) {
            fondo.update();
        }
        asegurar(fondo.offsetCorriente() > offsetIntermedio, "offsetCorriente avanza continuamente");
    }

    private static void prueba22ParticulaAmbienteAscensoYReciclaje() {
        ParticulaAmbiente particula = new ParticulaAmbiente(
                200.0, 5.0, 3.0, 8.0, 0.0, 2.5, new Color(160, 100, 255));
        double yInicial = particula.y();
        particula.update();
        asegurar(particula.y() < yInicial, "La particula debe ascender (disminuir y)");

        particula.update();
        asegurar(particula.y() >= 0.0 && particula.y() <= ConstantesJuego.ALTO_PANTALLA,
                "Al cruzar el borde superior debe reciclarse dentro del alto de pantalla");
    }

    private static void prueba23GeneradorMazmorraTiposYGrafoConexo() {
        MapaPiso piso1 = GeneradorMazmorra.generarPiso(1, 12345L);
        MapaPiso piso2 = GeneradorMazmorra.generarPiso(2, 12345L);
        MapaPiso piso3 = GeneradorMazmorra.generarPiso(3, 12345L);

        verificarComposicionYConectividad(piso1, TipoSala.PORTAL);
        verificarComposicionYConectividad(piso2, TipoSala.PORTAL);
        verificarComposicionYConectividad(piso3, TipoSala.JEFE);
    }

    private static void verificarComposicionYConectividad(MapaPiso mapa, TipoSala tipoFinalEsperado) {
        asegurar(mapa.todasLasSalas().size() == 5, "Cada piso debe tener 5 salas");
        SalaMazmorra inicio = mapa.obtenerSala(0, 0);
        asegurar(inicio != null && inicio.tipo() == TipoSala.INICIO, "(0,0) debe ser INICIO");

        int conteoInicio = 0;
        int conteoCombate = 0;
        int conteoCofre = 0;
        int conteoFinal = 0;
        for (SalaMazmorra s : mapa.todasLasSalas()) {
            if (s.tipo() == TipoSala.INICIO) {
                conteoInicio++;
            } else if (s.tipo() == TipoSala.COMBATE) {
                conteoCombate++;
            } else if (s.tipo() == TipoSala.COFRE) {
                conteoCofre++;
            } else if (s.tipo() == tipoFinalEsperado) {
                conteoFinal++;
            }
        }
        asegurar(conteoInicio == 1 && conteoCombate == 2 && conteoCofre == 1 && conteoFinal == 1,
                "Composicion exacta de salas invalida para piso " + mapa.numeroPiso());

        Set<String> visitadasBfs = new HashSet<>();
        Queue<SalaMazmorra> cola = new ArrayDeque<>();
        cola.add(inicio);
        visitadasBfs.add(MapaPiso.clave(0, 0));

        while (!cola.isEmpty()) {
            SalaMazmorra actual = cola.poll();
            for (Direccion dir : actual.puertasConectadas()) {
                int nc = actual.col() + dir.dx();
                int nf = actual.fila() + dir.dy();
                SalaMazmorra vecina = mapa.obtenerSala(nc, nf);
                asegurar(vecina != null, "Puerta apunta a sala inexistente");
                String claveVecina = MapaPiso.clave(nc, nf);
                if (visitadasBfs.add(claveVecina)) {
                    cola.add(vecina);
                }
            }
        }
        asegurar(visitadasBfs.size() == mapa.todasLasSalas().size(),
                "Todas las salas deben ser alcanzables por BFS desde (0,0)");
    }

    private static void prueba24SimetriaEstrictaDePuertas() {
        for (int piso = 1; piso <= ConstantesJuego.PISOS_TOTALES; piso++) {
            MapaPiso mapa = GeneradorMazmorra.generarPiso(piso, 98765L);
            for (SalaMazmorra sala : mapa.todasLasSalas()) {
                for (Direccion dir : Direccion.values()) {
                    if (sala.tienePuerta(dir)) {
                        SalaMazmorra vecina = mapa.obtenerSala(sala.col() + dir.dx(), sala.fila() + dir.dy());
                        asegurar(vecina != null, "Debe existir sala vecina en direccion " + dir);
                        asegurar(vecina.tienePuerta(dir.opuesta()),
                                "La vecina debe tener conectada la puerta opuesta " + dir.opuesta());
                    }
                }
            }
        }
    }

    private static void prueba25BloqueoYDesbloqueoSalaCombate() {
        MapaPiso mapa = GeneradorMazmorra.generarPiso(1, 42L);
        SalaMazmorra salaCombate = mapa.obtenerSala(1, 0);
        asegurar(salaCombate != null && salaCombate.tipo() == TipoSala.COMBATE, "Sala (1,0) debe ser COMBATE");
        asegurar(!salaCombate.enemigos().isEmpty(), "Sala COMBATE debe iniciar con enemigos");

        salaCombate.entrarSala();
        asegurar(salaCombate.visitada(), "entrarSala() debe marcar visitada");
        asegurar(salaCombate.bloqueada(), "Sala COMBATE con enemigos debe bloquear puertas");
        asegurar(!salaCombate.limpia(), "Sala COMBATE con enemigos no esta limpia");

        Caballero caballero = new Caballero(480.0, 320.0);
        for (Enemigo enemigo : salaCombate.enemigos()) {
            enemigo.recibirDano(999);
        }
        salaCombate.actualizarCombateYSala(caballero, SpritesJuego.vacio());

        asegurar(!salaCombate.bloqueada(), "Derrotar enemigos debe desbloquear puertas");
        asegurar(salaCombate.limpia(), "Derrotar enemigos debe marcar limpia() == true");
    }

    private static void prueba26TransicionPuertaSinBounceBack() {
        MapaPiso mapa = GeneradorMazmorra.generarPiso(1, 777L);
        Caballero caballero = new Caballero(900.0, 320.0);
        asegurar(mapa.colActual() == 0 && mapa.filaActual() == 0, "Inicia en (0,0)");

        boolean cruzo = false;
        for (int i = 0; i < 10 && !cruzo; i++) {
            caballero.mover(1, 0, mapa.salaActual().murosPerimetralesYObstaculos());
            cruzo = mapa.actualizarTransicionPuertas(caballero);
        }
        asegurar(cruzo, "Caminar por la puerta ESTE abierta debe activar transicion");
        asegurar(mapa.colActual() == 1 && mapa.filaActual() == 0, "Sala activa debe pasar a (1,0)");

        double esperadoX = ConstantesJuego.GROSOR_MURO + ConstantesJuego.MARGEN_APARICION_PUERTA;
        asegurar(Math.abs(caballero.x() - esperadoX) < 1e-6 && Math.abs(caballero.y() - 320.0) < 1e-6,
                "Caballero debe aparecer con margen interior seguro junto a puerta OESTE");

        for (Enemigo e : mapa.salaActual().enemigos()) {
            e.recibirDano(999);
        }
        mapa.salaActual().actualizarCombateYSala(caballero, SpritesJuego.vacio());

        caballero.mover(1, 0, mapa.salaActual().murosPerimetralesYObstaculos());
        boolean rebote = mapa.actualizarTransicionPuertas(caballero);
        asegurar(!rebote && mapa.colActual() == 1 && mapa.filaActual() == 0,
                "Mantener tecla pulsada en el siguiente tick NO debe causar bounce-back");
    }

    private static void prueba27ZonasAparicionDespejadasDeObstaculosYSierras() {
        List<Rectangle> zonasSeguras = List.of(
                new Rectangle(480.0 - 55.0, 320.0 - 55.0, 110.0, 110.0),
                new Rectangle(480.0 - 50.0, 48.0, 100.0, 95.0),
                new Rectangle(480.0 - 50.0, 640.0 - 48.0 - 95.0, 100.0, 95.0),
                new Rectangle(48.0, 320.0 - 50.0, 95.0, 100.0),
                new Rectangle(960.0 - 48.0 - 95.0, 320.0 - 50.0, 95.0, 100.0)
        );

        for (int piso = 1; piso <= ConstantesJuego.PISOS_TOTALES; piso++) {
            MapaPiso mapa = GeneradorMazmorra.generarPiso(piso, 2026L);
            for (SalaMazmorra sala : mapa.todasLasSalas()) {
                for (Rectangle obs : sala.obstaculosInteriores()) {
                    for (Rectangle zona : zonasSeguras) {
                        asegurar(!Collision.overlaps(obs, zona),
                                "Obstaculo interior invade zona segura en sala ("
                                        + sala.col() + "," + sala.fila() + ")");
                    }
                }
                for (SierraMovil sierra : sala.sierras()) {
                    for (int paso = 0; paso <= 20; paso++) {
                        double t = paso / 20.0;
                        double sx = sierra.x1() + (sierra.x2() - sierra.x1()) * t;
                        double sy = sierra.y1() + (sierra.y2() - sierra.y1()) * t;
                        Circle barrido = new Circle(sx, sy, SierraMovil.RADIO_SIERRA);
                        for (Rectangle zona : zonasSeguras) {
                            asegurar(!Collision.overlaps(barrido, zona),
                                    "Riel de SierraMovil invade zona segura en sala ("
                                            + sala.col() + "," + sala.fila() + ")");
                        }
                    }
                }
            }
        }
    }

    private static void prueba28RetornoASalaLimpiaMantieneEstado() {
        MapaPiso mapa = GeneradorMazmorra.generarPiso(1, 555L);
        mapa.fijarSalaActual(1, 0);
        SalaMazmorra combate = mapa.salaActual();
        combate.entrarSala();

        Caballero caballero = new Caballero(480.0, 320.0);
        for (Enemigo e : combate.enemigos()) {
            e.recibirDano(999);
        }
        combate.actualizarCombateYSala(caballero, SpritesJuego.vacio());
        asegurar(combate.limpia() && !combate.bloqueada(), "Sala (1,0) queda limpia");

        mapa.fijarSalaActual(0, 0);
        mapa.salaActual().entrarSala();

        mapa.fijarSalaActual(1, 0);
        mapa.salaActual().entrarSala();
        asegurar(mapa.salaActual().limpia(), "Sala (1,0) sigue limpia al regresar");
        asegurar(!mapa.salaActual().bloqueada(), "Puertas siguen abiertas al regresar");
        asegurar(mapa.salaActual().enemigos().isEmpty(), "No deben regenerarse enemigos en sala limpia");
    }

    private static void prueba29PortalActivoEnSalaPortalYJefe() {
        MapaPiso piso1 = GeneradorMazmorra.generarPiso(1, 888L);
        SalaMazmorra salaPortal = piso1.obtenerSala(3, 0);
        asegurar(salaPortal != null && salaPortal.tipo() == TipoSala.PORTAL, "Sala (3,0) piso 1 es PORTAL");
        salaPortal.entrarSala();
        Caballero caballero = new Caballero(480.0, 320.0);
        asegurar(!salaPortal.portalActivo(), "Portal inactivo mientras hay enemigos");
        asegurar(!salaPortal.intentarInteractuar(caballero), "No debe activar portal con enemigos vivos");

        for (Enemigo e : salaPortal.enemigos()) {
            e.recibirDano(999);
        }
        salaPortal.actualizarCombateYSala(caballero, SpritesJuego.vacio());
        asegurar(salaPortal.portalActivo(), "Portal se activa al limpiar sala PORTAL");
        asegurar(salaPortal.intentarInteractuar(caballero),
                "Interactuar en centro con portalActivo() debe retornar true");

        MapaPiso piso3 = GeneradorMazmorra.generarPiso(3, 888L);
        SalaMazmorra salaJefe = piso3.obtenerSala(3, 0);
        asegurar(salaJefe != null && salaJefe.tipo() == TipoSala.JEFE, "Sala (3,0) piso 3 es JEFE");
        salaJefe.entrarSala();
        for (Enemigo e : salaJefe.enemigos()) {
            e.recibirDano(999);
        }
        salaJefe.actualizarCombateYSala(caballero, SpritesJuego.vacio());
        asegurar(salaJefe.portalActivo() && salaJefe.intentarInteractuar(caballero),
                "Derrotar al jefe activa el portal final e interactuar retorna true");
    }

    private static void asegurar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }
}
