package soulknight;

import gamelab.graphics.GameImage;

public record SpritesJuego(
        GameImage caballero,
        GameImage duende,
        GameImage esqueleto,
        GameImage mago,
        GameImage jefe,
        GameImage pistola,
        GameImage rifle,
        GameImage escopeta,
        GameImage baston,
        GameImage balaJugador,
        GameImage balaEnemiga,
        GameImage sierra,
        GameImage cofre,
        GameImage portal,
        GameImage orbe) {

    public static SpritesJuego vacio() {
        return new SpritesJuego(
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null);
    }

    public GameImage spriteArma(TipoArma tipo) {
        if (tipo == null) {
            return null;
        }
        return switch (tipo) {
            case PISTOLA_GUARDIA -> pistola;
            case RIFLE_ASALTO -> rifle;
            case ESCOPETA_RUNICA -> escopeta;
            case BASTON_ARCANO -> baston;
        };
    }

    public GameImage spriteEnemigo(TipoEnemigo tipo) {
        if (tipo == null) {
            return null;
        }
        return switch (tipo) {
            case DUENDE_LANZADOR -> duende;
            case ESQUELETO_ESCUDERO -> esqueleto;
            case MAGO_RUNICO -> mago;
            case JEFE_GUARDIAN -> jefe;
        };
    }
}
