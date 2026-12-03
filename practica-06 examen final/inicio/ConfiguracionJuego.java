package inicio;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Configuración inicial inmutable leída desde un archivo {@code clave=valor} en UTF-8.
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

    /**
     * Devuelve la configuración predeterminada segura (3, 3, 100).
     */
    public static ConfiguracionJuego porDefecto() {
        return new ConfiguracionJuego(
                VIDAS_POR_DEFECTO,
                ASTEROIDES_POR_DEFECTO,
                MUNICION_POR_DEFECTO);
    }

    /**
     * Carga parámetros desde {@code archivo}; si no existe, devuelve {@link #porDefecto()}.
     */
    public static ConfiguracionJuego cargar(Path archivo) throws IOException {
        if (archivo == null || !Files.exists(archivo)) {
            return porDefecto();
        }

        int vidas = VIDAS_POR_DEFECTO;
        int asteroides = ASTEROIDES_POR_DEFECTO;
        int municion = MUNICION_POR_DEFECTO;

        try (BufferedReader reader = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String limpia = linea.trim();
                if (limpia.isEmpty() || limpia.startsWith("#") || !limpia.contains("=")) {
                    continue;
                }
                int idxIgual = limpia.indexOf('=');
                String clave = limpia.substring(0, idxIgual).trim();
                String valorTexto = limpia.substring(idxIgual + 1).trim();
                try {
                    int valor = Math.max(1, Integer.parseInt(valorTexto));
                    switch (clave) {
                        case "vidasIniciales" -> vidas = valor;
                        case "asteroidesIniciales" -> asteroides = valor;
                        case "municionAmetralladora" -> municion = valor;
                        default -> {
                            // Clave desconocida: se ignora sin fallar
                        }
                    }
                } catch (NumberFormatException ignorado) {
                    // Valor no numérico: conserva el valor previo o por defecto
                }
            }
        }

        return new ConfiguracionJuego(vidas, asteroides, municion);
    }
}
