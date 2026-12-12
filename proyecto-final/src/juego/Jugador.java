package juego;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Input;
import gamelab.input.Key;
import java.util.List;

public final class Jugador extends Entidad {

    public enum TipoArma {
        PISTOLA("Pistola", 0),
        ESCOPETA("Escopeta", 4),
        RIFLE("Rifle", 2);

        private final String nombre;
        private final int costoEnergia;

        TipoArma(String nombre, int costoEnergia) {
            this.nombre = nombre;
            this.costoEnergia = costoEnergia;
        }
        public String getNombre() { return nombre; }
        public int getCostoEnergia() { return costoEnergia; }
    }

    private final GameImage sprite;
    private int escudo = ConfigJuego.ESCUDO_MAXIMO_JUGADOR;
    private int energia = ConfigJuego.ENERGIA_MAXIMA_JUGADOR;
    private int timerRegenEscudo = 0;
    private int timerRegenEnergia = 0;

    private double dirX = 1.0;
    private double dirY = 0.0;
    private double anguloApuntado = 0.0;
    private int framesDash = 0;
    private int cooldownDash = 0;
    private int framesInvulnerable = 0;
    private int cooldownDisparo = 0;
    private int armasDesbloqueadas = 1;
    private TipoArma armaActual = TipoArma.PISTOLA;

    public Jugador(double x, double y, GameImage sprite) {
        super(x, y, 16.0, ConfigJuego.VIDA_MAXIMA_JUGADOR);
        this.sprite = sprite;
    }

    public void actualizar(Input input, List<Proyectil> proyectiles, List<Obstaculo> obstaculos) {
        if (cooldownDash > 0) cooldownDash--;
        if (framesInvulnerable > 0) framesInvulnerable--;
        if (cooldownDisparo > 0) cooldownDisparo--;

        if (timerRegenEscudo > 0) {
            timerRegenEscudo--;
        } else if (escudo < ConfigJuego.ESCUDO_MAXIMO_JUGADOR && ++timerRegenEnergia % 12 == 0) {
            escudo++;
        }
        if (energia < ConfigJuego.ENERGIA_MAXIMA_JUGADOR && Math.random() < 0.18) {
            energia++;
        }

        double mx = 0;
        double my = 0;
        if (input.isKeyDown(Key.W)) my -= 1;
        if (input.isKeyDown(Key.S)) my += 1;
        if (input.isKeyDown(Key.A)) mx -= 1;
        if (input.isKeyDown(Key.D)) mx += 1;

        if (mx != 0 || my != 0) {
            double mag = Math.hypot(mx, my);
            dirX = mx / mag;
            dirY = my / mag;
        }

        if (input.isKeyPressed(Key.SPACE) && cooldownDash == 0 && framesDash == 0) {
            framesDash = ConfigJuego.DURACION_DASH_FRAMES;
            cooldownDash = ConfigJuego.COOLDOWN_DASH_FRAMES;
            framesInvulnerable = ConfigJuego.DURACION_DASH_FRAMES + 5;
        }

        if (input.isKeyPressed(Key.Q) || input.isKeyPressed(Key.E)) {
            rotarArma();
        }

        double velocidad = (framesDash > 0) ? ConfigJuego.VELOCIDAD_DASH : ConfigJuego.VELOCIDAD_JUGADOR;
        if (framesDash > 0) {
            framesDash--;
            moverConColision(dirX * velocidad, dirY * velocidad, obstaculos);
        } else if (mx != 0 || my != 0) {
            moverConColision(dirX * velocidad, dirY * velocidad, obstaculos);
        }

        double ax = 0;
        double ay = 0;
        if (input.isKeyDown(Key.UP) || input.isKeyDown(Key.I)) ay -= 1;
        if (input.isKeyDown(Key.DOWN) || input.isKeyDown(Key.K)) ay += 1;
        if (input.isKeyDown(Key.LEFT) || input.isKeyDown(Key.J)) ax -= 1;
        if (input.isKeyDown(Key.RIGHT) || input.isKeyDown(Key.L)) ax += 1;

        if (ax != 0 || ay != 0) {
            anguloApuntado = Math.atan2(ay, ax);
            if (cooldownDisparo == 0) {
                disparar(anguloApuntado, proyectiles);
            }
        } else if (mx != 0 || my != 0) {
            anguloApuntado = Math.atan2(dirY, dirX);
        }
    }

