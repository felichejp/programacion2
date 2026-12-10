package tetrismano.input;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Lanza el rastreador de manos ({@code tracker/hand_tracker.py}) como proceso hijo.
 *
 * <p>Orden para elegir el interprete de Python:
 * <ol>
 *   <li>la variable de entorno {@code TETRIS_PYTHON}, si esta definida;</li>
 *   <li>el entorno virtual del proyecto ({@code .venv/bin/python} o {@code .venv\Scripts\python.exe});</li>
 *   <li>{@code python3}, {@code python} y {@code py} del sistema.</li>
 * </ol>
 */
public final class TrackerLauncher {
    public static final String SCRIPT = "tracker/hand_tracker.py";

    private TrackerLauncher() { }

    /** Lista de interpretes a probar, en orden. */
    public static List<String> pythonCandidates(String envValue, Path projectDir) {
        if (envValue != null && !envValue.isBlank()) return List.of(envValue);
        List<String> out = new ArrayList<>();
        for (Path venv : List.of(projectDir.resolve(".venv/bin/python"), projectDir.resolve(".venv/Scripts/python.exe")))
            if (Files.exists(venv)) out.add(venv.toString());
        out.addAll(List.of("python3", "python", "py"));
        return out;
    }

    /**
     * Intenta lanzar el rastreador.
     * @return el proceso, o vacio si no se encontro el script o ningun Python funciono
     *         (el motivo se informa a {@code input.reportError}).
     */
    public static Optional<Process> launch(Path projectDir, int port, int camera, boolean preview, HandInput input) {
        Path script = projectDir.resolve(SCRIPT);
        if (!Files.exists(script)) {
            input.reportError("No encuentro " + SCRIPT);
            return Optional.empty();
        }
        for (String py : pythonCandidates(System.getenv("TETRIS_PYTHON"), projectDir)) {
            List<String> cmd = new ArrayList<>(List.of(py, script.toString(), String.valueOf(port), String.valueOf(camera)));
            if (preview) cmd.add("--preview");
            try {
                Process p = new ProcessBuilder(cmd).inheritIO().start();
                Runtime.getRuntime().addShutdownHook(new Thread(p::destroy));
                return Optional.of(p);
            } catch (IOException ignored) {
                // probar el siguiente candidato
            }
        }
        input.reportError("No pude lanzar Python (instala python3 + tracker/requirements.txt)");
        return Optional.empty();
    }
}
