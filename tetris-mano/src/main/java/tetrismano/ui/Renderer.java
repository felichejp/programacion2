package tetrismano.ui;

import static tetrismano.ui.Palette.*;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import java.time.format.DateTimeFormatter;
import java.util.List;
import tetrismano.game.GameController;
import tetrismano.game.PlayMode;
import tetrismano.input.Gesture;
import tetrismano.input.Hand;
import tetrismano.input.HandMapping;
import tetrismano.input.HandSource;
import tetrismano.input.Side;
import tetrismano.model.GameState;
import tetrismano.model.Piece;
import tetrismano.model.TetrisEngine;
import tetrismano.model.Tetromino;
import tetrismano.persistence.HighScores;
import tetrismano.persistence.ScoreEntry;

/** Dibuja todo el juego con GameLab. Solo lee el estado; nunca lo modifica. */
final class Renderer {
    static final int W = 780, H = 700;
    static final int CELL = 30, OX = 160, OY = 70;          // tablero
    static final int LX = 20, LW = 120;                      // columna izquierda
    static final int RX = 490, RW = 270;                     // columna derecha
    private static final int COLS = TetrisEngine.COLS, ROWS = TetrisEngine.ROWS;
    private static final int[][] BONES = {{0, 1}, {1, 2}, {2, 3}, {3, 4}, {0, 5}, {5, 6}, {6, 7}, {7, 8}, {5, 9},
        {9, 10}, {10, 11}, {11, 12}, {9, 13}, {13, 14}, {14, 15}, {15, 16}, {13, 17}, {17, 18}, {18, 19},
        {19, 20}, {0, 17}};
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yy");

    private final GameController ctl;
    private final HighScores scores;

    Renderer(GameController ctl, HighScores scores) {
        this.ctl = ctl;
        this.scores = scores;
    }

    private TetrisEngine engine() { return ctl.engine(); }

    void draw(GameCanvas cv) {
        cv.clear(BG);
        if (engine().state() == GameState.MENU) drawMenu(cv);
        else drawGame(cv);
        drawMessage(cv);
    }

    // ================================================================== partida

    private void drawGame(GameCanvas cv) {
        TetrisEngine e = engine();
        cv.setColor(ACCENT);
        cv.drawText("TETRIS", OX, 50, 30);
        cv.setColor(TEXT);
        cv.drawText("MANO", OX + 112, 50, 30);
        cv.setColor(MUTED);
        cv.drawText("Mano: " + ctl.mode().label() + "   ·   " + e.playerName(), OX + 220, 48, 13);

        drawHold(cv, LX, OY);
        drawKeyHelp(cv, LX, 196);
        drawBoard(cv);
        drawNext(cv, RX, OY);
        drawStats(cv, RX, 235);
        panel(cv, RX, 380, RW, 192, "CÁMARA");
        drawCamera(cv, RX + 10, 402, RW - 20, 150);
        drawStatus(cv, RX, 586);

        if (e.popupTimer() > 0) {
            int y = OY + 230 - (80 - e.popupTimer()) / 3;
            cv.setColor(e.popupTimer() % 10 < 5 ? Color.WHITE : GOLD);
            centerText(cv, e.popup(), OX + COLS * CELL / 2.0, y, 34);
        }
        if (e.state() == GameState.PAUSED) {
            if (e.isAutoPaused()) {
                String who = ctl.mode().hint();
                overlay(cv, "¿Y TU MANO?", ("Muestra tu mano " + who).trim(),
                        "P = seguir · G = guardar partida · ESC = menú");
            } else {
                overlay(cv, "PAUSA", "P / pinza para seguir", "G = guardar partida · ESC = menú");
            }
        }
        if (e.state() == GameState.GAME_OVER) {
            String rank = e.isNewRecord() ? "  ¡RÉCORD!" : e.lastRank() > 0 ? "  (puesto #" + e.lastRank() + ")" : "";
            overlay(cv, "FIN DEL JUEGO", "Puntos: " + String.format("%,d", e.score()) + rank,
                    "Pinza o ENTER = otra vez · ESC = menú");
        }
    }

