package boton.hilos;

import boton.modelo.Botiquin;
import boton.modelo.Entidad;
import boton.modelo.ItemRecolectable;
import boton.modelo.Moneda;
import boton.modelo.MotorJuego;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Hilo 2 (Runnable): genera periódicamente monedas y botiquines en los 5 carriles.
 */
public final class GeneradorItems implements Runnable {

    private static final double MARGEN_X = 60.0;

    private final BuzonObjetos buzon;
    private final long intervaloMs;
    private volatile boolean activo = true;
    private volatile boolean generando = true;
    private int contador;

    public GeneradorItems(BuzonObjetos buzon, long intervaloMs) {
        if (buzon == null || intervaloMs <= 0L) {
            throw new IllegalArgumentException("El buzón y el intervalo deben ser válidos.");
        }
        this.buzon = buzon;
        this.intervaloMs = intervaloMs;
    }

    public void fijarActivoGenerando(boolean generando) {
        this.generando = generando;
    }

    public void detener() {
        this.activo = false;
    }

    @Override
    public void run() {
        while (activo) {
            try {
                Thread.sleep(intervaloMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            if (!activo) {
                break;
            }
            if (generando) {
                buzon.depositar(crearSiguienteItem());
                contador++;
            }
        }
    }

    private ItemRecolectable crearSiguienteItem() {
        double x = MARGEN_X
                + ThreadLocalRandom.current().nextDouble(Entidad.ANCHO_PANTALLA - 2.0 * MARGEN_X);
        int indiceCarril = ThreadLocalRandom.current().nextInt(MotorJuego.CARRILES_Y.length);
        double y = MotorJuego.CARRILES_Y[indiceCarril];
        // Cada 4 ítems genera un botiquín y el resto monedas
        return (contador % 4 == 3)
                ? new Botiquin(x, y, ItemRecolectable.DURACION_POR_DEFECTO)
                : new Moneda(x, y, ItemRecolectable.DURACION_POR_DEFECTO);
    }
}
