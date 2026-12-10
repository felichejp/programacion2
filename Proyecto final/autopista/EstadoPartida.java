package autopista;

import java.util.List;

/**
 * Instantánea inmutable del estado completo de una partida para persistencia en disco.
 */
public record EstadoPartida(
        double carroX,
        int vidas,
        int puntos,
        double velocidadBase,
        List<ObstaculoGuardado> obstaculos
) {

    /**
     * Datos serializables de un obstáculo activo en la autopista.
     */
    public record ObstaculoGuardado(
            double x,
            double y,
            double velocidad,
            TipoObstaculo tipo
    ) {
        public ObstaculoGuardado {
            velocidad = Math.max(0.5, velocidad);
            tipo = (tipo == null) ? TipoObstaculo.CARRO_ENEMIGO : tipo;
        }
    }

    public EstadoPartida {
        // Normalizar límites seguros y hacer copia defensiva para mantener la inmutabilidad
        vidas = Math.max(0, vidas);
        puntos = Math.max(0, puntos);
        velocidadBase = Math.max(1.0, velocidadBase);
        obstaculos = (obstaculos == null) ? List.of() : List.copyOf(obstaculos);
    }
}
