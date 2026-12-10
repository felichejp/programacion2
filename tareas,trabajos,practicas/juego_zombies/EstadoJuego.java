package juegozombies;

/**
 * Snapshot serializable del estado de la partida para persistencia en archivo.
 */
public record EstadoJuego(
        int oleada,
        int puntos,
        int vidas,
        double jugadorX,
        double jugadorY,
        double anguloGrados,
        boolean pausado) {

    public EstadoJuego {
        if (oleada < 1) {
            throw new IllegalArgumentException("La oleada debe ser >= 1");
        }
        if (puntos < 0 || vidas < 0) {
            throw new IllegalArgumentException("Puntos y vidas no pueden ser negativos");
        }
    }
}