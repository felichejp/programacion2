package boton;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import boton.modelo.Auto;
import boton.modelo.Botiquin;
import boton.modelo.EstadoJuego;
import boton.modelo.Moneda;
import boton.modelo.MotorJuego;
import boton.modelo.Nivel;
import boton.persistencia.RepositorioPartida;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class RepositorioPartidaTest {

    @Test
    void cargarArchivoInexistenteDevuelveEmptySinExcepcion() throws IOException {
        Path temp = Files.createTempFile("pato-no-existe-", ".csv");
        Files.deleteIfExists(temp);
        RepositorioPartida repo = new RepositorioPartida();
        assertTrue(repo.cargar(temp).isEmpty());
    }

    @Test
    void guardarYCargarRestauraNivelOffsetPatoYTodosLosObjetos() throws IOException {
        Path temp = Files.createTempFile("pato-partida-", ".csv");
        try {
            MotorJuego original = new MotorJuego();
            original.pato().fijarPosicion(320.0, 290.0);
            original.pato().fijarEstado(4, 750, 15);
            original.fijarOffsetFondoX(123.5);
            original.actualizarTick(0.0, 0.0, List.of(
                    new Moneda(200.0, 140.0, 250),
                    new Botiquin(500.0, 365.0, 180)));

            RepositorioPartida repo = new RepositorioPartida();
            repo.guardar(temp, original);

            Optional<MotorJuego> restauradoOpt = repo.cargar(temp);
            assertTrue(restauradoOpt.isPresent());
            MotorJuego restaurado = restauradoOpt.get();
            assertEquals(original.nivelActual(), restaurado.nivelActual());
            assertEquals(original.offsetFondoX(), restaurado.offsetFondoX(), 1e-6);
            assertEquals(original.pato().x(), restaurado.pato().x(), 1e-6);
            assertEquals(original.pato().y(), restaurado.pato().y(), 1e-6);
            assertEquals(4, restaurado.pato().vidas());
            assertEquals(750, restaurado.pato().puntos());
            assertEquals(original.autos().size(), restaurado.autos().size());
            assertEquals(2, restaurado.items().size());
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    @Test
    void cargarPartidaGuardadaComoPausadaRestauraEstadoPausado() throws IOException {
        Path temp = Files.createTempFile("pato-pausa-", ".csv");
        try {
            MotorJuego motor = new MotorJuego();
            motor.pausar();
            RepositorioPartida repo = new RepositorioPartida();
            repo.guardar(temp, motor);

            MotorJuego restaurado = repo.cargar(temp).orElseThrow();
            assertEquals(EstadoJuego.PAUSADO, restaurado.estado());
            restaurado.reanudar();
            assertEquals(EstadoJuego.JUGANDO, restaurado.estado());
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    @Test
    void cargarOmiteLineasDeObjetosCorruptasSinPerderValidos() throws IOException {
        Path temp = Files.createTempFile("pato-corrupto-", ".csv");
        try {
            String contenido = String.join("\n",
                    "ESTADO,PAUSADO,2,45.0",
                    "BOTON,400.0,300.0,3,500,0",
                    "AUTO,150.0,140.0,3.5,1,1",
                    "AUTO,NO_NUM,140.0,3.5,1,1",
                    "MONEDA,250.0,215.0,120",
                    "DESCONOCIDO,1,2,3");
            Files.writeString(temp, contenido);

            RepositorioPartida repo = new RepositorioPartida();
            MotorJuego restaurado = repo.cargar(temp).orElseThrow();
            assertEquals(2, repo.lineasInvalidasOmitidas());
            assertEquals(Nivel.CIUDAD_ATARDECER, restaurado.nivelActual());
            assertEquals(1, restaurado.autos().size());
            assertEquals(1, restaurado.items().size());
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    @Test
    void cargarSinCabeceraValidaDeEstadoLanzaExcepcion() throws IOException {
        Path temp = Files.createTempFile("pato-sin-cabecera-", ".csv");
        try {
            Files.writeString(temp, "AUTO,150.0,140.0,3.5,1,1\n");
            RepositorioPartida repo = new RepositorioPartida();
            assertThrows(IllegalArgumentException.class, () -> repo.cargar(temp));
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
