package boton.modelo;

import gamelab.geometry.Collision;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Núcleo de reglas de El Camino de BOTÓN: 3 niveles de 5 carriles, colisiones, ítems y pausa.
 */
public final class MotorJuego {

    public static final double[] CARRILES_Y = {140.0, 215.0, 290.0, 365.0, 440.0};
    public static final double META_Y = 60.0;
    public static final double PASO_HORIZONTAL = 40.0;
    public static final int PUNTOS_POR_CRUCE = 500;

    private static final double[] FILAS_Y = {META_Y, 140.0, 215.0, 290.0, 365.0, 440.0, Pato.POSICION_INICIAL_Y};

    private Nivel nivelActual = Nivel.CIUDAD_DIA;
    private EstadoJuego estado = EstadoJuego.JUGANDO;
    private Pato pato = new Pato();
    private final List<Auto> autos = new ArrayList<>();
    private final List<ItemRecolectable> items = new ArrayList<>();
    private double offsetFondoX;

    public MotorJuego() {
        poblarAutosNivel(nivelActual);
    }

    public Nivel nivelActual() {
        return nivelActual;
    }

    public EstadoJuego estado() {
        return estado;
    }

    public Pato pato() {
        return pato;
    }

    public List<Auto> autos() {
        return List.copyOf(autos);
    }

    public List<ItemRecolectable> items() {
        return List.copyOf(items);
    }

    public double offsetFondoX() {
        return offsetFondoX;
    }

    public void fijarOffsetFondoX(double offsetFondoX) {
        this.offsetFondoX = offsetFondoX;
    }

    public void pausar() {
        if (estado == EstadoJuego.JUGANDO) {
            estado = EstadoJuego.PAUSADO;
        }
    }

    public void reanudar() {
        if (estado == EstadoJuego.PAUSADO) {
            estado = EstadoJuego.JUGANDO;
        }
    }

    public void alternarPausa() {
        if (estado == EstadoJuego.JUGANDO) {
            estado = EstadoJuego.PAUSADO;
        } else if (estado == EstadoJuego.PAUSADO) {
            estado = EstadoJuego.JUGANDO;
        }
    }

    /** Ejecuta un tick de simulación cuando el estado es JUGANDO. */
    public void actualizarTick(double dx, double dy, List<ItemRecolectable> nuevosItems) {
        if (estado != EstadoJuego.JUGANDO) {
            return;
        }

        if (nuevosItems != null && !nuevosItems.isEmpty()) {
            items.addAll(nuevosItems);
        }

        pato.actualizar();
        pato.mover(dx, dy);

        for (Auto auto : autos) {
            auto.actualizar();
        }

        actualizarYRecolectarItems();
        procesarColisionesConAutos();
        verificarMetaNivel();
    }

    private void actualizarYRecolectarItems() {
        Iterator<ItemRecolectable> it = items.iterator();
        while (it.hasNext()) {
            ItemRecolectable item = it.next();
            item.actualizar();
            if (Collision.overlaps(pato.circulo(), item.circulo())) {
                if (item instanceof Moneda) {
                    pato.sumarPuntos(puntosMonedaNivelActual());
                } else {
                    item.aplicarA(pato);
                }
                it.remove();
            } else if (item.expirado()) {
                it.remove();
            }
        }
    }

    public int puntosMonedaNivelActual() {
        return switch (nivelActual) {
            case CIUDAD_DIA -> 100;
            case CIUDAD_ATARDECER -> 200;
            case CIUDAD_NOCHE -> 300;
            case ESTANQUE -> 0;
        };
    }

    private void procesarColisionesConAutos() {
        if (pato.esInvulnerable()) {
            return;
        }
        for (Auto auto : autos) {
            if (Collision.overlaps(pato.circulo(), auto.circulo())) {
                if (pato.recibirGolpe() && !pato.estaVivo()) {
                    estado = EstadoJuego.GAME_OVER;
                }
                break;
            }
        }
    }

    private void verificarMetaNivel() {
        if (estado != EstadoJuego.JUGANDO || pato.y() > META_Y) {
            return;
        }
        pato.sumarPuntos(PUNTOS_POR_CRUCE);
        Nivel siguiente = nivelActual.siguiente();
        if (siguiente == null || siguiente == Nivel.ESTANQUE) {
            nivelActual = Nivel.ESTANQUE;
            estado = EstadoJuego.VICTORIA;
            autos.clear();
            items.clear();
            pato.reiniciarEnAcera();
            return;
        }

        nivelActual = siguiente;
        pato.reiniciarEnAcera();
        items.clear();
        poblarAutosNivel(nivelActual);
    }

    private void poblarAutosNivel(Nivel nivel) {
        autos.clear();
        if (nivel == Nivel.ESTANQUE) {
            return;
        }
        double mult = nivel.multiplicadorVelocidad();
        double[] velocidadesBase = {4.0, -4.6, 5.2, -4.4, 5.8};
        for (int i = 0; i < CARRILES_Y.length; i++) {
            double y = CARRILES_Y[i];
            double vx = velocidadesBase[i] * mult;
            int variante = (i % 2) + 1;
            autos.add(new Auto(140.0 + i * 95.0, y, vx, i + 1, variante));
            autos.add(new Auto(520.0 - i * 60.0, y, vx, i + 1, (variante % 2) + 1));
        }
    }

    /** Calcula el desplazamiento vertical exacto para saltar entre acera, los 5 carriles y la meta. */
    public static double calcularSaltoVertical(double yActual, int direccion) {
        if (direccion == 0) {
            return 0.0;
        }
        int indiceMasCercano = 0;
        double mejorDistancia = Math.abs(yActual - FILAS_Y[0]);
        for (int i = 1; i < FILAS_Y.length; i++) {
            double dist = Math.abs(yActual - FILAS_Y[i]);
            if (dist < mejorDistancia) {
                mejorDistancia = dist;
                indiceMasCercano = i;
            }
        }
        int siguienteIndice = Math.clamp(indiceMasCercano + direccion, 0, FILAS_Y.length - 1);
        return FILAS_Y[siguienteIndice] - yActual;
    }

    /** Reinicia completamente la partida desde Nivel 1 con 3 vidas y 0 puntos. */
    public void reiniciarPartida() {
        this.nivelActual = Nivel.CIUDAD_DIA;
        this.estado = EstadoJuego.JUGANDO;
        this.pato = new Pato();
        this.items.clear();
        this.offsetFondoX = 0.0;
        poblarAutosNivel(nivelActual);
    }

    /** Restaura el estado completo desde una partida guardada. */
    public void restaurarEstado(
            Nivel nivel,
            EstadoJuego nuevoEstado,
            double nuevoOffsetFondoX,
            Pato patoRestaurado,
            List<Auto> autosRestaurados,
            List<ItemRecolectable> itemsRestaurados) {
        this.nivelActual = nivel;
        this.estado = nuevoEstado;
        this.offsetFondoX = nuevoOffsetFondoX;
        this.pato = patoRestaurado;
        this.autos.clear();
        this.autos.addAll(autosRestaurados);
        this.items.clear();
        this.items.addAll(itemsRestaurados);
    }
}
