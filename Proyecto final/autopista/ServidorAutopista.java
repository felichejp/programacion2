package autopista;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servidor TCP multihilo (puerto 5050 por defecto) que sincroniza el marcador
 * de los jugadores conectados en tiempo real usando un monitor synchronized.
 */
public final class ServidorAutopista {

    public static final int PUERTO_POR_DEFECTO = 5050;

    private final int puertoSolicitado;
    private final Map<String, Integer> puntajes = new HashMap<>();
    private volatile ServerSocket serverSocket;
    private Thread hiloAceptador;
    private volatile boolean activo;

    public ServidorAutopista(int puerto) {
        this.puertoSolicitado = puerto;
    }

    /** Inicia el ServerSocket y lanza un hilo daemon aceptador para atender clientes sin bloquear. */
    public synchronized void iniciar() throws IOException {
        if (activo) {
            return;
        }
        serverSocket = new ServerSocket(puertoSolicitado);
        activo = true;
        hiloAceptador = new Thread(this::bucleAceptacion, "servidor-autopista-accept");
        hiloAceptador.setDaemon(true);
        hiloAceptador.start();
    }

    private void bucleAceptacion() {
        while (activo) {
            try {
                Socket cliente = serverSocket.accept();
                Thread atendedor = new Thread(() -> atenderCliente(cliente), "servidor-cliente-handler");
                atendedor.setDaemon(true);
                atendedor.start();
            } catch (IOException e) {
                if (!activo) {
                    break;
                }
            }
        }
    }

    /** Lee una línea de comando TCP del cliente, la procesa y devuelve la respuesta. */
    private void atenderCliente(Socket socket) {
        try (Socket s = socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8))) {
            s.setSoTimeout(3000);
            String linea = in.readLine();
            if (linea != null) {
                String respuesta = procesarComando(linea);
                out.write(respuesta);
                out.newLine();
                out.flush();
            }
        } catch (IOException ignorado) {
            // Desconexión normal del cliente
        }
    }

    /** Procesa comandos ACTUALIZAR y RANKING protegiendo el mapa compartido con synchronized. */
    public synchronized String procesarComando(String linea) {
        if (linea == null || linea.isBlank()) {
            return "ERROR;COMANDO_VACIO";
        }
        String limpia = linea.trim();
        if ("RANKING".equalsIgnoreCase(limpia)) {
            return "RANKING;" + formatearTopRanking(5);
        }
        String[] partes = limpia.split(";");
        if (partes.length >= 3 && "ACTUALIZAR".equalsIgnoreCase(partes[0].trim())) {
            String piloto = ClienteRedAutopista.sanearPiloto(partes[1]);
            try {
                int puntos = Math.max(0, Integer.parseInt(partes[2].trim()));
                puntajes.put(piloto, puntos);
                return "OK;" + formatearTopRanking(5);
            } catch (NumberFormatException e) {
                return "ERROR;PUNTOS_INVALIDOS";
            }
        }
        return "ERROR;COMANDO_DESCONOCIDO";
    }

    private synchronized String formatearTopRanking(int limite) {
        if (puntajes.isEmpty()) {
            return "SIN_REGISTROS";
        }
        List<Map.Entry<String, Integer>> entradas = new ArrayList<>(puntajes.entrySet());
        entradas.sort((a, b) -> {
            int cmp = Integer.compare(b.getValue(), a.getValue());
            return cmp != 0 ? cmp : a.getKey().compareTo(b.getKey());
        });
        int tope = Math.min(limite, entradas.size());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tope; i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(entradas.get(i).getKey()).append(":").append(entradas.get(i).getValue());
        }
        return sb.toString();
    }

    public synchronized Map<String, Integer> puntajesActuales() {
        return Map.copyOf(puntajes);
    }

    public synchronized int puertoEscucha() {
        return (serverSocket != null) ? serverSocket.getLocalPort() : puertoSolicitado;
    }

    /** Cierra el ServerSocket para detener el bucle de aceptación limpiamente. */
    public synchronized void detener() {
        activo = false;
        ServerSocket actual = serverSocket;
        if (actual != null) {
            try {
                actual.close();
            } catch (IOException ignorado) {
                // Cierre limpio del socket servidor
            }
        }
    }

    public static void main(String[] args) throws Exception {
        int puerto = PUERTO_POR_DEFECTO;
        if (args.length > 0) {
            puerto = Integer.parseInt(args[0]);
        }
        ServidorAutopista servidor = new ServidorAutopista(puerto);
        servidor.iniciar();
        String ipLocal = InetAddress.getLocalHost().getHostAddress();
        System.out.println("=== SERVIDOR AUTOPISTA 2D ACTIVO ===");
        System.out.println("Escuchando en 127.0.0.1:" + servidor.puertoEscucha()
                + " y en IP local " + ipLocal + ":" + servidor.puertoEscucha());
        System.out.println("Presiona Ctrl+C para detener el servidor.");
        Thread.currentThread().join();
    }
}
