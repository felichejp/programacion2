package proyecto_final.inicio;

// Imagen usada en las pruebas para comprobar las texturas cargadas.
import gamelab.graphics.GameImage;
import proyecto_final.inicio.LectorTeclas.DireccionConteo;
import proyecto_final.inicio.Serpiente.Celda;
import proyecto_final.inicio.Serpiente.Direccion;
import proyecto_final.inicio.Serpiente.ResultadoMovimiento;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Pruebas ejecutables sin JUnit: comprueba todas las reglas principales.
public final class InitTest {
    // Códigos de color para mostrar aprobadas y fallidas en la consola.
    private static final String VERDE = "\u001B[32m";
    private static final String ROJO = "\u001B[31m";
    private static final String REINICIAR_COLOR = "\u001B[0m";
    // Contadores globales del resultado de las pruebas.
    private static int aprobadas;
    private static int fallidas;

    // Impide crear instancias porque esta clase solo expone el programa principal.
    private InitTest() {
    }

    // Ejecuta los casos y devuelve estado distinto de cero si alguno falla.
    public static void main(String[] args) throws Exception {
        // Aísla los archivos temporales de récord y teclas para no alterar datos reales.
        Path directorioTemporal = Files.createTempDirectory("snake-tests");
        Path archivoRecord = directorioTemporal.resolve("datos/record.txt");
        RecordPersistencia persistencia = new RecordPersistencia(archivoRecord);

        // Ejecuta secuencialmente los casos de serpiente, frutas y persistencia.
        try {
            ejecutar(caso("La serpiente comienza con tres segmentos",
                    () -> exigir(new Serpiente(5, 5).segmentos().size() == 3,
                            "longitud inicial distinta de tres")));
            ejecutar(caso("La cabeza aparece en la celda inicial indicada",
                    () -> exigir(new Serpiente(5, 5).cabeza().equals(new Celda(5, 5)),
                            "posición inicial de cabeza incorrecta")));
            ejecutar(caso("La dirección inicial apunta a la derecha",
                    () -> exigir(new Serpiente(5, 5).direccion() == Direccion.DERECHA,
                            "dirección inicial incorrecta")));
            ejecutar(caso("El cuerpo comienza detrás de la cabeza",
                    () -> exigir(new Serpiente(5, 5).segmentos().get(1).equals(new Celda(4, 5)),
                            "el primer segmento no está detrás de la cabeza")));
            ejecutar(caso("Avanza una celda hacia la derecha",
                    () -> {
                        Serpiente serpiente = new Serpiente(5, 5);
                        exigir(serpiente.avanzar(10, 10, null) == ResultadoMovimiento.AVANZO,
                                "el movimiento no se registró como avance");
                        exigir(serpiente.cabeza().equals(new Celda(6, 5)),
                                "la cabeza no avanzó una columna");
                    }));
            ejecutar(caso("Conserva su longitud cuando no come",
                    () -> {
                        Serpiente serpiente = new Serpiente(5, 5);
                        serpiente.avanzar(10, 10, null);
                        exigir(serpiente.segmentos().size() == 3,
                                "la serpiente creció sin comer");
                    }));
            ejecutar(caso("Acepta un giro perpendicular",
                    () -> exigir(new Serpiente(5, 5).cambiarDireccion(Direccion.ARRIBA),
                            "rechazó un giro válido")));
            ejecutar(caso("Avanza hacia arriba después de girar",
                    () -> {
                        Serpiente serpiente = new Serpiente(5, 5);
                        serpiente.cambiarDireccion(Direccion.ARRIBA);
                        serpiente.avanzar(10, 10, null);
                        exigir(serpiente.cabeza().equals(new Celda(5, 4)),
                                "la fila no disminuyó al subir");
                    }));
            ejecutar(caso("Rechaza el giro contrario y mantiene su dirección",
                    () -> {
                        Serpiente serpiente = new Serpiente(5, 5);
                        serpiente.cambiarDireccion(Direccion.ARRIBA);
                        exigir(!serpiente.cambiarDireccion(Direccion.ABAJO),
                                "aceptó girar directamente hacia atrás");
                        exigir(serpiente.direccion() == Direccion.ARRIBA,
                                "cambió de dirección después del giro rechazado");
                    }));
            ejecutar(caso("Detecta cuando la cabeza alcanza la manzana",
                    () -> exigir(new Serpiente(3, 3).avanzar(8, 8, new Celda(4, 3))
                                    == ResultadoMovimiento.COMIO,
                            "no detectó la manzana")));
            ejecutar(caso("Crece un segmento al comer",
                    () -> {
                        Serpiente serpiente = new Serpiente(3, 3);
                        serpiente.avanzar(8, 8, new Celda(4, 3));
                        exigir(serpiente.segmentos().size() == 4,
                                "la longitud no aumentó al comer");
                    }));
            ejecutar(caso("La cabeza ocupa la celda de la manzana comida",
                    () -> {
                        Serpiente serpiente = new Serpiente(3, 3);
                        Celda manzana = new Celda(4, 3);
                        serpiente.avanzar(8, 8, manzana);
                        exigir(serpiente.cabeza().equals(manzana),
                                "la cabeza no terminó en la manzana");
                    }));
            ejecutar(caso("La manzana huidiza aparece cada tres manzanas comidas",
                    () -> {
                        exigir(!ManzanaHuidiza.debeAparecer(2),
                                "apareció antes de comer tres manzanas");
                        exigir(ManzanaHuidiza.debeAparecer(3),
                                "no apareció al comer la tercera manzana");
                        exigir(ManzanaHuidiza.debeAparecer(6),
                                "no volvió a aparecer al comer seis manzanas");
                    }));
            ejecutar(caso("La manzana huidiza se aleja y evita obstáculos",
                    () -> {
                        ManzanaHuidiza huidiza = new ManzanaHuidiza(new Celda(3, 3));
                        List<Celda> segmentos = List.of(
                                new Celda(2, 3), new Celda(1, 3), new Celda(1, 2));
                        huidiza.huir(segmentos, new Celda(3, 2), 5, 5);
                        exigir(huidiza.posicion().equals(new Celda(3, 4)),
                                "no eligió una celda libre que la aleje de la serpiente");
                    }));
            ejecutar(caso("La serpiente puede comerse la manzana huidiza y crecer",
                    () -> {
                        Serpiente serpiente = new Serpiente(3, 3);
                        Celda manzanaHuidiza = new Celda(4, 3);
                        exigir(serpiente.avanzar(8, 8, null, manzanaHuidiza)
                                        == ResultadoMovimiento.COMIO,
                                "no reconoció la manzana huidiza como alimento");
                        exigir(serpiente.cabeza().equals(manzanaHuidiza),
                                "la cabeza no llegó a la manzana huidiza");
                        exigir(serpiente.segmentos().size() == 4,
                                "la serpiente no creció al comerla");
                    }));
            ejecutar(caso("Termina al chocar con el borde izquierdo",
                    () -> comprobarChoque(new Serpiente(
                            List.of(new Celda(0, 1), new Celda(1, 1), new Celda(2, 1)),
                            Direccion.IZQUIERDA), 4, 4)));
            ejecutar(caso("Termina al chocar con el borde derecho",
                    () -> comprobarChoque(new Serpiente(
                            List.of(new Celda(3, 1), new Celda(2, 1), new Celda(1, 1)),
                            Direccion.DERECHA), 4, 4)));
            ejecutar(caso("Termina al chocar con el borde superior",
                    () -> comprobarChoque(new Serpiente(
                            List.of(new Celda(1, 0), new Celda(1, 1), new Celda(1, 2)),
                            Direccion.ARRIBA), 4, 4)));
            ejecutar(caso("Termina al chocar con el borde inferior",
                    () -> comprobarChoque(new Serpiente(
                            List.of(new Celda(1, 3), new Celda(1, 2), new Celda(1, 1)),
                            Direccion.ABAJO), 4, 4)));
            ejecutar(caso("Detecta el choque con el cuerpo y permite entrar en la cola libre",
                    () -> {
                        Serpiente cuerpo = new Serpiente(
                                List.of(new Celda(1, 1), new Celda(2, 1),
                                        new Celda(2, 2), new Celda(1, 2)),
                                Direccion.DERECHA);
                        exigir(cuerpo.avanzar(5, 5, null) == ResultadoMovimiento.CHOQUE,
                                "no detectó el choque con el cuerpo");

                        Serpiente cola = new Serpiente(
                                List.of(new Celda(1, 1), new Celda(1, 2),
                                        new Celda(2, 2), new Celda(2, 1)),
                                Direccion.DERECHA);
                        exigir(cola.avanzar(5, 5, null) == ResultadoMovimiento.AVANZO,
                                "no permitió entrar en la celda que deja libre la cola");
                    }));
            ejecutar(caso("Rechaza dimensiones inválidas del tablero",
                    () -> {
                        Serpiente serpiente = new Serpiente(3, 3);
                        esperarExcepcion(IllegalArgumentException.class,
                                () -> serpiente.avanzar(0, 5, null));
                        esperarExcepcion(IllegalArgumentException.class,
                                () -> serpiente.avanzar(5, -1, null));
                    }));
            ejecutar(caso("Rechaza una serpiente inicial vacía o con dirección nula",
                    () -> {
                        esperarExcepcion(IllegalArgumentException.class,
                                () -> new Serpiente(List.of(), Direccion.DERECHA));
                        esperarExcepcion(NullPointerException.class,
                                () -> new Serpiente(List.of(new Celda(0, 0)), null));
                    }));
            ejecutar(caso("Usa cero cuando todavía no existe un récord guardado",
                    () -> exigir(persistencia.leer() == 0,
                            "el récord inicial no fue cero")));
            ejecutar(caso("Guarda el primer récord y crea las carpetas necesarias",
                    () -> {
                        exigir(persistencia.guardarSiEsRecord(8),
                                "no guardó el primer récord");
                        exigir(Files.exists(archivoRecord),
                                "no creó el archivo de récord");
                    }));
            ejecutar(caso("Lee el récord y lo almacena como texto",
                    () -> {
                        exigir(persistencia.leer() == 8,
                                "leyó un valor distinto del récord");
                        exigir(Files.readString(archivoRecord, StandardCharsets.UTF_8).equals("8"),
                                "el archivo no contiene el récord como texto simple");
                    }));
            ejecutar(caso("No reemplaza el récord con una puntuación menor o igual",
                    () -> {
                        exigir(!persistencia.guardarSiEsRecord(5),
                                "aceptó una puntuación menor");
                        exigir(!persistencia.guardarSiEsRecord(8),
                                "aceptó una puntuación igual");
                        exigir(persistencia.leer() == 8,
                                "el récord cambió después de puntuaciones menores o iguales");
                    }));
            ejecutar(caso("Actualiza el récord cuando obtiene una puntuación mayor",
                    () -> {
                        exigir(persistencia.guardarSiEsRecord(12),
                                "no guardó la puntuación mayor");
                        exigir(persistencia.leer() == 12,
                                "no pudo leer el récord actualizado");
                    }));
            ejecutar(caso("Acepta espacios alrededor del valor guardado",
                    () -> {
                        Files.writeString(archivoRecord, " 17\n", StandardCharsets.UTF_8);
                        exigir(persistencia.leer() == 17,
                                "no eliminó los espacios al leer el récord");
                    }));
            ejecutar(caso("Rechaza récord vacío, no numérico o negativo",
                    () -> {
                        for (String contenido : List.of("", "no-es-numero", "-4")) {
                            Files.writeString(archivoRecord, contenido, StandardCharsets.UTF_8);
                            esperarExcepcion(IOException.class, persistencia::leer);
                        }
                        esperarExcepcion(IllegalArgumentException.class,
                                () -> persistencia.guardarSiEsRecord(-1));
                    }));
            ejecutar(caso("Carga la textura de fondo de 800 por 520 píxeles",
                    () -> {
                        GameImage fondo = new CargadorDeTexturas().cargar("/fondo.png");
                        exigir(fondo.width() == 800 && fondo.height() == 520,
                                "dimensiones incorrectas para el fondo");
                    }));
            ejecutar(caso("Carga la textura del cuerpo de 20 por 20 píxeles",
                    () -> comprobarTextura("/cuerpo.png")));
            ejecutar(caso("Carga la textura de la cabeza de 20 por 20 píxeles",
                    () -> comprobarTextura("/cabeza.png")));
            ejecutar(caso("Carga la textura de la manzana de 20 por 20 píxeles",
                    () -> comprobarTextura("/manzana.png")));
            ejecutar(caso("Inicializa en cero los contadores de teclas",
                    () -> {
                        LectorTeclas lector = new LectorTeclas();
                        exigir(lector.contar(DireccionConteo.ARRIBA) == 0,
                                "la tecla arriba no comenzó en cero");
                        exigir(lector.contar(DireccionConteo.ABAJO) == 0,
                                "la tecla abajo no comenzó en cero");
                        exigir(lector.contar(DireccionConteo.IZQUIERDA) == 0,
                                "la tecla izquierda no comenzó en cero");
                        exigir(lector.contar(DireccionConteo.DERECHA) == 0,
                                "la tecla derecha no comenzó en cero");
                    }));
            ejecutar(caso("Cuenta de forma independiente cada tecla direccional",
                    () -> {
                        LectorTeclas lector = new LectorTeclas();
                        exigir(lector.registrar(DireccionConteo.ARRIBA) == 1,
                                "no contó la primera pulsación de arriba");
                        lector.registrar(DireccionConteo.ARRIBA);
                        lector.registrar(DireccionConteo.DERECHA);
                        exigir(lector.contar(DireccionConteo.ARRIBA) == 2,
                                "no acumuló las pulsaciones de arriba");
                        exigir(lector.contar(DireccionConteo.DERECHA) == 1,
                                "no contó la pulsación de derecha");
                        exigir(lector.contar(DireccionConteo.ABAJO) == 0,
                                "abajo recibió pulsaciones ajenas");
                    }));
            ejecutar(caso("Registra entradas de teclas exitosas y suma sus pulsaciones",
                    () -> {
                        LectorTeclas lector = new LectorTeclas();
                        exigir(lector.registrar(DireccionConteo.ARRIBA) == 1,
                                "no registró la primera entrada de arriba");
                        exigir(lector.registrar(DireccionConteo.DERECHA) == 1,
                                "no registró la primera entrada de derecha");
                        exigir(lector.registrar(DireccionConteo.ARRIBA) == 2,
                                "no sumó la segunda entrada de arriba");

                        int total = lector.contar(DireccionConteo.ARRIBA)
                                + lector.contar(DireccionConteo.ABAJO)
                                + lector.contar(DireccionConteo.IZQUIERDA)
                                + lector.contar(DireccionConteo.DERECHA);
                        exigir(total == 3, "la suma de entradas no coincide con las teclas registradas");
                    }));
            ejecutar(caso("Guarda y vuelve a cargar los contadores de teclas",
                    () -> {
                        Path archivoTeclas = directorioTemporal.resolve("datos/teclas.txt");
                        LectorTeclas lector = new LectorTeclas(archivoTeclas);
                        exigir(Files.exists(archivoTeclas),
                                "no creó el archivo de contadores");
                        lector.registrar(DireccionConteo.ARRIBA);
                        lector.registrar(DireccionConteo.ARRIBA);
                        lector.registrar(DireccionConteo.IZQUIERDA);

                        LectorTeclas lectorRecargado = new LectorTeclas(archivoTeclas);
                        exigir(lectorRecargado.contar(DireccionConteo.ARRIBA) == 2,
                                "no recuperó las pulsaciones de arriba");
                        exigir(lectorRecargado.contar(DireccionConteo.IZQUIERDA) == 1,
                                "no recuperó la pulsación de izquierda");
                        exigir(lectorRecargado.contar(DireccionConteo.ABAJO) == 0,
                                "el contador de abajo no conservó su valor inicial");
                    }));
        } finally {
            Files.deleteIfExists(archivoRecord);
            Files.deleteIfExists(directorioTemporal.resolve("datos/teclas.txt"));
            Files.deleteIfExists(archivoRecord.getParent());
            Files.deleteIfExists(directorioTemporal);
        }

        System.out.printf("Resultado: %d/37 aprobadas, %d fallidas.%n", aprobadas, fallidas);
        if (fallidas > 0) {
            System.exit(1);
        }
    }

