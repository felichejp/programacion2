package juegozombies;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Administra en memoria y en disco (CSV con try-con-recursos) el ranking de partidas.
 */
public final class GestorRankingZombies {

    private static final String CABECERA = "callsign,puntos,oleada";

    private final List<RegistroRecordZombie> registros = new ArrayList<>();
    private int lineasInvalidasOmitidas;

    public void registrar(RegistroRecordZombie registro) {
        if (registro == null) {
            throw new IllegalArgumentException("El registro no puede ser nulo.");
        }
        registros.add(registro);
        Collections.sort(registros);
    }

    public List<RegistroRecordZombie> top(int limite) {
        int fin = Math.max(0, Math.min(limite, registros.size()));
        return List.copyOf(registros.subList(0, fin));
    }

    public void guardar(Path archivo) throws IOException {
        if (archivo == null) {
            throw new IllegalArgumentException("El archivo no puede ser nulo.");
        }
        if (archivo.getParent() != null) {
            Files.createDirectories(archivo.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            writer.write(CABECERA);
            writer.newLine();
            for (RegistroRecordZombie reg : top(100)) {
                writer.write(reg.callsign() + "," + reg.puntos() + "," + reg.oleada());
                writer.newLine();
            }
        }
    }

    public void cargar(Path archivo) throws IOException {
        lineasInvalidasOmitidas = 0;
        registros.clear();
        if (archivo == null || !Files.exists(archivo)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            boolean primera = true;
            while ((linea = reader.readLine()) != null) {
                String limpia = linea.trim();
                if (primera) {
                    primera = false;
                    if (limpia.equalsIgnoreCase(CABECERA)) {
                        continue;
                    }
                }
                if (limpia.isEmpty()) {
                    continue;
                }
                String[] partes = limpia.split(",", -1);
                if (partes.length != 3) {
                    lineasInvalidasOmitidas++;
                    continue;
                }
                try {
                    String callsign = partes[0].trim();
                    int puntos = Integer.parseInt(partes[1].trim());
                    int oleada = Integer.parseInt(partes[2].trim());
                    registrar(new RegistroRecordZombie(callsign, puntos, oleada));
                } catch (IllegalArgumentException ex) {
                    lineasInvalidasOmitidas++;
                }
            }
        }
    }

    public int lineasInvalidasOmitidas() {
        return lineasInvalidasOmitidas;
    }
}