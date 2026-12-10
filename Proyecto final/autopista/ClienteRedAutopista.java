package autopista;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Cliente de red en segundo plano (Runnable) que sincroniza periódicamente el puntaje
 * con {@link ServidorAutopista} por TCP sin bloquear el hilo de 60 FPS de gamelab.
 */
public final class ClienteRedAutopista implements Runnable {

    private final String host;
    private final int puerto;
    private final String piloto;
    private final long intervaloMs;

    private volatile boolean activo = true;
    private volatile boolean conectado;
    private volatile String ultimoRankingTexto;

    private int puntosLocales;
    private int vidasLocales = CarroJugador.VIDAS_INICIALES;

    public ClienteRedAutopista(String host, int puerto, String piloto) {
        this(host, puerto, piloto, 1000L);
    }

    public ClienteRedAutopista(String host, int puerto, String piloto, long intervaloMs) {
        this.host = (host == null || host.isBlank()) ? "127.0.0.1" : host.trim();
        this.puerto = puerto;
        this.piloto = sanearPiloto(piloto);
        this.intervaloMs = Math.max(50L, intervaloMs);
        this.ultimoRankingTexto = "MODO LOCAL (" + this.piloto + ":0)";
    }

    /** Limpia delimitadores del protocolo TCP (;, :, comas, saltos) para evitar inyección de campos. */
    public static String sanearPiloto(String texto) {
        if (texto == null) {
            return "GUS-01";
        }
        String limpio = texto.replaceAll("[;,:\\r\\n\\t]", "").trim().toUpperCase(Locale.ROOT);
        if (limpio.isEmpty()) {
            return "GUS-01";
        }
        return limpio.length() > 14 ? limpio.substring(0, 14) : limpio;
    }

    public String piloto() {
        return piloto;
    }

    /** Abre una conexión TCP corta con timeout para enviar un comando y leer la respuesta. */
    public static String enviarComandoUnico(String host, int puerto, String comando, int timeoutMs)
            throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, puerto), timeoutMs);
            socket.setSoTimeout(timeoutMs);
            try (BufferedWriter out = new BufferedWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
                 BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
                out.write(comando);
                out.newLine();
                out.flush();
                return in.readLine();
            }
        }
    }

    /** Actualiza puntos y vidas desde el hilo principal del juego de forma thread-safe. */
    public synchronized void actualizarEstadoLocal(int puntos, int vidas) {
        this.puntosLocales = Math.max(0, puntos);
        this.vidasLocales = Math.max(0, vidas);
    }

    /** Intenta enviar el estado al servidor; si no responde, pasa a modo local sin lanzar error. */
    public void sincronizarUnaVez() {
        int pts;
        int vds;
        synchronized (this) {
            pts = this.puntosLocales;
            vds = this.vidasLocales;
        }
        String comando = "ACTUALIZAR;" + piloto + ";" + pts + ";" + vds;
        try {
            String resp = enviarComandoUnico(host, puerto, comando, 500);
            if (resp != null && resp.startsWith("OK;")) {
                conectado = true;
                ultimoRankingTexto = "ONLINE [" + host + ":" + puerto + "] TOP: " + resp.substring(3);
            } else {
                conectado = false;
                ultimoRankingTexto = "MODO LOCAL (" + piloto + ":" + pts + ")";
            }
        } catch (IOException e) {
            conectado = false;
            ultimoRankingTexto = "MODO LOCAL (" + piloto + ":" + pts + ")";
        }
    }

    public boolean conectado() {
        return conectado;
    }

    public String ultimoRankingTexto() {
        return ultimoRankingTexto;
    }

    public void detener() {
        this.activo = false;
    }

    @Override
    public void run() {
        while (activo) {
            sincronizarUnaVez();
            try {
                Thread.sleep(intervaloMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
