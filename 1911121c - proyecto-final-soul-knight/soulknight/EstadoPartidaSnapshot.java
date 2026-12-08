package soulknight;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public record EstadoPartidaSnapshot(
        DatosJugador jugador,
        int numeroPiso,
        long semilla,
        int colActual,
        int filaActual,
        List<DatosSala> salas,
        List<DatosEnemigo> enemigosSalaActual,
        List<DatosSierra> sierrasSalaActual,
        List<DatosBotin> botinesSalaActual) {

    public EstadoPartidaSnapshot {
        Objects.requireNonNull(jugador, "jugador no puede ser null");
        salas = salas == null ? List.of() : List.copyOf(salas);
        enemigosSalaActual = enemigosSalaActual == null ? List.of() : List.copyOf(enemigosSalaActual);
        sierrasSalaActual = sierrasSalaActual == null ? List.of() : List.copyOf(sierrasSalaActual);
        botinesSalaActual = botinesSalaActual == null ? List.of() : List.copyOf(botinesSalaActual);
    }

    public record DatosJugador(
            double x,
            double y,
            double dirX,
            double dirY,
            int hp,
            int escudo,
            int framesSinDano,
            int energia,
            int oro,
            TipoArma armaPrimaria,
            TipoArma armaSecundaria,
            int indiceArmaActiva,
            int framesDobleArma,
            int enfriamientoHabilidad,
            int enemigosDerrotados) {

        public DatosJugador {
            Objects.requireNonNull(armaPrimaria, "armaPrimaria no puede ser null");
        }
    }

    public record DatosSala(
            int col,
            int fila,
            TipoSala tipo,
            boolean visitada,
            boolean limpia,
            boolean cofreAbierto,
            TipoArma armaCofre,
            Set<Direccion> puertas) {

        public DatosSala {
            Objects.requireNonNull(tipo, "tipo de sala no puede ser null");
            if (puertas == null || puertas.isEmpty()) {
                puertas = Set.of();
            } else {
                puertas = Collections.unmodifiableSet(EnumSet.copyOf(puertas));
            }
        }
    }

    public record DatosEnemigo(
            TipoEnemigo tipo,
            double x,
            double y,
            int hpActual) {

        public DatosEnemigo {
            Objects.requireNonNull(tipo, "tipo de enemigo no puede ser null");
        }
    }

    public record DatosSierra(
            double x1,
            double y1,
            double x2,
            double y2,
            double xActual,
            double yActual,
            boolean haciaExtremo2,
            double rapidez) {
    }

    public record DatosBotin(
            TipoBotin tipo,
            double x,
            double y) {

        public DatosBotin {
            Objects.requireNonNull(tipo, "tipo de botin no puede ser null");
        }
    }
}
