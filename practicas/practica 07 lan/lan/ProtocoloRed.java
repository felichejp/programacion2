package lan;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Protocolo textual (1 línea por mensaje) para comunicación TCP cliente-servidor en LAN.
 * Usa Locale.ROOT para garantizar punto decimal consistente entre sistemas operativos.
 */
public final class ProtocoloRed {

    private static final Pattern PATRON_CALLSIGN = Pattern.compile("^[A-Z]{3}-\\d{2}$");

    private ProtocoloRed() {
    }

    public static boolean esCallsignValido(String texto) {
        return texto != null && PATRON_CALLSIGN.matcher(texto).matches();
    }

    public static String normalizarCallsign(String texto, int idRespaldo) {
        if (texto != null) {
            String limpio = texto.trim().toUpperCase(Locale.ROOT);
            if (esCallsignValido(limpio)) {
                return limpio;
            }
        }
        return String.format(Locale.ROOT, "JUG-%02d", idRespaldo);
    }

    public static String codificarJoin(String callsign) {
        return "JOIN|" + callsign;
    }

    public static String decodificarJoin(String linea) {
        if (linea == null || !linea.startsWith("JOIN|")) {
            throw new IllegalArgumentException("Mensaje JOIN inválido: " + linea);
        }
        return linea.substring("JOIN|".length()).trim().toUpperCase(Locale.ROOT);
    }

    public static String codificarWelcome(int id, String callsign) {
        return "WELCOME|" + id + "|" + callsign;
    }

    public static String codificarFull(String motivo) {
        return "FULL|" + motivo;
    }

    public static String codificarInput(EstadoTeclas t) {
        return "INPUT|"
                + (t.up() ? "1" : "0") + "|"
                + (t.down() ? "1" : "0") + "|"
                + (t.left() ? "1" : "0") + "|"
                + (t.right() ? "1" : "0") + "|"
                + (t.spacePressed() ? "1" : "0") + "|"
                + (t.spaceDown() ? "1" : "0");
    }

    public static EstadoTeclas decodificarInput(String linea) {
        if (linea == null || !linea.startsWith("INPUT|")) {
            throw new IllegalArgumentException("Mensaje INPUT inválido: " + linea);
        }
        String[] p = linea.split("\\|", -1);
        if (p.length != 7) {
            throw new IllegalArgumentException("Se esperaban 7 campos en INPUT: " + linea);
        }
        return new EstadoTeclas(
                "1".equals(p[1]),
                "1".equals(p[2]),
                "1".equals(p[3]),
                "1".equals(p[4]),
                "1".equals(p[5]),
                "1".equals(p[6]));
    }

    public static String codificarState(SnapshotMundo s) {
        StringBuilder sb = new StringBuilder(512);
        sb.append("STATE|").append(s.oleada()).append('|');

        for (int i = 0; i < s.naves().size(); i++) {
            if (i > 0) sb.append(';');
            SnapshotMundo.DtoNave n = s.naves().get(i);
            sb.append(String.format(Locale.ROOT, "%d,%s,%.1f,%.1f,%.1f,%d,%d,%d,%d",
                    n.id(), n.callsign(), n.x(), n.y(), n.angulo(),
                    n.vidas(), n.escudo() ? 1 : 0, n.municion(), n.puntos()));
        }
        sb.append('|');

        for (int i = 0; i < s.asteroides().size(); i++) {
            if (i > 0) sb.append(';');
            SnapshotMundo.DtoAsteroide a = s.asteroides().get(i);
            sb.append(String.format(Locale.ROOT, "%.1f,%.1f,%.1f,%s",
                    a.x(), a.y(), a.angulo(), a.tamano().codigo()));
        }
        sb.append('|');

        for (int i = 0; i < s.disparos().size(); i++) {
            if (i > 0) sb.append(';');
            SnapshotMundo.DtoDisparo d = s.disparos().get(i);
            sb.append(String.format(Locale.ROOT, "%.1f,%.1f,%d",
                    d.x(), d.y(), d.grande() ? 1 : 0));
        }
        sb.append('|');

        for (int i = 0; i < s.powerUps().size(); i++) {
            if (i > 0) sb.append(';');
            SnapshotMundo.DtoPowerUp p = s.powerUps().get(i);
            sb.append(String.format(Locale.ROOT, "%s,%.1f,%.1f",
                    p.tipo(), p.x(), p.y()));
        }
        return sb.toString();
    }

    public static SnapshotMundo decodificarState(String linea) {
        if (linea == null || !linea.startsWith("STATE|")) {
            throw new IllegalArgumentException("Mensaje STATE inválido: " + linea);
        }
        String[] secciones = linea.split("\\|", -1);
        if (secciones.length != 6) {
            throw new IllegalArgumentException("Se esperaban 6 secciones en STATE: " + linea);
        }
        int oleada = Integer.parseInt(secciones[1]);

        List<SnapshotMundo.DtoNave> naves = new ArrayList<>();
        if (!secciones[2].isEmpty()) {
            for (String item : secciones[2].split(";")) {
                String[] c = item.split(",");
                naves.add(new SnapshotMundo.DtoNave(
                        Integer.parseInt(c[0]),
                        c[1],
                        Double.parseDouble(c[2]),
                        Double.parseDouble(c[3]),
                        Double.parseDouble(c[4]),
                        Integer.parseInt(c[5]),
                        "1".equals(c[6]),
                        Integer.parseInt(c[7]),
                        Integer.parseInt(c[8])));
            }
        }

        List<SnapshotMundo.DtoAsteroide> asteroides = new ArrayList<>();
        if (!secciones[3].isEmpty()) {
            for (String item : secciones[3].split(";")) {
                String[] c = item.split(",");
                asteroides.add(new SnapshotMundo.DtoAsteroide(
                        Double.parseDouble(c[0]),
                        Double.parseDouble(c[1]),
                        Double.parseDouble(c[2]),
                        TamanoAsteroide.desdeCodigo(c[3])));
            }
        }

        List<SnapshotMundo.DtoDisparo> disparos = new ArrayList<>();
        if (!secciones[4].isEmpty()) {
            for (String item : secciones[4].split(";")) {
                String[] c = item.split(",");
                disparos.add(new SnapshotMundo.DtoDisparo(
                        Double.parseDouble(c[0]),
                        Double.parseDouble(c[1]),
                        "1".equals(c[2])));
            }
        }

        List<SnapshotMundo.DtoPowerUp> powerUps = new ArrayList<>();
        if (!secciones[5].isEmpty()) {
            for (String item : secciones[5].split(";")) {
                String[] c = item.split(",");
                powerUps.add(new SnapshotMundo.DtoPowerUp(
                        c[0],
                        Double.parseDouble(c[1]),
                        Double.parseDouble(c[2])));
            }
        }

        return new SnapshotMundo(oleada, naves, asteroides, disparos, powerUps);
    }
}