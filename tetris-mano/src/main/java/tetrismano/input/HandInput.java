package tetrismano.input;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.function.LongSupplier;

/**
 * Recibe por UDP (solo desde localhost) las manos que detecta el rastreador de Python
 * y las ofrece al juego. Un hilo demonio escucha el socket; los campos son {@code volatile}
 * para que el hilo del juego vea siempre el ultimo paquete.
 */
public final class HandInput implements HandSource {
    /** Una mano con mas antiguedad que esta (ms) se considera perdida. */
    public static final long STALE_MS = 300;
    /** Sin paquetes durante este tiempo (ms), el rastreador se considera caido. */
    public static final long ALIVE_MS = 1000;

    private final LongSupplier clock;
    private volatile HandFrame frame = HandFrame.EMPTY;
    private volatile long lastPacket = -1;
    private volatile String error;
    private volatile DatagramSocket socket;

    public HandInput() { this(System::currentTimeMillis); }

    /** @param clock reloj en milisegundos (inyectable para pruebas) */
    public HandInput(LongSupplier clock) { this.clock = clock; }

    /** Abre el socket UDP en un hilo demonio. */
    public void listen(int port) {
        Thread t = new Thread(() -> loop(port), "hand-udp");
        t.setDaemon(true);
        t.start();
    }

    private void loop(int port) {
        try (DatagramSocket s = new DatagramSocket(port, InetAddress.getLoopbackAddress())) {
            socket = s;
            byte[] buf = new byte[4096];
            while (!s.isClosed()) {
                DatagramPacket p = new DatagramPacket(buf, buf.length);
                s.receive(p);
                accept(new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8));
            }
        } catch (SocketException e) {
            if (socket == null || !socket.isClosed()) error = "UDP " + port + ": " + e.getMessage();
        } catch (IOException e) {
            error = "UDP " + port + ": " + e.getMessage();
        }
    }

    /** Procesa un paquete de texto (lo llama el hilo UDP; publico para pruebas). */
    public void accept(String msg) {
        long now = clock.getAsLong();
        frame = HandPacketParser.parse(msg, now);
        lastPacket = now;
    }

    /** Cierra el socket. */
    public void close() {
        DatagramSocket s = socket;
        if (s != null) s.close();
    }

    /** Registra un error externo (p.ej. no se pudo lanzar Python). */
    public void reportError(String message) { this.error = message; }

    @Override public boolean trackerAlive() { return lastPacket >= 0 && clock.getAsLong() - lastPacket < ALIVE_MS; }

    @Override public boolean trackerSeen() { return lastPacket >= 0; }

    @Override public Hand hand(Side side) {
        Hand h = frame.hand(side);
        return h != null && clock.getAsLong() - h.time() < STALE_MS ? h : null;
    }

    @Override public String error() { return error; }
}