    private void drawBoard(GameCanvas cv) {
        TetrisEngine e = engine();
        int bw = COLS * CELL, bh = ROWS * CELL;
        cv.setColor(PANEL_EDGE);
        cv.fillRectangle(OX - 4, OY - 4, bw + 8, bh + 8);
        cv.setColor(BOARD);
        cv.fillRectangle(OX, OY, bw, bh);

        int target = ctl.targetColumn();                       // franja a la que apunta la mano
        if (target >= 0) {
            cv.setColor(TARGET);
            cv.fillRectangle(OX + target * CELL, OY, e.current().width() * CELL, bh);
        }
        cv.setColor(GRID);
        for (int x = 1; x < COLS; x++) cv.drawLine(OX + x * CELL, OY, OX + x * CELL, OY + bh);
        for (int y = 1; y < ROWS; y++) cv.drawLine(OX, OY + y * CELL, OX + bw, OY + y * CELL);

        List<Integer> clearing = e.clearingRows();
        for (int y = 0; y < ROWS; y++) {
            boolean flashing = e.state() == GameState.CLEARING && clearing.contains(y);
            for (int x = 0; x < COLS; x++) {
                int v = e.board().get(x, y);
                if (v == 0) continue;
                if (flashing) {
                    int c = (e.clearTimer() / 3) % 2 == 0 ? 255 : 200;
                    cv.setColor(new Color(c, c, c));
                    cv.fillRectangle(OX + x * CELL + 1, OY + y * CELL + 1, CELL - 2, CELL - 2);
                } else {
                    block(cv, OX + x * CELL, OY + y * CELL, CELL, PIECES[v]);
                }
            }
        }
        if (e.state() == GameState.PLAYING || e.state() == GameState.PAUSED) {
            Color col = PIECES[e.current().type().colorIndex()];
            cv.setColor(darker(col, 0.55));                    // pieza fantasma
            for (int[] c : e.ghost().absoluteCells()) if (c[1] >= 0) {
                cv.drawRectangle(OX + c[0] * CELL + 2, OY + c[1] * CELL + 2, CELL - 4, CELL - 4);
                cv.drawRectangle(OX + c[0] * CELL + 3, OY + c[1] * CELL + 3, CELL - 6, CELL - 6);
            }
            for (int[] c : e.current().absoluteCells())
                if (c[1] >= 0) block(cv, OX + c[0] * CELL, OY + c[1] * CELL, CELL, col);
        }
    }

    private void drawHold(GameCanvas cv, int x, int y) {
        panel(cv, x, y, LW, 110, "GUARDADA [C]");
        Tetromino held = engine().held();
        if (held == null) {
            cv.setColor(MUTED);
            centerText(cv, "vacía", x + LW / 2.0, y + 66, 12);
            return;
        }
        int c = 20;
        Piece p = Piece.spawn(held, COLS);
        Color col = engine().canHold() ? PIECES[held.colorIndex()] : darker(PIECES[held.colorIndex()], 0.5);
        shape(cv, p, x + LW / 2.0 - p.width() * c / 2.0, y + 62 - p.height() * c / 2.0, c, col);
    }

    private void drawKeyHelp(GameCanvas cv, int x, int y) {
        panel(cv, x, y, LW, 250, "TECLADO");
        String[][] rows = {{"← →", "mover"}, {"↑ / X", "rotar"}, {"↓", "bajar"}, {"ESPACIO", "soltar"},
            {"C", "guardar pieza"}, {"P", "pausa"}, {"G", "guardar partida"}, {"ESC", "menú"}};
        for (int i = 0; i < rows.length; i++) {
            cv.setColor(TEXT);
            cv.drawText(rows[i][0], x + 10, y + 42 + i * 26, 11);
            cv.setColor(MUTED);
            cv.drawText(rows[i][1], x + 10, y + 55 + i * 26, 10);
        }
    }

    private void drawNext(GameCanvas cv, int x, int y) {
        panel(cv, x, y, RW, 150, "SIGUIENTE");
        Piece first = Piece.spawn(engine().next(0), COLS);
        int c = 24;
        shape(cv, first, x + RW / 2.0 - first.width() * c / 2.0, y + 50 - (first.height() - 2) * c / 2.0, c,
                PIECES[first.type().colorIndex()]);
        for (int i = 1; i <= 2; i++) {
            Piece t = Piece.spawn(engine().next(i), COLS);
            int sc = 14;
            double cx = x + RW / 2.0 + (i == 1 ? -60 : 60);
            shape(cv, t, cx - t.width() * sc / 2.0, y + 112, sc, PIECES[t.type().colorIndex()]);
        }
    }