    private static Caso caso(String descripcion, Prueba prueba) {
        // Envuelve la descripción y la prueba en un registro simple.
        return new Caso(descripcion, prueba);
    }

    // Ejecuta un caso y actualiza los contadores e imprime el resultado.
    private static void ejecutar(Caso caso) {
        try {
            caso.prueba().ejecutar();
            aprobadas++;
            System.out.printf("%s[OK] %02d. %s%s%n",
                    VERDE, aprobadas + fallidas, caso.descripcion(), REINICIAR_COLOR);
        } catch (Exception | AssertionError error) {
            fallidas++;
            System.err.printf("%s[FALLÓ] %02d. %s: %s%s%n",
                    ROJO, aprobadas + fallidas, caso.descripcion(),
                    error.getMessage(), REINICIAR_COLOR);
        }
    }

    // Comprueba que chocar no mueve ni modifica ningún segmento.
    private static void comprobarChoque(Serpiente serpiente, int columnas, int filas) {
        Celda cabezaAntes = serpiente.cabeza();
        List<Celda> segmentosAntes = serpiente.segmentos();
        exigir(serpiente.avanzar(columnas, filas, null) == ResultadoMovimiento.CHOQUE,
                "no detectó el choque");
        exigir(serpiente.cabeza().equals(cabezaAntes),
                "movió la cabeza después del choque");
        exigir(serpiente.segmentos().equals(segmentosAntes),
                "alteró el cuerpo después del choque");
    }

    // Comprueba el tamaño estándar de una textura de 20 por 20.
    private static void comprobarTextura(String ruta) {
        GameImage textura = new CargadorDeTexturas().cargar(ruta);
        exigir(textura.width() == 20 && textura.height() == 20,
                "dimensiones incorrectas para " + ruta);
    }

    // Comprueba que una operación lance exactamente el tipo de excepción esperado.
    private static void esperarExcepcion(
            Class<? extends Exception> tipoEsperado, Prueba prueba) throws Exception {
        try {
            prueba.ejecutar();
        } catch (Exception excepcion) {
            if (tipoEsperado.isInstance(excepcion)) {
                return;
            }
            throw excepcion;
        }
        throw new AssertionError("No se lanzó " + tipoEsperado.getSimpleName());
    }

    // Lanza una aserción con el mensaje indicado si la condición no se cumple.
    private static void exigir(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    // Datos de una prueba: descripción que se muestra y función que se ejecuta.
    private record Caso(String descripcion, Prueba prueba) {
    }

    // Contrato que permite expresar cada prueba como una función sin parámetros.
    @FunctionalInterface
    private interface Prueba {
        void ejecutar() throws Exception;
    }
}
