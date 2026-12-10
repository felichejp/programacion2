package autopista;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Persistencia en archivo de texto UTF-8 (clave=valor) del estado completo de la partida.
 */
public final class RepositorioEstadoJuego {

    /** Guarda la instantánea de la partida en formato clave=valor UTF-8 usando try-con-recursos. */
    public void guardar(Path archivo, EstadoPartida estado) throws IOException {
        if (archivo == null || estado == null) {
            throw new IllegalArgumentException("El archivo y el estado a guardar no pueden ser nulos.");
        }
        try (BufferedWriter writer = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            writer.write("# Estado persistente de Autopista 2D");
            writer.newLine();
            writer.write(String.format(Locale.US, "carroX=%.2f", estado.carroX()));
            writer.newLine();
            writer.write("vidas=" + estado.vidas());
            writer.newLine();
            writer.write("puntos=" + estado.puntos());
            writer.newLine();
            writer.write(String.format(Locale.US, "velocidadBase=%.2f", estado.velocidadBase()));
            writer.newLine();
            for (EstadoPartida.ObstaculoGuardado obs : estado.obstaculos()) {
                writer.write(String.format(
                        Locale.US,
                        "obstaculo=%.2f,%.2f,%.2f,%s",
                        obs.x(),
                        obs.y(),
                        obs.velocidad(),
                        obs.tipo().name()));
                writer.newLine();
            }
        }
    }

    /**
     * Carga una partida previa desde disco. Si el archivo no existe, devuelve null;
     * si contiene líneas corruptas o comentarios '#', las omite sin lanzar excepción.
     */
    public EstadoPartida cargar(Path archivo) throws IOException {
        if (archivo == null || !Files.exists(archivo)) {
            return null;
        }
        double carroX = AutopistaScroller.xCentradoEnCarril(1, CarroJugador.ANCHO);
        int vidas = CarroJugador.VIDAS_INICIALES;
        int puntos = 0;
        double velocidadBase = MundoAutopista.VELOCIDAD_INICIAL;
        List<EstadoPartida.ObstaculoGuardado> obstaculos = new ArrayList<>();
        boolean leyoClaveValida = false;

        try (BufferedReader reader = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String limpia = linea.trim();
                if (limpia.isEmpty() || limpia.startsWith("#") || !limpia.contains("=")) {
                    continue;
                }
                int idx = limpia.indexOf('=');
                String clave = limpia.substring(0, idx).trim();
                String valor = limpia.substring(idx + 1).trim();
                try {
                    switch (clave) {
                        case "carroX" -> {
                            carroX = Double.parseDouble(valor);
                            leyoClaveValida = true;
                        }
                        case "vidas" -> {
                            vidas = Math.max(0, Integer.parseInt(valor));
                            leyoClaveValida = true;
                        }
                        case "puntos" -> {
                            puntos = Math.max(0, Integer.parseInt(valor));
                            leyoClaveValida = true;
                        }
                        case "velocidadBase" -> {
                            velocidadBase = Math.max(1.0, Double.parseDouble(valor));
                            leyoClaveValida = true;
                        }
                        case "obstaculo" -> {
                            String[] partes = valor.split(",", -1);
                            if (partes.length == 4) {
                                double ox = Double.parseDouble(partes[0].trim());
                                double oy = Double.parseDouble(partes[1].trim());
                                double ovel = Double.parseDouble(partes[2].trim());
                                TipoObstaculo tipo = TipoObstaculo.valueOf(partes[3].trim());
                                obstaculos.add(new EstadoPartida.ObstaculoGuardado(ox, oy, ovel, tipo));
                                leyoClaveValida = true;
                            }
                        }
                        default -> {
                            // Clave desconocida: se ignora
                        }
                    }
                } catch (IllegalArgumentException ignorado) {
                    // Valor numérico o enum corrupto: se omite sin abortar la carga
                }
            }
        }
        return leyoClaveValida ? new EstadoPartida(carroX, vidas, puntos, velocidadBase, obstaculos) : null;
    }

    public void eliminarSiExiste(Path archivo) {
        if (archivo != null) {
            try {
                Files.deleteIfExists(archivo);
            } catch (IOException ignorado) {
                // Ignorado en limpieza opcional
            }
        }
    }
}
