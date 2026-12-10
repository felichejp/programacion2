package tetrismano.ui;

import gamelab.graphics.Color;

/** Colores de la interfaz y de las piezas. */
final class Palette {
    private Palette() { }

    /** Colores por {@code Tetromino.colorIndex()} (0 = vacio). */
    static final Color[] PIECES = {null,
        new Color(0, 200, 230), new Color(250, 210, 50), new Color(170, 80, 230),
        new Color(80, 210, 100), new Color(235, 70, 80), new Color(60, 110, 240),
        new Color(250, 150, 40)};

    static final Color BG = new Color(14, 15, 26), PANEL = new Color(26, 28, 46),
        PANEL_EDGE = new Color(60, 64, 100), BOARD = new Color(20, 21, 36),
        GRID = new Color(32, 34, 54), TEXT = new Color(235, 236, 245),
        MUTED = new Color(140, 144, 175), ACCENT = new Color(0, 220, 200),
        WARN = new Color(255, 120, 90), GOLD = PIECES[2], SELECTED = new Color(24, 60, 70),
        TARGET = new Color(30, 40, 62), OVERLAY = new Color(16, 17, 30),
        CAMERA_BG = new Color(12, 13, 22), CAMERA_GUIDE = new Color(36, 40, 64),
        DROP_ZONE = new Color(60, 36, 44), DROP_TEXT = new Color(150, 90, 100),
        INACTIVE_HAND = new Color(80, 84, 110);

    static Color darker(Color c, double f) {
        return new Color((int) (c.red() * f), (int) (c.green() * f), (int) (c.blue() * f));
    }

    static Color lighter(Color c, double f) {
        return new Color(c.red() + (int) ((255 - c.red()) * f), c.green() + (int) ((255 - c.green()) * f),
                c.blue() + (int) ((255 - c.blue()) * f));
    }
}
