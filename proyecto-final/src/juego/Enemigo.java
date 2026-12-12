package juego;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import java.util.List;

/**
 * Clase base abstracta para todos los enemigos de la mazmorra.
 * Demuestra herencia y polimorfismo en actuar() y dibujarCuerpo().
 */
public abstract class Enemigo extends Entidad {

    protected final int puntos;

    protected Enemigo(double x, double y, double radio, int vidaMaxima, int puntos) {
        super(x, y, radio, vidaMaxima);
        this.puntos = puntos;
    }

    public abstract void actuar(Jugador jugador, List<Proyectil> proyectiles);

    protected abstract void dibujarCuerpo(GameCanvas canvas);

    /** Punto unico de entrada para el dano a enemigos. */
    public void recibirDanio(int danio) {
        if (ConfigJuego.ENEMIGOS_INVENCIBLES) {
            return;
        }
        this.vida = Math.max(0, this.vida - danio);
    }

    @Override
    public void update() {}

    @Override
    public void draw(GameCanvas canvas) {
        dibujarCuerpo(canvas);

        // Barra de vida sobre el enemigo
        double anchoBarra = radio * 2.2;
        double porcentaje = (double) vida / vidaMaxima;
        canvas.setColor(new Color(50, 20, 20));
        canvas.fillRectangle(x - anchoBarra / 2, y - radio - 11, anchoBarra, 5);
        canvas.setColor(new Color(235, 65, 65));
        canvas.fillRectangle(x - anchoBarra / 2, y - radio - 11, anchoBarra * porcentaje, 5);
    }

    public int getPuntos() { return puntos; }
}
