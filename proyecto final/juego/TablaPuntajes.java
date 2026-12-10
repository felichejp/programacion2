package juego;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Administra la tabla de puntajes del juego en memoria y la guarda en un archivo CSV.
 * Mantiene los registros ordenados del puntaje mas alto al mas bajo.
 */
public final class TablaPuntajes {

    private static final String CABECERA = "jugador,puntos";
    private static final int MAX_GUARDADOS = 50;

    /**
     * Un registro individual en la tabla de puntajes.
     * Implementa Comparable para ordenarse automaticamente de mayor a menor puntaje.
     */
    public record Registro(String jugador, int puntos) implements Comparable<Registro> {
        public Registro {
            if (jugador == null || jugador.isBlank()) {
                throw new IllegalArgumentException("El nombre del jugador no puede estar vacio");
            }
            if (puntos < 0) {
                throw new IllegalArgumentException("Los puntos no pueden ser negativos");
            }
            jugador = jugador.trim().toUpperCase(Locale.ROOT);
        }

        @Override
        public int compareTo(Registro otro) {
            // Primero mayor puntaje; si empatan, orden alfabetico por jugador.
            int porPuntos = Integer.compare(otro.puntos, this.puntos);
            if (porPuntos != 0) {
                return porPuntos;
            }
            return this.jugador.compareTo(otro.jugador);
        }
    }

    private final List<Registro> registros = new ArrayList<>();

    /** Agrega un nuevo puntaje a la tabla y la vuelve a ordenar. */
    public void registrar(String jugador, int puntos) {
        registros.add(new Registro(jugador, puntos));
        Collections.sort(registros);
    }

    /** Devuelve los primeros 'n' puntajes mas altos en una lista de solo lectura. */
    public List<Registro> top(int n) {
        if (n <= 0 || registros.isEmpty()) {
            return List.of();
        }
        int limite = Math.min(n, registros.size());
        return List.copyOf(registros.subList(0, limite));
    }

    /** Devuelve el puntaje record actual, o 0 si todavia no hay registros. */
    public int mejorPuntaje() {
        return registros.isEmpty() ? 0 : registros.get(0).puntos();
    }

    public int totalRegistros() {
        return registros.size();
    }

    /** Guarda los mejores puntajes en disco en formato CSV UTF-8. */
    public void guardar(Path archivo) throws IOException {
        if (archivo == null) {
            throw new IllegalArgumentException("La ruta del archivo no puede ser null");
        }
        try (BufferedWriter escritor = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            escritor.write(CABECERA);
            escritor.newLine();
            for (Registro r : top(MAX_GUARDADOS)) {
                escritor.write(r.jugador() + "," + r.puntos());
                escritor.newLine();
            }
        }
    }

    /**
     * Carga la tabla desde disco. Si el archivo no existe, devuelve una tabla vacia.
     * Tolera cabecera, lineas en blanco y BOM UTF-8.
     */
    public static TablaPuntajes cargar(Path archivo) throws IOException {
        if (archivo == null) {
            throw new IllegalArgumentException("La ruta del archivo no puede ser null");
        }
        TablaPuntajes tabla = new TablaPuntajes();
        if (!Files.exists(archivo)) {
            return tabla;
        }

        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        for (int i = 0; i < lineas.size(); i++) {
            String limpia = lineas.get(i).trim();
            if (i == 0 && limpia.startsWith("\uFEFF")) {
                limpia = limpia.substring(1).trim();
            }
            if (limpia.isEmpty() || limpia.equalsIgnoreCase(CABECERA)) {
                continue;
            }
            String[] partes = limpia.split(",", -1);
            if (partes.length != 2) {
                throw new IllegalArgumentException("Linea de puntaje invalida: " + limpia);
            }
            try {
                String jugador = partes[0];
                int puntos = Integer.parseInt(partes[1].trim());
                tabla.registrar(jugador, puntos);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Puntaje numerico invalido en linea: " + limpia);
            }
        }
        return tabla;
    }
}
