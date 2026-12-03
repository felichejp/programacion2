package inicio;

import gamelab.graphics.GameImage;
import gamelab.resources.Images;

/**
 * Hilo productor que genera periódicamente power-ups en BuzonEspacial.
 */
public final class GeneradorPowerUps implements Runnable {

    private final BuzonEspacial buzon;
    private final GameImage spriteEstrella;
    private final GameImage spriteArmaEspecial;
    private final long intervaloMs;
    private volatile boolean activo = true;
    private int contador;

    public static final String RUTA_ESCUDO = "/sprites/escudo.png";

    private static final GameImage ESCUDO = cargarOpcional(
            RUTA_ESCUDO, 92, 50);

    private static GameImage cargarOpcional(String ruta) {
        try {
            return Images.load(ruta);
        } catch (Exception e) {
            System.err.println("No se pudo cargar la imagen: " + ruta + " (" + e.getMessage() + ")");
            return null;
        }
    }

    public static GameImage cargarOpcional(String ruta, int anchoEsperado, int altoEsperado) {
        GameImage imagen = cargarOpcional(ruta);
        if (imagen == null) {
            return null;
        }
        if (imagen.width() != anchoEsperado || imagen.height() != altoEsperado) {
            System.err.println("Aviso: " + ruta + " mide " + imagen.width() + "x" + imagen.height()
                    + " y se esperaba " + anchoEsperado + "x" + altoEsperado
                    + ". Redimensiona el PNG; mientras tanto se dibuja una figura de respaldo.");
            return null;
        }
        return imagen;
    }

    public GeneradorPowerUps(BuzonEspacial buzon, GameImage spriteEstrella,
                             GameImage spriteArmaEspecial, long intervaloMs) {
        this.buzon = buzon;
        this.spriteEstrella = spriteEstrella;
        this.spriteArmaEspecial = spriteArmaEspecial;
        this.intervaloMs = intervaloMs;
    }

    public void detener() {
        this.activo = false;
    }

    @Override
    public void run() {
        while (activo) {
            try {
                Thread.sleep(intervaloMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            if (!activo) {
                return;
            }
            double x = 80.0 + (contador * 137.0) % 640.0;
            double y = 80.0 + (contador * 89.0) % 440.0;
            PowerUp item = switch (contador % 3) {
                case 0 -> new EstrellaVida(x, y, spriteEstrella);
                case 1 -> new CajaAmetralladora(x, y, spriteArmaEspecial);
                default -> new EscudoExtra(x, y, ESCUDO);
            };
            buzon.depositar(item);
            contador++;
        }
    }
}