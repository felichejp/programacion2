import inicio.ConfiguracionJuego;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Programa de prueba autónomo para validar la lectura de {@code config.txt}
 * mediante {@link ConfiguracionJuego}.
 */
public final class RETO_CASA {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Verificación Reto para Casa (Práctica 5) ===");

        verificarValoresPorDefecto();
        verificarArchivoProyecto();
        verificarToleranciaErrores();

        System.out.println("PASS: ConfiguracionJuego validada correctamente.");
    }

    private static void verificarValoresPorDefecto() {
        ConfiguracionJuego defecto = ConfiguracionJuego.porDefecto();
        if (defecto.vidasIniciales() != 3
                || defecto.asteroidesIniciales() != 3
                || defecto.municionAmetralladora() != 100) {
            throw new AssertionError("Valores por defecto incorrectos: " + defecto);
        }
        ConfiguracionJuego ausente = ConfiguracionJuego.cargar(Path.of("inexistente-config.txt"));
        if (!ausente.equals(defecto)) {
            throw new AssertionError("Un archivo inexistente debe regresar valores por defecto");
        }
        System.out.println("[VERDE] 1. ConfiguracionJuego.porDefecto() -> " + defecto);
    }

    private static void verificarArchivoProyecto() {
        ConfiguracionJuego actual = ConfiguracionJuego.cargar(Path.of("config.txt"));
        if (actual.vidasIniciales() != 3
                || actual.asteroidesIniciales() != 4
                || actual.municionAmetralladora() != 120) {
            throw new AssertionError("Se esperaba (3, 4, 120) desde config.txt, obtenido: " + actual);
        }
        System.out.println("[VERDE] 2. Lectura de config.txt -> " + actual);
    }

    private static void verificarToleranciaErrores() throws Exception {
        Path temporal = Files.createTempFile("config-prueba-", ".txt");
        try {
            Files.writeString(temporal,
                    "# Archivo de prueba con líneas inválidas\n"
                    + "\n"
                    + "entrada_sin_separador\n"
                    + "vidasIniciales=-5\n"
                    + "asteroidesIniciales=TEXTO\n"
                    + "municionAmetralladora=250\n");
            ConfiguracionJuego resultado = ConfiguracionJuego.cargar(temporal);
            if (resultado.vidasIniciales() != 1
                    || resultado.asteroidesIniciales() != 3
                    || resultado.municionAmetralladora() != 250) {
                throw new AssertionError("Falló tolerancia a errores | obtenido: " + resultado);
            }
            System.out.println("[VERDE] 3. Tolerancia a errores y mínimo de 1 -> " + resultado);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }
}
