package proyecto.inicio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public final class Comida {

    public static final int DURACION_MINIMA_FRAMES = 120;
    public static final int DURACION_MAXIMA_FRAMES = 360;
    public static final int ESPERA_MINIMA_FRAMES = 60;
    public static final int ESPERA_MAXIMA_FRAMES = 240;

    private final int columnas;
    private final int filas;
    private final Random aleatorio;
    private Posicion posicion;
    private int framesRestantes;
    private int framesHastaReaparicion;
    private boolean visible;

    public Comida(int columnas, int filas, Collection<Posicion> ocupadas, Random aleatorio) {
        if (columnas <= 0 || filas <= 0) {
            throw new IllegalArgumentException("El tablero debe tener dimensiones positivas.");
        }
        this.columnas = columnas;
        this.filas = filas;
        this.aleatorio = Objects.requireNonNull(aleatorio, "El generador aleatorio no puede ser nulo.");
        aparecer(Objects.requireNonNull(ocupadas, "Las posiciones ocupadas no pueden ser nulas."));
    }

    public boolean visible() {
        return visible;
    }

    public Posicion posicion() {
        if (!visible) {
            throw new IllegalStateException("La comida está oculta.");
        }
        return posicion;
    }

    public int framesRestantes() {
        return framesRestantes;
    }

    public int framesHastaReaparicion() {
        return framesHastaReaparicion;
    }

    public void recoger() {
        if (visible) {
            ocultar();
            framesHastaReaparicion = siguienteEspera(aleatorio);
        }
    }

    public void actualizar(Collection<Posicion> ocupadas) {
        Objects.requireNonNull(ocupadas, "Las posiciones ocupadas no pueden ser nulas.");
        if (visible) {
            if (ocupadas.contains(posicion)) {
                ocultar();
                framesHastaReaparicion = siguienteEspera(aleatorio);
                return;
            }
            framesRestantes--;
            if (framesRestantes <= 0) {
                ocultar();
                framesHastaReaparicion = siguienteEspera(aleatorio);
            }
            return;
        }

        if (framesHastaReaparicion > 0) {
            framesHastaReaparicion--;
        }
        if (framesHastaReaparicion == 0) {
            if (hayCeldaLibre(ocupadas)) {
                aparecer(ocupadas);
            } else {
                framesHastaReaparicion = 1;
            }
        }
    }

    private void aparecer(Collection<Posicion> ocupadas) {
        posicion = generar(columnas, filas, ocupadas, aleatorio);
        framesRestantes = DURACION_MINIMA_FRAMES
                + aleatorio.nextInt(DURACION_MAXIMA_FRAMES - DURACION_MINIMA_FRAMES + 1);
        framesHastaReaparicion = 0;
        visible = true;
    }

    private void ocultar() {
        visible = false;
        posicion = null;
        framesRestantes = 0;
    }

    private boolean hayCeldaLibre(Collection<Posicion> ocupadas) {
        for (int y = 0; y < filas; y++) {
            for (int x = 0; x < columnas; x++) {
                if (!ocupadas.contains(new Posicion(x, y))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static int siguienteEspera(Random aleatorio) {
        return ESPERA_MINIMA_FRAMES
                + aleatorio.nextInt(ESPERA_MAXIMA_FRAMES - ESPERA_MINIMA_FRAMES + 1);
    }

    public static Posicion generar(int columnas, int filas, Collection<Posicion> ocupadas, Random aleatorio) {
        if (columnas <= 0 || filas <= 0) {
            throw new IllegalArgumentException("El tablero debe tener dimensiones positivas.");
        }
        Objects.requireNonNull(ocupadas, "Las posiciones ocupadas no pueden ser nulas.");
        Objects.requireNonNull(aleatorio, "El generador aleatorio no puede ser nulo.");

        List<Posicion> libres = new ArrayList<>();
        for (int y = 0; y < filas; y++) {
            for (int x = 0; x < columnas; x++) {
                Posicion posicion = new Posicion(x, y);
                if (!ocupadas.contains(posicion)) {
                    libres.add(posicion);
                }
            }
        }
        if (libres.isEmpty()) {
            throw new IllegalStateException("No hay celdas libres para colocar la comida.");
        }
        return libres.get(aleatorio.nextInt(libres.size()));
    }

    public static Posicion generar(int columnas, int filas, Collection<Posicion> ocupadas) {
        return generar(columnas, filas, ocupadas, new Random());
    }
}
