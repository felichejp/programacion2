package boton.persistencia;

import boton.modelo.Auto;
import boton.modelo.Botiquin;
import boton.modelo.EstadoJuego;
import boton.modelo.ItemRecolectable;
import boton.modelo.Moneda;
import boton.modelo.MotorJuego;
import boton.modelo.Nivel;
import boton.modelo.Pato;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Persiste y restaura el estado completo de la partida (pausa) en texto UTF-8 con try-con-recursos.
 */
public final class RepositorioPartida {

    private int lineasInvalidasOmitidas;

    public int lineasInvalidasOmitidas() {
        return lineasInvalidasOmitidas;
    }

    public void guardar(Path archivo, MotorJuego motor) throws IOException {
        if (archivo == null || motor == null) {
            throw new IllegalArgumentException("Archivo y motor no pueden ser nulos.");
        }
        if (archivo.getParent() != null) {
            Files.createDirectories(archivo.getParent());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
            writer.write(String.format(
                    Locale.ROOT,
                    "ESTADO,%s,%d,%.4f",
                    motor.estado().name(),
                    motor.nivelActual().numero(),
                    motor.offsetFondoX()));
            writer.newLine();

            Pato p = motor.pato();
            writer.write(String.format(
                    Locale.ROOT,
                    "BOTON,%.4f,%.4f,%d,%d,%d",
                    p.x(), p.y(), p.vidas(), p.puntos(), p.framesInvulnerable()));
            writer.newLine();

            for (Auto auto : motor.autos()) {
                writer.write(String.format(
                        Locale.ROOT,
                        "AUTO,%.4f,%.4f,%.4f,%d,%d",
                        auto.x(), auto.y(), auto.velocidadX(), auto.carril(), auto.variante()));
                writer.newLine();
            }

            for (ItemRecolectable item : motor.items()) {
                writer.write(String.format(
                        Locale.ROOT,
                        "%s,%.4f,%.4f,%d",
                        item.tipo(), item.x(), item.y(), item.ticksRestantes()));
                writer.newLine();
            }
        }
    }

    public Optional<MotorJuego> cargar(Path archivo) throws IOException {
        lineasInvalidasOmitidas = 0;
        if (archivo == null || !Files.exists(archivo)) {
            return Optional.empty();
        }

        EstadoJuego estado = null;
        Nivel nivel = null;
        double offsetFondo = 0.0;
        Pato pato = null;
        List<Auto> autos = new ArrayList<>();
        List<ItemRecolectable> items = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String limpia = linea.trim();
                if (limpia.isEmpty()) {
                    continue;
                }
                String[] partes = limpia.split(",", -1);
                String etiqueta = partes[0];
                try {
                    switch (etiqueta) {
                        case "ESTADO" -> {
                            estado = EstadoJuego.valueOf(partes[1]);
                            nivel = Nivel.porNumero(Integer.parseInt(partes[2]));
                            offsetFondo = Double.parseDouble(partes[3]);
                        }
                        case "BOTON" -> {
                            pato = new Pato();
                            pato.fijarPosicion(Double.parseDouble(partes[1]), Double.parseDouble(partes[2]));
                            pato.fijarEstado(
                                    Integer.parseInt(partes[3]),
                                    Integer.parseInt(partes[4]),
                                    Integer.parseInt(partes[5]));
                        }
                        case "AUTO" -> autos.add(new Auto(
                                Double.parseDouble(partes[1]),
                                Double.parseDouble(partes[2]),
                                Double.parseDouble(partes[3]),
                                Integer.parseInt(partes[4]),
                                Integer.parseInt(partes[5])));
                        case "MONEDA" -> items.add(new Moneda(
                                Double.parseDouble(partes[1]),
                                Double.parseDouble(partes[2]),
                                Integer.parseInt(partes[3])));
                        case "BOTIQUIN" -> items.add(new Botiquin(
                                Double.parseDouble(partes[1]),
                                Double.parseDouble(partes[2]),
                                Integer.parseInt(partes[3])));
                        default -> lineasInvalidasOmitidas++;
                    }
                } catch (RuntimeException e) {
                    lineasInvalidasOmitidas++;
                }
            }
        }

        if (estado == null || nivel == null || pato == null) {
            throw new IllegalArgumentException("Archivo de partida sin cabecera válida de ESTADO y BOTON.");
        }

        MotorJuego motor = new MotorJuego();
        motor.restaurarEstado(nivel, estado, offsetFondo, pato, autos, items);
        return Optional.of(motor);
    }
}
