package soulknight;

import gamelab.geometry.Collision;
import gamelab.geometry.Point;
import gamelab.geometry.Rectangle;
import java.util.List;
import java.util.Optional;

public final class SistemaAutoAim {

    private SistemaAutoAim() {
    }

    public static Optional<Enemigo> buscarObjetivoMasCercano(
            double x, double y, List<Enemigo> enemigos, List<Rectangle> muros) {
        if (enemigos == null || enemigos.isEmpty()) {
            return Optional.empty();
        }

        Enemigo mejorConVista = null;
        double mejorDistVista = Double.POSITIVE_INFINITY;

        Enemigo mejorGeneral = null;
        double mejorDistGeneral = Double.POSITIVE_INFINITY;

        for (Enemigo enemigo : enemigos) {
            if (enemigo == null || !enemigo.estaVivo()) {
                continue;
            }
            double dist = Math.hypot(enemigo.x() - x, enemigo.y() - y);
            if (Double.isNaN(dist)) {
                continue;
            }
            if (dist < mejorDistGeneral) {
                mejorDistGeneral = dist;
                mejorGeneral = enemigo;
            }
            if (dist < mejorDistVista && tieneLineaDeVista(x, y, enemigo.x(), enemigo.y(), muros)) {
                mejorDistVista = dist;
                mejorConVista = enemigo;
            }
        }

        if (mejorConVista != null) {
            return Optional.of(mejorConVista);
        }
        return Optional.ofNullable(mejorGeneral);
    }

    public static double[] calcularVectorDisparo(
            Caballero caballero, List<Enemigo> enemigos, List<Rectangle> muros) {
        if (caballero == null) {
            return new double[] {1.0, 0.0};
        }

        Optional<Enemigo> objetivo = buscarObjetivoMasCercano(
                caballero.x(), caballero.y(), enemigos, muros);

        if (objetivo.isPresent()) {
            Enemigo blanco = objetivo.get();
            double dx = blanco.x() - caballero.x();
            double dy = blanco.y() - caballero.y();
            double dist = Math.hypot(dx, dy);
            if (dist <= 1e-9 || Double.isNaN(dist)) {
                return new double[] {1.0, 0.0};
            }
            return new double[] {dx / dist, dy / dist};
        }

        double mx = caballero.dirMiradaX();
        double my = caballero.dirMiradaY();
        double mag = Math.hypot(mx, my);
        if (mag <= 1e-9 || Double.isNaN(mag)) {
            return new double[] {1.0, 0.0};
        }
        return new double[] {mx / mag, my / mag};
    }

    private static boolean tieneLineaDeVista(
            double x1, double y1, double x2, double y2, List<Rectangle> muros) {
        if (muros == null || muros.isEmpty()) {
            return true;
        }
        double dist = Math.hypot(x2 - x1, y2 - y1);
        if (dist <= 1e-6) {
            return true;
        }
        int pasos = Math.max(2, (int) Math.ceil(dist / 8.0));
        for (int i = 1; i < pasos; i++) {
            double t = i / (double) pasos;
            Point muestra = new Point(x1 + (x2 - x1) * t, y1 + (y2 - y1) * t);
            for (Rectangle muro : muros) {
                if (muro != null && Collision.contains(muro, muestra)) {
                    return false;
                }
            }
        }
        return true;
    }
}