    private void drawStats(GameCanvas cv, int x, int y) {
        TetrisEngine e = engine();
        panel(cv, x, y, RW, 132, "PUNTOS");
        cv.setColor(TEXT);
        cv.drawText(String.format("%,d", e.score()), x + 14, y + 58, 30);
        String[][] rows = {{"NIVEL", "" + e.level()}, {"LÍNEAS", "" + e.lines()},
            {"RÉCORD", String.format("%,d", Math.max(e.record(), e.score()))}};
        for (int i = 0; i < 3; i++) {
            double cx = x + 14 + i * 85;
            cv.setColor(MUTED);
            cv.drawText(rows[i][0], cx, y + 92, 11);
            cv.setColor(i == 2 ? GOLD : TEXT);
            cv.drawText(rows[i][1], cx, y + 116, 18);
        }
    }

    private void drawStatus(GameCanvas cv, int x, int y) {
        Hand active = ctl.activeHand();
        String g = active == null ? "" : switch (ctl.stableGesture()) {
            case PINCH -> "  ·  PINZA";
            case FIST -> "  ·  PUÑO";
            default -> "";
        };
        cv.setColor(active != null ? ACCENT : (ctl.hands().trackerAlive() ? WARN : MUTED));
        String who = ctl.mode() == PlayMode.ANY ? "una mano" : "tu mano " + ctl.mode().hint();
        cv.drawText(active != null ? "● Mano detectada" + g : "○ Muestra " + who, x, y + 4, 13);
        cv.setColor(MUTED);
        cv.drawText("Mover la mano  →  mover pieza", x, y + 28, 12);
        cv.drawText("Pinza  →  rotar      Puño  →  soltar", x, y + 46, 12);
        cv.drawText("Mano abajo  →  bajar rápido", x, y + 64, 12);
    }

    /** Dibuja el esqueleto de las manos que ve MediaPipe, como si fuera la vista de la camara. */
    private void drawCamera(GameCanvas cv, double x, double y, double w, double h) {
        HandSource hs = ctl.hands();
        cv.setColor(CAMERA_BG);
        cv.fillRectangle(x, y, w, h);
        cv.setColor(CAMERA_GUIDE);
        cv.drawLine(x + HandMapping.RANGE_MIN * w, y, x + HandMapping.RANGE_MIN * w, y + h);
        cv.drawLine(x + HandMapping.RANGE_MAX * w, y, x + HandMapping.RANGE_MAX * w, y + h);
        cv.setColor(DROP_ZONE);
        cv.fillRectangle(x, y + HandMapping.SOFT_DROP_Y * h, w, (1 - HandMapping.SOFT_DROP_Y) * h);
        cv.setColor(DROP_TEXT);
        cv.drawText("bajar rápido", x + 6, y + h - 6, 10);

        if (!hs.trackerAlive()) {
            cv.setColor(WARN);
            String err = hs.error();
            centerText(cv, err != null ? "Sin cámara" : "Iniciando cámara...", x + w / 2, y + h / 2 - 4, 14);
            if (err != null) {
                cv.setColor(MUTED);
                centerText(cv, shorten(err, 38), x + w / 2, y + h / 2 + 16, 10);
            }
            return;
        }
        Hand active = ctl.activeHand();
        boolean menu = engine().state() == GameState.MENU;
        for (Side side : Side.values()) {
            Hand hd = hs.hand(side);
            if (hd == null) continue;
            boolean isActive = menu || (active != null && hd.side() == active.side());
            Color col = isActive ? ACCENT : INACTIVE_HAND;
            if (isActive && hd.gesture() == Gesture.PINCH) col = GOLD;
            if (isActive && hd.gesture() == Gesture.FIST) col = WARN;
            skeleton(cv, hd, x, y, w, h, col);
            cv.setColor(col);
            cv.drawText(side == Side.LEFT ? "IZQ" : "DER", clamp(x + hd.x(0) * w - 10, x + 2, x + w - 26),
                    clamp(y + hd.y(0) * h + 16, y + 12, y + h - 2), 11);
        }
    }

