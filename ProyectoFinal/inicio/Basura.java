package inicio;

import gamelab.graphics.Color;
import gamelab.graphics.GameImage;

/** Basura marina (bota o lata). Al engancharla hay que subirla y bloquea la caña 5 segundos. */
public final class Basura extends ElementoMarino {

    public enum Tipo {
        BOTA("Bota", 17.0, "/sprites/boot.png"),
        LATA("Lata", 13.0, "/sprites/lata.png");

        private final String nombre;
        private final double radio;
        private final String rutaSprite;

        Tipo(String nombre, double radio, String rutaSprite) {
            this.nombre = nombre;
            this.radio = radio;
            this.rutaSprite = rutaSprite;
        }

        public String nombre() {
            return nombre;
        }

        public double radio() {
            return radio;
        }

        public String rutaSprite() {
            return rutaSprite;
        }
    }

    public static final double RADIO = Tipo.BOTA.radio();
    public static final double RAPIDEZ = 1.0;
    public static final double SEGUNDOS_BLOQUEO = 5.0;

    private final Tipo tipo;

    public Basura(Tipo tipo, double x, double y, boolean haciaDerecha, GameImage sprite) {
        super(x, y, haciaDerecha ? RAPIDEZ : -RAPIDEZ, tipo.radio(), sprite);
        this.tipo = tipo;
    }

    public Basura(double x, double y, boolean haciaDerecha, GameImage sprite) {
        this(Tipo.BOTA, x, y, haciaDerecha, sprite);
    }

    public Tipo tipo() {
        return tipo;
    }

    @Override
    public String nombre() {
        return tipo.nombre();
    }

    @Override
    protected Color colorRespaldo() {
        return Color.WHITE;
    }
}
