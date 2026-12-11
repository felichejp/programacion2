import gamelab.input.Key;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Registro inmutable que almacena y persiste la configuración del jugador
 * (identificador, vidas iniciales y mapeo de teclas) en formato clave=valor (.properties).
 */
public record ConfiguracionJuego(
        String callsign,
        int vidasIniciales,
        Key teclaIzquierda,
        Key teclaDerecha,
        Key teclaArriba,
        Key teclaAbajo,
        Key teclaDisparo,
        Key teclaPausa) {

    /** Constructor compacto que sanea valores nulos o fuera de rango con valores seguros. */
    public ConfiguracionJuego {
        callsign = (callsign != null && ValidadorJugador.esCallsignValido(callsign)) ? callsign : "JUG-01";
        vidasIniciales = Math.max(1, Math.min(9, vidasIniciales));
        teclaIzquierda = (teclaIzquierda != null) ? teclaIzquierda : Key.LEFT;
        teclaDerecha = (teclaDerecha != null) ? teclaDerecha : Key.RIGHT;
        teclaArriba = (teclaArriba != null) ? teclaArriba : Key.UP;
        teclaAbajo = (teclaAbajo != null) ? teclaAbajo : Key.DOWN;
        teclaDisparo = (teclaDisparo != null) ? teclaDisparo : Key.SPACE;
        teclaPausa = (teclaPausa != null) ? teclaPausa : Key.P;
    }

    /** Devuelve la configuración estándar estilo recreativa. */
    public static ConfiguracionJuego porDefecto() {
        return new ConfiguracionJuego(
                "JUG-01",
                GameConstants.INITIAL_LIVES,
                Key.LEFT, Key.RIGHT, Key.UP, Key.DOWN,
                Key.SPACE, Key.P
        );
    }

    /** Guarda las preferencias en un archivo de propiedades UTF-8. */
    public void guardar(Path archivo) throws IOException {
        if (archivo.getParent() != null) {
            Files.createDirectories(archivo.getParent());
        }
        try (BufferedWriter w = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            w.write("# Configuracion Centipede-Java");
            w.newLine();
            w.write("callsign=" + callsign); w.newLine();
            w.write("vidasIniciales=" + vidasIniciales); w.newLine();
            w.write("teclaIzquierda=" + teclaIzquierda.name()); w.newLine();
            w.write("teclaDerecha=" + teclaDerecha.name()); w.newLine();
            w.write("teclaArriba=" + teclaArriba.name()); w.newLine();
            w.write("teclaAbajo=" + teclaAbajo.name()); w.newLine();
            w.write("teclaDisparo=" + teclaDisparo.name()); w.newLine();
            w.write("teclaPausa=" + teclaPausa.name()); w.newLine();
        }
    }

    /** Carga la configuración desde disco o devuelve porDefecto() si el archivo no existe. */
    public static ConfiguracionJuego cargar(Path archivo) {
        if (archivo == null || !Files.exists(archivo)) {
            return porDefecto();
        }
        ConfiguracionJuego def = porDefecto();
        String callsign = def.callsign();
        int vidas = def.vidasIniciales();
        Key izq = def.teclaIzquierda();
        Key der = def.teclaDerecha();
        Key arr = def.teclaArriba();
        Key aba = def.teclaAbajo();
        Key disp = def.teclaDisparo();
        Key pausa = def.teclaPausa();

        try (BufferedReader r = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = r.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#") || !linea.contains("=")) continue;
                String[] p = linea.split("=", 2);
                String k = p[0].trim();
                String v = p[1].trim();
                switch (k) {
                    case "callsign" -> callsign = v.toUpperCase(Locale.ROOT);
                    case "vidasIniciales" -> {
                        try { vidas = Integer.parseInt(v); } catch (NumberFormatException ignored) {}
                    }
                    case "teclaIzquierda" -> izq = parseKey(v, izq);
                    case "teclaDerecha" -> der = parseKey(v, der);
                    case "teclaArriba" -> arr = parseKey(v, arr);
                    case "teclaAbajo" -> aba = parseKey(v, aba);
                    case "teclaDisparo" -> disp = parseKey(v, disp);
                    case "teclaPausa" -> pausa = parseKey(v, pausa);
                }
            }
        } catch (IOException ignored) {
            return def;
        }
        return new ConfiguracionJuego(callsign, vidas, izq, der, arr, aba, disp, pausa);
    }

    /** Convierte el nombre de una tecla a su constante Key sin lanzar excepción si es inválida. */
    private static Key parseKey(String nombre, Key fallback) {
        try {
            return Key.valueOf(nombre.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}