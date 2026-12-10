package proyecto.inicio;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class RepositorioRecords {

    public void guardar(Path archivo, TablaRecords records) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            for (RegistroRecord registro : records.top(Integer.MAX_VALUE)) {
                escritor.write(registro.jugador() + "," + registro.puntos() + "," + registro.nivel());
                escritor.newLine();
            }
        }
    }

    public TablaRecords cargar(Path archivo) throws IOException {
        TablaRecords records = new TablaRecords();
        try (BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                String[] columnas = linea.split(",", -1);
                if (columnas.length != 3) {
                    continue;
                }
                try {
                    records.registrar(new RegistroRecord(
                            columnas[0].trim(),
                            Integer.parseInt(columnas[1].trim()),
                            Integer.parseInt(columnas[2].trim())));
                } catch (IllegalArgumentException lineaInvalida) {
                    continue;
                }
            }
        }
        return records;
    }
}
