package boton;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import boton.hilos.AnimadorFondo;
import boton.hilos.BuzonObjetos;
import boton.hilos.GeneradorItems;
import boton.modelo.Entidad;
import boton.modelo.ItemRecolectable;
import boton.modelo.Moneda;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class HilosYScrollTest {

    @Test
    void buzonRechazaNuloYSoportaMultiplesHilosSinPerderItems() throws InterruptedException {
        BuzonObjetos buzon = new BuzonObjetos();
        assertThrows(IllegalArgumentException.class, () -> buzon.depositar(null));

        int hilos = 4;
        int porHilo = 200;
        List<Thread> productores = new ArrayList<>();
        for (int h = 0; h < hilos; h++) {
            Thread t = new Thread(() -> {
                for (int i = 0; i < porHilo; i++) {
                    buzon.depositar(new Moneda(100.0, 140.0, 300));
                }
            });
            productores.add(t);
            t.start();
        }
        for (Thread t : productores) {
            t.join();
        }
        assertEquals(800, buzon.totalDepositados());
        assertEquals(800, buzon.extraerPendientes().size());
    }

    @Test
    void buzonExtraerPendientesDevuelveCopiaDefensivaYLimpia() {
        BuzonObjetos buzon = new BuzonObjetos();
        buzon.depositar(new Moneda(200.0, 215.0, 300));
        List<ItemRecolectable> primera = buzon.extraerPendientes();
        assertEquals(1, primera.size());
        assertTrue(buzon.extraerPendientes().isEmpty());
    }

    @Test
    void animadorFondoAvanzaOffsetYSeCongelaCuandoEstaPausado() throws InterruptedException {
        AnimadorFondo animador = new AnimadorFondo(5.0, 10L);
        Thread hilo = new Thread(animador, "test-animador");
        hilo.start();
        Thread.sleep(45L);
        double offsetActivo = animador.offsetX();
        assertTrue(offsetActivo > 0.0);

        animador.fijarEnMovimiento(false);
        Thread.sleep(25L);
        double offsetPausado = animador.offsetX();
        Thread.sleep(35L);
        assertEquals(offsetPausado, animador.offsetX(), 1e-6);

        animador.detener();
        hilo.join(500L);
        assertFalse(hilo.isAlive());
    }

    @Test
    void animadorFondoHaceWrapAlSuperarAnchoDePantalla() {
        AnimadorFondo animador = new AnimadorFondo(10.0, 10L);
        animador.fijarOffsetX(Entidad.ANCHO_PANTALLA - 5.0);
        animador.avanzarPaso();
        assertEquals(5.0, animador.offsetX(), 1e-6);
    }

    @Test
    void generadorItemsProduceItemsYSeDetieneCooperativamente() throws InterruptedException {
        BuzonObjetos buzon = new BuzonObjetos();
        GeneradorItems generador = new GeneradorItems(buzon, 10L);
        Thread hilo = new Thread(generador, "test-generador");
        hilo.start();
        Thread.sleep(55L);
        generador.detener();
        hilo.join(500L);

        assertFalse(hilo.isAlive());
        assertFalse(buzon.extraerPendientes().isEmpty());
    }
}
