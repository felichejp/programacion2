package tetrismano.config;

import java.nio.file.Path;

/**
 * Opciones de la linea de comandos.
 *
 * @param port        puerto UDP local por el que llegan las manos
 * @param cameraIndex indice de la camara para OpenCV
 * @param camera      {@code false} para jugar solo con teclado (no lanza Python)
 * @param preview     abrir ventana de depuracion de la camara (Python)
 * @param scoresFile  CSV de mejores puntajes
 * @param saveFile    archivo de partida guardada
 * @param playerName  nombre para la tabla de puntajes
 * @param help        mostrar ayuda y salir
 */
public record AppConfig(int port, int cameraIndex, boolean camera, boolean preview,
                        Path scoresFile, Path saveFile, String playerName, boolean help) {

    public static AppConfig parse(String... args) {
        int port = 5005, cam = 0;
        boolean camera = true, preview = false, help = false;
        Path scores = Path.of("puntajes.csv"), save = Path.of("partida.sav");
        String name = "Jugador";
        for (int i = 0; i < args.length; i++) {
            String a = args[i];
            switch (a) {
                case "--port" -> port = intArg(args, ++i, a, 1, 65535);
                case "--camera" -> cam = intArg(args, ++i, a, 0, 99);
                case "--no-camera" -> camera = false;
                case "--preview" -> preview = true;
                case "--scores" -> scores = Path.of(value(args, ++i, a));
                case "--save" -> save = Path.of(value(args, ++i, a));
                case "--name" -> name = value(args, ++i, a);
                case "-h", "--help" -> help = true;
                default -> throw new IllegalArgumentException("Opcion desconocida: " + a + "\n" + usage());
            }
        }
        return new AppConfig(port, cam, camera, preview, scores, save, name, help);
    }

    private static String value(String[] args, int i, String opt) {
        if (i >= args.length) throw new IllegalArgumentException("Falta el valor de " + opt);
        return args[i];
    }

    private static int intArg(String[] args, int i, String opt, int min, int max) {
        String v = value(args, i, opt);
        try {
            int n = Integer.parseInt(v);
            if (n < min || n > max) throw new IllegalArgumentException(opt + " debe estar entre " + min + " y " + max);
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(opt + " necesita un numero: " + v);
        }
    }

    public static String usage() {
        return """
            Uso: ./run.sh [opciones]
              --name NOMBRE     nombre para la tabla de puntajes (por defecto: Jugador)
              --no-camera       jugar solo con teclado (no lanza el rastreador de manos)
              --camera N        indice de la camara (por defecto 0)
              --preview         ventana de depuracion con la imagen de la camara
              --port N          puerto UDP local (por defecto 5005)
              --scores ARCHIVO  CSV de mejores puntajes (por defecto puntajes.csv)
              --save ARCHIVO    archivo de partida guardada (por defecto partida.sav)
              -h, --help        mostrar esta ayuda""";
    }
}
