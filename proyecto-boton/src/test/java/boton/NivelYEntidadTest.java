package boton;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import boton.modelo.Entidad;
import boton.modelo.EstadoJuego;
import boton.modelo.Nivel;
import org.junit.jupiter.api.Test;

class NivelYEntidadTest {

    private static final class EntidadPrueba extends Entidad {
        EntidadPrueba(double x, double y, double radio) {
            super(x, y, radio);
        }
    }

    @Test
    void progresionDeNivelesYMultiplicador() {
        assertEquals(Nivel.CIUDAD_ATARDECER, Nivel.CIUDAD_DIA.siguiente());
        assertEquals(Nivel.CIUDAD_NOCHE, Nivel.CIUDAD_ATARDECER.siguiente());
        assertEquals(Nivel.ESTANQUE, Nivel.CIUDAD_NOCHE.siguiente());
        assertNull(Nivel.ESTANQUE.siguiente());
        assertTrue(Nivel.CIUDAD_NOCHE.multiplicadorVelocidad() > Nivel.CIUDAD_DIA.multiplicadorVelocidad());
        assertEquals(EstadoJuego.JUGANDO, EstadoJuego.valueOf("JUGANDO"));
    }

    @Test
    void porNumeroInvalidoLanzaExcepcion() {
        assertEquals(Nivel.CIUDAD_DIA, Nivel.porNumero(1));
        assertEquals(Nivel.ESTANQUE, Nivel.porNumero(4));
        assertThrows(IllegalArgumentException.class, () -> Nivel.porNumero(99));
    }

    @Test
    void entidadCalculaCirculoYRechazaRadioNoPositivo() {
        EntidadPrueba entidad = new EntidadPrueba(120.0, 240.0, 15.0);
        assertEquals(120.0, entidad.circulo().centerX(), 1e-6);
        assertEquals(240.0, entidad.circulo().centerY(), 1e-6);
        assertEquals(15.0, entidad.circulo().radius(), 1e-6);
        assertThrows(IllegalArgumentException.class, () -> new EntidadPrueba(10.0, 10.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new EntidadPrueba(10.0, 10.0, -5.0));
    }

    @Test
    void entidadActualizaPosicionConDesplazarYFijar() {
        EntidadPrueba entidad = new EntidadPrueba(100.0, 200.0, 10.0);
        entidad.desplazar(15.0, -25.0);
        assertEquals(115.0, entidad.x(), 1e-6);
        assertEquals(175.0, entidad.y(), 1e-6);
        entidad.fijarPosicion(300.0, 400.0);
        assertEquals(300.0, entidad.x(), 1e-6);
        assertEquals(400.0, entidad.y(), 1e-6);
    }
}
