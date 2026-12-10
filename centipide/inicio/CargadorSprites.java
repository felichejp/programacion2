package inicio;

import gamelab.errors.ResourceException;
import gamelab.graphics.GameImage;
import gamelab.resources.Images;

public final class CargadorSprites {
    public GameImage cargar(String ruta, String proposito) {
        if (ruta == null || !ruta.startsWith("/sprites/") || !ruta.toLowerCase().endsWith(".png")) {
            throw new IllegalArgumentException("Ruta de sprite inválida: " + ruta);
        }
        try {
            GameImage imagen = Images.load(ruta);
            if (imagen == null || imagen.width() <= 0 || imagen.height() <= 0) {
                throw new IllegalStateException("El sprite no tiene dimensiones válidas: " + ruta);
            }
            return imagen;
        } catch (ResourceException ex) {
            throw new IllegalStateException("No se pudo cargar " + proposito + " desde " + ruta, ex);
        }
    }
}