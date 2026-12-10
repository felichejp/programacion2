package proyecto.inicio;

import java.util.Objects;

public final class RegistroRecord implements Comparable<RegistroRecord> {

    private final String jugador;
    private final int puntos;
    private final int nivel;

    public RegistroRecord(String jugador, int puntos, int nivel) {
        if (puntos < 0 || nivel < 1) {
            throw new IllegalArgumentException("Los puntos no pueden ser negativos y el nivel debe ser positivo.");
        }
        this.jugador = normalizarNombre(jugador);
        this.puntos = puntos;
        this.nivel = nivel;
    }

    public static String normalizarNombre(String nombre) {
        if (nombre == null) {
            throw new IllegalArgumentException("El nombre no puede ser nulo.");
        }
        String normalizado = nombre.trim();
        if (normalizado.isEmpty() || normalizado.length() > 20 || normalizado.contains(",")) {
            throw new IllegalArgumentException(
                    "El nombre debe tener entre 1 y 20 caracteres y no contener comas.");
        }
        for (int i = 0; i < normalizado.length(); i++) {
            if (Character.isISOControl(normalizado.charAt(i))) {
                throw new IllegalArgumentException("El nombre no puede contener caracteres de control.");
            }
        }
        return normalizado;
    }

    public String jugador() {
        return jugador;
    }

    public int puntos() {
        return puntos;
    }

    public int nivel() {
        return nivel;
    }

    @Override
    public int compareTo(RegistroRecord otro) {
        Objects.requireNonNull(otro, "El registro no puede ser nulo.");
        int porPuntos = Integer.compare(otro.puntos, puntos);
        if (porPuntos != 0) {
            return porPuntos;
        }
        int porNivel = Integer.compare(otro.nivel, nivel);
        return porNivel != 0 ? porNivel : jugador.compareTo(otro.jugador);
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof RegistroRecord)) {
            return false;
        }
        RegistroRecord otro = (RegistroRecord) objeto;
        return puntos == otro.puntos && nivel == otro.nivel && jugador.equals(otro.jugador);
    }

    @Override
    public int hashCode() {
        return Objects.hash(jugador, puntos, nivel);
    }

    @Override
    public String toString() {
        return jugador + " - " + puntos + " pts (nivel " + nivel + ")";
    }
}
