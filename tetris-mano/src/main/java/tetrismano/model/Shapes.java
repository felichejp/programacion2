package tetrismano.model;

/** Operaciones puras sobre formas: listas de celdas {x, y}. */
final class Shapes {
    private Shapes() { }

    /** Traslada la forma para que su minimo x e y sean 0. */
    static int[][] normalize(int[][] s) {
        int mx = Integer.MAX_VALUE, my = Integer.MAX_VALUE;
        for (int[] c : s) { mx = Math.min(mx, c[0]); my = Math.min(my, c[1]); }
        int[][] r = new int[s.length][2];
        for (int i = 0; i < s.length; i++) { r[i][0] = s[i][0] - mx; r[i][1] = s[i][1] - my; }
        return r;
    }

    /** Rotacion de 90 grados en sentido horario (con el eje Y hacia abajo) y normalizada. */
    static int[][] rotateClockwise(int[][] s) {
        int[][] r = new int[s.length][2];
        for (int i = 0; i < s.length; i++) { r[i][0] = -s[i][1]; r[i][1] = s[i][0]; }
        return normalize(r);
    }

    static int width(int[][] s) { int m = 0; for (int[] c : s) m = Math.max(m, c[0]); return m + 1; }

    static int height(int[][] s) { int m = 0; for (int[] c : s) m = Math.max(m, c[1]); return m + 1; }

    static int[][] copy(int[][] s) {
        int[][] r = new int[s.length][];
        for (int i = 0; i < s.length; i++) r[i] = s[i].clone();
        return r;
    }

    /** Compara dos formas como conjuntos de celdas (sin importar el orden). */
    static boolean sameCells(int[][] a, int[][] b) {
        if (a.length != b.length) return false;
        outer:
        for (int[] ca : a) {
            for (int[] cb : b) if (ca[0] == cb[0] && ca[1] == cb[1]) continue outer;
            return false;
        }
        return true;
    }
}
