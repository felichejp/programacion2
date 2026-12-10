package proyecto.inicio;

import java.util.Collection;
import java.util.Objects;
import java.util.Random;

public final class Bomba {

    public static final int NIVEL_ACTIVACION = 3;
    public static final int INTERVALO_MINIMO_APARICION_FRAMES = 120;
    public static final int INTERVALO_MAXIMO_APARICION_FRAMES = 300;
    public static final int DURACION_MINIMA_FRAMES = 180;
    public static final int DURACION_MAXIMA_FRAMES = 420;

    private final Posicion posicion;
    private int framesRestantes;

    public Bomba(Posicion posicion, int duracionFrames) {
        this.posicion = Objects.requireNonNull(posicion, "La posición de la bomba no puede ser nula.");
        if (duracionFrames <= 0) {
            throw new IllegalArgumentException("La duración de la bomba debe ser positiva.");
        }
        framesRestantes = duracionFrames;
    }

    public Posicion posicion() {
        return posicion;
    }

    public int framesRestantes() {
        return framesRestantes;
    }

    public boolean activa() {
        return framesRestantes > 0;
    }

    public boolean colisiona(Posicion otraPosicion) {
        return posicion.equals(otraPosicion);
    }

    public boolean actualizar() {
        if (framesRestantes > 0) {
            framesRestantes--;
        }
        return activa();
    }

    public static boolean seActivaEnNivel(int nivel) {
        return nivel >= NIVEL_ACTIVACION;
    }

    public static int siguienteIntervalo(Random aleatorio) {
        Objects.requireNonNull(aleatorio, "El generador aleatorio no puede ser nulo.");
        return INTERVALO_MINIMO_APARICION_FRAMES
                + aleatorio.nextInt(INTERVALO_MAXIMO_APARICION_FRAMES - INTERVALO_MINIMO_APARICION_FRAMES + 1);
    }

    public static Bomba generar(
            int columnas,
            int filas,
            Collection<Posicion> ocupadas,
            Random aleatorio) {
        Objects.requireNonNull(aleatorio, "El generador aleatorio no puede ser nulo.");
        Posicion posicion = Comida.generar(columnas, filas, ocupadas, aleatorio);
        int duracion = DURACION_MINIMA_FRAMES
                + aleatorio.nextInt(DURACION_MAXIMA_FRAMES - DURACION_MINIMA_FRAMES + 1);
        return new Bomba(posicion, duracion);
    }
}
