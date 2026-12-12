package juego;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import java.util.List;

public final class Proyectil extends Entidad {

    private final double vx;
    private final double vy;
    private final int danio;
    private final boolean delJugador;
    private boolean activo = true;

    public Proyectil(double x, double y, double angulo, double velocidad, int danio, boolean delJugador) {
        super(x, y, delJugador ? 5.0 : 6.0, 1);
        this.vx = Math.cos(angulo) * velocidad;
        this.vy = Math.sin(angulo) * velocidad;
        this.danio = danio;
        this.delJugador = delJugador;
    }

    public void actualizar(List<Obstaculo> obstaculos) {
        x += vx;
        y += vy;

        // Limites de la sala
        if (x < 64 || x > ConfigJuego.ANCHO - 64 || y < 84 || y > ConfigJuego.ALTO - 54) {
            activo = false;
            return;
        }

        // Choque con columnas de cobertura
        for (Obstaculo obs : obstaculos) {
            if (obs.colisionaCon(hitbox())) {
                activo = false;
                return;
            }
        }
    }

    @Override
    public void update() {}

    @Override
    public void draw(GameCanvas canvas) {
        // Halo exterior
        canvas.setColor(delJugador ? new Color(60, 190, 255) : new Color(255, 75, 55));
        canvas.fillCircle(x, y, radio + 2);
        // Nucleo brillante
        canvas.setColor(delJugador ? new Color(210, 250, 255) : new Color(255, 220, 140));
        canvas.fillCircle(x, y, radio * 0.6);
    }

    public void desactivar() { this.activo = false; }
    public boolean estaActivo() { return activo; }
    public int getDanio() { return danio; }
    public boolean esDelJugador() { return delJugador; }
}
