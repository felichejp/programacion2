package proyecto.inicio;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class InitTestProyecto {

    private static final int TOTAL_PRUEBAS = 40;

    @FunctionalInterface
    private interface Prueba {
        void ejecutar() throws Exception;
    }

    private static int verdes;
    private static int rojas;

    private InitTestProyecto() {
    }

    public static void main(String[] args) {
        System.out.println("=== Pruebas TDD de Snake ===");

        ejecutar("01 longitud inicial", () -> igual(3, new Viborita(40, 30).longitud()));
        ejecutar("02 cabeza inicial centrada", () -> igual(new Posicion(20, 15), new Viborita(40, 30).cabeza()));
        ejecutar("03 dirección inicial derecha", () -> igual(Viborita.Direccion.DERECHA, new Viborita(40, 30).direccion()));
        ejecutar("04 vidas iniciales", () -> igual(3, new Viborita(40, 30).vidas()));
        ejecutar("05 puntuación inicial", () -> igual(0, new Viborita(40, 30).puntos()));
        ejecutar("06 nivel inicial", () -> igual(1, new Viborita(40, 30).nivel()));
        ejecutar("07 avanza una celda", () -> {
            Viborita snake = new Viborita(40, 30);
            snake.avanzar();
            igual(new Posicion(21, 15), snake.cabeza());
        });
        ejecutar("08 el cuerpo sigue a la cabeza", () -> {
            Viborita snake = new Viborita(40, 30);
            Posicion cabezaAnterior = snake.cabeza();
            snake.avanzar();
            igual(cabezaAnterior, snake.posiciones().get(1));
        });
        ejecutar("09 cambia a dirección perpendicular", () -> {
            Viborita snake = new Viborita(40, 30);
            cierto(snake.cambiarDireccion(Viborita.Direccion.ARRIBA));
            igual(Viborita.Direccion.ARRIBA, snake.direccion());
        });
        ejecutar("10 impide reversa inmediata", () -> {
            Viborita snake = new Viborita(40, 30);
            cierto(!snake.cambiarDireccion(Viborita.Direccion.IZQUIERDA));
            igual(Viborita.Direccion.DERECHA, snake.direccion());
        });
        ejecutar("11 envuelve el borde derecho", () -> {
            Viborita snake = new Viborita(3, 5);
            snake.avanzar();
            snake.avanzar();
            igual(0, snake.cabeza().x());
        });
        ejecutar("12 envuelve el borde izquierdo", () -> {
            Viborita snake = new Viborita(3, 5);
            snake.avanzar();
            snake.avanzar();
            snake.cambiarDireccion(Viborita.Direccion.ARRIBA);
            snake.avanzar();
            snake.cambiarDireccion(Viborita.Direccion.IZQUIERDA);
            snake.avanzar();
            igual(2, snake.cabeza().x());
        });
        ejecutar("13 envuelve el borde inferior", () -> {
            Viborita snake = new Viborita(5, 3);
            snake.cambiarDireccion(Viborita.Direccion.ABAJO);
            snake.avanzar();
            snake.avanzar();
            igual(0, snake.cabeza().y());
        });
        ejecutar("14 envuelve el borde superior", () -> {
            Viborita snake = new Viborita(5, 3);
            snake.cambiarDireccion(Viborita.Direccion.ARRIBA);
            snake.avanzar();
            snake.avanzar();
            igual(2, snake.cabeza().y());
        });
        ejecutar("15 comer suma diez puntos", () -> {
            Viborita snake = new Viborita(40, 30);
            snake.comer();
            igual(10, snake.puntos());
        });
        ejecutar("16 comer aumenta la longitud al avanzar", () -> {
            Viborita snake = new Viborita(40, 30);
            snake.comer();
            snake.avanzar();
            igual(4, snake.longitud());
        });
        ejecutar("17 cinco comidas suben de nivel", () -> {
            Viborita snake = new Viborita(40, 30);
            for (int i = 0; i < 5; i++) {
                snake.comer();
            }
            igual(2, snake.nivel());
        });
        ejecutar("18 subir nivel acelera el movimiento", () -> {
            Viborita snake = new Viborita(40, 30);
            int inicial = snake.intervaloMovimientoMillis();
            for (int i = 0; i < 5; i++) {
                snake.comer();
            }
            cierto(snake.intervaloMovimientoMillis() < inicial);
        });
        ejecutar("19 perder una vida", () -> {
            Viborita snake = new Viborita(40, 30);
            snake.perderVidaYReiniciar();
            igual(2, snake.vidas());
        });
        ejecutar("20 las vidas no bajan de cero", () -> {
            Viborita snake = new Viborita(40, 30);
            for (int i = 0; i < 5; i++) {
                snake.perderVidaYReiniciar();
            }
            igual(0, snake.vidas());
        });
        ejecutar("21 detecta choque con el propio cuerpo", () -> {
            Viborita snake = new Viborita(4, 4);
            snake.comer();
            snake.comer();
            snake.cambiarDireccion(Viborita.Direccion.ARRIBA);
            snake.avanzar();
            snake.cambiarDireccion(Viborita.Direccion.IZQUIERDA);
            snake.avanzar();
            snake.cambiarDireccion(Viborita.Direccion.ABAJO);
            cierto(!snake.avanzar());
        });
        ejecutar("22 reiniciar devuelve la serpiente al centro", () -> {
            Viborita snake = new Viborita(40, 30);
            snake.avanzar();
            snake.perderVidaYReiniciar();
            igual(new Posicion(20, 15), snake.cabeza());
        });
        ejecutar("23 reiniciar restablece la dirección", () -> {
            Viborita snake = new Viborita(40, 30);
            snake.cambiarDireccion(Viborita.Direccion.ARRIBA);
            snake.perderVidaYReiniciar();
            igual(Viborita.Direccion.DERECHA, snake.direccion());
        });
        ejecutar("24 perder vida conserva la puntuación", () -> {
            Viborita snake = new Viborita(40, 30);
            snake.comer();
            snake.perderVidaYReiniciar();
            igual(10, snake.puntos());
        });
        ejecutar("25 la comida aparece dentro del tablero", () -> {
            Posicion comida = Comida.generar(10, 8, List.of(), new Random(7));
            cierto(comida.x() >= 0 && comida.x() < 10 && comida.y() >= 0 && comida.y() < 8);
        });
        ejecutar("26 la comida evita las celdas ocupadas", () -> {
            List<Posicion> ocupadas = new ArrayList<>();
            for (int y = 0; y < 4; y++) {
                for (int x = 0; x < 4; x++) {
                    if (x != 3 || y != 3) {
                        ocupadas.add(new Posicion(x, y));
                    }
                }
            }
            igual(new Posicion(3, 3), Comida.generar(4, 4, ocupadas, new Random(5)));
        });
        ejecutar("27 semilla fija reproduce la comida", () -> {
            Posicion una = Comida.generar(9, 7, List.of(), new Random(123));
            Posicion otra = Comida.generar(9, 7, List.of(), new Random(123));
            igual(una, otra);
        });
        ejecutar("28 ranking ordena y limita el top", () -> {
            TablaRecords records = new TablaRecords();
            records.registrar(new RegistroRecord("ANA", 10, 1));
            records.registrar(new RegistroRecord("LUZ", 50, 2));
            records.registrar(new RegistroRecord("SOL", 30, 2));
            igual("LUZ", records.top(1).get(0).jugador());
            igual(1, records.top(1).size());
        });
        ejecutar("29 ranking se guarda y carga", () -> {
            Path archivo = Files.createTempFile("snake-records-", ".csv");
            try {
                TablaRecords original = new TablaRecords();
                original.registrar(new RegistroRecord("Ana María", 80, 3));
                original.registrar(new RegistroRecord("SOL", 40, 2));
                RepositorioRecords repositorio = new RepositorioRecords();
                repositorio.guardar(archivo, original);
                igual(original.top(10), repositorio.cargar(archivo).top(10));
            } finally {
                Files.deleteIfExists(archivo);
            }
        });
        ejecutar("30 sprite de cabeza hacia arriba", () ->
                igual("/viboraup.png", Viborita.Direccion.ARRIBA.recursoSprite()));
        ejecutar("31 sprite de cabeza hacia abajo", () ->
                igual("/viboradown.png", Viborita.Direccion.ABAJO.recursoSprite()));
        ejecutar("32 sprite de cabeza hacia la izquierda", () ->
                igual("/viboraleft.png", Viborita.Direccion.IZQUIERDA.recursoSprite()));
        ejecutar("33 sprite de cabeza hacia la derecha", () ->
                igual("/vibora.png", Viborita.Direccion.DERECHA.recursoSprite()));
        ejecutar("34 las bombas se activan desde el nivel tres", () -> {
            cierto(!Bomba.seActivaEnNivel(1));
            cierto(!Bomba.seActivaEnNivel(2));
            cierto(Bomba.seActivaEnNivel(3));
            cierto(Bomba.seActivaEnNivel(4));
        });
        ejecutar("35 bombas aleatorias no ocupan la misma celda", () -> {
            List<Posicion> ocupadas = new ArrayList<>();
            for (int y = 0; y < 5; y++) {
                for (int x = 0; x < 5; x++) {
                    if (!(x == 4 && y == 4) && !(x == 3 && y == 3)) {
                        ocupadas.add(new Posicion(x, y));
                    }
                }
            }
            Bomba primera = Bomba.generar(5, 5, ocupadas, new Random(11));
            cierto(primera.posicion().equals(new Posicion(4, 4))
                    || primera.posicion().equals(new Posicion(3, 3)));
            cierto(primera.framesRestantes() >= Bomba.DURACION_MINIMA_FRAMES
                    && primera.framesRestantes() <= Bomba.DURACION_MAXIMA_FRAMES);
            cierto(primera.colisiona(primera.posicion()));
            ocupadas.add(primera.posicion());
            Bomba segunda = Bomba.generar(5, 5, ocupadas, new Random(12));
            cierto(!primera.posicion().equals(segunda.posicion()));
        });
        ejecutar("36 bomba desaparece al agotarse su tiempo", () -> {
            Bomba bomba = new Bomba(new Posicion(2, 2), 3);
            cierto(bomba.actualizar());
            cierto(bomba.actualizar());
            cierto(!bomba.actualizar());
            cierto(!bomba.activa());
            igual(0, bomba.framesRestantes());
        });
        ejecutar("37 los intervalos aleatorios están acotados", () -> {
            Random aleatorio = new Random(38);
            for (int i = 0; i < 100; i++) {
                int intervalo = Bomba.siguienteIntervalo(aleatorio);
                cierto(intervalo >= Bomba.INTERVALO_MINIMO_APARICION_FRAMES
                        && intervalo <= Bomba.INTERVALO_MAXIMO_APARICION_FRAMES);
            }
        });
        ejecutar("38 comida inicia visible dentro del tablero", () -> {
            Comida comida = new Comida(10, 8, List.of(), new Random(39));
            cierto(comida.visible());
            Posicion posicion = comida.posicion();
            cierto(posicion.x() >= 0 && posicion.x() < 10 && posicion.y() >= 0 && posicion.y() < 8);
            cierto(comida.framesRestantes() >= Comida.DURACION_MINIMA_FRAMES
                    && comida.framesRestantes() <= Comida.DURACION_MAXIMA_FRAMES);
        });
        ejecutar("39 recoger comida la oculta y programa reaparición", () -> {
            Comida comida = new Comida(10, 8, List.of(), new Random(40));
            comida.recoger();
            cierto(!comida.visible());
            cierto(comida.framesHastaReaparicion() >= Comida.ESPERA_MINIMA_FRAMES
                    && comida.framesHastaReaparicion() <= Comida.ESPERA_MAXIMA_FRAMES);
            lanza(IllegalStateException.class, comida::posicion);
        });
        ejecutar("40 la comida desaparece al terminar su duración aleatoria", () -> {
            Comida comida = new Comida(10, 8, List.of(), new Random(41));
            int duracion = comida.framesRestantes();
            for (int i = 0; i < duracion; i++) {
                comida.actualizar(List.of());
            }
            cierto(!comida.visible());
        });

        System.out.println("----------------------------------------");
        System.out.println("Resultado TDD: " + verdes + "/" + TOTAL_PRUEBAS
                + " VERDE, " + rojas + "/" + TOTAL_PRUEBAS + " ROJO.");
        if (rojas > 0) {
            System.exit(1);
        }
    }

    private static void ejecutar(String titulo, Prueba prueba) {
        try {
            prueba.ejecutar();
            verdes++;
            System.out.println("[VERDE] " + titulo);
        } catch (Throwable fallo) {
            rojas++;
            System.out.println("[ROJO]  " + titulo + " -> " + fallo.getMessage());
        }
    }

    private static void igual(Object esperado, Object actual) {
        if (esperado == null ? actual != null : !esperado.equals(actual)) {
            throw new AssertionError("Esperado: " + esperado + "; actual: " + actual);
        }
    }

    private static void cierto(boolean condicion) {
        if (!condicion) {
            throw new AssertionError("La condición debía ser verdadera.");
        }
    }

    private static void lanza(Class<? extends Throwable> tipo, Prueba accion) throws Exception {
        try {
            accion.ejecutar();
        } catch (Throwable fallo) {
            if (tipo.isInstance(fallo)) {
                return;
            }
            throw new AssertionError("Se esperaba " + tipo.getSimpleName() + " y se recibió "
                    + fallo.getClass().getSimpleName(), fallo);
        }
        throw new AssertionError("Se esperaba " + tipo.getSimpleName());
    }
}
