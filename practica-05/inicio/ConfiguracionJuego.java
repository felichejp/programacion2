package inicio;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

// =================================================================================
// === RETO PARA CASA: ConfiguracionJuego (Lectura de archivos clave=valor)      ===
// =================================================================================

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

    // === 1. Valores por defecto seguros: (3, 3, 100) ===
    public static ConfiguracionJuego porDefecto() {
        return new ConfiguracionJuego(
                VIDAS_POR_DEFECTO,
                ASTEROIDES_POR_DEFECTO,
                MUNICION_POR_DEFECTO);
    }

    // === 2. Lectura robusta con try-con-recursos desde config.txt ===
    public static ConfiguracionJuego cargar(Path archivo) {
        int vidas = VIDAS_POR_DEFECTO;
        int asteroides = ASTEROIDES_POR_DEFECTO;
        int municion = MUNICION_POR_DEFECTO;

        if (archivo == null || !Files.exists(archivo)) {
            return porDefecto();
        }

        try (BufferedReader reader = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String limpia = linea.trim();
                // Ignorar líneas vacías, comentarios '#' y líneas sin '='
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
                    // Valor no numérico: conserva el valor por defecto o previo seguro
                }
            }
        } catch (IOException e) {
            return porDefecto();
        }

        return new ConfiguracionJuego(vidas, asteroides, municion);
    }
}
