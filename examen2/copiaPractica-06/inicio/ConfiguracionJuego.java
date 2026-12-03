package inicio;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Configuración inicial del juego cargada desde un archivo clave=valor (config.txt).
 */
public final class ConfiguracionJuego {

    private static final int VIDAS_POR_DEFECTO = 3;
    private static final int ASTEROIDES_POR_DEFECTO = 3;
    private static final int MUNICION_POR_DEFECTO = 100;

    private final int vidasIniciales;
    private final int asteroidesIniciales;
    private final int municionAmetralladora;

    public ConfiguracionJuego(int vidasIniciales, int asteroidesIniciales, int municionAmetralladora) {
        this.vidasIniciales = Math.max(1, vidasIniciales);
        this.asteroidesIniciales = Math.max(1, asteroidesIniciales);
        this.municionAmetralladora = Math.max(1, municionAmetralladora);
    }

    public static ConfiguracionJuego porDefecto() {
        return new ConfiguracionJuego(VIDAS_POR_DEFECTO, ASTEROIDES_POR_DEFECTO, MUNICION_POR_DEFECTO);
    }

    public static ConfiguracionJuego cargar(Path archivo) {
        ConfiguracionJuego base = porDefecto();
        if (archivo == null || Files.notExists(archivo)) {
            return base;
        }
        int vidas = base.vidasIniciales();
        int asteroides = base.asteroidesIniciales();
        int municion = base.municionAmetralladora();

        try (BufferedReader reader = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String limpia = linea.trim();
                if (limpia.isEmpty() || limpia.startsWith("#")) {
                    continue;
                }
                int idxIgual = limpia.indexOf('=');
                if (idxIgual <= 0) {
                    continue;
                }
                String clave = limpia.substring(0, idxIgual).trim();
                String valorTexto = limpia.substring(idxIgual + 1).trim();
                try {
                    int valor = Math.max(1, Integer.parseInt(valorTexto));
                    switch (clave) {
                        case "vidasIniciales" -> vidas = valor;
                        case "asteroidesIniciales" -> asteroides = valor;
                        case "municionAmetralladora" -> municion = valor;
                        default -> {
                        }
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        } catch (IOException ignored) {
            return base;
        }

        return new ConfiguracionJuego(vidas, asteroides, municion);
    }

    public int vidasIniciales() {
        return vidasIniciales;
    }

    public int asteroidesIniciales() {
        return asteroidesIniciales;
    }

    public int municionAmetralladora() {
        return municionAmetralladora;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ConfiguracionJuego otro)) {
            return false;
        }
        return vidasIniciales == otro.vidasIniciales
                && asteroidesIniciales == otro.asteroidesIniciales
                && municionAmetralladora == otro.municionAmetralladora;
    }

    @Override
    public int hashCode() {
        return Objects.hash(vidasIniciales, asteroidesIniciales, municionAmetralladora);
    }

    @Override
    public String toString() {
        return String.format(
                "ConfiguracionJuego[vidasIniciales=%d, asteroidesIniciales=%d, municionAmetralladora=%d]",
                vidasIniciales, asteroidesIniciales, municionAmetralladora);
    }
}
