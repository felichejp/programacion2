package inicio;

import gamelab.errors.ResourceException;
import gamelab.graphics.GameImage;
import gamelab.resources.Images;

public final  class CargaSprites {
    private String ultimoFalloDecorativo;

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
