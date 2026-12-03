package inicio;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Carga parámetros iniciales del juego desde un archivo de texto {@code config.txt}
 * con formato {@code clave=valor} en UTF-8 usando try-con-recursos.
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

    /** Devuelve la configuración segura por defecto (3, 3, 100). */
    public static ConfiguracionJuego porDefecto() {
        return new ConfiguracionJuego(
                VIDAS_POR_DEFECTO,
                ASTEROIDES_POR_DEFECTO,
                MUNICION_POR_DEFECTO);
    }

    /** Lee la configuración desde {@code archivo}; si no existe o falla la lectura, devuelve los valores por defecto. */
    public static ConfiguracionJuego cargar(Path archivo) {
        if (archivo == null || !Files.exists(archivo)) {
            return porDefecto();
        }

        int vidas = VIDAS_POR_DEFECTO;
        int asteroides = ASTEROIDES_POR_DEFECTO;
        int municion = MUNICION_POR_DEFECTO;

        try (BufferedReader reader = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String[] par = extraerParClaveValor(linea);
                if (par == null) {
                    continue;
                }
                int valor = parsearEnteroPositivo(par[1]);
                if (valor <= 0) {
                    continue;
                }
                switch (par[0]) {
                    case "vidasIniciales" -> vidas = valor;
                    case "asteroidesIniciales" -> asteroides = valor;
                    case "municionAmetralladora" -> municion = valor;
                    default -> {
                        // Clave desconocida: se ignora sin fallar
                    }
                }
            }
        } catch (IOException e) {
            return porDefecto();
        }

        return new ConfiguracionJuego(vidas, asteroides, municion);
    }

    private static String[] extraerParClaveValor(String linea) {
        String limpia = linea.trim();
        if (limpia.isEmpty() || limpia.startsWith("#") || !limpia.contains("=")) {
            return null;
        }
        int idxIgual = limpia.indexOf('=');
        return new String[]{
            limpia.substring(0, idxIgual).trim(),
            limpia.substring(idxIgual + 1).trim()
        };
    }

    private static int parsearEnteroPositivo(String valorTexto) {
        try {
            return Math.max(1, Integer.parseInt(valorTexto));
        } catch (NumberFormatException ignorado) {
            return -1;
        }
    }
}
