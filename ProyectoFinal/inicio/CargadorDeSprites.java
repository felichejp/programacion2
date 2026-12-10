package inicio;

import gamelab.errors.ResourceException;
import gamelab.graphics.GameImage;
import gamelab.resources.Images;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Carga todos los sprites PNG del juego recorriendo los {@code enum} de ambientes, peces,
 * basuras y peligros. Si falta alguno devuelve {@code null} y lo registra en {@link #rutasFaltantes()}.
 */
public final class CargadorDeSprites {

    public static final String RUTA_BARCA = "/sprites/barca.png";

    private final Map<Ambiente, GameImage> fondos = new EnumMap<>(Ambiente.class);
    private final Map<TipoPez, GameImage> peces = new EnumMap<>(TipoPez.class);
    private final Map<TipoPeligro, GameImage> peligros = new EnumMap<>(TipoPeligro.class);
    private final Map<Basura.Tipo, GameImage> basuras = new EnumMap<>(Basura.Tipo.class);
    private final List<String> faltantes = new ArrayList<>();
    private GameImage barca;

    public GameImage cargarDecorativo(String ruta) {
        try {
            return Images.load(ruta);
        } catch (ResourceException | IllegalArgumentException fallo) {
            faltantes.add(ruta);
            return null;
        }
    }

    public void cargarTodo() {
        faltantes.clear();
        for (Ambiente a : Ambiente.values()) {
            fondos.put(a, cargarDecorativo(a.rutaFondo()));
        }
        for (TipoPez t : TipoPez.values()) {
            peces.put(t, cargarDecorativo(t.rutaSprite()));
        }
        for (TipoPeligro t : TipoPeligro.values()) {
            peligros.put(t, cargarDecorativo(t.rutaSprite()));
        }
        for (Basura.Tipo t : Basura.Tipo.values()) {
            basuras.put(t, cargarDecorativo(t.rutaSprite()));
        }
        barca = cargarDecorativo(RUTA_BARCA);
    }

    public GameImage fondo(Ambiente ambiente) {
        return fondos.get(ambiente);
    }

    public GameImage pez(TipoPez tipo) {
        return peces.get(tipo);
    }

    public GameImage peligro(TipoPeligro tipo) {
        return peligros.get(tipo);
    }

    public GameImage basura(Basura.Tipo tipo) {
        return basuras.get(tipo);
    }

    public GameImage barca() {
        return barca;
    }

    public List<String> rutasFaltantes() {
        return List.copyOf(faltantes);
    }
}
