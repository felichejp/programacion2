import gamelab.graphics.GameImage;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.lang.reflect.Constructor;
import javax.imageio.ImageIO;

public final class Assets {
    public static final int[] VALID_PALETTES = {
        0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 13, 14
    };

    private static BufferedImage sheet;
    private static Constructor<?> gameImageCtor;
    private static int currentPaletteSlot = 0;

    public static GameImage playerReady;
    public static GameImage playerShooting;
    public static GameImage bullet;

    public static GameImage[] playerExplosion       = new GameImage[8];
    public static GameImage[] enemyExplosion        = new GameImage[6];

    public static GameImage score300;
    public static GameImage score600;
    public static GameImage score900;

    public static GameImage[] centipedeHeadRight    = new GameImage[8];
    public static GameImage[] centipedeHeadLeft     = new GameImage[8];
    public static GameImage[] centipedeHeadTurn     = new GameImage[6];
    public static GameImage[] centipedeBodyRight    = new GameImage[8];
    public static GameImage[] centipedeBodyLeft     = new GameImage[8];
    public static GameImage[] centipedeBodyTurn     = new GameImage[6];

    public static GameImage[] spider                = new GameImage[8];
    public static GameImage[] flea                  = new GameImage[4];
    public static GameImage[] scorpionRight         = new GameImage[4];
    public static GameImage[] scorpionLeft          = new GameImage[4];
    public static GameImage[] mushroomNormal        = new GameImage[4];
    public static GameImage[] mushroomPoison        = new GameImage[4];

    private Assets() {}

    public static boolean isInitialized() {
        return sheet != null && playerReady != null;
    }

    public static int currentPaletteIndex() {
        return VALID_PALETTES[currentPaletteSlot];
    }

    public static void init() {
        try {
            Class<?> clazz = Class.forName("gamelab.internal.graphics.BufferedGameImage");
            gameImageCtor = clazz.getDeclaredConstructor(BufferedImage.class);
            gameImageCtor.setAccessible(true);

            var stream = Assets.class.getResourceAsStream("/resources/spritesheet.png");
            if (stream == null) {
                throw new IllegalStateException("No se encontró /resources/spritesheet.png en el classpath");
            }
            sheet = ImageIO.read(stream);
            loadPaletteByLevel(1);
        } catch (Exception e) {
            throw new RuntimeException("Error inicializando Assets de Centipede", e);
        }
    }

    public static void loadPaletteByLevel(int level) {
        int slot = Math.floorMod(Math.max(1, level) - 1, VALID_PALETTES.length);
        currentPaletteSlot = slot;
        loadPalette(VALID_PALETTES[slot]);
    }

    public static void loadPalette(int paletteIndex) {
        if (sheet == null) {
            init();
            return;
        }
        int colBlock = paletteIndex % 4;
        int rowBlock = paletteIndex / 4;
        int ox = colBlock * 170;
        int oy = rowBlock * 117;

        playerReady    = toGameImage(sheet.getSubimage(ox + 0,  oy + 1, 16, 16));
        bullet         = toGameImage(sheet.getSubimage(ox + 17, oy + 0, 16, 8));
        playerShooting = toGameImage(sheet.getSubimage(ox + 17, oy + 9, 16, 8));

        for (int i = 0; i < 8; i++) {
            playerExplosion[i] = toGameImage(sheet.getSubimage(ox + 34 + i * 17, oy + 0, 16, 8));
        }

        score300 = toGameImage(sheet.getSubimage(ox + 34, oy + 9, 16, 8));
        score600 = toGameImage(sheet.getSubimage(ox + 51, oy + 9, 16, 8));
        score900 = toGameImage(sheet.getSubimage(ox + 68, oy + 9, 16, 8));

        for (int i = 0; i < 8; i++) {
            BufferedImage head = stripBlackBackground(sheet.getSubimage(ox + i * 17, oy + 18, 16, 8));
            BufferedImage body = stripBlackBackground(sheet.getSubimage(ox + i * 17, oy + 36, 16, 8));
            centipedeHeadLeft[i]  = wrapGameImage(head);
            centipedeHeadRight[i] = wrapGameImage(flipHorizontal(head));
            centipedeBodyLeft[i]  = wrapGameImage(body);
            centipedeBodyRight[i] = wrapGameImage(flipHorizontal(body));
            spider[i]             = toGameImage(sheet.getSubimage(ox + i * 17, oy + 54, 16, 8));
        }

        for (int i = 0; i < 6; i++) {
            centipedeHeadTurn[i] = toGameImage(sheet.getSubimage(ox + i * 17, oy + 27, 16, 8));
            centipedeBodyTurn[i] = toGameImage(sheet.getSubimage(ox + i * 17, oy + 45, 16, 8));
            enemyExplosion[i]    = toGameImage(sheet.getSubimage(ox + 68 + i * 17, oy + 63, 16, 8));
        }

        for (int i = 0; i < 4; i++) {
            flea[i]           = toGameImage(sheet.getSubimage(ox + i * 17, oy + 63, 16, 8));
            BufferedImage sc  = stripBlackBackground(sheet.getSubimage(ox + i * 17, oy + 72, 16, 8));
            scorpionLeft[i]   = wrapGameImage(sc);
            scorpionRight[i]  = wrapGameImage(flipHorizontal(sc));
            mushroomNormal[i] = toGameImage(sheet.getSubimage(ox + 68 + i * 9, oy + 72, 8, 8));
            mushroomPoison[i] = toGameImage(sheet.getSubimage(ox + 68 + i * 9, oy + 81, 8, 8));
        }
    }

    /**
     * Convierte los píxeles negros del fondo en totalmente transparentes (ARGB)
     * dejando intactos únicamente los píxeles de color del sprite.
     */
    private static BufferedImage stripBlackBackground(BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage clean = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int rgb = src.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                if (r <= 12 && g <= 12 && b <= 12) {
                    clean.setRGB(x, y, 0x00000000);
                } else {
                    clean.setRGB(x, y, 0xFF000000 | (rgb & 0x00FFFFFF));
                }
            }
        }
        return clean;
    }

    private static BufferedImage flipHorizontal(BufferedImage src) {
        AffineTransform tx = AffineTransform.getScaleInstance(-1, 1);
        tx.translate(-src.getWidth(), 0);
        AffineTransformOp op = new AffineTransformOp(tx, AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
        BufferedImage dst = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        return op.filter(src, dst);
    }

    private static GameImage toGameImage(BufferedImage img) {
        return wrapGameImage(stripBlackBackground(img));
    }

    private static GameImage wrapGameImage(BufferedImage argbImg) {
        try {
            return (GameImage) gameImageCtor.newInstance(argbImg);
        } catch (Exception e) {
            throw new RuntimeException("No se pudo envolver BufferedImage en GameImage", e);
        }
    }
}