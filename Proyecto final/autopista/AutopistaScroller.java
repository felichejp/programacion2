package autopista;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

/**
 * Geometría de los 4 carriles de la autopista y cálculo del scroll vertical infinito.
 */
public final class AutopistaScroller {

    public static final double ANCHO_PANTALLA = 800.0;
    public static final double ALTO_PANTALLA = 600.0;

    // Coincide exactamente con los 4 carriles de asfalto (x = 160..640, 120 px por carril)
    public static final double CARRIL_MIN_X = 160.0;
    public static final double CARRIL_MAX_X = 640.0;
    public static final double[] CENTROS_CARRILES = {220.0, 340.0, 460.0, 580.0};

    private AutopistaScroller() {
    }

    /** Calcula la coordenada X para centrar un sprite en uno de los 4 carriles (0..3). */
    public static double xCentradoEnCarril(int indiceCarril, double anchoObjeto) {
        int idx = Math.floorMod(indiceCarril, CENTROS_CARRILES.length);
        return CENTROS_CARRILES[idx] - (anchoObjeto / 2.0);
    }

    /** Avanza el desplazamiento vertical cíclico en [0, altoCiclo) para scroll infinito. */
    public static double avanzarOffset(double offsetActual, double velocidad, double altoCiclo) {
        if (altoCiclo <= 0.0) {
            return 0.0;
        }
        double siguiente = (offsetActual + velocidad) % altoCiclo;
        return siguiente < 0.0 ? siguiente + altoCiclo : siguiente;
    }

    /** Dibuja dos copias apiladas del fondo para crear la ilusión de movimiento continuo. */
    public static void dibujarFondoEnMovimiento(GameCanvas canvas, GameImage fondo, double offset) {
        if (fondo != null) {
            canvas.drawImage(fondo, 0.0, offset - ALTO_PANTALLA, ANCHO_PANTALLA, ALTO_PANTALLA);
            canvas.drawImage(fondo, 0.0, offset, ANCHO_PANTALLA, ALTO_PANTALLA);
            return;
        }
        // Respaldo procedural si falta la imagen decorativa
        canvas.clear(new Color(46, 125, 50));
        canvas.setColor(new Color(65, 68, 72));
        canvas.fillRectangle(CARRIL_MIN_X, 0, CARRIL_MAX_X - CARRIL_MIN_X, ALTO_PANTALLA);
        canvas.setColor(Color.WHITE);
        canvas.fillRectangle(CARRIL_MIN_X - 6, 0, 6, ALTO_PANTALLA);
        canvas.fillRectangle(CARRIL_MAX_X, 0, 6, ALTO_PANTALLA);

        double[] divisores = {280.0, 400.0, 520.0};
        for (double xDiv : divisores) {
            for (int seg = -1; seg < 8; seg++) {
                double ySeg = (seg * 90.0) + (offset % 90.0);
                canvas.fillRectangle(xDiv - 3.0, ySeg, 6.0, 48.0);
            }
        }
    }
}
