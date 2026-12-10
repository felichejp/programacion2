package inicio;

import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public final class GrupoEnemigos {

    private static final double MARGEN_LATERAL = 28.0;
    private static final double SEPARACION_X = 72.0;
    private static final double SEPARACION_Y = 36.0;
    private static final double INICIO_Y = 78.0;
    private static final double DESCENSO_POR_REBOTE = 18.0;

    private final List<Enemigo> enemigos = new ArrayList<>();
    private final int cantidadInicial;
    private final double rapidezBase;
    private int direccionHorizontal = 1;
    private int cooldownDisparoFrames;

    private GrupoEnemigos(int cantidadInicial, double rapidezBase, int cooldownInicial) {
        this.cantidadInicial = Math.max(1, cantidadInicial);
        this.rapidezBase = rapidezBase;
        this.cooldownDisparoFrames = cooldownInicial;
    }

    public static GrupoEnemigos crearParaNivel(int nivel, int columnasBase) {
        return crearParaNivel(nivel, columnasBase, Map.of());
    }

    public static GrupoEnemigos crearParaNivel(
            int nivel,
            int columnasBase,
            Map<TipoEnemigo, GameImage> spritesEnemigo) {
        int nivelSeguro = Math.max(1, nivel);
        int filas = Math.min(5, 3 + nivelSeguro);
        int columnas = Math.min(10, Math.max(4, columnasBase + (nivelSeguro - 1) / 2));
        double rapidezBase = 1.7 + (nivelSeguro - 1) * 0.45;
        int intervaloDisparo = intervaloDisparoParaNivel(nivelSeguro);

        GrupoEnemigos grupo = new GrupoEnemigos(filas * columnas, rapidezBase, intervaloDisparo);
        double anchoFormacion = (columnas - 1) * SEPARACION_X;
        double inicioX = (EntidadMovil.ANCHO - anchoFormacion) / 2.0;

        for (int fila = 0; fila < filas; fila++) {
            TipoEnemigo tipo = tipoParaFila(fila, nivelSeguro);
            GameImage sprite = spritesEnemigo != null ? spritesEnemigo.get(tipo) : null;
            double y = INICIO_Y + fila * SEPARACION_Y;
            for (int col = 0; col < columnas; col++) {
                double x = inicioX + col * SEPARACION_X;
                grupo.enemigos.add(new Enemigo(x, y, tipo, sprite));
            }
        }
        return grupo;
    }

    private static TipoEnemigo tipoParaFila(int fila, int nivel) {
        if (fila == 0 || (nivel >= 3 && fila == 1)) {
            return TipoEnemigo.COMANDANTE;
        }
        if (fila <= 2) {
            return TipoEnemigo.BLINDADO;
        }
        return TipoEnemigo.EXPLORADOR;
    }

    public static int intervaloDisparoParaNivel(int nivel) {
        return Math.max(16, 55 - (Math.max(1, nivel) - 1) * 9);
    }

    public static double rapidezDisparoParaNivel(int nivel) {
        return Math.min(8.5, 5.2 + (Math.max(1, nivel) - 1) * 0.55);
    }

    public List<Enemigo> activos() {
        return enemigos;
    }

    public boolean estaVacio() {
        return enemigos.isEmpty();
    }

    public double velocidadHorizontal() {
        double proporcionRestante = (double) enemigos.size() / cantidadInicial;
        double factorFuria = 1.0 + 0.85 * (1.0 - proporcionRestante);
        return direccionHorizontal * rapidezBase * factorFuria;
    }

    public void actualizarMovimiento() {
        if (enemigos.isEmpty()) {
            return;
        }
        double vxActual = velocidadHorizontal();
        boolean tocarBorde = false;
        for (Enemigo enemigo : enemigos) {
            double siguienteX = enemigo.x() + vxActual;
            double mitadAncho = enemigo.ancho() / 2.0;
            if (siguienteX - mitadAncho < MARGEN_LATERAL
                    || siguienteX + mitadAncho > EntidadMovil.ANCHO - MARGEN_LATERAL) {
                tocarBorde = true;
                break;
            }
        }

        if (tocarBorde) {
            direccionHorizontal = -direccionHorizontal;
            for (Enemigo enemigo : enemigos) {
                enemigo.desplazar(0.0, DESCENSO_POR_REBOTE);
            }
        } else {
            for (Enemigo enemigo : enemigos) {
                enemigo.desplazar(vxActual, 0.0);
            }
        }
    }

    public Disparo intentarDisparoEnemigo(int nivel, GameImage spriteDisparo) {
        List<Disparo> rafaga = intentarDisparosEnemigos(
                nivel, EntidadMovil.ANCHO / 2.0, NaveJugador.Y_INICIAL, spriteDisparo);
        return rafaga.isEmpty() ? null : rafaga.get(0);
    }

    public List<Disparo> intentarDisparosEnemigos(
            int nivel,
            double objetivoX,
            double objetivoY,
            GameImage spriteDisparo) {
        if (enemigos.isEmpty()) {
            return List.of();
        }
        if (cooldownDisparoFrames > 0) {
            cooldownDisparoFrames--;
            return List.of();
        }
        cooldownDisparoFrames = intervaloDisparoParaNivel(nivel);

        int tiradores = Math.min(enemigos.size(), 1 + Math.min(2, Math.max(0, nivel - 1)));
        double rapidez = rapidezDisparoParaNivel(nivel);
        List<Disparo> disparos = new ArrayList<>(tiradores);
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        for (int i = 0; i < tiradores; i++) {
            Enemigo tirador = enemigos.get(rng.nextInt(enemigos.size()));
            if (tirador.tipo() == TipoEnemigo.COMANDANTE) {
                disparos.add(tirador.crearDisparoDirigido(rapidez, objetivoX, objetivoY, spriteDisparo));
            } else {
                disparos.add(tirador.crearDisparo(rapidez, spriteDisparo));
            }
        }
        return disparos;
    }

    public boolean alcanzoLinea(double limiteY) {
        for (Enemigo enemigo : enemigos) {
            if (enemigo.y() + enemigo.alto() / 2.0 >= limiteY) {
                return true;
            }
        }
        return false;
    }

    public void subirFormacion(double desplazamientoY) {
        for (Enemigo enemigo : enemigos) {
            enemigo.desplazar(0.0, -Math.abs(desplazamientoY));
        }
    }

    public Iterator<Enemigo> iterator() {
        return enemigos.iterator();
    }

    public void drawAll(GameCanvas canvas) {
        for (Enemigo enemigo : enemigos) {
            enemigo.draw(canvas);
        }
    }
}