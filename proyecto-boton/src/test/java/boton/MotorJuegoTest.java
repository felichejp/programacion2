package boton;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import boton.modelo.Auto;
import boton.modelo.Botiquin;
import boton.modelo.EstadoJuego;
import boton.modelo.Moneda;
import boton.modelo.MotorJuego;
import boton.modelo.Nivel;
import boton.modelo.Pato;
import java.util.List;
import org.junit.jupiter.api.Test;

class MotorJuegoTest {

    @Test
    void iniciaEnCiudadDiaConAutosEnLosCincoCarriles() {
        MotorJuego motor = new MotorJuego();
        assertEquals(Nivel.CIUDAD_DIA, motor.nivelActual());
        assertEquals(EstadoJuego.JUGANDO, motor.estado());
        assertEquals(3, motor.pato().vidas());
        assertTrue(motor.autos().size() >= 5);
    }

    @Test
    void moverPatoEnEstadoPausadoNoMueveNiActualizaAutos() {
        MotorJuego motor = new MotorJuego();
        double patoYInicial = motor.pato().y();
        double autoXInicial = motor.autos().get(0).x();
        motor.pausar();
        assertEquals(EstadoJuego.PAUSADO, motor.estado());

        motor.actualizarTick(0.0, -50.0, List.of());
        assertEquals(patoYInicial, motor.pato().y(), 1e-6);
        assertEquals(autoXInicial, motor.autos().get(0).x(), 1e-6);
    }

    @Test
    void cruzarHastaMetaSumaPuntosYAvanzaDeDiaAAtardecerYNoche() {
        MotorJuego motor = new MotorJuego();
        motor.pato().fijarPosicion(400.0, MotorJuego.META_Y);
        motor.actualizarTick(0.0, 0.0, List.of());
        assertEquals(Nivel.CIUDAD_ATARDECER, motor.nivelActual());
        assertEquals(MotorJuego.PUNTOS_POR_CRUCE, motor.pato().puntos());
        assertEquals(Pato.POSICION_INICIAL_Y, motor.pato().y(), 1e-6);

        motor.pato().fijarPosicion(400.0, MotorJuego.META_Y);
        motor.actualizarTick(0.0, 0.0, List.of());
        assertEquals(Nivel.CIUDAD_NOCHE, motor.nivelActual());
        assertEquals(MotorJuego.PUNTOS_POR_CRUCE * 2, motor.pato().puntos());
    }

    @Test
    void cruzarNivelTresLlevaAEstanqueYEstadoVictoria() {
        MotorJuego motor = new MotorJuego();
        motor.pato().fijarPosicion(400.0, MotorJuego.META_Y);
        motor.actualizarTick(0.0, 0.0, List.of());
        motor.pato().fijarPosicion(400.0, MotorJuego.META_Y);
        motor.actualizarTick(0.0, 0.0, List.of());
        motor.pato().fijarPosicion(400.0, MotorJuego.META_Y);
        motor.actualizarTick(0.0, 0.0, List.of());

        assertEquals(Nivel.ESTANQUE, motor.nivelActual());
        assertEquals(EstadoJuego.VICTORIA, motor.estado());
        assertTrue(motor.autos().isEmpty());
    }

    @Test
    void colisionConAutoRestaVidaYLlegaAGameOverAlPerderLasTres() {
        MotorJuego motor = new MotorJuego();
        Auto primerAuto = motor.autos().get(0);
        for (int intento = 0; intento < 3; intento++) {
            motor.pato().fijarEstado(3 - intento, 0, 0);
            motor.pato().fijarPosicion(primerAuto.x() - primerAuto.velocidadX(), primerAuto.y());
            motor.actualizarTick(0.0, 0.0, List.of());
        }
        assertEquals(0, motor.pato().vidas());
        assertEquals(EstadoJuego.GAME_OVER, motor.estado());
    }

    @Test
    void recogerMonedaYBotiquinEnTickActualizaEstadoYRemueveItems() {
        MotorJuego motor = new MotorJuego();
        motor.pato().fijarEstado(2, 0, 0);
        Moneda moneda = new Moneda(motor.pato().x(), motor.pato().y(), 100);
        Botiquin botiquin = new Botiquin(motor.pato().x(), motor.pato().y(), 100);

        motor.actualizarTick(0.0, 0.0, List.of(moneda, botiquin));
        assertEquals(Moneda.VALOR_PUNTOS, motor.pato().puntos());
        assertEquals(3, motor.pato().vidas());
        assertTrue(motor.items().isEmpty());
    }

    @Test
    void alternarPausaCambiaEntreJugandoYPausadoSinAfectarVictoria() {
        MotorJuego motor = new MotorJuego();
        motor.alternarPausa();
        assertEquals(EstadoJuego.PAUSADO, motor.estado());
        motor.alternarPausa();
        assertEquals(EstadoJuego.JUGANDO, motor.estado());

        motor.restaurarEstado(Nivel.ESTANQUE, EstadoJuego.VICTORIA, 0.0, new Pato(), List.of(), List.of());
        motor.alternarPausa();
        assertEquals(EstadoJuego.VICTORIA, motor.estado());
    }

    @Test
    void reiniciarPartidaRestauraNivelInicialVidasYPuntosTrasTerminar() {
        MotorJuego motor = new MotorJuego();
        motor.restaurarEstado(Nivel.ESTANQUE, EstadoJuego.VICTORIA, 120.0, new Pato(), List.of(), List.of());
        motor.pato().fijarEstado(1, 1500, 30);

        motor.reiniciarPartida();
        assertEquals(Nivel.CIUDAD_DIA, motor.nivelActual());
        assertEquals(EstadoJuego.JUGANDO, motor.estado());
        assertEquals(3, motor.pato().vidas());
        assertEquals(0, motor.pato().puntos());
        assertEquals(0.0, motor.offsetFondoX(), 1e-6);
        assertTrue(motor.autos().size() >= 5);
    }

    @Test
    void autosTienenMayorRapidezInicialYEscalaDificultad() {
        MotorJuego motor = new MotorJuego();
        for (Auto auto : motor.autos()) {
            assertTrue(Math.abs(auto.velocidadX()) >= 4.0);
        }
        assertTrue(Nivel.CIUDAD_NOCHE.multiplicadorVelocidad() >= 1.8);
    }

    @Test
    void saltoVerticalCaeExactamenteEnCadaUnoDeLosCincoCarrilesYMeta() {
        double y = Pato.POSICION_INICIAL_Y;
        double[] esperados = {440.0, 365.0, 290.0, 215.0, 140.0, 60.0};
        for (double esperado : esperados) {
            y += MotorJuego.calcularSaltoVertical(y, -1);
            assertEquals(esperado, y, 1e-6);
        }
    }
}