    private void skeleton(GameCanvas cv, Hand hd, double x, double y, double w, double h, Color col) {
        cv.setColor(col);
        for (int[] b : BONES) {
            double x1 = x + hd.x(b[0]) * w, y1 = y + hd.y(b[0]) * h, x2 = x + hd.x(b[1]) * w, y2 = y + hd.y(b[1]) * h;
            if (inside(x1, y1, x, y, w, h) && inside(x2, y2, x, y, w, h)) cv.drawLine(x1, y1, x2, y2);
        }
        for (int i : new int[]{4, 8, 12, 16, 20}) {
            double px = x + hd.x(i) * w, py = y + hd.y(i) * h;
            if (inside(px, py, x, y, w, h)) cv.fillCircle(px, py, 3);
        }
    }

    // ================================================================== menu

    private void drawMenu(GameCanvas cv) {
        cv.setColor(ACCENT);
        centerText(cv, "TETRIS MANO", W / 2.0, 110, 52);
        cv.setColor(MUTED);
        centerText(cv, "Juega con tu mano usando la cámara (MediaPipe)", W / 2.0, 145, 15);

        Tetromino[] all = Tetromino.values();
        for (int i = 0; i < all.length; i++) {
            Piece p = Piece.spawn(all[i], COLS);
            shape(cv, p, 128 + i * 76, 175 + (i % 2) * 14, 14, PIECES[all[i].colorIndex()]);
        }

        cv.setColor(TEXT);
        centerText(cv, "¿Con qué mano quieres jugar?", W / 2.0, 262, 20);
        String[] keys = {"I", "D", "A"};
        String[] desc = {"mano izquierda", "mano derecha", "la que veas"};
        PlayMode[] modes = PlayMode.values();
        for (int i = 0; i < modes.length; i++) {
            int bx = 120 + i * 185, by = 285, bw = 170, bh = 104;
            boolean sel = i == ctl.menu().index();
            cv.setColor(sel ? SELECTED : PANEL);
            cv.fillRectangle(bx, by, bw, bh);
            cv.setColor(sel ? ACCENT : PANEL_EDGE);
            cv.drawRectangle(bx, by, bw, bh);
            if (sel) cv.drawRectangle(bx + 1, by + 1, bw - 2, bh - 2);
            cv.setColor(sel ? TEXT : MUTED);
            centerText(cv, modes[i].label().toUpperCase(), bx + bw / 2.0, by + 42, 19);
            cv.setColor(MUTED);
            centerText(cv, desc[i], bx + bw / 2.0, by + 66, 12);
            centerText(cv, "[" + keys[i] + "]", bx + bw / 2.0, by + 90, 12);
            if (sel && ctl.menu().progress() > 0) {             // barra de carga de la pinza
                cv.setColor(GOLD);
                cv.fillRectangle(bx, by + bh - 4, bw * ctl.menu().progress(), 4);
            }
        }
        cv.setColor(TEXT);
        centerText(cv, "Haz PINZA con la mano que quieras usar (las dos = cualquiera)", W / 2.0, 414, 14);
        cv.setColor(MUTED);
        centerText(cv, "o elige con ← → / I D A y pulsa ENTER   ·   ESC = salir", W / 2.0, 434, 12);
        cv.setColor(ctl.hasSavedGame() ? GOLD : MUTED);
        centerText(cv, (ctl.hasSavedGame() ? "C = continuar partida guardada   ·   " : "")
                + "T = " + (ctl.showingScores() ? "ver cámara" : "mejores puntajes"), W / 2.0, 454, 12);

        if (ctl.showingScores()) drawScoreTable(cv, W / 2 - 190, 466, 380, 186);
        else {
            panel(cv, W / 2 - 150, 466, 300, 200, "CÁMARA");
            drawCamera(cv, W / 2.0 - 140, 488, 280, 168);
        }
    }