    private void moverConColision(double dx, double dy, List<Obstaculo> obstaculos) {
        double prevX = x;
        x = Math.max(76, Math.min(ConfigJuego.ANCHO - 76, x + dx));
        for (Obstaculo obs : obstaculos) {
            if (obs.colisionaCon(hitbox())) {
                x = prevX;
                break;
            }
        }

        double prevY = y;
        y = Math.max(96, Math.min(ConfigJuego.ALTO - 66, y + dy));
        for (Obstaculo obs : obstaculos) {
            if (obs.colisionaCon(hitbox())) {
                y = prevY;
                break;
            }
        }
    }

    private void disparar(double angulo, List<Proyectil> proyectiles) {
        TipoArma armaDisparo = (energia >= armaActual.getCostoEnergia()) ? armaActual : TipoArma.PISTOLA;
        energia = Math.max(0, energia - armaDisparo.getCostoEnergia());

        double bocaX = x + Math.cos(angulo) * 18;
        double bocaY = y + Math.sin(angulo) * 18;

        switch (armaDisparo) {
            case PISTOLA -> {
                proyectiles.add(new Proyectil(bocaX, bocaY, angulo, 10.0, ConfigJuego.DANO_PISTOLA, true));
                cooldownDisparo = ConfigJuego.COOLDOWN_DISPARO_BASE;
            }
            case ESCOPETA -> {
                proyectiles.add(new Proyectil(bocaX, bocaY, angulo - 0.18, 9.2, ConfigJuego.DANO_ESCOPETA, true));
                proyectiles.add(new Proyectil(bocaX, bocaY, angulo, 9.6, ConfigJuego.DANO_ESCOPETA, true));
                proyectiles.add(new Proyectil(bocaX, bocaY, angulo + 0.18, 9.2, ConfigJuego.DANO_ESCOPETA, true));
                cooldownDisparo = Math.max(0, ConfigJuego.COOLDOWN_DISPARO_BASE + 10);
            }
            case RIFLE -> {
                double dispersion = (Math.random() - 0.5) * 0.08;
                proyectiles.add(new Proyectil(bocaX, bocaY, angulo + dispersion, 11.0, ConfigJuego.DANO_RIFLE, true));
                cooldownDisparo = Math.max(0, ConfigJuego.COOLDOWN_DISPARO_BASE / 2);
            }
        }
    }

    public void desbloquearSiguienteArma() {
        if (armasDesbloqueadas < TipoArma.values().length) {
            armasDesbloqueadas++;
            armaActual = TipoArma.values()[armasDesbloqueadas - 1];
        }
        energia = ConfigJuego.ENERGIA_MAXIMA_JUGADOR;
    }

    private void rotarArma() {
        TipoArma[] todas = TipoArma.values();
        int siguiente = (armaActual.ordinal() + 1) % armasDesbloqueadas;
        armaActual = todas[siguiente];
    }

    public void curar(int cantidad) {
        this.vida = Math.min(vidaMaxima, this.vida + cantidad);
        this.escudo = ConfigJuego.ESCUDO_MAXIMO_JUGADOR;
    }

    public void recibirDanio(int danio) {
        if (ConfigJuego.JUGADOR_INMORTAL || framesInvulnerable > 0) {
            return;
        }
        timerRegenEscudo = 180;
        if (escudo > 0) {
            int absorbido = Math.min(escudo, danio);
            escudo -= absorbido;
            danio -= absorbido;
        }
        if (danio > 0) {
            this.vida = Math.max(0, this.vida - danio);
        }
        this.framesInvulnerable = 32;
    }

    @Override
    public void update() {}

    @Override
    public void draw(GameCanvas canvas) {
        canvas.setColor(new Color(16, 18, 24));
        canvas.fillCircle(x, y + 8, radio);

        if (framesInvulnerable > 0 || ConfigJuego.JUGADOR_INMORTAL) {
            canvas.setColor(new Color(90, 245, 220));
            canvas.drawCircle(x, y, radio + 6);
        }

        if (sprite != null) {
            canvas.drawImage(sprite, x - 22, y - 24, 44, 48);
        } else {
            canvas.setColor(framesDash > 0 ? new Color(150, 230, 255) : new Color(65, 130, 235));
            canvas.fillCircle(x, y, radio);
            canvas.setColor(new Color(220, 230, 245));
            canvas.fillRectangle(x - 10, y - 8, 20, 9);
        }

        double puntaX = x + Math.cos(anguloApuntado) * 20;
        double puntaY = y + Math.sin(anguloApuntado) * 20;
        canvas.setColor(new Color(210, 215, 230));
        canvas.drawLine(x, y, puntaX, puntaY);
        canvas.fillCircle(puntaX, puntaY, 3.5);
    }

    public TipoArma getArmaActual() { return armaActual; }
    public int getEscudo() { return escudo; }
    public int getEnergia() { return energia; }
    public boolean dashListo() { return cooldownDash == 0; }
}
