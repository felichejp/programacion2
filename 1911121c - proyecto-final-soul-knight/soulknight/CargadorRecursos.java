package soulknight;

import gamelab.graphics.GameImage;
import gamelab.resources.Images;

public final class CargadorRecursos {

    private CargadorRecursos() {
    }

    public static GameImage cargarSeguro(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            return null;
        }
        try {
            return Images.load(ruta);
        } catch (RuntimeException e) {
            return null;
        }
    }

    public static SpritesJuego cargarSprites() {
        return new SpritesJuego(
                cargarSeguro("/sprites/caballero.png"),
                cargarSeguro("/sprites/duende.png"),
                cargarSeguro("/sprites/esqueleto.png"),
                cargarSeguro("/sprites/mago.png"),
                cargarSeguro("/sprites/jefe.png"),
                cargarSeguro("/sprites/pistola.png"),
                cargarSeguro("/sprites/rifle.png"),
                cargarSeguro("/sprites/escopeta.png"),
                cargarSeguro("/sprites/baston.png"),
                cargarSeguro("/sprites/bala-jugador.png"),
                cargarSeguro("/sprites/bala-enemiga.png"),
                cargarSeguro("/sprites/sierra.png"),
                cargarSeguro("/sprites/cofre.png"),
                cargarSeguro("/sprites/portal.png"),
                cargarSeguro("/sprites/orbe.png")
        );
    }
}
