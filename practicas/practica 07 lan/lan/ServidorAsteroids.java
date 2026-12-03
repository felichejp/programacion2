package lan;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Servidor TCP autoritativo en LAN para hasta 3 jugadores con entrada/salida dinámica (drop-in/drop-out).
 */
public final class ServidorAsteroids implements AutoCloseable {

    public static final int PUERTO_DEFECTO = 5051;

    private final MundoServidor mundo = new MundoServidor();
    private final Map<Integer, PrintWriter> salidas = new ConcurrentHashMap<>();
    private final ServerSocket serverSocket;
    private final ScheduledExecutorService relojSimulacion;

    private volatile boolean activo = true;
    private int contadorTicks;

    public ServidorAsteroids(int puerto) throws IOException {
        this.serverSocket = new ServerSocket(puerto);
        this.relojSimulacion = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "servidor-simulacion");
            t.setDaemon(true);
            return t;
        });
    }

    public int puertoLocal() {
        return serverSocket.getLocalPort();
    }

    public MundoServidor mundo() {
        return mundo;
    }

    public void iniciar() {
        Thread aceptador = new Thread(this::bucleAceptar, "servidor-aceptador");
        aceptador.setDaemon(true);
        aceptador.start();

        relojSimulacion.scheduleAtFixedRate(this::pasoSimulacion, 0, 16, TimeUnit.MILLISECONDS);
    }

    private void pasoSimulacion() {
        if (!activo) {
            return;
        }
        mundo.tick();
        contadorTicks++;
        if (contadorTicks % 2 == 0 && !salidas.isEmpty()) {
            String mensajeEstado = ProtocoloRed.codificarState(mundo.tomarSnapshot());
            for (Map.Entry<Integer, PrintWriter> entry : salidas.entrySet()) {
                PrintWriter out = entry.getValue();
                synchronized (out) {
                    out.println(mensajeEstado);
                    if (out.checkError()) {
                        salidas.remove(entry.getKey());
                        mundo.desconectarJugador(entry.getKey());
                    }
                }
            }
        }
    }

    private void bucleAceptar() {
        while (activo) {
            try {
                Socket cliente = serverSocket.accept();
                cliente.setTcpNoDelay(true);
                Thread hiloCliente = new Thread(new ManejadorCliente(cliente), "cliente-tcp");
                hiloCliente.setDaemon(true);
                hiloCliente.start();
            } catch (IOException e) {
                if (activo) {
                    System.err.println("[SERVIDOR] Error aceptando conexión: " + e.getMessage());
                }
            }
        }
    }

    private final class ManejadorCliente implements Runnable {
        private final Socket socket;

        ManejadorCliente(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            Integer idAsignado = null;
            try (Socket s = socket;
                 BufferedReader in = new BufferedReader(
                         new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter out = new PrintWriter(
                         new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {

                String primeraLinea = in.readLine();
                if (primeraLinea == null || !primeraLinea.startsWith("JOIN|")) {
                    return;
                }
                String callsignSolicitado = ProtocoloRed.decodificarJoin(primeraLinea);
                MundoServidor.JugadorConectado jugador = mundo.conectarJugador(callsignSolicitado);
                if (jugador == null) {
                    out.println(ProtocoloRed.codificarFull("Sala llena (max " + MundoServidor.MAX_JUGADORES + " jugadores)"));
                    return;
                }

                idAsignado = jugador.id();
                salidas.put(idAsignado, out);
                synchronized (out) {
                    out.println(ProtocoloRed.codificarWelcome(jugador.id(), jugador.callsign()));
                    out.println(ProtocoloRed.codificarState(mundo.tomarSnapshot()));
                }
                System.out.println("[SERVIDOR] Conectado jugador #" + jugador.id() + " (" + jugador.callsign()
                        + ") desde " + s.getRemoteSocketAddress());

                String linea;
                while (activo && (linea = in.readLine()) != null) {
                    if ("QUIT".equals(linea)) {
                        break;
                    }
                    if (linea.startsWith("INPUT|")) {
                        mundo.actualizarTeclas(idAsignado, ProtocoloRed.decodificarInput(linea));
                    }
                }
            } catch (IOException ignored) {
                // Desconexión normal o caída de red del cliente
            } finally {
                if (idAsignado != null) {
                    salidas.remove(idAsignado);
                    mundo.desconectarJugador(idAsignado);
                    System.out.println("[SERVIDOR] Desconectado jugador #" + idAsignado);
                }
            }
        }
    }

    @Override
    public void close() throws IOException {
        activo = false;
        relojSimulacion.shutdownNow();
        serverSocket.close();
    }

    public static void main(String[] args) throws Exception {
        int puerto = (args.length > 0) ? Integer.parseInt(args[0]) : PUERTO_DEFECTO;
        try (ServidorAsteroids servidor = new ServidorAsteroids(puerto)) {
            servidor.iniciar();
            System.out.println("=== ServidorAsteroids LAN escuchando en puerto " + servidor.puertoLocal() + " ===");
            System.out.println("Hasta " + MundoServidor.MAX_JUGADORES + " jugadores pueden entrar/salir en cualquier momento.");
            System.out.println("Presiona ENTER para detener el servidor.");
            System.in.read();
        }
    }
}