    private void drawScoreTable(GameCanvas cv, double x, double y, double w, double h) {
        panel(cv, x, y, w, h, "MEJORES PUNTAJES");
        List<ScoreEntry> list = scores.entries();
        if (list.isEmpty()) {
            cv.setColor(MUTED);
            centerText(cv, "Aún no hay puntajes: ¡juega una partida!", x + w / 2, y + h / 2, 13);
            return;
        }
        double[] cols = {x + 14, x + 44, x + 190, x + 270, x + 316};
        String[] head = {"#", "NOMBRE", "PUNTOS", "LÍN.", "FECHA"};
        cv.setColor(MUTED);
        for (int i = 0; i < head.length; i++) cv.drawText(head[i], cols[i], y + 36, 10);
        for (int i = 0; i < list.size(); i++) {
            ScoreEntry s = list.get(i);
            double ry = y + 52 + i * 13.5;
            cv.setColor(i == 0 ? GOLD : TEXT);
            cv.drawText(String.valueOf(i + 1), cols[0], ry, 11);
            cv.drawText(shorten(s.name(), 16), cols[1], ry, 11);
            cv.drawText(String.format("%,d", s.score()), cols[2], ry, 11);
            cv.drawText(String.valueOf(s.lines()), cols[3], ry, 11);
            cv.setColor(MUTED);
            cv.drawText(s.date().format(DATE), cols[4], ry, 10);
        }
    }

    // ================================================================== utilidades

    private void drawMessage(GameCanvas cv) {
        String m = ctl.message();
        if (m.isEmpty()) return;
        double width = m.length() * 14 * 0.56 + 30;
        cv.setColor(PANEL_EDGE);
        cv.fillRectangle(W / 2.0 - width / 2 - 2, H - 34, width + 4, 28);
        cv.setColor(OVERLAY);
        cv.fillRectangle(W / 2.0 - width / 2, H - 32, width, 24);
        cv.setColor(ACCENT);
        centerText(cv, m, W / 2.0, H - 15, 14);
    }

    private void overlay(GameCanvas cv, String title, String line1, String line2) {
        double bx = OX + 10, by = OY + 220, bw = COLS * CELL - 20, bh = 150;
        cv.setColor(PANEL_EDGE);
        cv.fillRectangle(bx - 2, by - 2, bw + 4, bh + 4);
        cv.setColor(OVERLAY);
        cv.fillRectangle(bx, by, bw, bh);
        double cx = OX + COLS * CELL / 2.0;
        cv.setColor(engine().state() == GameState.GAME_OVER ? WARN : ACCENT);
        centerText(cv, title, cx, by + 50, 28);
        cv.setColor(TEXT);
        centerText(cv, line1, cx, by + 88, 14);
        cv.setColor(MUTED);
        centerText(cv, line2, cx, by + 118, 11);
    }

    private static void panel(GameCanvas cv, double x, double y, double w, double h, String title) {
        cv.setColor(PANEL);
        cv.fillRectangle(x, y, w, h);
        cv.setColor(PANEL_EDGE);
        cv.drawRectangle(x, y, w, h);
        cv.setColor(MUTED);
        cv.drawText(title, x + 12, y + 18, 11);
    }

    private static void shape(GameCanvas cv, Piece p, double x, double y, int c, Color col) {
        for (int[] cell : p.cells()) block(cv, x + cell[0] * c, y + cell[1] * c, c, col);
    }

    /** Bloque con relieve: borde claro arriba/izquierda y oscuro abajo/derecha. */
    private static void block(GameCanvas cv, double x, double y, double s, Color col) {
        double b = Math.max(2, s / 8);
        cv.setColor(darker(col, 0.55));
        cv.fillRectangle(x + 1, y + 1, s - 2, s - 2);
        cv.setColor(lighter(col, 0.45));
        cv.fillRectangle(x + 1, y + 1, s - 2 - b, s - 2 - b);
        cv.setColor(col);
        cv.fillRectangle(x + 1 + b, y + 1 + b, s - 2 - 2 * b, s - 2 - 2 * b);
    }

    private static void centerText(GameCanvas cv, String t, double cx, double y, int size) {
        cv.drawText(t, cx - t.length() * size * 0.28, y, size);     // ancho aproximado de SansSerif
    }

    private static boolean inside(double px, double py, double x, double y, double w, double h) {
        return px >= x && px <= x + w && py >= y && py <= y + h;
    }

    private static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }

    private static String shorten(String s, int n) { return s.length() <= n ? s : s.substring(0, n - 1) + "…"; }
}
