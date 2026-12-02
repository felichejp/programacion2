package inicio;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Representa los parámetros de arranque del juego leídos desde un archivo {@code clave=valor}.
 * Ante valores inválidos o archivo ausente, conserva límites mínimos seguros de 1.
 */
public record ConfiguracionJuego(
        int vidasIniciales,
        int asteroidesIniciales,
        int municionAmetralladora
) {

    public static final int VIDAS_POR_DEFECTO = 3;
    public static final int ASTEROIDES_POR_DEFECTO = 3;
    public static final int MUNICION_POR_DEFECTO = 100;

    public ConfiguracionJuego {
        vidasIniciales = Math.max(1, vidasIniciales);
        asteroidesIniciales = Math.max(1, asteroidesIniciales);
        municionAmetralladora = Math.max(1, municionAmetralladora);
    }

    /** Devuelve la configuración estándar (3 vidas, 3 asteroides, 100 disparos). */
    public static ConfiguracionJuego porDefecto() {
        return new ConfiguracionJuego(
                VIDAS_POR_DEFECTO,
                ASTEROIDES_POR_DEFECTO,
                MUNICION_POR_DEFECTO);
    }

    /**
     * Lee el archivo indicado en UTF-8 ignorando comentarios (#), líneas vacías o malformadas.
     */
    public static ConfiguracionJuego cargar(Path archivo) {
        if (archivo == null || !Files.exists(archivo)) {
            return porDefecto();
        }
        int[] parametros = {VIDAS_POR_DEFECTO, ASTEROIDES_POR_DEFECTO, MUNICION_POR_DEFECTO};
        try (BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                aplicarLinea(linea, parametros);
            }
        } catch (IOException ex) {
            return porDefecto();
        }
        return new ConfiguracionJuego(parametros[0], parametros[1], parametros[2]);
    }

    private static void aplicarLinea(String linea, int[] parametros) {
        String limpia = linea.trim();
        if (limpia.isEmpty() || limpia.startsWith("#") || !limpia.contains("=")) {
            return;
        }
        String[] partes = limpia.split("=", 2);
        String clave = partes[0].trim();
        String valorTexto = partes[1].trim();
        try {
            int valor = Math.max(1, Integer.parseInt(valorTexto));
            switch (clave) {
                case "vidasIniciales" -> parametros[0] = valor;
                case "asteroidesIniciales" -> parametros[1] = valor;
                case "municionAmetralladora" -> parametros[2] = valor;
                default -> {
                    // Se omiten claves no reconocidas para mantener compatibilidad futura
                }
            }
        } catch (NumberFormatException ignored) {
            // Se conserva el valor previo cuando el texto no representa un entero válido
        }
    }
}
