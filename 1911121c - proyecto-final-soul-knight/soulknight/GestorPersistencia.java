package soulknight;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public final class GestorPersistencia {

    public static final String CABECERA = "SOULKNIGHT_SAVE_V1";
    public static final String CENTINELA_NINGUNA = "NINGUNA";
    private static final String PIE_ARCHIVO = "FIN_PARTIDA";

    public void guardar(Path archivo, EstadoPartidaSnapshot snapshot) throws PersistenciaPartidaException {
        if (archivo == null) {
            throw new PersistenciaPartidaException("La ruta de guardado no puede ser nula.");
        }
        if (snapshot == null) {
            throw new PersistenciaPartidaException("El snapshot de la partida no puede ser nulo.");
        }

        Path destinoAbsoluto = archivo.toAbsolutePath();
        Path directorioPadre = destinoAbsoluto.getParent();
        if (directorioPadre == null) {
            throw new PersistenciaPartidaException("Ruta de archivo sin directorio contenedor valido: " + archivo);
        }

        Path nombreArchivo = destinoAbsoluto.getFileName();
        if (nombreArchivo == null) {
            throw new PersistenciaPartidaException("Nombre de archivo invalido: " + archivo);
        }
        Path temporal = directorioPadre.resolve(nombreArchivo.toString() + ".tmp");

        try {
            Files.createDirectories(directorioPadre);
            try (BufferedWriter writer = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
                escribirLinea(writer, CABECERA);

                EstadoPartidaSnapshot.DatosJugador j = snapshot.jugador();
                escribirLinea(writer, String.format(
                        Locale.ROOT,
                        "JUGADOR:%s,%s,%s,%s,%d,%d,%d,%d,%d,%s,%s,%d,%d,%d,%d",
                        formatearDouble(j.x(), "jugador.x"),
                        formatearDouble(j.y(), "jugador.y"),
                        formatearDouble(j.dirX(), "jugador.dirX"),
                        formatearDouble(j.dirY(), "jugador.dirY"),
                        j.hp(),
                        j.escudo(),
                        j.framesSinDano(),
                        j.energia(),
                        j.oro(),
                        j.armaPrimaria().name(),
                        serializarArmaOpcional(j.armaSecundaria()),
                        j.indiceArmaActiva(),
                        j.framesDobleArma(),
                        j.enfriamientoHabilidad(),
                        j.enemigosDerrotados()
                ));

                escribirLinea(writer, String.format(
                        Locale.ROOT,
                        "PISO:%d,%d,%d,%d",
                        snapshot.numeroPiso(),
                        snapshot.semilla(),
                        snapshot.colActual(),
                        snapshot.filaActual()
                ));

                escribirLinea(writer, String.format(
                        Locale.ROOT,
                        "CONTEOS:%d,%d,%d,%d",
                        snapshot.salas().size(),
                        snapshot.enemigosSalaActual().size(),
                        snapshot.sierrasSalaActual().size(),
                        snapshot.botinesSalaActual().size()
                ));

                for (EstadoPartidaSnapshot.DatosSala sala : snapshot.salas()) {
                    escribirLinea(writer, String.format(
                            Locale.ROOT,
                            "SALA:%d,%d,%s,%b,%b,%b,%s,%s",
                            sala.col(),
                            sala.fila(),
                            sala.tipo().name(),
                            sala.visitada(),
                            sala.limpia(),
                            sala.cofreAbierto(),
                            serializarArmaOpcional(sala.armaCofre()),
                            serializarPuertas(sala.puertas())
                    ));
                }

                for (EstadoPartidaSnapshot.DatosEnemigo enemigo : snapshot.enemigosSalaActual()) {
                    escribirLinea(writer, String.format(
                            Locale.ROOT,
                            "ENEMIGO:%s,%s,%s,%d",
                            enemigo.tipo().name(),
                            formatearDouble(enemigo.x(), "enemigo.x"),
                            formatearDouble(enemigo.y(), "enemigo.y"),
                            enemigo.hpActual()
                    ));
                }

                for (EstadoPartidaSnapshot.DatosSierra sierra : snapshot.sierrasSalaActual()) {
                    escribirLinea(writer, String.format(
                            Locale.ROOT,
                            "SIERRA:%s,%s,%s,%s,%s,%s,%b,%s",
                            formatearDouble(sierra.x1(), "sierra.x1"),
                            formatearDouble(sierra.y1(), "sierra.y1"),
                            formatearDouble(sierra.x2(), "sierra.x2"),
                            formatearDouble(sierra.y2(), "sierra.y2"),
                            formatearDouble(sierra.xActual(), "sierra.xActual"),
                            formatearDouble(sierra.yActual(), "sierra.yActual"),
                            sierra.haciaExtremo2(),
                            formatearDouble(sierra.rapidez(), "sierra.rapidez")
                    ));
                }

                for (EstadoPartidaSnapshot.DatosBotin botin : snapshot.botinesSalaActual()) {
                    escribirLinea(writer, String.format(
                            Locale.ROOT,
                            "BOTIN:%s,%s,%s",
                            botin.tipo().name(),
                            formatearDouble(botin.x(), "botin.x"),
                            formatearDouble(botin.y(), "botin.y")
                    ));
                }

                escribirLinea(writer, PIE_ARCHIVO);
            }

            try {
                Files.move(
                        temporal,
                        destinoAbsoluto,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporal, destinoAbsoluto, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new PersistenciaPartidaException("No se pudo escribir el archivo de partida: " + e.getMessage(), e);
        } finally {
            try {
                Files.deleteIfExists(temporal);
            } catch (IOException ignored) {
            }
        }
    }

    public Optional<EstadoPartidaSnapshot> cargar(Path archivo) throws PersistenciaPartidaException {
        if (archivo == null || !Files.exists(archivo)) {
            return Optional.empty();
        }
        if (Files.isDirectory(archivo)) {
            throw new PersistenciaPartidaException("La ruta de carga corresponde a un directorio: " + archivo);
        }

        List<String> lineasCrudas;
        try {
            lineasCrudas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaPartidaException("Error leyendo archivo UTF-8 de partida: " + e.getMessage(), e);
        }

        List<String> lineas = new ArrayList<>();
        for (String linea : lineasCrudas) {
            String limpia = linea.trim();
            if (!limpia.isEmpty()) {
                lineas.add(limpia);
            }
        }

        if (lineas.size() < 5) {
            throw new PersistenciaPartidaException("Archivo de partida incompleto o truncado.");
        }
        if (!CABECERA.equals(lineas.get(0))) {
            throw new PersistenciaPartidaException("Cabecera de partida invalida: " + lineas.get(0));
        }
        if (!PIE_ARCHIVO.equals(lineas.get(lineas.size() - 1))) {
            throw new PersistenciaPartidaException("Archivo de partida truncado: falta marcador final " + PIE_ARCHIVO);
        }

        EstadoPartidaSnapshot.DatosJugador jugador = null;
        boolean pisoLeido = false;
        int numeroPiso = 0;
        long semilla = 0L;
        int colActual = 0;
        int filaActual = 0;

        boolean conteosLeidos = false;
        int salasEsperadas = 0;
        int enemigosEsperados = 0;
        int sierrasEsperadas = 0;
        int botinesEsperados = 0;

        List<EstadoPartidaSnapshot.DatosSala> salas = new ArrayList<>();
        List<EstadoPartidaSnapshot.DatosEnemigo> enemigos = new ArrayList<>();
        List<EstadoPartidaSnapshot.DatosSierra> sierras = new ArrayList<>();
        List<EstadoPartidaSnapshot.DatosBotin> botines = new ArrayList<>();

        for (int i = 1; i < lineas.size() - 1; i++) {
            String linea = lineas.get(i);
            int idxSeparador = linea.indexOf(':');
            if (idxSeparador <= 0) {
                throw new PersistenciaPartidaException("Linea con formato invalido en partida: " + linea);
            }
            String clave = linea.substring(0, idxSeparador);
            String cuerpo = linea.substring(idxSeparador + 1);

            switch (clave) {
                case "JUGADOR" -> {
                    if (jugador != null) {
                        throw new PersistenciaPartidaException("Seccion JUGADOR duplicada.");
                    }
                    jugador = parsearJugador(cuerpo);
                }
                case "PISO" -> {
                    if (pisoLeido) {
                        throw new PersistenciaPartidaException("Seccion PISO duplicada.");
                    }
                    String[] c = partirCampos(cuerpo, 4, "PISO");
                    numeroPiso = parsearEntero(c[0], "numeroPiso");
                    if (numeroPiso < 1) {
                        throw new PersistenciaPartidaException("numeroPiso invalido: " + numeroPiso);
                    }
                    semilla = parsearLong(c[1], "semilla");
                    colActual = parsearEntero(c[2], "colActual");
                    filaActual = parsearEntero(c[3], "filaActual");
                    pisoLeido = true;
                }
                case "CONTEOS" -> {
                    if (conteosLeidos) {
                        throw new PersistenciaPartidaException("Seccion CONTEOS duplicada.");
                    }
                    String[] c = partirCampos(cuerpo, 4, "CONTEOS");
                    salasEsperadas = parsearEnteroNoNegativo(c[0], "conteoSalas");
                    enemigosEsperados = parsearEnteroNoNegativo(c[1], "conteoEnemigos");
                    sierrasEsperadas = parsearEnteroNoNegativo(c[2], "conteoSierras");
                    botinesEsperados = parsearEnteroNoNegativo(c[3], "conteoBotines");
                    conteosLeidos = true;
                }
                case "SALA" -> salas.add(parsearSala(cuerpo));
                case "ENEMIGO" -> enemigos.add(parsearEnemigo(cuerpo));
                case "SIERRA" -> sierras.add(parsearSierra(cuerpo));
                case "BOTIN" -> botines.add(parsearBotin(cuerpo));
                default -> throw new PersistenciaPartidaException("Etiqueta desconocida en partida: " + clave);
            }
        }

        if (jugador == null) {
            throw new PersistenciaPartidaException("Falta la seccion obligatoria JUGADOR.");
        }
        if (!pisoLeido) {
            throw new PersistenciaPartidaException("Falta la seccion obligatoria PISO.");
        }
        if (!conteosLeidos) {
            throw new PersistenciaPartidaException("Falta la seccion obligatoria CONTEOS.");
        }
        if (salas.size() != salasEsperadas
                || enemigos.size() != enemigosEsperados
                || sierras.size() != sierrasEsperadas
                || botines.size() != botinesEsperados) {
            throw new PersistenciaPartidaException("Conteo de entidades no coincide con lo declarado (archivo corrupto).");
        }

        return Optional.of(new EstadoPartidaSnapshot(
                jugador,
                numeroPiso,
                semilla,
                colActual,
                filaActual,
                salas,
                enemigos,
                sierras,
                botines
        ));
    }

    private static EstadoPartidaSnapshot.DatosJugador parsearJugador(String cuerpo)
            throws PersistenciaPartidaException {
        String[] c = partirCampos(cuerpo, 15, "JUGADOR");
        double x = parsearDouble(c[0], "jugador.x");
        double y = parsearDouble(c[1], "jugador.y");
        double dirX = parsearDouble(c[2], "jugador.dirX");
        double dirY = parsearDouble(c[3], "jugador.dirY");
        int hp = parsearEnteroNoNegativo(c[4], "jugador.hp");
        int escudo = parsearEnteroNoNegativo(c[5], "jugador.escudo");
        int framesSinDano = parsearEnteroNoNegativo(c[6], "jugador.framesSinDano");
        int energia = parsearEnteroNoNegativo(c[7], "jugador.energia");
        int oro = parsearEnteroNoNegativo(c[8], "jugador.oro");
        TipoArma armaPrimaria = parsearEnum(TipoArma.class, c[9], "jugador.armaPrimaria");
        TipoArma armaSecundaria = parsearArmaOpcional(c[10], "jugador.armaSecundaria");
        int indiceArmaActiva = parsearEntero(c[11], "jugador.indiceArmaActiva");
        if (indiceArmaActiva != 0 && indiceArmaActiva != 1) {
            throw new PersistenciaPartidaException("indiceArmaActiva fuera de rango: " + indiceArmaActiva);
        }
        int framesDobleArma = parsearEnteroNoNegativo(c[12], "jugador.framesDobleArma");
        int enfriamientoHabilidad = parsearEnteroNoNegativo(c[13], "jugador.enfriamientoHabilidad");
        int enemigosDerrotados = parsearEnteroNoNegativo(c[14], "jugador.enemigosDerrotados");

        return new EstadoPartidaSnapshot.DatosJugador(
                x, y, dirX, dirY,
                hp, escudo, framesSinDano, energia, oro,
                armaPrimaria, armaSecundaria, indiceArmaActiva,
                framesDobleArma, enfriamientoHabilidad, enemigosDerrotados
        );
    }

    private static EstadoPartidaSnapshot.DatosSala parsearSala(String cuerpo)
            throws PersistenciaPartidaException {
        String[] c = partirCampos(cuerpo, 8, "SALA");
        int col = parsearEntero(c[0], "sala.col");
        int fila = parsearEntero(c[1], "sala.fila");
        TipoSala tipo = parsearEnum(TipoSala.class, c[2], "sala.tipo");
        boolean visitada = parsearBooleano(c[3], "sala.visitada");
        boolean limpia = parsearBooleano(c[4], "sala.limpia");
        boolean cofreAbierto = parsearBooleano(c[5], "sala.cofreAbierto");
        TipoArma armaCofre = parsearArmaOpcional(c[6], "sala.armaCofre");
        Set<Direccion> puertas = parsearPuertas(c[7]);

        return new EstadoPartidaSnapshot.DatosSala(
                col, fila, tipo, visitada, limpia, cofreAbierto, armaCofre, puertas);
    }

    private static EstadoPartidaSnapshot.DatosEnemigo parsearEnemigo(String cuerpo)
            throws PersistenciaPartidaException {
        String[] c = partirCampos(cuerpo, 4, "ENEMIGO");
        TipoEnemigo tipo = parsearEnum(TipoEnemigo.class, c[0], "enemigo.tipo");
        double x = parsearDouble(c[1], "enemigo.x");
        double y = parsearDouble(c[2], "enemigo.y");
        int hpActual = parsearEntero(c[3], "enemigo.hpActual");
        return new EstadoPartidaSnapshot.DatosEnemigo(tipo, x, y, hpActual);
    }

    private static EstadoPartidaSnapshot.DatosSierra parsearSierra(String cuerpo)
            throws PersistenciaPartidaException {
        String[] c = partirCampos(cuerpo, 8, "SIERRA");
        double x1 = parsearDouble(c[0], "sierra.x1");
        double y1 = parsearDouble(c[1], "sierra.y1");
        double x2 = parsearDouble(c[2], "sierra.x2");
        double y2 = parsearDouble(c[3], "sierra.y2");
        double xActual = parsearDouble(c[4], "sierra.xActual");
        double yActual = parsearDouble(c[5], "sierra.yActual");
        boolean haciaExtremo2 = parsearBooleano(c[6], "sierra.haciaExtremo2");
        double rapidez = parsearDouble(c[7], "sierra.rapidez");
        return new EstadoPartidaSnapshot.DatosSierra(
                x1, y1, x2, y2, xActual, yActual, haciaExtremo2, rapidez);
    }

    private static EstadoPartidaSnapshot.DatosBotin parsearBotin(String cuerpo)
            throws PersistenciaPartidaException {
        String[] c = partirCampos(cuerpo, 3, "BOTIN");
        TipoBotin tipo = parsearEnum(TipoBotin.class, c[0], "botin.tipo");
        double x = parsearDouble(c[1], "botin.x");
        double y = parsearDouble(c[2], "botin.y");
        return new EstadoPartidaSnapshot.DatosBotin(tipo, x, y);
    }

    private static void escribirLinea(BufferedWriter writer, String texto) throws IOException {
        writer.write(texto);
        writer.newLine();
    }

    private static String formatearDouble(double valor, String campo) throws PersistenciaPartidaException {
        if (!Double.isFinite(valor)) {
            throw new PersistenciaPartidaException("Valor numerico no finito en " + campo + ": " + valor);
        }
        return Double.toString(valor);
    }

    private static String serializarArmaOpcional(TipoArma arma) {
        return arma == null ? CENTINELA_NINGUNA : arma.name();
    }

    private static TipoArma parsearArmaOpcional(String token, String campo)
            throws PersistenciaPartidaException {
        if (CENTINELA_NINGUNA.equals(token)) {
            return null;
        }
        return parsearEnum(TipoArma.class, token, campo);
    }

    private static String serializarPuertas(Set<Direccion> puertas) {
        if (puertas == null || puertas.isEmpty()) {
            return CENTINELA_NINGUNA;
        }
        StringBuilder sb = new StringBuilder();
        for (Direccion dir : Direccion.values()) {
            if (puertas.contains(dir)) {
                if (sb.length() > 0) {
                    sb.append('|');
                }
                sb.append(dir.name());
            }
        }
        return sb.length() == 0 ? CENTINELA_NINGUNA : sb.toString();
    }

    private static Set<Direccion> parsearPuertas(String token) throws PersistenciaPartidaException {
        if (CENTINELA_NINGUNA.equals(token)) {
            return Set.of();
        }
        if (token.isEmpty()) {
            throw new PersistenciaPartidaException("Campo de puertas vacio en SALA.");
        }
        String[] partes = token.split("\\|", -1);
        EnumSet<Direccion> conjunto = EnumSet.noneOf(Direccion.class);
        for (String parte : partes) {
            conjunto.add(parsearEnum(Direccion.class, parte, "sala.puerta"));
        }
        return conjunto;
    }

    private static String[] partirCampos(String cuerpo, int cantidadEsperada, String seccion)
            throws PersistenciaPartidaException {
        String[] partes = cuerpo.split(",", -1);
        if (partes.length != cantidadEsperada) {
            throw new PersistenciaPartidaException(
                    "Seccion " + seccion + " esperaba " + cantidadEsperada
                            + " campos pero encontro " + partes.length);
        }
        return partes;
    }

    private static int parsearEntero(String token, String campo) throws PersistenciaPartidaException {
        try {
            return Integer.parseInt(token.trim());
        } catch (NumberFormatException e) {
            throw new PersistenciaPartidaException("Entero invalido en " + campo + ": '" + token + "'", e);
        }
    }

    private static int parsearEnteroNoNegativo(String token, String campo) throws PersistenciaPartidaException {
        int valor = parsearEntero(token, campo);
        if (valor < 0) {
            throw new PersistenciaPartidaException("Valor negativo no permitido en " + campo + ": " + valor);
        }
        return valor;
    }

    private static long parsearLong(String token, String campo) throws PersistenciaPartidaException {
        try {
            return Long.parseLong(token.trim());
        } catch (NumberFormatException e) {
            throw new PersistenciaPartidaException("Long invalido en " + campo + ": '" + token + "'", e);
        }
    }

    private static double parsearDouble(String token, String campo) throws PersistenciaPartidaException {
        try {
            double valor = Double.parseDouble(token.trim());
            if (!Double.isFinite(valor)) {
                throw new PersistenciaPartidaException("Double no finito en " + campo + ": '" + token + "'");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new PersistenciaPartidaException("Double invalido en " + campo + ": '" + token + "'", e);
        }
    }

    private static boolean parsearBooleano(String token, String campo) throws PersistenciaPartidaException {
        String limpio = token.trim();
        if ("true".equals(limpio)) {
            return true;
        }
        if ("false".equals(limpio)) {
            return false;
        }
        throw new PersistenciaPartidaException("Booleano invalido en " + campo + ": '" + token + "'");
    }

    private static <E extends Enum<E>> E parsearEnum(Class<E> claseEnum, String token, String campo)
            throws PersistenciaPartidaException {
        try {
            return Enum.valueOf(claseEnum, token.trim());
        } catch (IllegalArgumentException e) {
            throw new PersistenciaPartidaException("Valor enum invalido en " + campo + ": '" + token + "'", e);
        }
    }
}
