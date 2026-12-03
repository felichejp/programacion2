package inicio;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

/**
 * Verificador TDD (sin stack trace) para la Práctica 5:
 * Puntuación Diferencial, Comparable, Comparator, Persistencia CSV y Oleadas Progresivas.
 */
public final class InitTestPractica05 {

    public static void main(String[] args) {
        System.out.println("=== Tablero INIT-TEST (inicio) - Práctica 5 ===");
        int verdes = 0;
        int total = 7;

        TablaRanking ranking = new TablaRanking();

        if (ejecutarPaso("Paso 1: RegistroPuntuacion.compareTo y TablaRanking.top(n)", () -> {
            ranking.registrar(new RegistroPuntuacion("BETA", 250, 5));
            ranking.registrar(new RegistroPuntuacion("ALFA", 500, 8));
            ranking.registrar(new RegistroPuntuacion("GAMMA", 500, 12));
            ranking.registrar(new RegistroPuntuacion("DELTA", 120, 3));

            List<RegistroPuntuacion> top3 = ranking.top(3);
            if (top3.size() != 3) {
                throw new AssertionError("top(3) debía devolver 3 registros | obtenido: " + top3.size());
            }
            if (!top3.get(0).callsign().equals("ALFA")
                    || !top3.get(1).callsign().equals("GAMMA")
                    || !top3.get(2).callsign().equals("BETA")) {
                throw new AssertionError("Orden natural incorrecto (esperado ALFA(500), GAMMA(500), BETA(250)): " + top3);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 2: TablaRanking.ordenadosPor con Comparator", () -> {
            List<RegistroPuntuacion> porNombre = ranking.ordenadosPor(RegistroPuntuacion.POR_CALLSIGN);
            if (porNombre.size() != 4
                    || !porNombre.get(0).callsign().equals("ALFA")
                    || !porNombre.get(1).callsign().equals("BETA")
                    || !porNombre.get(2).callsign().equals("DELTA")
                    || !porNombre.get(3).callsign().equals("GAMMA")) {
                throw new AssertionError("POR_CALLSIGN debía ordenar ALFA, BETA, DELTA, GAMMA | obtenido: " + porNombre);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 3: Comparator POR_ASTEROIDES_DESTRUIDOS sin alterar orden natural ni límites de top()", () -> {
            List<RegistroPuntuacion> porDestruidos = ranking.ordenadosPor(RegistroPuntuacion.POR_ASTEROIDES_DESTRUIDOS);
            if (porDestruidos.size() != 4
                    || !porDestruidos.get(0).callsign().equals("GAMMA")
                    || !porDestruidos.get(1).callsign().equals("ALFA")
                    || !porDestruidos.get(2).callsign().equals("BETA")
                    || !porDestruidos.get(3).callsign().equals("DELTA")) {
                throw new AssertionError("POR_ASTEROIDES_DESTRUIDOS debía ordenar GAMMA(12), ALFA(8), BETA(5), DELTA(3)");
            }
            List<RegistroPuntuacion> naturalIntacto = ranking.top(10);
            if (!naturalIntacto.get(0).callsign().equals("ALFA")
                    || !naturalIntacto.get(1).callsign().equals("GAMMA")
                    || ! ranking.top(0).isEmpty()) {
                throw new AssertionError("ordenadosPor no debe mutar el orden natural interno y top(0) debe ser vacío");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 4: Búsqueda binaria con TablaRanking.buscarPorPuntos", () -> {
            int idx250 = ranking.buscarPorPuntos(250);
            int idx120 = ranking.buscarPorPuntos(120);
            int idx999 = ranking.buscarPorPuntos(999);
            if (idx250 != 2 || idx120 != 3 || idx999 >= 0) {
                throw new AssertionError("Búsqueda binaria incorrecta | esperado idx250=2, idx120=3, idx999<0 | obtenido: "
                        + idx250 + ", " + idx120 + ", " + idx999);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 5: RepositorioRankingArchivo.guardar y cargar con try-con-recursos", () -> {
            try {
                RepositorioRankingArchivo repo = new RepositorioRankingArchivo();
                Path inexistente = Files.createTempFile("ranking-no-existe-", ".csv");
                Files.deleteIfExists(inexistente);
                TablaRanking vacio = repo.cargar(inexistente);
                if (vacio == null || !vacio.top(10).isEmpty()) {
                    throw new AssertionError("Si el archivo no existe, cargar() debe devolver un TablaRanking vacío");
                }

                Path tempCsv = Files.createTempFile("ranking-p05-", ".csv");
                repo.guardar(tempCsv, ranking);
                TablaRanking cargado = repo.cargar(tempCsv);
                Files.deleteIfExists(tempCsv);

                List<RegistroPuntuacion> topCargado = cargado.top(10);
                if (topCargado.size() != 4
                        || !topCargado.get(0).equals(new RegistroPuntuacion("ALFA", 500, 8))
                        || !topCargado.get(3).equals(new RegistroPuntuacion("DELTA", 120, 3))) {
                    throw new AssertionError("El ranking cargado desde CSV no coincide con el guardado: " + topCargado);
                }
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage(), e);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 6: Tolerancia a líneas CSV corruptas (lineasInvalidasOmitidas = 3)", () -> {
            try {
                Path corrupto = Files.createTempFile("ranking-corrupto-", ".csv");
                Files.writeString(corrupto,
                        "callsign,puntos,asteroidesDestruidos\n"
                        + "ORION,900,15\n"
                        + "LINEA_SIN_COMAS\n"
                        + "NOVA,NO_NUMERICO,4\n"
                        + "   ,300,5\n"
                        + "VEGA,450,9\n");
                RepositorioRankingArchivo repo = new RepositorioRankingArchivo();
                TablaRanking cargado = repo.cargar(corrupto);
                Files.deleteIfExists(corrupto);

                if (repo.lineasInvalidasOmitidas() != 3 || cargado.top(10).size() != 2) {
                    throw new AssertionError("Esperaba omitir 3 líneas corruptas y cargar 2 válidas | omitidas="
                            + repo.lineasInvalidasOmitidas() + ", cargadas=" + cargado.top(10).size());
                }
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage(), e);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 7: Oleada progresiva al quedarse sin asteroides (Asteroide.avanzarOleadaSiVacia)", () -> {
            gamelab.graphics.GameImage imgGrande = gamelab.resources.Images.load("/sprites/asteroide-grande.png");
            List<Asteroide> activos = new java.util.ArrayList<>();
            int oleada = 1;
            oleada = Asteroide.avanzarOleadaSiVacia(oleada, activos, imgGrande);
            if (oleada != 2 || activos.size() != 4) {
                throw new AssertionError("Al vaciarse en oleada 1 debe avanzar a oleada 2 con 4 asteroides (2 + oleada) | oleada="
                        + oleada + ", size=" + activos.size());
            }
            int mismaOleada = Asteroide.avanzarOleadaSiVacia(oleada, activos, imgGrande);
            if (mismaOleada != 2 || activos.size() != 4) {
                throw new AssertionError("Si aún hay asteroides activos no debe avanzar de oleada");
            }
        })) {
            verdes++;
        }

        System.out.println("----------------------------------------");
        System.out.println("Resumen TDD: " + verdes + "/" + total + " pasos en VERDE.");
        if (verdes == total) {
            System.out.println("PASS: Práctica 5 verificada.");
        } else {
            System.out.println("Siguiente acción: resuelve el primer paso marcado en [ROJO] y vuelve a ejecutar.");
            System.exit(1);
        }
    }

    private static boolean ejecutarPaso(String titulo, Runnable prueba) {
        try {
            prueba.run();
            System.out.println("[VERDE] " + titulo);
            return true;
        } catch (Throwable e) {
            System.out.println("[ROJO]  " + titulo);
            System.out.println("        -> " + e.getMessage());
            return false;
        }
    }
}
