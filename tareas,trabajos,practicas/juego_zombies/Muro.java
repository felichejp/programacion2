package juegozombies;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;

/**
 * Obstáculo sólido (pared o bloque urbano) que forma calles y pasillos en la arena.
 * Bloquea el avance del jugador y los zombies y absorbe las balas.
 */
public final class Muro {

    private static final Color COLOR_RELLENO = new Color(75, 82, 95);
    private static final Color COLOR_BORDE = new Color(145, 155, 175);

    private final double x;
    private final double y;
    private final double ancho;
    private final double alto;

    public Muro(double x, double y, double ancho, double alto) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double ancho() {
        return ancho;
    }

    public double alto() {
        return alto;
    }

    /** Comprueba si un círculo con centro (cx, cy) y radio r se superpone con este muro. */
    public boolean colisionaConCirculo(double cx, double cy, double r) {
        double closestX = Math.max(x, Math.min(cx, x + ancho));
        double closestY = Math.max(y, Math.min(cy, y + alto));
        double dx = cx - closestX;
        double dy = cy - closestY;
        return (dx * dx + dy * dy) < (r * r);
    }

    /** Empuja suavemente una entidad móvil fuera del muro si entra en él. */
    public void resolverColisionEntidad(EntidadMovil entidad, double radio) {
        double cx = entidad.x();
        double cy = entidad.y();
        double closestX = Math.max(x, Math.min(cx, x + ancho));
        double closestY = Math.max(y, Math.min(cy, y + alto));
        double dx = cx - closestX;
        double dy = cy - closestY;
        double distSq = dx * dx + dy * dy;

        if (distSq >= radio * radio) {
            return;
        }

        double dist = Math.sqrt(distSq);
        if (dist > 0.0001) {
            double overlap = radio - dist;
            entidad.fijarPosicion(cx + (dx / dist) * overlap, cy + (dy / dist) * overlap);
        } else {
            // Centro dentro del rectángulo: empuja hacia el borde más cercano
            double izq = Math.abs(cx - x);
            double der = Math.abs((x + ancho) - cx);
            double arr = Math.abs(cy - y);
            double aba = Math.abs((y + alto) - cy);
            double min = Math.min(Math.min(izq, der), Math.min(arr, aba));

            if (min == izq) {
                entidad.fijarPosicion(x - radio, cy);
            } else if (min == der) {
                entidad.fijarPosicion(x + ancho + radio, cy);
            } else if (min == arr) {
                entidad.fijarPosicion(cx, y - radio);
            } else {
                entidad.fijarPosicion(cx, y + alto + radio);
            }
        }
    }

    public void draw(GameCanvas canvas) {
        // Rellena el interior del muro con franjas/círculos compatibles con GameCanvas
        canvas.setColor(COLOR_RELLENO);
        double pasoY = 6.0;
        for (double py = y + 3.0; py < y + alto; py += pasoY) {
            canvas.drawLine(x, py, x + ancho, py);
        }

        // Dibuja el contorno rectangular del muro con cuatro segmentos
        canvas.setColor(COLOR_BORDE);
        double x2 = x + ancho;
        double y2 = y + alto;
        canvas.drawLine(x, y, x2, y);
        canvas.drawLine(x2, y, x2, y2);
        canvas.drawLine(x2, y2, x, y2);
        canvas.drawLine(x, y2, x, y);
    }
}