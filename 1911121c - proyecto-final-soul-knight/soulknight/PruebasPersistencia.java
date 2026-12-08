package soulknight;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class PruebasPersistencia {

    private PruebasPersistencia() {
    }

    public static void main(String[] args) {
        try {
            int pasadas = ejecutarTodas();
            System.out.println("PruebasPersistencia: " + pasadas + "/6 pruebas en VERDE.");
        } catch (AssertionError | RuntimeException e) {
            System.err.println("[ROJO] Fallo en PruebasPersistencia: " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }

    public static int ejecutarTodas() {
        Path dirTemp = null;
        try {
            dirTemp = Files.createTempDirectory("soulknight_test_persist_");
            int pasadas = 0;

            prueba30PreservaEstadisticasJugador(dirTemp);
            System.out.println("[VERDE] #30 Guardar y cargar preserva estadisticas exactas del jugador");
            pasadas++;

            prueba31ArmaSecundariaNulaUsaCentinelaNinguna(dirTemp);
            System.out.println("[VERDE] #31 Guardar y cargar con armaSecundaria null usa NINGUNA y restaura null");
            pasadas++;

            prueba32PreservaPisoSemillaYGrafoDeSalas(dirTemp);
            System.out.println("[VERDE] #32 Guardar y cargar preserva piso, semilla, sala actual y grafo de salas");
            pasadas++;

            prueba33PreservaEntidadesVivasDeSalaActual(dirTemp);
            System.out.println("[VERDE] #33 Guardar y cargar preserva enemigos vivos, sierras y botin de la sala");
            pasadas++;

            prueba34RutaInexistenteYEscrituraAtomicaUtf8SinTmp(dirTemp);
            System.out.println("[VERDE] #34 Cargar ruta inexistente retorna Optional.empty() y guardado UTF-8 no deja .tmp");
            pasadas++;

            prueba35ArchivosTruncadosOCorruptosLanzanExcepcion(dirTemp);
            System.out.println("[VERDE] #35 Cargar archivo truncado o corrupto lanza PersistenciaPartidaException");
            pasadas++;

            return pasadas;
        } catch (IOException e) {
            throw new AssertionError("No se pudo preparar directorio temporal de pruebas: " + e.getMessage(), e);
        } finally {
            limpiarDirectorioSilencioso(dirTemp);
        }
    }

    private static void prueba30PreservaEstadisticasJugador(Path dirTemp) {
        Path archivo = dirTemp.resolve("test30_jugador.txt");
        GestorPersistencia gestor = new GestorPersistencia();
        EstadoPartidaSnapshot.DatosJugador jugadorOriginal = new EstadoPartidaSnapshot.DatosJugador(
                482.75,
                318.25,
                0.7071067811865476,
                -0.7071067811865476,
                4,
                3,
                95,
                142,
                37,
                TipoArma.PISTOLA_GUARDIA,
                TipoArma.BASTON_ARCANO,
                1,
                120,
                310,
                11
        );
        EstadoPartidaSnapshot original = new EstadoPartidaSnapshot(
                jugadorOriginal,
                2,
                987654321L,
                0,
                0,
                List.of(new EstadoPartidaSnapshot.DatosSala(
                        0, 0, TipoSala.INICIO, true, true, false, null, Set.of(Direccion.ESTE))),
                List.of(),
                List.of(),
                List.of()
        );

        try {
            gestor.guardar(archivo, original);
            Optional<EstadoPartidaSnapshot> cargadoOpt = gestor.cargar(archivo);
            asegurar(cargadoOpt.isPresent(), "El snapshot guardado debe cargarse");
            EstadoPartidaSnapshot.DatosJugador j = cargadoOpt.get().jugador();

            asegurar(Math.abs(j.x() - 482.75) < 1e-12, "x del jugador debe preservarse");
            asegurar(Math.abs(j.y() - 318.25) < 1e-12, "y del jugador debe preservarse");
            asegurar(Math.abs(j.dirX() - 0.7071067811865476) < 1e-12, "dirX debe preservarse");
            asegurar(Math.abs(j.dirY() - (-0.7071067811865476)) < 1e-12, "dirY debe preservarse");
            asegurar(j.hp() == 4, "hp debe ser 4");
            asegurar(j.escudo() == 3, "escudo debe ser 3");
            asegurar(j.framesSinDano() == 95, "framesSinDano debe ser 95");
            asegurar(j.energia() == 142, "energia debe ser 142");
            asegurar(j.oro() == 37, "oro debe ser 37");
            asegurar(j.armaPrimaria() == TipoArma.PISTOLA_GUARDIA, "armaPrimaria debe ser PISTOLA_GUARDIA");
            asegurar(j.armaSecundaria() == TipoArma.BASTON_ARCANO, "armaSecundaria debe ser BASTON_ARCANO");
            asegurar(j.indiceArmaActiva() == 1, "indiceArmaActiva debe ser 1");
            asegurar(j.framesDobleArma() == 120, "framesDobleArma debe ser 120");
            asegurar(j.enfriamientoHabilidad() == 310, "enfriamientoHabilidad debe ser 310");
            asegurar(j.enemigosDerrotados() == 11, "enemigosDerrotados debe ser 11");
        } catch (PersistenciaPartidaException e) {
            throw new AssertionError("No debio fallar prueba #30: " + e.getMessage(), e);
        }
    }

    private static void prueba31ArmaSecundariaNulaUsaCentinelaNinguna(Path dirTemp) {
        Path archivo = dirTemp.resolve("test31_ninguna.txt");
        GestorPersistencia gestor = new GestorPersistencia();
        EstadoPartidaSnapshot.DatosJugador jugadorSinSecundaria = new EstadoPartidaSnapshot.DatosJugador(
                480.0, 320.0, 1.0, 0.0,
                6, 5, 0, 180, 0,
                TipoArma.PISTOLA_GUARDIA,
                null,
                0, 0, 0, 0
        );
        EstadoPartidaSnapshot original = new EstadoPartidaSnapshot(
                jugadorSinSecundaria,
                1,
                42L,
                0,
                0,
                List.of(new EstadoPartidaSnapshot.DatosSala(
                        0, 0, TipoSala.INICIO, true, true, false, null, Set.of())),
                List.of(),
                List.of(),
                List.of()
        );

        try {
            gestor.guardar(archivo, original);
            String contenido = Files.readString(archivo, StandardCharsets.UTF_8);
            asegurar(contenido.contains("NINGUNA"), "El archivo debe escribir centinela NINGUNA");
            asegurar(!contenido.contains("null"), "El archivo nunca debe escribir literal 'null'");

            EstadoPartidaSnapshot cargado = gestor.cargar(archivo).orElseThrow();
            asegurar(cargado.jugador().armaSecundaria() == null, "armaSecundaria debe restaurarse como null");
            asegurar(cargado.salas().get(0).armaCofre() == null, "armaCofre nulo debe restaurarse como null");
            asegurar(cargado.salas().get(0).puertas().isEmpty(), "Sala sin puertas debe restaurar conjunto vacio");
        } catch (IOException | PersistenciaPartidaException e) {
            throw new AssertionError("No debio fallar prueba #31: " + e.getMessage(), e);
        }
    }

    private static void prueba32PreservaPisoSemillaYGrafoDeSalas(Path dirTemp) {
        Path archivo = dirTemp.resolve("test32_grafo.txt");
        GestorPersistencia gestor = new GestorPersistencia();

        List<EstadoPartidaSnapshot.DatosSala> salas = List.of(
                new EstadoPartidaSnapshot.DatosSala(
                        0, 0, TipoSala.INICIO, true, true, false, null,
                        EnumSet.of(Direccion.ESTE)),
                new EstadoPartidaSnapshot.DatosSala(
                        1, 0, TipoSala.COMBATE, true, true, false, null,
                        EnumSet.of(Direccion.OESTE, Direccion.NORTE, Direccion.SUR)),
                new EstadoPartidaSnapshot.DatosSala(
                        1, -1, TipoSala.COFRE, true, true, true, TipoArma.ESCOPETA_RUNICA,
                        EnumSet.of(Direccion.SUR)),
                new EstadoPartidaSnapshot.DatosSala(
                        1, 1, TipoSala.COMBATE, true, false, false, null,
                        EnumSet.of(Direccion.NORTE, Direccion.ESTE)),
                new EstadoPartidaSnapshot.DatosSala(
                        2, 1, TipoSala.JEFE, false, false, false, null,
                        EnumSet.of(Direccion.OESTE))
        );

        EstadoPartidaSnapshot original = new EstadoPartidaSnapshot(
                crearJugadorBase(),
                3,
                -77441122334455L,
                1,
                1,
                salas,
                List.of(),
                List.of(),
                List.of()
        );

        try {
            gestor.guardar(archivo, original);
            EstadoPartidaSnapshot cargado = gestor.cargar(archivo).orElseThrow();

            asegurar(cargado.numeroPiso() == 3, "numeroPiso debe ser 3");
            asegurar(cargado.semilla() == -77441122334455L, "semilla debe preservarse exactamente");
            asegurar(cargado.colActual() == 1 && cargado.filaActual() == 1, "Sala actual (1,1) debe preservarse");
            asegurar(cargado.salas().size() == 5, "Deben preservarse las 5 salas");

            for (int i = 0; i < salas.size(); i++) {
                EstadoPartidaSnapshot.DatosSala esp = salas.get(i);
                EstadoPartidaSnapshot.DatosSala act = cargado.salas().get(i);
                asegurar(esp.col() == act.col() && esp.fila() == act.fila(), "Coordenadas sala #" + i);
                asegurar(esp.tipo() == act.tipo(), "Tipo sala #" + i);
                asegurar(esp.visitada() == act.visitada(), "Visitada sala #" + i);
                asegurar(esp.limpia() == act.limpia(), "Limpia sala #" + i);
                asegurar(esp.cofreAbierto() == act.cofreAbierto(), "CofreAbierto sala #" + i);
                asegurar(esp.armaCofre() == act.armaCofre(), "ArmaCofre sala #" + i);
                asegurar(esp.puertas().equals(act.puertas()), "Puertas sala #" + i);
            }
        } catch (PersistenciaPartidaException e) {
            throw new AssertionError("No debio fallar prueba #32: " + e.getMessage(), e);
        }
    }

    private static void prueba33PreservaEntidadesVivasDeSalaActual(Path dirTemp) {
        Path archivo = dirTemp.resolve("test33_entidades.txt");
        GestorPersistencia gestor = new GestorPersistencia();

        List<EstadoPartidaSnapshot.DatosEnemigo> enemigos = List.of(
                new EstadoPartidaSnapshot.DatosEnemigo(TipoEnemigo.MAGO_RUNICO, 620.5, 210.25, 5),
                new EstadoPartidaSnapshot.DatosEnemigo(TipoEnemigo.JEFE_GUARDIAN, 480.0, 180.0, 43)
        );
        List<EstadoPartidaSnapshot.DatosSierra> sierras = List.of(
                new EstadoPartidaSnapshot.DatosSierra(200.0, 160.0, 760.0, 160.0, 412.5, 160.0, true, 2.6),
                new EstadoPartidaSnapshot.DatosSierra(200.0, 480.0, 760.0, 480.0, 690.0, 480.0, false, 3.1)
        );
        List<EstadoPartidaSnapshot.DatosBotin> botines = List.of(
                new EstadoPartidaSnapshot.DatosBotin(TipoBotin.ORO, 310.0, 400.0),
                new EstadoPartidaSnapshot.DatosBotin(TipoBotin.ENERGIA, 520.25, 290.75),
                new EstadoPartidaSnapshot.DatosBotin(TipoBotin.POCION_VIDA, 480.0, 320.0)
        );

        EstadoPartidaSnapshot original = new EstadoPartidaSnapshot(
                crearJugadorBase(),
                3,
                12345L,
                0,
                0,
                List.of(new EstadoPartidaSnapshot.DatosSala(
                        0, 0, TipoSala.JEFE, true, false, false, null, Set.of(Direccion.SUR))),
                enemigos,
                sierras,
                botines
        );

        try {
            gestor.guardar(archivo, original);
            EstadoPartidaSnapshot cargado = gestor.cargar(archivo).orElseThrow();

            asegurar(cargado.enemigosSalaActual().equals(enemigos), "Lista de enemigos debe preservarse exacta");
            asegurar(cargado.sierrasSalaActual().equals(sierras), "Lista de sierras debe preservarse exacta");
            asegurar(cargado.botinesSalaActual().equals(botines), "Lista de botines debe preservarse exacta");
        } catch (PersistenciaPartidaException e) {
            throw new AssertionError("No debio fallar prueba #33: " + e.getMessage(), e);
        }
    }

    private static void prueba34RutaInexistenteYEscrituraAtomicaUtf8SinTmp(Path dirTemp) {
        GestorPersistencia gestor = new GestorPersistencia();
        Path inexistente = dirTemp.resolve("no_existe_partida.txt");

        try {
            asegurar(gestor.cargar(inexistente).isEmpty(), "Archivo inexistente debe retornar Optional.empty()");
            asegurar(gestor.cargar(null).isEmpty(), "Ruta null en cargar debe retornar Optional.empty()");

            Path subCarpeta = dirTemp.resolve("sub").resolve("partida_guardada.txt");
            EstadoPartidaSnapshot snap = new EstadoPartidaSnapshot(
                    crearJugadorBase(),
                    1,
                    777L,
                    0,
                    0,
                    List.of(new EstadoPartidaSnapshot.DatosSala(
                            0, 0, TipoSala.INICIO, true, true, false, null, Set.of(Direccion.NORTE))),
                    List.of(),
                    List.of(),
                    List.of()
            );
            gestor.guardar(subCarpeta, snap);
            asegurar(Files.exists(subCarpeta), "El archivo guardado debe existir en disco");

            List<String> lineas = Files.readAllLines(subCarpeta, StandardCharsets.UTF_8);
            asegurar(!lineas.isEmpty() && "SOULKNIGHT_SAVE_V1".equals(lineas.get(0)),
                    "Primera linea debe ser SOULKNIGHT_SAVE_V1 en UTF-8");

            try (DirectoryStream<Path> stream = Files.newDirectoryStream(subCarpeta.getParent(), "*.tmp")) {
                asegurar(!stream.iterator().hasNext(), "No debe quedar ningun archivo .tmp huerfano");
            }
        } catch (IOException | PersistenciaPartidaException e) {
            throw new AssertionError("No debio fallar prueba #34: " + e.getMessage(), e);
        }
    }

    private static void prueba35ArchivosTruncadosOCorruptosLanzanExcepcion(Path dirTemp) {
        GestorPersistencia gestor = new GestorPersistencia();

        Path cabeceraMala = dirTemp.resolve("corrupto_cabecera.txt");
        Path truncado = dirTemp.resolve("corrupto_truncado.txt");
        Path numeroMalo = dirTemp.resolve("corrupto_numero.txt");
        Path enumMalo = dirTemp.resolve("corrupto_enum.txt");
        Path booleanoMalo = dirTemp.resolve("corrupto_bool.txt");

        try {
            Files.writeString(cabeceraMala, "OTRO_FORMATO_V99\nFIN_PARTIDA\n", StandardCharsets.UTF_8);

            Path valido = dirTemp.resolve("base_valida.txt");
            EstadoPartidaSnapshot snap = new EstadoPartidaSnapshot(
                    crearJugadorBase(),
                    1,
                    101L,
                    0,
                    0,
                    List.of(new EstadoPartidaSnapshot.DatosSala(
                            0, 0, TipoSala.COMBATE, true, false, false, null, Set.of(Direccion.ESTE))),
                    List.of(new EstadoPartidaSnapshot.DatosEnemigo(TipoEnemigo.DUENDE_LANZADOR, 300.0, 300.0, 6)),
                    List.of(),
                    List.of()
            );
            gestor.guardar(valido, snap);
            List<String> lineasValidas = Files.readAllLines(valido, StandardCharsets.UTF_8);
            Files.write(truncado, lineasValidas.subList(0, lineasValidas.size() - 2), StandardCharsets.UTF_8);

            String textoValido = Files.readString(valido, StandardCharsets.UTF_8);
            Files.writeString(numeroMalo, textoValido.replace("PISO:1,", "PISO:abc,"), StandardCharsets.UTF_8);
            Files.writeString(enumMalo, textoValido.replace("PISTOLA_GUARDIA", "ARMA_INVENTADA"), StandardCharsets.UTF_8);
            Files.writeString(booleanoMalo, textoValido.replace(",true,", ",talvez,"), StandardCharsets.UTF_8);
        } catch (IOException | PersistenciaPartidaException e) {
            throw new AssertionError("Error preparando archivos corruptos: " + e.getMessage(), e);
        }

        asegurarLanzaPersistenciaException(gestor, cabeceraMala, "Cabecera invalida");
        asegurarLanzaPersistenciaException(gestor, truncado, "Archivo truncado");
        asegurarLanzaPersistenciaException(gestor, numeroMalo, "Numero corrupto");
        asegurarLanzaPersistenciaException(gestor, enumMalo, "Enum corrupto");
        asegurarLanzaPersistenciaException(gestor, booleanoMalo, "Booleano corrupto");
    }

    private static void asegurarLanzaPersistenciaException(
            GestorPersistencia gestor, Path ruta, String caso) {
        try {
            gestor.cargar(ruta);
            throw new AssertionError("Debio lanzar PersistenciaPartidaException para: " + caso);
        } catch (PersistenciaPartidaException esperado) {
            asegurar(esperado.getMessage() != null && !esperado.getMessage().isBlank(),
                    "Excepcion debe incluir mensaje descriptivo en: " + caso);
        }
    }

    private static EstadoPartidaSnapshot.DatosJugador crearJugadorBase() {
        return new EstadoPartidaSnapshot.DatosJugador(
                480.0, 320.0, 1.0, 0.0,
                6, 5, 0, 180, 10,
                TipoArma.PISTOLA_GUARDIA,
                TipoArma.RIFLE_ASALTO,
                0, 0, 0, 2
        );
    }

    private static void limpiarDirectorioSilencioso(Path dir) {
        if (dir == null || !Files.exists(dir)) {
            return;
        }
        try {
            Files.walk(dir)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException ignored) {
        }
    }

    private static void asegurar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }
}
