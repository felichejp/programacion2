package lan;

import java.io.IOException;
import java.util.List;

/**
 * Verificador automatizado (5 pasos) para el prototipo Multijugador LAN (hasta 3 jugadores drop-in/drop-out).
 */
public final class TestLanMultiplayer {

    @FunctionalInterface
    private interface PasoConExcepcion {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        System.out.println("=== Tablero TEST - Práctica 7 LAN (3 jugadores drop-in/drop-out) ===");
        int verdes = 0;
        int total = 5;

        if (ejecutarPaso("Paso 1: ProtocoloRed (JOIN, INPUT y validación de callsign)", () -> {
            String join = ProtocoloRed.codificarJoin("FOX-07");
            if (!"FOX-07".equals(ProtocoloRed.decodificarJoin(join))) {
                throw new AssertionError("JOIN mal decodificado: " + join);
            }
            if (!"JUG-02".equals(ProtocoloRed.normalizarCallsign("malo;1", 2))) {
                throw new AssertionError("normalizarCallsign debía usar respaldo JUG-02");
            }
            EstadoTeclas orig = new EstadoTeclas(true, false, true, false, true, true);
            EstadoTeclas dec = ProtocoloRed.decodificarInput(ProtocoloRed.codificarInput(orig));
            if (!orig.equals(dec)) {
                throw new AssertionError("INPUT ida y vuelta falló | esperado=" + orig + ", obtenido=" + dec);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 2: ProtocoloRed (serialización y deserialización de SnapshotMundo)", () -> {
            SnapshotMundo orig = new SnapshotMundo(
                    2,
                    List.of(
                            new SnapshotMundo.DtoNave(1, "FOX-01", 260.5, 300.0, 45.0, 3, true, 0, 120),
                            new SnapshotMundo.DtoNave(2, "ACE-02", 400.0, 180.5, 180.0, 2, false, 85, 350)),
                    List.of(new SnapshotMundo.DtoAsteroide(120.0, 90.0, 12.5, TamanoAsteroide.GRANDE)),
                    List.of(new SnapshotMundo.DtoDisparo(300.0, 250.0, true)),
                    List.of(new SnapshotMundo.DtoPowerUp("E", 500.0, 400.0)));
            String linea = ProtocoloRed.codificarState(orig);
            SnapshotMundo dec = ProtocoloRed.decodificarState(linea);
            if (dec.oleada() != 2
                    || dec.naves().size() != 2
                    || !dec.naves().get(1).callsign().equals("ACE-02")
                    || dec.naves().get(1).puntos() != 350
                    || dec.asteroides().size() != 1
                    || dec.asteroides().get(0).tamano() != TamanoAsteroide.GRANDE
                    || dec.disparos().size() != 1
                    || !dec.disparos().get(0).grande()
                    || dec.powerUps().size() != 1
                    || !"E".equals(dec.powerUps().get(0).tipo())) {
                throw new AssertionError("SnapshotMundo corrupto tras round-trip: " + dec);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 3: MundoServidor (drop-in hasta 3 jugadores, rechazo del 4.º y liberación de cupo)", () -> {
            MundoServidor mundo = new MundoServidor();
            var j1 = mundo.conectarJugador("FOX-01");
            var j2 = mundo.conectarJugador("ACE-02");
            var j3 = mundo.conectarJugador("MAX-03");
            var j4 = mundo.conectarJugador("EXT-04");
            if (j1 == null || j2 == null || j3 == null || j4 != null) {
                throw new AssertionError("Debía aceptar 3 jugadores y rechazar al 4.º");
            }
            if (j1.id() != 1 || j2.id() != 2 || j3.id() != 3) {
                throw new AssertionError("IDs asignados inesperados: " + j1.id() + "," + j2.id() + "," + j3.id());
            }
            SnapshotMundo snap = mundo.tomarSnapshot();
            if (!snap.naves().get(0).escudo()) {
                throw new AssertionError("Un jugador recién conectado debe entrar con escudo protector");
            }
            mundo.desconectarJugador(2);
            var reemplazo = mundo.conectarJugador("NEO-05");
            if (reemplazo == null || reemplazo.id() != 2) {
                throw new AssertionError("Tras desconectar al jugador 2, el nuevo debía reutilizar el cupo 2");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 4: MundoServidor (control independiente de naves y puntaje al dueño del disparo)", () -> {
            MundoServidor mundo = new MundoServidor();
            mundo.limpiarAsteroidesParaPrueba();
            var j1 = mundo.conectarJugador("FOX-01");
            var j2 = mundo.conectarJugador("ACE-02");
            // J1 nace en (260, 300) apuntando arriba (0 deg); colocamos un asteroide pequeño justo enfrente
            mundo.agregarAsteroideParaPrueba(260.0, 240.0, 0.0, 0.0, TamanoAsteroide.PEQUENO);
            mundo.actualizarTeclas(j1.id(), new EstadoTeclas(false, false, false, false, true, false));
            mundo.actualizarTeclas(j2.id(), new EstadoTeclas(true, false, false, false, false, false));

            for (int i = 0; i < 10; i++) {
                mundo.tick();
                mundo.actualizarTeclas(j1.id(), EstadoTeclas.VACIO);
            }

            SnapshotMundo snap = mundo.tomarSnapshot();
            SnapshotMundo.DtoNave n1 = snap.naves().get(0);
            SnapshotMundo.DtoNave n2 = snap.naves().get(1);
            if (n1.puntos() != 100 || n2.puntos() != 0) {
                throw new AssertionError("Solo J1 debía recibir 100 pts | J1=" + n1.puntos() + ", J2=" + n2.puntos());
            }
            if (n2.y() >= 300.0) {
                throw new AssertionError("J2 debía haberse movido hacia arriba con UP | y=" + n2.y());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 5: Integración TCP en localhost (3 clientes drop-in/drop-out + sala llena)", () -> {
            try (ServidorAsteroids servidor = new ServidorAsteroids(0)) {
                servidor.iniciar();
                int puerto = servidor.puertoLocal();

                try (ClienteRed c1 = new ClienteRed("127.0.0.1", puerto, "FOX-01");
                     ClienteRed c2 = new ClienteRed("127.0.0.1", puerto, "ACE-02")) {

                    esperarHasta(() -> c1.ultimoEstado().naves().size() == 2
                            && c2.ultimoEstado().naves().size() == 2, 1500);

                    // Entra un 3.er jugador en caliente (drop-in)
                    try (ClienteRed c3 = new ClienteRed("127.0.0.1", puerto, "MAX-03")) {
                        esperarHasta(() -> c1.ultimoEstado().naves().size() == 3
                                && c3.ultimoEstado().naves().size() == 3, 1500);

                        // Un 4.º cliente debe ser rechazado (sala llena)
                        boolean rechazado = false;
                        try (ClienteRed ignored = new ClienteRed("127.0.0.1", puerto, "EXT-04")) {
                            // No debería conectar
                        } catch (IOException esperado) {
                            rechazado = esperado.getMessage().contains("Sala llena");
                        }
                        if (!rechazado) {
                            throw new AssertionError("El 4.º cliente debía ser rechazado con 'Sala llena'");
                        }
                    }

                    // Tras salir c3 (drop-out), c1 y c2 deben seguir recibiendo STATE con 2 naves
                    esperarHasta(() -> c1.ultimoEstado().naves().size() == 2
                            && c2.ultimoEstado().naves().size() == 2, 1500);

                    // Un nuevo jugador puede entrar al cupo liberado
                    try (ClienteRed cNuevo = new ClienteRed("127.0.0.1", puerto, "NEO-05")) {
                        if (cNuevo.idJugador() != 3) {
                            throw new AssertionError("Debía reutilizar cupo 3 | obtenido=" + cNuevo.idJugador());
                        }
                        esperarHasta(() -> cNuevo.ultimoEstado().naves().size() == 3, 1500);
                    }
                }
            }
        })) {
            verdes++;
        }

        System.out.println("----------------------------------------");
        System.out.println("Resumen TDD LAN: " + verdes + "/" + total + " pasos en VERDE.");
        if (verdes == total) {
            System.out.println("PASS: Prototipo Multijugador LAN verificado.");
        } else {
            System.exit(1);
        }
    }

    private static void esperarHasta(java.util.function.BooleanSupplier condicion, long timeoutMs) throws InterruptedException {
        long limite = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < limite) {
            if (condicion.getAsBoolean()) {
                return;
            }
            Thread.sleep(20);
        }
        throw new AssertionError("Tiempo agotado (" + timeoutMs + " ms) esperando sincronización de estado en red");
    }

    private static boolean ejecutarPaso(String titulo, PasoConExcepcion prueba) {
        try {
            prueba.run();
            System.out.println("[VERDE] " + titulo);
            return true;
        } catch (Throwable e) {
            System.out.println("[ROJO]  " + titulo);
            System.out.println("        -> " + e.getMessage());
            return false;
        }
    }
}