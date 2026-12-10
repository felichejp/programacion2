package autopista;

import gamelab.errors.ResourceException;
import gamelab.graphics.GameImage;
import gamelab.resources.Images;

/**
 * Carga imágenes aplicando degradación elegante para recursos decorativos
 * y política fail-fast para sprites esenciales.
 */
public final class CargadorDeSprites {

    private String ultimoFalloDecorativo;

    /** Carga un sprite secundario: si falla, registra el mensaje y devuelve null sin detener el juego. */
    public GameImage cargarDecorativo(String ruta) {
        try {
            GameImage img = Images.load(ruta);
            ultimoFalloDecorativo = null;
            return img;
        } catch (ResourceException fallo) {
            ultimoFalloDecorativo = fallo.getMessage();
            return null;
        }
    }

    /** Carga un sprite obligatorio: si falta, lanza RecursoEsencialException de inmediato (fail-fast). */
    public GameImage cargarEsencial(String ruta, String proposito) {
        try {
            return Images.load(ruta);
        } catch (ResourceException fallo) {
            throw new RecursoEsencialException(
                    ruta, "Falta recurso esencial para " + proposito + " (" + ruta + ")", fallo);
        }
    }

    public String ultimoFalloDecorativo() {
        return ultimoFalloDecorativo;
    }
}
