package boton;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import boton.modelo.Entidad;
import boton.modelo.Pato;
import org.junit.jupiter.api.Test;

class PatoTest {

    @Test
    void iniciaEnAceraInferiorConTresVidas() {
        Pato pato = new Pato();
        assertEquals(Pato.POSICION_INICIAL_X, pato.x(), 1e-6);
        assertEquals(Pato.POSICION_INICIAL_Y, pato.y(), 1e-6);
        assertEquals(3, pato.vidas());
        assertEquals(0, pato.puntos());
        assertTrue(pato.estaVivo());
        assertFalse(pato.esInvulnerable());
    }

    @Test
    void seMueveEnCuatroDirecciones() {
        Pato pato = new Pato();
        pato.mover(10.0, -20.0);
        assertEquals(410.0, pato.x(), 1e-6);
        assertEquals(520.0, pato.y(), 1e-6);
        pato.mover(-15.0, 5.0);
        assertEquals(395.0, pato.x(), 1e-6);
        assertEquals(525.0, pato.y(), 1e-6);
    }

    @Test
    void quedaAcotadoDentroDeLaPantalla() {
        Pato pato = new Pato();
        pato.mover(-2000.0, -2000.0);
        assertEquals(Pato.RADIO, pato.x(), 1e-6);
        assertEquals(Pato.RADIO, pato.y(), 1e-6);

        pato.mover(5000.0, 5000.0);
        assertEquals(Entidad.ANCHO_PANTALLA - Pato.RADIO, pato.x(), 1e-6);
        assertEquals(Entidad.ALTO_PANTALLA - Pato.RADIO, pato.y(), 1e-6);
    }

    @Test
    void recibirGolpeRestaVidaReiniciaEnAceraYActivaInvulnerabilidad() {
        Pato pato = new Pato();
        pato.mover(100.0, -200.0);
        assertTrue(pato.recibirGolpe());
        assertEquals(2, pato.vidas());
        assertEquals(Pato.POSICION_INICIAL_X, pato.x(), 1e-6);
        assertEquals(Pato.POSICION_INICIAL_Y, pato.y(), 1e-6);
        assertTrue(pato.esInvulnerable());
        assertEquals(Pato.DURACION_INVULNERABILIDAD, pato.framesInvulnerable());
    }

    @Test
    void golpeMientrasEstaInvulnerableNoRestaVida() {
        Pato pato = new Pato();
        assertTrue(pato.recibirGolpe());
        assertFalse(pato.recibirGolpe());
        assertEquals(2, pato.vidas());
        for (int i = 0; i < Pato.DURACION_INVULNERABILIDAD; i++) {
            pato.actualizar();
        }
        assertFalse(pato.esInvulnerable());
    }

    @Test
    void ganarVidaRespetaMaximoDeCincoVidas() {
        Pato pato = new Pato();
        pato.ganarVida();
        pato.ganarVida();
        pato.ganarVida();
        assertEquals(Pato.VIDAS_MAXIMAS, pato.vidas());
    }

    @Test
    void alLlegarACeroVidasNoEstaVivoYRechazaGolpes() {
        Pato pato = new Pato();
        pato.fijarEstado(1, 300, 0);
        assertTrue(pato.recibirGolpe());
        assertEquals(0, pato.vidas());
        assertFalse(pato.estaVivo());
        assertFalse(pato.recibirGolpe());
    }
}
