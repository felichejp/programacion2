package juego;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Guarda y carga el estado completo del juego en un archivo de texto UTF-8.
 * Usa formato "clave=valor" para poder leerlo facilmente y explicar que se guardo.
 */
public final class RepositorioEstado {

    /**
     * Escribe en disco los puntos, las banderas (pausado/gameOver) y la posicion/velocidad
     * del jugador, el objetivo y la pelota enemiga.
     */
    public void guardar(Path archivo, EstadoJuego estado) throws IOException {
        if (archivo == null || estado == null) {
            throw new IllegalArgumentException("El archivo y el estado son obligatorios");
        }
        try (BufferedWriter escritor = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            escribirLinea(escritor, "puntos", String.valueOf(estado.puntos()));
            escribirLinea(escritor, "pausado", String.valueOf(estado.pausado()));
            escribirLinea(escritor, "gameOver", String.valueOf(estado.gameOver()));
            escribirLinea(escritor, "jugadorX", String.valueOf(estado.jugadorX()));
            escribirLinea(escritor, "jugadorY", String.valueOf(estado.jugadorY()));
            escribirLinea(escritor, "jugVx", String.valueOf(estado.jugVx()));
            escribirLinea(escritor, "jugVy", String.valueOf(estado.jugVy()));
            escribirLinea(escritor, "objetivoX", String.valueOf(estado.objetivoX()));
            escribirLinea(escritor, "objetivoY", String.valueOf(estado.objetivoY()));
            escribirLinea(escritor, "objVx", String.valueOf(estado.objVx()));
            escribirLinea(escritor, "objVy", String.valueOf(estado.objVy()));
            escribirLinea(escritor, "enemigoX", String.valueOf(estado.enemigoX()));
            escribirLinea(escritor, "enemigoY", String.valueOf(estado.enemigoY()));
            escribirLinea(escritor, "enemVx", String.valueOf(estado.enemVx()));
            escribirLinea(escritor, "enemVy", String.valueOf(estado.enemVy()));
        }
    }

    /**
     * Carga el estado desde disco:
     * - Si el archivo no existe todavia, devuelve una partida nueva.
     * - Si existe pero tiene datos incompletos o invalidos, lanza IllegalArgumentException.
     */
    public EstadoJuego cargar(Path archivo) throws IOException {
        if (archivo == null) {
            throw new IllegalArgumentException("La ruta del archivo no puede ser null");
        }
        if (!Files.exists(archivo)) {
            return new EstadoJuego();
        }

        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        Map<String, String> datos = new HashMap<>();
        for (int i = 0; i < lineas.size(); i++) {
            String limpia = lineas.get(i).trim();
            // Quitamos el caracter BOM UTF-8 si el archivo fue editado manualmente en Windows.
            if (i == 0 && limpia.startsWith("\uFEFF")) {
                limpia = limpia.substring(1).trim();
            }
            if (limpia.isEmpty()) {
                continue;
            }
            int separador = limpia.indexOf('=');
            if (separador <= 0) {
                throw new IllegalArgumentException("Linea invalida en el archivo: " + limpia);
            }
            String clave = limpia.substring(0, separador).trim();
            String valor = limpia.substring(separador + 1).trim();
            datos.put(clave, valor);
        }

        int puntos = parsearEntero(obtenerObligatorio(datos, "puntos"), "puntos");
        boolean pausado = parsearBooleano(obtenerObligatorio(datos, "pausado"), "pausado");
        boolean gameOver = parsearBooleano(obtenerObligatorio(datos, "gameOver"), "gameOver");
        double jugadorX = parsearDouble(obtenerObligatorio(datos, "jugadorX"), "jugadorX");
        double jugadorY = parsearDouble(obtenerObligatorio(datos, "jugadorY"), "jugadorY");
        double jugVx = parsearDouble(obtenerObligatorio(datos, "jugVx"), "jugVx");
        double jugVy = parsearDouble(obtenerObligatorio(datos, "jugVy"), "jugVy");
        double objetivoX = parsearDouble(obtenerObligatorio(datos, "objetivoX"), "objetivoX");
        double objetivoY = parsearDouble(obtenerObligatorio(datos, "objetivoY"), "objetivoY");
        double objVx = parsearDouble(obtenerObligatorio(datos, "objVx"), "objVx");
        double objVy = parsearDouble(obtenerObligatorio(datos, "objVy"), "objVy");
        double enemigoX = parsearDouble(obtenerObligatorio(datos, "enemigoX"), "enemigoX");
        double enemigoY = parsearDouble(obtenerObligatorio(datos, "enemigoY"), "enemigoY");
        double enemVx = parsearDouble(obtenerObligatorio(datos, "enemVx"), "enemVx");
        double enemVy = parsearDouble(obtenerObligatorio(datos, "enemVy"), "enemVy");

        return new EstadoJuego(
                jugadorX, jugadorY, jugVx, jugVy,
                objetivoX, objetivoY, objVx, objVy,
                enemigoX, enemigoY, enemVx, enemVy,
                puntos, pausado, gameOver);
    }

    private static void escribirLinea(BufferedWriter escritor, String clave, String valor) throws IOException {
        escritor.write(clave + "=" + valor);
        escritor.newLine();
    }

    private static String obtenerObligatorio(Map<String, String> datos, String clave) {
        String valor = datos.get(clave);
        if (valor == null || valor.isEmpty()) {
            throw new IllegalArgumentException("Falta la clave obligatoria: " + clave);
        }
        return valor;
    }

    private static int parsearEntero(String texto, String campo) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Numero entero invalido en " + campo + ": " + texto);
        }
    }

    private static double parsearDouble(String texto, String campo) {
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Numero decimal invalido en " + campo + ": " + texto);
        }
    }

    private static boolean parsearBooleano(String texto, String campo) {
        if ("true".equalsIgnoreCase(texto)) {
            return true;
        }
        if ("false".equalsIgnoreCase(texto)) {
            return false;
        }
        throw new IllegalArgumentException("Booleano invalido en " + campo + ": " + texto);
    }
}
