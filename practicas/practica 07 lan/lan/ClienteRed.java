package lan;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Cliente TCP en segundo plano que envía teclas al servidor y actualiza la última
 * instantánea del mundo (volatile) para que gamelab la dibuje sin bloqueos.
 */
public final class ClienteRed implements AutoCloseable {

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private final int idJugador;
    private final String callsign;

    private volatile boolean conectado = true;
    private volatile SnapshotMundo ultimoEstado = SnapshotMundo.VACIO;

    public ClienteRed(String host, int puerto, String callsignSolicitado) throws IOException {
        this.socket = new Socket(host, puerto);
        this.socket.setTcpNoDelay(true);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

        out.println(ProtocoloRed.codificarJoin(callsignSolicitado));
        String respuesta = in.readLine();
        if (respuesta == null) {
            socket.close();
            throw new IOException("El servidor cerró la conexión sin responder.");
        }
        if (respuesta.startsWith("FULL|")) {
            socket.close();
            throw new IOException(respuesta.substring("FULL|".length()));
        }
        if (!respuesta.startsWith("WELCOME|")) {
            socket.close();
            throw new IOException("Respuesta inesperada del servidor: " + respuesta);
        }

        String[] partes = respuesta.split("\\|");
        this.idJugador = Integer.parseInt(partes[1]);
        this.callsign = partes[2];

        Thread lector = new Thread(this::bucleLectura, "cliente-red-" + idJugador);
        lector.setDaemon(true);
        lector.start();
    }

    public int idJugador() {
        return idJugador;
    }

    public String callsign() {
        return callsign;
    }

    public boolean estaConectado() {
        return conectado;
    }

    public SnapshotMundo ultimoEstado() {
        return ultimoEstado;
    }

    public void enviarTeclas(EstadoTeclas teclas) {
        if (!conectado) {
            return;
        }
        synchronized (out) {
            out.println(ProtocoloRed.codificarInput(teclas));
        }
    }

    private void bucleLectura() {
        try {
            String linea;
            while (conectado && (linea = in.readLine()) != null) {
                if (linea.startsWith("STATE|")) {
                    ultimoEstado = ProtocoloRed.decodificarState(linea);
                }
            }
        } catch (IOException ignored) {
            // Conexión cerrada
        } finally {
            conectado = false;
        }
    }

    @Override
    public void close() throws IOException {
        if (conectado) {
            conectado = false;
            synchronized (out) {
                out.println("QUIT");
            }
        }
        socket.close();
    }
}