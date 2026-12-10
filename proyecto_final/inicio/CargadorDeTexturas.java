package proyecto_final.inicio;

// Tipos usados por Gamelab para cargar imágenes desde el classpath.
import gamelab.graphics.GameImage;
import gamelab.resources.Images;

// Centraliza la carga de todas las texturas del juego.
public final class CargadorDeTexturas {
    // Carga una imagen por su ruta dentro de los recursos.
    public GameImage cargar(String rutaClasspath) {
        return Images.load(rutaClasspath);
    }

    // Carga específicamente la textura especial de la manzana huidiza.
    public GameImage cargarManzanaHuidiza() {
        return cargar("/manzana-huidiza.png");
    }
}
