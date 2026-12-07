package boton;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import boton.modelo.Auto;
import boton.modelo.Botiquin;
import boton.modelo.Entidad;
import boton.modelo.Moneda;
import boton.modelo.Pato;
import org.junit.jupiter.api.Test;

class AutoEItemsTest {

    @Test
    void autoAvanzaADerechaYEnvuelvePorIzquierda() {
        Auto auto = new Auto(Entidad.ANCHO_PANTALLA + Auto.RADIO + 1.0, 140.0, 4.0, 1, 1);
        auto.actualizar();
        assertEquals(-Auto.RADIO, auto.x(), 1e-6);
    }

    @Test
    void autoAvanzaAIzquierdaYEnvuelvePorDerecha() {
        Auto auto = new Auto(-Auto.RADIO - 1.0, 215.0, -4.0, 2, 2);
        auto.actualizar();
        assertEquals(Entidad.ANCHO_PANTALLA + Auto.RADIO, auto.x(), 1e-6);
    }

    @Test
    void autoRechazaVelocidadCeroOCarrilInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Auto(100.0, 140.0, 0.0, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Auto(100.0, 140.0, 3.0, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Auto(100.0, 140.0, 3.0, 6, 1));
    }

    @Test
    void monedaSumaCienPuntosAlPato() {
        Pato pato = new Pato();
        Moneda moneda = new Moneda(400.0, 300.0, 300);
        moneda.aplicarA(pato);
        assertEquals(Moneda.VALOR_PUNTOS, pato.puntos());
        assertEquals("MONEDA", moneda.tipo());
    }

    @Test
    void botiquinSumaUnaVidaSinPasarDelMaximo() {
        Pato pato = new Pato();
        pato.fijarEstado(2, 0, 0);
        Botiquin botiquin = new Botiquin(400.0, 300.0, 300);
        botiquin.aplicarA(pato);
        assertEquals(3, pato.vidas());
        assertEquals("BOTIQUIN", botiquin.tipo());
    }

    @Test
    void itemExpiraAlAgotarSusTicks() {
        Moneda moneda = new Moneda(200.0, 200.0, 2);
        assertFalse(moneda.expirado());
        moneda.actualizar();
        assertFalse(moneda.expirado());
        moneda.actualizar();
        assertTrue(moneda.expirado());
    }

    @Test
    void itemRechazaDuracionNegativa() {
        assertThrows(IllegalArgumentException.class, () -> new Moneda(100.0, 100.0, -1));
        assertThrows(IllegalArgumentException.class, () -> new Botiquin(100.0, 100.0, -5));
    }
}
