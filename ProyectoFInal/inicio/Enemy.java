package inicio;

import java.util.Map;
import java.util.Random;

import gamelab.geometry.Circle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

public class Enemy extends Entidad {
    private static final Random RANDOM = new Random();

    private double timeLife = Config.TIEMPO_DE_APARICION;
    private boolean activo = false;
    private boolean seMueve = false;
    private boolean destruido = false;

    private double dirX = Config.DIRECCION_POSITIVA;
    private double dirY = Config.DIRECCION_POSITIVA;

    private final GameImage image;

    public Enemy(double x, double y, GameImage image, Tamanos tamanos) {
        super(x, y, tamanos.radio());
        this.image = image;
    }

    /** Enemigo con tamano y posicion al azar; se mueve con probabilidad PROB_ENEMIGO_MOVIL. */
    public static Enemy aleatorio(Random random, Map<Tamanos, GameImage> sprites) {
        Tamanos[] tamanos = Tamanos.values();
        Tamanos tam = tamanos[random.nextInt(tamanos.length)];
        double r = tam.radio();

        double x = random.nextDouble(r, Config.WIDTH - r);
        double y = random.nextDouble(r, Config.HEIGHT - r);

        Enemy e = new Enemy(x, y, sprites.get(tam), tam);
        e.setSeMueve(random.nextDouble() < Config.PROB_ENEMIGO_MOVIL);
        return e;
    }

    public void setSeMueve(boolean seMueve) {
        this.seMueve = seMueve;
        if (seMueve) {
            // Velocidad entre 1 y 5 y direccion inicial aleatorias
            setVelocidadX(RANDOM.nextInt(1, 6));
            setVelocidadY(RANDOM.nextInt(1, 6));
            this.dirX = RANDOM.nextBoolean() ? Config.DIRECCION_POSITIVA : Config.DIRECCION_NEGATIVA;
            this.dirY = RANDOM.nextBoolean() ? Config.DIRECCION_POSITIVA : Config.DIRECCION_NEGATIVA;
        } else {
            setVelocidadX(0);
            setVelocidadY(0);
        }
    }

    public boolean estaSeMueve() {
        return this.seMueve;
    }

    public boolean estaActivo() {
    return this.activo;
}

    public void setTiempoAparicion(double tiempo) {
        if(tiempo > 0) {
            this.timeLife = tiempo * Config.SEGUNDO;
        }
    }
    public double getTime() {
        return timeLife;
    }

    public void avisoAparicion() {
        if (timeLife > 0) timeLife--;
        if (timeLife == 0) activo= true;
    }

    public boolean estaDestruido() {
        return this.destruido;
    }

    public void destruir() {
        this.destruido = true;
    }

    public void mover() {
        if (!activo || !seMueve) return;

        movX(dirX);
        movY(dirY);

        // Si toca un borde se coloca dentro y cambia de direccion
        if (getX() <= getRadio()) {
            setX(getRadio());
            dirX = Config.DIRECCION_POSITIVA;
        } else if (getX() >= Config.WIDTH - getRadio()) {
            setX(Config.WIDTH - getRadio());
            dirX = Config.DIRECCION_NEGATIVA;
        }

        if (getY() <= getRadio()) {
            setY(getRadio());
            dirY = Config.DIRECCION_POSITIVA;
        } else if (getY() >= Config.HEIGHT - getRadio()) {
            setY(Config.HEIGHT - getRadio());
            dirY = Config.DIRECCION_NEGATIVA;
        }
    }

    public Circle circulo() {
        return new Circle(getX(), getY(), getRadio());
    }

    @Override
    public void update() {
            avisoAparicion();
            mover();
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (!activo) {
            canvas.setColor(Color.RED);
            canvas.fillCircle(getX(), getY(), getRadio());
        } else {
            canvas.drawImageRotated(image, getX(), getY(), 0);
        }
    }
}
