package inicio;

import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Input;
import gamelab.input.Key;
import java.util.List;
import java.util.Objects;

public final class Player extends EntidadMovil {
    private final List<InsectoSaltarin> insectos;
    private final GameImage sprite;
    private double velocidad = Configuraciones.Jugador.VELOCIDAD_MINIMA;
    private int vidas = Configuraciones.Jugador.VIDAS_INICIALES;
    private int invulnerabilidad;
    private int enfriamientoDisparo;
    private Input input;

    public Player(double x, double y, GameImage sprite, List<InsectoSaltarin> insectos, List<Hongo> hongos) {
        super(x, y, Configuraciones.Entidad.RADIO, List.of(),
                Objects.requireNonNull(hongos, "La lista de hongos no puede ser nula."));
        this.sprite = sprite;
        this.insectos = Objects.requireNonNull(insectos, "La lista de insectos no puede ser nula.");
    }

    public Player(double x, double y, GameImage sprite) {
        this(x, y, sprite, new java.util.ArrayList<>(), new java.util.ArrayList<>());
    }

    public int vidas() { return vidas; }
    public int invulnerabilidad() { return invulnerabilidad; }

    public void fijarInput(Input input) { 
        this.input = input; 
    }

    public void fijarVelocidad(double velocidad) {
        this.velocidad = Math.max(0.0, velocidad);
    }

    public void actualizarMovimiento(boolean derecha, boolean izquierda, boolean arriba, boolean abajo) {
        double dx = (derecha ? 1.0 : 0.0) - (izquierda ? 1.0 : 0.0);
        double dy = (abajo ? 1.0 : 0.0) - (arriba ? 1.0 : 0.0);
        if (dx != 0.0 && dy != 0.0) {
            dx *= Configuraciones.Jugador.FACTOR_DIAGONAL;
            dy *= Configuraciones.Jugador.FACTOR_DIAGONAL;
        }
        double nuevoX = limitar(x() + dx * velocidad, radio(), Configuraciones.Juego.ANCHO - radio());
        double nuevoY = limitar(y() + dy * velocidad, radio(), Configuraciones.Juego.ALTO - radio());
        gamelab.geometry.Circle destino = new gamelab.geometry.Circle(nuevoX, nuevoY, radio());
        if (BuscadorColisiones.hayInsectoTocando(destino, insectos)) {
            recibirImpacto();
            return;
        }
        fijarPosicion(nuevoX, nuevoY);
    }

    /** Crea un proyectil vertical; la orientación del movimiento no altera su dirección. */
    public Bala crearDisparo(GameImage spriteBala) {
        if (enfriamientoDisparo > 0) return null;
        enfriamientoDisparo = Configuraciones.Bala.CADENCIA_FRAMES;
        return new Bala(x(), y() - radio() - Configuraciones.Bala.RADIO,
                spriteBala);
    }

    public boolean recibirImpacto() {
        if (invulnerabilidad > 0 || vidas <= 0) return false;
        vidas--;
        invulnerabilidad = Configuraciones.Jugador.INVULNERABILIDAD_FRAMES;
        fijarPosicion(Configuraciones.Juego.ANCHO / 2.0,
                Configuraciones.Juego.ALTO - Configuraciones.Entidad.RADIO * 1.5);
        return true;
    }

    public void ganarVida() {
        if (vidas < Configuraciones.Jugador.VIDAS_MAXIMAS) vidas++;
    }

    @Override
    public void update() { 
        if (input != null) {

            actualizarMovimiento(
                input.isKeyDown(Key.RIGHT),
                input.isKeyDown(Key.LEFT),
                input.isKeyDown(Key.UP),
                input.isKeyDown(Key.DOWN));
        }
        enfriamientoDisparo = Math.max(0, enfriamientoDisparo - 1);
        invulnerabilidad = Math.max(0, invulnerabilidad - 1);
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (invulnerabilidad == 0 || (invulnerabilidad / 5) % 2 == 0) {
            dibujarCentrada(canvas, sprite);
        }
    }
}
