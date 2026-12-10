package tetrismano.game;

/** Acciones de teclado, independientes de la libreria grafica (ver {@code GameLabControls}). */
public enum Action {
    /** Flecha izquierda. */ LEFT,
    /** Flecha derecha. */ RIGHT,
    /** Flecha arriba o X. */ ROTATE,
    /** Flecha abajo (caida rapida). */ DOWN,
    /** Espacio (caida instantanea). */ DROP,
    /** C o Shift (guardar pieza). */ HOLD,
    /** P. */ PAUSE,
    /** Enter. */ CONFIRM,
    /** Escape. */ BACK,
    /** G: guardar partida (en pausa). */ SAVE,
    /** C en el menu: continuar partida guardada. */ CONTINUE,
    /** T en el menu: tabla de puntajes. */ SCORES,
    /** I en el menu. */ PICK_LEFT,
    /** D en el menu. */ PICK_RIGHT,
    /** A en el menu. */ PICK_ANY
}
