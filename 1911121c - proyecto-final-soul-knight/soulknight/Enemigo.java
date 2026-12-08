package soulknight;

import gamelab.geometry.Circle;
import gamelab.geometry.Collision;
import gamelab.geometry.Rectangle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.ArrayList;
import java.util.List;

public final class Enemigo {

    private static final int PROYECTILES_ANILLO_JEFE = 10;
    private static final Color COLOR_SOMBRA = new Color(16, 16, 26);
    private static final Color COLOR_DUENDE = new Color(75, 185, 85);
    private static final Color COLOR_ESQUELETO = new Color(215, 215, 205);
    private static final Color COLOR_MAGO = new Color(145, 70, 215);
    private static final Color COLOR_JEFE = new Color(190, 45, 130);
    private static final Color COLOR_BARRA_FONDO = new Color(35, 35, 45);
    private static final Color COLOR_BARRA_HP = new Color(235, 65, 75);

    private final TipoEnemigo tipo;
    private double x;
    private double y;
    private int hp;
    private int contadorDisparo;
    private int ticksIA;
    private double anguloAnilloJefe;

    public Enemigo(TipoEnemigo tipo, double x, double y, int hpActual) {
        this.tipo = (tipo != null) ? tipo : TipoEnemigo.DUENDE_LANZADOR;
        this.x = x;
        this.y = y;
        this.hp = Math.max(0, Math.min(this.tipo.hpMax(), hpActual));
        this.contadorDisparo = 0;
        this.ticksIA = 0;
        this.anguloAnilloJefe = 0.0;
    }

    public Enemigo(TipoEnemigo tipo, double x, double y) {
        this(tipo, x, y, (tipo != null) ? tipo.hpMax() : TipoEnemigo.DUENDE_LANZADOR.hpMax());
    }

    public List<Proyectil> actualizarIA(Caballero objetivo, List<Rectangle> muros, SpritesJuego sprites) {
        if (!estaVivo() || objetivo == null || !objetivo.estaVivo()) {
            return List.of();
        }

        ticksIA++;
        contadorDisparo++;

        double dx = objetivo.x() - x;
        double dy = objetivo.y() - y;
        double dist = Math.hypot(dx, dy);
        double ux = (dist > 1e-9 && !Double.isNaN(dist)) ? (dx / dist) : 1.0;
        double uy = (dist > 1e-9 && !Double.isNaN(dist)) ? (dy / dist) : 0.0;

        moverSegunArquetipo(ux, uy, dist, muros);

        if (contadorDisparo < tipo.cadenciaDisparo()) {
            return List.of();
        }

        contadorDisparo = 0;
        GameImage spriteBala = (sprites != null) ? sprites.balaEnemiga() : null;
        return generarDisparos(ux, uy, spriteBala);
    }

    private void moverSegunArquetipo(double ux, double uy, double dist, List<Rectangle> muros) {
        double rapidez = tipo.rapidez();
        double vx;
        double vy;

        switch (tipo) {
            case DUENDE_LANZADOR -> {
                if (dist > 170.0) {
                    vx = ux * rapidez;
                    vy = uy * rapidez;
                } else if (dist < 105.0) {
                    vx = -ux * rapidez * 0.85;
                    vy = -uy * rapidez * 0.85;
                } else {
                    double sentido = ((ticksIA / 45) % 2 == 0) ? 1.0 : -1.0;
                    vx = -uy * rapidez * 0.8 * sentido + ux * rapidez * 0.25;
                    vy = ux * rapidez * 0.8 * sentido + uy * rapidez * 0.25;
                }
            }
            case ESQUELETO_ESCUDERO -> {
                vx = ux * rapidez;
                vy = uy * rapidez;
            }
            case MAGO_RUNICO -> {
                double sentido = ((ticksIA / 60) % 2 == 0) ? 1.0 : -1.0;
                double acercar = (dist > 220.0) ? 0.55 : -0.15;
                vx = (-uy * 0.8 * sentido + ux * acercar) * rapidez;
                vy = (ux * 0.8 * sentido + uy * acercar) * rapidez;
            }
            case JEFE_GUARDIAN -> {
                boolean embestida = (ticksIA % 120) >= 85;
                double factor = embestida ? 1.65 : 0.9;
                vx = ux * rapidez * factor;
                vy = uy * rapidez * factor;
                anguloAnilloJefe += 0.04;
            }
            default -> {
                vx = ux * rapidez;
                vy = uy * rapidez;
            }
        }

        double candX = x + vx;
        if (!colisionaConMuros(candX, y, muros)) {
            x = candX;
        }
        double candY = y + vy;
        if (!colisionaConMuros(x, candY, muros)) {
            y = candY;
        }
    }

