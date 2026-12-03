package lan;

import java.util.List;

/**
 * Instantánea inmutable del mundo enviada por el servidor a los clientes para renderizar en gamelab.
 */
public record SnapshotMundo(
        int oleada,
        List<DtoNave> naves,
        List<DtoAsteroide> asteroides,
        List<DtoDisparo> disparos,
        List<DtoPowerUp> powerUps) {

    public static final SnapshotMundo VACIO =
            new SnapshotMundo(1, List.of(), List.of(), List.of(), List.of());

    public record DtoNave(
            int id,
            String callsign,
            double x,
            double y,
            double angulo,
            int vidas,
            boolean escudo,
            int municion,
            int puntos) {
    }

    public record DtoAsteroide(
            double x,
            double y,
            double angulo,
            TamanoAsteroide tamano) {
    }

    public record DtoDisparo(
            double x,
            double y,
            boolean grande) {
    }

    public record DtoPowerUp(
            String tipo,
            double x,
            double y) {
    }
}