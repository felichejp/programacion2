package inicio;

import gamelab.errors.ResourceException;
import gamelab.graphics.GameImage;
import gamelab.resources.Images;

/**
 * Encapsula la carga de imágenes diferenciando recursos opcionales de recursos
 * indispensables.
 */
public final class CargadorDeSprites {

    private String ultimoFalloDecorativo;

    /** Carga una textura opcional; si falla, guarda el detalle y devuelve null. */
    public GameImage cargarDecorativo(String ruta) {
        try {
            GameImage imagen = Images.load(ruta);
            ultimoFalloDecorativo = null;
            return imagen;
        } catch (ResourceException ex) {
            ultimoFalloDecorativo = ex.getMessage();
            return null;
        }
    }

    /**
     * Carga una textura obligatoria o lanza {@link RecursoEsencialException} si no
     * existe.
     */
    public GameImage cargarEsencial(String ruta, String proposito) {
        try {
            return Images.load(ruta);
        } catch (ResourceException ex) {
            String detalle = String.format("No se pudo cargar recurso esencial (%s) para %s", ruta, proposito);
            throw new RecursoEsencialException(ruta, detalle, ex);
        }
    }

    public String ultimoFalloDecorativo() {
        return ultimoFalloDecorativo;
    }
}
