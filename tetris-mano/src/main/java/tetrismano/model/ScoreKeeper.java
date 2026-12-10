package tetrismano.model;

/**
 * Puerto (interfaz) con el que el motor registra resultados y consulta el record,
 * sin saber si se guardan en CSV, en memoria o en otro sitio.
 */
public interface ScoreKeeper {
    /** @return el mejor puntaje conocido (0 si no hay ninguno). */
    int best();

    /** Registra el resultado de una partida. @return puesto en la tabla (1 = primero) o -1 si no entra. */
    int submit(String player, int score, int lines, int level);
}
