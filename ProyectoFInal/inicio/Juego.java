package inicio;

import gamelab.input.Key;

import java.util.List;

import java.util.Map;

import gamelab.core.Game;
import gamelab.core.World;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Random;

public final class Juego extends Game {
    private final World mundo = new World();

    private final List<Enemy> enemigos = new ArrayList<>();

    private final List<Consumible> consumibles = new ArrayList<>();
    private final Random random = new Random();

    private Generador<Enemy> generadorEnemigos;
    private Generador<Consumible> generadorConsumibles;

    private final Map<Tamanos, GameImage> spritesEnemy = new EnumMap<>(Tamanos.class);

    private final CargaSprites cargar = new CargaSprites();

    private GameImage fondo;
    private GameImage playerImg;

    private Player player;

    private long framesVivo = 0;
    private boolean puntajeGuardado = false;
    private double mejorTiempo;
    private boolean nuevoRecord = false;

    public Juego() {
        super("Messirve Attack",Config.WIDTH,Config.HEIGHT);
    }

    @Override
    public void start() {
        fondo = cargar.cargarDecorativo("/sprites/fondo.png");
        playerImg = cargar.cargarEsencial("/sprites/balonT.png","player");

        spritesEnemy.put(Tamanos.PEQUENO,cargar.cargarEsencial("/sprites/enemigo_pequeno.png","player"));
        spritesEnemy.put(Tamanos.MEDIANO,cargar.cargarEsencial("/sprites/enemigo_mediano.png","player"));
        spritesEnemy.put(Tamanos.GRANDE,cargar.cargarEsencial("/sprites/enemigo_grande.png","player"));

        mejorTiempo = Puntajes.mejor(java.nio.file.Path.of(Puntajes.ARCHIVO));

        player = new Player(Config.WIDTH/2,Config.HEIGHT/2,playerImg);
        player.fijarInput(input());
        mundo.add(player);

        // Primera oleada en el frame 1; despues una cada TIEMPO_OLEADA
        generadorEnemigos = new Generador<>(Config.TIEMPO_OLEADA, 1, Config.OLEADA_MIN, Config.OLEADA_MAX,
                r -> Enemy.aleatorio(r, spritesEnemy), random);

        generadorConsumibles = new Generador<>(Config.TIEMPO_ENTRE_CONSUMIBLES, Config.TIEMPO_ENTRE_CONSUMIBLES,
                1, 1, Consumible::aleatorio, random);
    }

    @Override
    public void update() {
        if (input().isKeyPressed(Key.ESCAPE)) {
            stop();
            return;
        }
        if (player.estaMuerto()) {
            return ;
        }

        framesVivo++;
        player.fijarInput(input());
        generar();
        for (Enemy e : enemigos) {
            e.update();
        }
        mundo.update();

        for (Consumible c : consumibles) {
            c.update();
        }

        Colisiones.resolver(player, enemigos);
        Colisiones.resolverConsumibles(player, consumibles);

        if (player.estaMuerto()) {
            guardarPuntaje();
        }
    }

    public double segundosVivo() {
        return framesVivo / Config.SEGUNDO;
    }

    /** Guarda el tiempo en el CSV una sola vez por partida y revisa si es record. */
    private void guardarPuntaje() {
        if (puntajeGuardado) {
            return;
        }
        puntajeGuardado = true;
        double segundos = segundosVivo();
        nuevoRecord = segundos > mejorTiempo;
        mejorTiempo = Math.max(mejorTiempo, segundos);
        Puntajes.guardar(java.nio.file.Path.of(Puntajes.ARCHIVO), segundos);
    }
    @Override
    public void draw(GameCanvas canvas) {
        if (fondo != null) {
            canvas.drawImage(fondo, 0, 0, canvas.width(), canvas.height());
        }

        for (Consumible c : consumibles) {
            c.draw(canvas);
        }
        for (Enemy e : enemigos) {
            e.draw(canvas);
        }
        mundo.draw(canvas);

        canvas.setColor(Color.WHITE);
        canvas.drawText(String.format("VIDAS: %d || ESCUDOS %d || TIEMPO: %.1f s",
                player.getVidas(), player.getEscudos(), segundosVivo()), 16, 28, 16);
        if (player.estaMuerto()) {
            canvas.setColor(Color.YELLOW);
            canvas.drawText("GAME OVER", Config.WIDTH / 2 - 120, Config.HEIGHT / 2, 40);
            canvas.setColor(Color.WHITE);
            canvas.drawText(String.format("Sobreviviste %.1f s  ||  Record: %.1f s%s", segundosVivo(), mejorTiempo,
                    nuevoRecord ? "  (NUEVO RECORD!)" : ""), Config.WIDTH / 2 - 120, Config.HEIGHT / 2 + 40, 18);
            canvas.drawText("Presiona ESC para salir", Config.WIDTH / 2 - 120, Config.HEIGHT / 2 + 70, 18);
        }
    }

    /** Agrega lo que generen los generadores este frame, sin pasar de los maximos. */
    private void generar() {
        agregarHasta(enemigos, generadorEnemigos.update(), Config.ENEMIGOS_MAX);
        agregarHasta(consumibles, generadorConsumibles.update(), Config.CONSUMIBLES_MAX);
    }

    private static <T> void agregarHasta(List<T> lista, List<T> nuevos, int maximo) {
        for (T t : nuevos) {
            if (lista.size() >= maximo) {
                return;
            }
            lista.add(t);
        }
    }

    public static void main(String[] args) {
        new Juego().run();
    }
}















