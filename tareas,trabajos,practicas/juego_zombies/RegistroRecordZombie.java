package juegozombies;

import java.util.Locale;

/**
 * Registro inmutable de puntuación para la tabla de récords al terminar una partida.
 */
public record RegistroRecordZombie(String callsign, int puntos, int oleada)
        implements Comparable<RegistroRecordZombie> {

    public RegistroRecordZombie {
        if (callsign == null || callsign.isBlank()) {
            throw new IllegalArgumentException("El callsign no puede estar vacío.");
        }
        if (puntos < 0 || oleada < 1) {
            throw new IllegalArgumentException("Puntos y oleada no válidos.");
        }
        callsign = callsign.trim().toUpperCase(Locale.ROOT);
    }

    @Override
    public int compareTo(RegistroRecordZombie otro) {
        // Mayor puntaje primero; si empatan, mayor oleada alcanzada; luego orden alfabético por callsign
        int cmpPuntos = Integer.compare(otro.puntos, this.puntos);
        if (cmpPuntos != 0) {
            return cmpPuntos;
        }
        int cmpOleada = Integer.compare(otro.oleada, this.oleada);
        if (cmpOleada != 0) {
            return cmpOleada;
        }
        return this.callsign.compareTo(otro.callsign);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s - %d pts (Oleada %d)", callsign, puntos, oleada);
    }
}