    private boolean colisionaConMuros(double cx, double cy, List<Rectangle> muros) {
        if (muros == null || muros.isEmpty()) {
            return false;
        }
        Circle hitbox = new Circle(cx, cy, tipo.radio());
        for (Rectangle muro : muros) {
            if (muro != null && Collision.overlaps(hitbox, muro)) {
                return true;
            }
        }
        return false;
    }

    private List<Proyectil> generarDisparos(double ux, double uy, GameImage spriteBala) {
        List<Proyectil> disparos = new ArrayList<>();
        double anguloBase = Math.atan2(uy, ux);

        switch (tipo) {
            case DUENDE_LANZADOR -> {
                disparos.add(new Proyectil(
                        x, y, ux * 5.2, uy * 5.2, 5.0, 1, false, spriteBala));
            }
            case ESQUELETO_ESCUDERO -> {
                for (int i = -1; i <= 1; i += 2) {
                    double ang = anguloBase + Math.toRadians(i * 6.0);
                    disparos.add(new Proyectil(
                            x, y, Math.cos(ang) * 5.6, Math.sin(ang) * 5.6, 5.0, 1, false, spriteBala));
                }
            }
            case MAGO_RUNICO -> {
                for (int i = -1; i <= 1; i++) {
                    double ang = anguloBase + Math.toRadians(i * 18.0);
                    disparos.add(new Proyectil(
                            x, y, Math.cos(ang) * 4.8, Math.sin(ang) * 4.8, 6.0, 1, false, spriteBala));
                }
            }
            case JEFE_GUARDIAN -> {
                anguloAnilloJefe += Math.toRadians(18.0);
                double pasoRad = (Math.PI * 2.0) / PROYECTILES_ANILLO_JEFE;
                for (int i = 0; i < PROYECTILES_ANILLO_JEFE; i++) {
                    double ang = anguloAnilloJefe + i * pasoRad;
                    disparos.add(new Proyectil(
                            x, y, Math.cos(ang) * 4.6, Math.sin(ang) * 4.6, 6.5, 2, false, spriteBala));
                }
            }
        }
        return disparos;
    }

    public void recibirDano(int dano) {
        if (dano <= 0 || !estaVivo()) {
            return;
        }
        hp = Math.max(0, hp - dano);
    }

    public boolean estaVivo() {
        return hp > 0;
    }

    public TipoEnemigo tipo() {
        return tipo;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public int hp() {
        return hp;
    }

    public int hpMax() {
        return tipo.hpMax();
    }

    public Circle circulo() {
        return new Circle(x, y, tipo.radio());
    }

    public void draw(GameCanvas canvas, SpritesJuego sprites) {
        if (canvas == null || !estaVivo()) {
            return;
        }

        double r = tipo.radio();
        canvas.setColor(COLOR_SOMBRA);
        canvas.fillCircle(x, y + r - 2.0, r * 0.85);

        if (tipo == TipoEnemigo.JEFE_GUARDIAN) {
            double pulso = 3.0 + Math.sin(ticksIA * 0.12) * 2.5;
            canvas.setColor(COLOR_JEFE);
            canvas.drawCircle(x, y, r + pulso);
        }

        GameImage sprite = (sprites != null) ? sprites.spriteEnemigo(tipo) : null;
        if (sprite != null) {
            canvas.drawImage(sprite, x - sprite.width() / 2.0, y - sprite.height() / 2.0);
        } else {
            Color colorBase = switch (tipo) {
                case DUENDE_LANZADOR -> COLOR_DUENDE;
                case ESQUELETO_ESCUDERO -> COLOR_ESQUELETO;
                case MAGO_RUNICO -> COLOR_MAGO;
                case JEFE_GUARDIAN -> COLOR_JEFE;
            };
            canvas.setColor(colorBase);
            canvas.fillCircle(x, y, r);
            canvas.setColor(Color.RED);
            canvas.fillCircle(x - r * 0.3, y - r * 0.2, 2.5);
            canvas.fillCircle(x + r * 0.3, y - r * 0.2, 2.5);
        }

        if (tipo != TipoEnemigo.JEFE_GUARDIAN && hp < tipo.hpMax()) {
            double anchoBarra = r * 2.0;
            double bx = x - r;
            double by = y - r - 9.0;
            canvas.setColor(COLOR_BARRA_FONDO);
            canvas.fillRectangle(bx, by, anchoBarra, 4.0);
            canvas.setColor(COLOR_BARRA_HP);
            canvas.fillRectangle(bx, by, anchoBarra * (hp / (double) tipo.hpMax()), 4.0);
        }
    }
}
