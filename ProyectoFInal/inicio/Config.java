package inicio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Valores del juego leidos de config.txt (lineas clave=valor).
 * Si falta el archivo o un valor es invalido, se usa el valor por defecto.
 */
public class Config {
    public static final String ARCHIVO = "config.txt";

    // Debe declararse antes que las constantes porque se usa para calcularlas
    private static final Map<String, String> CONF = cargarArchivo(Path.of(ARCHIVO));

    public static final int WIDTH = leerEntero(CONF, "ancho", 1520, 400, 3840);
    public static final int HEIGHT = leerEntero(CONF, "alto", 800, 300, 2160);

    public static final int VIDAS_MAX = leerEntero(CONF, "vidas_max", 5, 1, 99);
    public static final int VIDAS_INICIALES =
            leerEntero(CONF, "vidas_iniciales", Math.min(3, VIDAS_MAX), 1, VIDAS_MAX);

    public static final double RADIO_DEFAULD = leerDecimal(CONF, "radio_player", 20, 1, 200);

    public static final double VELOCIDAD_DEFAULD = leerDecimal(CONF, "velocidad_player", 10.0, 1, 50);

    public static final int DIRECCION_POSITIVA = 1;
    public static final int DIRECCION_NEGATIVA = -1;

    // Frames por segundo: todos los tiempos se guardan en frames (segundos * SEGUNDO)
    public static final double SEGUNDO = 60;

    public static final int ESCUDOS_MAX = leerEntero(CONF, "escudos_max", 5, 1, 99);
    public static final int ESCUDOS_INICIALES =
            leerEntero(CONF, "escudos_iniciales", Math.min(1, ESCUDOS_MAX), 0, ESCUDOS_MAX);

    public static final double RADIO_CONSUMIBLE = 12;

    public static final double TIEMPO_ENTRE_CONSUMIBLES = leerEntero(CONF, "tiempo_consumible", 8, 1, 120) * SEGUNDO;

    public static final double DURACION_CONSUMIBLE = leerEntero(CONF, "duracion_consumible", 6, 1, 60) * SEGUNDO;

    public static final int CONSUMIBLES_MAX = leerEntero(CONF, "consumibles_max", 3, 1, 20);

    public static final double TIEMPO_OLEADA = leerEntero(CONF, "tiempo_oleada", 5, 1, 60) * SEGUNDO;

    public static final int OLEADA_MIN = leerEntero(CONF, "oleada_min", 2, 1, 20);
    public static final int OLEADA_MAX = leerEntero(CONF, "oleada_max", Math.max(4, OLEADA_MIN), OLEADA_MIN, 20);

    public static final int ENEMIGOS_MAX = leerEntero(CONF, "enemigos_max", 25, 1, 200);

    public static final double PROB_ENEMIGO_MOVIL = leerDecimal(CONF, "prob_enemigo_movil", 0.75, 0, 1);

    public static final double TIEMPO_DE_APARICION = leerEntero(CONF, "tiempo_aparicion", 3, 1, 30) * SEGUNDO;

    public static final double TIEMPO_ESCUDO = leerEntero(CONF, "tiempo_escudo", 3, 0, 30) * SEGUNDO;

    private Config(){}

    /** Lee lineas clave=valor; omite vacias, comentarios (#) y lineas sin "=". Mapa vacio si no se puede leer. */
    static Map<String, String> cargarArchivo(Path ruta) {
        Map<String, String> valores = new HashMap<>();
        if (ruta == null || !Files.isRegularFile(ruta)) {
            return valores;
        }
        try {
            for (String linea : Files.readAllLines(ruta, StandardCharsets.UTF_8)) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                int igual = linea.indexOf('=');
                if (igual <= 0) {
                    continue;
                }
                valores.put(linea.substring(0, igual).trim(), linea.substring(igual + 1).trim());
            }
        } catch (IOException e) {
            System.err.println("[Config] No se pudo leer " + ruta + " (" + e.getMessage()
                    + "). Se usan los valores por defecto.");
            return new HashMap<>();
        }
        return valores;
    }

    /** Devuelve el valor si es un entero entre min y max; si no, porDefecto. */
    static int leerEntero(Map<String, String> valores, String clave, int porDefecto, int min, int max) {
        String texto = valores.get(clave);
        if (texto == null) {
            return porDefecto;
        }
        try {
            int valor = Integer.parseInt(texto);
            if (valor < min || valor > max) {
                advertir(clave, texto, porDefecto, "fuera del rango " + min + " a " + max);
                return porDefecto;
            }
            return valor;
        } catch (NumberFormatException e) {
            advertir(clave, texto, porDefecto, "no es un numero entero");
            return porDefecto;
        }
    }

    /** Devuelve el valor si es un decimal entre min y max; si no, porDefecto. */
    static double leerDecimal(Map<String, String> valores, String clave, double porDefecto, double min, double max) {
        String texto = valores.get(clave);
        if (texto == null) {
            return porDefecto;
        }
        try {
            double valor = Double.parseDouble(texto);
            if (Double.isNaN(valor) || valor < min || valor > max) {
                advertir(clave, texto, porDefecto, "fuera del rango " + min + " a " + max);
                return porDefecto;
            }
            return valor;
        } catch (NumberFormatException e) {
            advertir(clave, texto, porDefecto, "no es un numero");
            return porDefecto;
        }
    }

    private static void advertir(String clave, String texto, Object porDefecto, String motivo) {
        System.err.println("[Config] " + clave + "=" + texto + " " + motivo + ". Se usa " + porDefecto + ".");
    }

    public static void main(String[] args) {
    }
}
