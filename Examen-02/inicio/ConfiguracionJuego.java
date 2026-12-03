package inicio;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Parámetros iniciales del juego leídos desde un archivo clave=valor.
 */
public record ConfiguracionJuego(
        int vidasIniciales,
        int asteroidesIniciales,
        int municionAmetralladora,
        int duracionEscudo,
        int vidasMaximas,
        int cadenciaAmetralladora) {

    /** Garantiza un mínimo de 1 en cada valor. */
    public ConfiguracionJuego {
        vidasIniciales = Math.max(1, vidasIniciales);
        asteroidesIniciales = Math.max(1, asteroidesIniciales);
        municionAmetralladora = Math.max(1, municionAmetralladora);
        duracionEscudo = Math.max(1, duracionEscudo);
        vidasMaximas = Math.max(1, vidasMaximas);
        cadenciaAmetralladora = Math.max(1, cadenciaAmetralladora);
    }

    public static ConfiguracionJuego porDefecto() {
        return new ConfiguracionJuego(3, 3, 100, 180, 5, 5);
    }

    public static ConfiguracionJuego cargar(Path archivo) throws IOException {
        ConfiguracionJuego base = porDefecto();
        if (!Files.exists(archivo)) {
            return base;
        }
        int vidas = base.vidasIniciales();
        int asteroides = base.asteroidesIniciales();
        int municion = base.municionAmetralladora();
        int escudo = base.duracionEscudo();
        int vidasMax = base.vidasMaximas();
        int cadencia = base.cadenciaAmetralladora();

        try (BufferedReader reader = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                int igual = linea.indexOf('=');
                if (igual < 0) {
                    continue; // línea sin '='
                }
                String clave = linea.substring(0, igual).trim();
                String valor = linea.substring(igual + 1).trim();
                try {
                    int numero = Integer.parseInt(valor);
                    switch (clave) {
                        case "vidasIniciales" -> vidas = numero;
                        case "asteroidesIniciales" -> asteroides = numero;
                        case "municionAmetralladora" -> municion = numero;
                        case "duracionEscudo" -> escudo = numero;
                        case "vidasMaximas" -> vidasMax = numero;
                        case "cadenciaAmetralladora" -> cadencia = numero;
                        default -> { } // clave desconocida: se ignora
                    }
                } catch (NumberFormatException e) {
                    // valor inválido: se conserva el valor por defecto de esa clave
                }
            }
        }
        return new ConfiguracionJuego(vidas, asteroides, municion, escudo, vidasMax, cadencia);
    }
}