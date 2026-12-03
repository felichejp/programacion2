import inicio.ConfiguracionJuego;
import java.nio.file.Files;
import java.nio.file.Path;

// =================================================================================
// === ARCHIVO EXTRA: RETO_CASA.java (Verificador del Reto para Casa Práctica 5) ===
// =================================================================================

/**
 * Ejecuta y demuestra exclusivamente el RETO PARA CASA de la Práctica 5:
 * Lectura de archivos clave=valor (config.txt) con {@link ConfiguracionJuego}.
 */
public final class RETO_CASA {

    public static void main(String[] args) throws Exception {
        System.out.println("=============================================================");
        System.out.println("===        VERIFICADOR DEL RETO PARA CASA (P05)           ===");
        System.out.println("=============================================================");

        // 1. Valores por defecto seguros (3, 3, 100) y archivo inexistente
        ConfiguracionJuego def = ConfiguracionJuego.porDefecto();
        if (def.vidasIniciales() != 3 || def.asteroidesIniciales() != 3 || def.municionAmetralladora() != 100) {
            throw new AssertionError("porDefecto() debe devolver (3, 3, 100) | obtenido: " + def);
        }
        Path noExiste = Path.of("archivo-que-no-existe-12345.txt");
        ConfiguracionJuego desdeInexistente = ConfiguracionJuego.cargar(noExiste);
        if (!desdeInexistente.equals(def)) {
            throw new AssertionError("Si el archivo no existe, cargar() debe devolver porDefecto()");
        }
        System.out.println("[VERDE] 1. ConfiguracionJuego.porDefecto() -> " + def);

        // 2. Lectura de config.txt real del proyecto
        Path configProyecto = Path.of("config.txt");
        ConfiguracionJuego cargada = ConfiguracionJuego.cargar(configProyecto);
        if (cargada.vidasIniciales() != 3
                || cargada.asteroidesIniciales() != 4
                || cargada.municionAmetralladora() != 120) {
            throw new AssertionError("config.txt debía cargar (3, 4, 120) | obtenido: " + cargada);
        }
        System.out.println("[VERDE] 2. Lectura de config.txt -> " + cargada);

        // 3. Tolerancia a comentarios (#), líneas vacías, líneas sin '=', errores numéricos y mínimo 1
        Path tempCorrupto = Files.createTempFile("config-reto-casa-", ".txt");
        Files.writeString(tempCorrupto,
                "# Comentario inicial\n"
                + "\n"
                + "linea_sin_signo_igual\n"
                + "vidasIniciales=-5\n"
                + "asteroidesIniciales=NO_ES_NUMERO\n"
                + "municionAmetralladora=250\n");
        ConfiguracionJuego tolerante = ConfiguracionJuego.cargar(tempCorrupto);
        Files.deleteIfExists(tempCorrupto);

        if (tolerante.vidasIniciales() != 1
                || tolerante.asteroidesIniciales() != 3
                || tolerante.municionAmetralladora() != 250) {
            throw new AssertionError("Fallo en tolerancia a errores | esperado (1, 3, 250), obtenido: " + tolerante);
        }
        System.out.println("[VERDE] 3. Tolerancia a errores y mínimo de 1 -> " + tolerante);
        System.out.println("=============================================================");
        System.out.println("=== PASS: RETO PARA CASA (ConfiguracionJuego) VERIFICADO  ===");
        System.out.println("=============================================================");
    }
}
