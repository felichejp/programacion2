package juegozombies;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Guarda y carga el estado persistente del juego en texto plano usando try-con-recursos.
 */
public final class GestorPersistenciaEstado {

    private static final String CABECERA = "oleada,puntos,vidas,x,y,angulo,pausado";

    private int lineasInvalidasOmitidas;

    public void guardar(Path archivo, EstadoJuego estado) throws IOException {
        if (archivo == null || estado == null) {
            throw new IllegalArgumentException("Archivo y estado no pueden ser nulos.");
        }
        if (archivo.getParent() != null) {
            Files.createDirectories(archivo.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            writer.write(CABECERA);
            writer.newLine();
            writer.write(String.format(
                    Locale.ROOT,
                    "%d,%d,%d,%.2f,%.2f,%.2f,%b",
                    estado.oleada(),
                    estado.puntos(),
                    estado.vidas(),
                    estado.jugadorX(),
                    estado.jugadorY(),
                    estado.anguloGrados(),
                    estado.pausado()));
            writer.newLine();
        }
    }

    /**
     * Carga el último estado guardado; si el archivo no existe o no tiene filas válidas,
     * devuelve un estado inicial por defecto sin lanzar excepción de archivo faltante.
     */
    public EstadoJuego cargar(Path archivo) throws IOException {
        lineasInvalidasOmitidas = 0;
        EstadoJuego porDefecto = new EstadoJuego(
                1, 0, Jugador.VIDAS_INICIALES, EntidadMovil.ANCHO / 2.0, EntidadMovil.ALTO / 2.0, 0.0, false);

        if (archivo == null || !Files.exists(archivo)) {
            return porDefecto;
        }

        EstadoJuego ultimoValido = porDefecto;
        try (BufferedReader reader = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            boolean primera = true;
            while ((linea = reader.readLine()) != null) {
                String limpia = linea.trim();
                if (primera) {
                    primera = false;
                    if (limpia.equalsIgnoreCase(CABECERA)) {
                        continue;
                    }
                }
                if (limpia.isEmpty()) {
                    continue;
                }

                String[] partes = limpia.split(",", -1);
                if (partes.length != 7) {
                    lineasInvalidasOmitidas++;
                    continue;
                }
                try {
                    int oleada = Integer.parseInt(partes[0].trim());
                    int puntos = Integer.parseInt(partes[1].trim());
                    int vidas = Integer.parseInt(partes[2].trim());
                    double x = Double.parseDouble(partes[3].trim());
                    double y = Double.parseDouble(partes[4].trim());
                    double angulo = Double.parseDouble(partes[5].trim());
                    boolean pausado = Boolean.parseBoolean(partes[6].trim());
                    ultimoValido = new EstadoJuego(oleada, puntos, vidas, x, y, angulo, pausado);
                } catch (IllegalArgumentException ex) {
                    lineasInvalidasOmitidas++;
                }
            }
        }
        return ultimoValido;
    }

    public int lineasInvalidasOmitidas() {
        return lineasInvalidasOmitidas;
    }
}