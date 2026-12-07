package boton.vista;

import gamelab.errors.ResourceException;
import gamelab.graphics.GameImage;
import gamelab.resources.Images;

/**
 * Carga sprites opcionales de forma segura: si alguno falta todavía, devuelve null para usar respaldo visual.
 */
public final class CargadorSprites {

    public GameImage cargarOpcional(String ruta) {
        try {
            return Images.load(ruta);
        } catch (RuntimeException e) {
            return null;
        }
    }
}
