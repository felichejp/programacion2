package inicio;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Configuración inicial de Breakout Galáctico cargada desde config.txt.
 */
public final class ConfiguracionJuego {

    private static final int VIDAS_POR_DEFECTO = 3;
    private static final int COLUMNAS_POR_DEFECTO = 6;
    private static final int MUNICION_POR_DEFECTO = 100;

    private final int vidasIniciales;
    private final int columnasIniciales;
    private final int municionAmetralladora;

    public ConfiguracionJuego(int vidasIniciales, int columnasIniciales, int municionAmetralladora) {
        this.vidasIniciales = Math.max(1, vidasIniciales);
        this.columnasIniciales = Math.max(1, Math.min(10, columnasIniciales));
        this.municionAmetralladora = Math.max(1, municionAmetralladora);
    }

    public static ConfiguracionJuego porDefecto() {
        return new ConfiguracionJuego(VIDAS_POR_DEFECTO, COLUMNAS_POR_DEFECTO, MUNICION_POR_DEFECTO);
    }

    public static ConfiguracionJuego cargar(Path archivo) {
        ConfiguracionJuego base = porDefecto();
        if (archivo == null || Files.notExists(archivo)) {
            return base;
        }
        int vidas = base.vidasIniciales();
        int columnas = base.columnasIniciales();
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
                        case "columnasIniciales" -> columnas = valor;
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

        return new ConfiguracionJuego(vidas, columnas, municion);
    }

    public int vidasIniciales() {
        return vidasIniciales;
    }

    public int columnasIniciales() {
        return columnasIniciales;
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
                && columnasIniciales == otro.columnasIniciales
                && municionAmetralladora == otro.municionAmetralladora;
    }

    @Override
    public int hashCode() {
        return Objects.hash(vidasIniciales, columnasIniciales, municionAmetralladora);
    }

    @Override
    public String toString() {
        return String.format(
                "ConfiguracionJuego[vidasIniciales=%d, columnasIniciales=%d, municionAmetralladora=%d]",
                vidasIniciales, columnasIniciales, municionAmetralladora);
    }
}
