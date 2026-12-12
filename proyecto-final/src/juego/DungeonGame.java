package juego;

import gamelab.core.Game;
import gamelab.geometry.Circle;
import gamelab.geometry.Collision;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Key;
import gamelab.resources.Images;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Proyecto Final: Dungeon Knight (Roguelike Top-Down estilo Soul Knight).
 * Carga sprites .png desde la carpeta de recursos.
 */
public final class DungeonGame extends Game {

    private enum Estado { JUGANDO, VICTORIA, GAME_OVER }

    private Jugador jugador;
    private final List<Enemigo> enemigos = new ArrayList<>();
    private final List<Proyectil> proyectiles = new ArrayList<>();
    private final List<Obstaculo> obstaculos = new ArrayList<>();
    private Cofre cofreSala;
    private int salaActual;
    private int bajas;
    private Estado estado;

    // Sprites cargados
    private GameImage spriteJugador;
    private GameImage spriteSlime;
    private GameImage spriteArquero;
    private GameImage spriteJefe;
    private GameImage spriteCofre;

    public DungeonGame() {
        super("Dungeon Knight - Proyecto Final Progra 2", ConfigJuego.ANCHO, ConfigJuego.ALTO);
    }

    @Override
    public void start() {
        cargarSprites();
        reiniciarPartida();
    }

    private void cargarSprites() {
        try {
            spriteJugador = Images.load("/jugador.png");
            spriteSlime = Images.load("/slime.png");
            spriteArquero = Images.load("/arquero.png");
            spriteJefe = Images.load("/jefe.png");
            spriteCofre = Images.load("/cofre.png");
        } catch (Exception e) {
            System.err.println("Aviso: No se pudieron cargar todas las imagenes. Se usara renderizado de respaldo: " + e.getMessage());
        }
    }

    private void reiniciarPartida() {
        jugador = new Jugador(130, ConfigJuego.ALTO / 2.0, spriteJugador);
        salaActual = ConfigJuego.SALA_INICIAL;
        bajas = 0;
        estado = Estado.JUGANDO;
        cargarSala(salaActual);
    }

    private void cargarSala(int numeroSala) {
        enemigos.clear();
        proyectiles.clear();
        obstaculos.clear();
        cofreSala = null;
        jugador.x = 120;
        jugador.y = ConfigJuego.ALTO / 2.0;

        // Columnas tacticas de cobertura
        obstaculos.add(new Obstaculo(240, 175, 44, 44));
        obstaculos.add(new Obstaculo(240, ConfigJuego.ALTO - 210, 44, 44));
        obstaculos.add(new Obstaculo(ConfigJuego.ANCHO - 284, 175, 44, 44));
        obstaculos.add(new Obstaculo(ConfigJuego.ANCHO - 284, ConfigJuego.ALTO - 210, 44, 44));

        switch (numeroSala) {
            case 1 -> {
                enemigos.add(new Slime(560, 200, spriteSlime));
                enemigos.add(new Slime(650, 330, spriteSlime));
                enemigos.add(new Slime(560, 460, spriteSlime));
            }
            case 2 -> {
                enemigos.add(new Slime(500, 180, spriteSlime));
                enemigos.add(new Slime(500, 470, spriteSlime));
                enemigos.add(new ArqueroEsqueleto(720, 240, spriteArquero));
                enemigos.add(new ArqueroEsqueleto(720, 420, spriteArquero));
            }
            case 3 -> {
                enemigos.add(new Slime(480, 325, spriteSlime));
                enemigos.add(new Slime(540, 210, spriteSlime));
                enemigos.add(new ArqueroEsqueleto(700, 160, spriteArquero));
                enemigos.add(new ArqueroEsqueleto(750, 325, spriteArquero));
                enemigos.add(new ArqueroEsqueleto(700, 490, spriteArquero));
            }
            default -> {
                enemigos.add(new JefeReySlime(660, ConfigJuego.ALTO / 2.0, spriteJefe));
                enemigos.add(new Slime(540, 170, spriteSlime));
                enemigos.add(new Slime(540, 480, spriteSlime));
            }
        }
    }

    @Override
    public void update() {
        if (input().isKeyPressed(Key.ESCAPE)) {
            stop();
            return;
        }

        if (estado != Estado.JUGANDO) {
            if (input().isKeyPressed(Key.R)) {
                reiniciarPartida();
            }
            return;
        }

        jugador.actualizar(input(), proyectiles, obstaculos);

        for (Enemigo enemigo : enemigos) {
            enemigo.actuar(jugador, proyectiles);
            if (enemigo.colisionaCon(jugador)) {
                jugador.recibirDanio(14);
            }
        }

        Iterator<Proyectil> itProj = proyectiles.iterator();
        while (itProj.hasNext()) {
            Proyectil p = itProj.next();
            p.actualizar(obstaculos);

            if (p.esDelJugador()) {
                for (Enemigo enemigo : enemigos) {
                    if (p.estaActivo() && p.colisionaCon(enemigo)) {
                        enemigo.recibirDanio(p.getDanio());
                        p.desactivar();
                    }
                }
            } else if (p.estaActivo() && p.colisionaCon(jugador)) {
                jugador.recibirDanio(p.getDanio());
                p.desactivar();
            }

            if (!p.estaActivo()) {
                itProj.remove();
            }
        }

        Iterator<Enemigo> itEnem = enemigos.iterator();
        while (itEnem.hasNext()) {
            Enemigo e = itEnem.next();
            if (!e.estaViva()) {
                bajas++;
                itEnem.remove();
            }
        }

        if (enemigos.isEmpty()) {
            if (salaActual >= ConfigJuego.TOTAL_SALAS) {
                estado = Estado.VICTORIA;
                return;
            }
            if (cofreSala == null) {
                cofreSala = new Cofre(ConfigJuego.ANCHO / 2.0, ConfigJuego.ALTO / 2.0, spriteCofre);
            }
            if (jugador.colisionaCon(cofreSala)) {
                cofreSala.abrir(jugador);
            }
            Circle puerta = new Circle(ConfigJuego.ANCHO - 58, ConfigJuego.ALTO / 2.0, 32);
            if (Collision.overlaps(jugador.hitbox(), puerta)) {
                salaActual++;
                cargarSala(salaActual);
            }
        }

        if (!jugador.estaViva()) {
            estado = Estado.GAME_OVER;
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        canvas.clear(new Color(20, 22, 30));

        // 1. Piso cuadriculado de mazmorra
        int arenaX = 60;
        int arenaY = 80;
        int arenaW = ConfigJuego.ANCHO - 120;
        int arenaH = ConfigJuego.ALTO - 130;
        int tile = 40;

        for (int gx = arenaX; gx < arenaX + arenaW; gx += tile) {
            for (int gy = arenaY; gy < arenaY + arenaH; gy += tile) {
                int col = (gx - arenaX) / tile;
                int row = (gy - arenaY) / tile;
                boolean par = (col + row) % 2 == 0;
                canvas.setColor(par ? new Color(42, 46, 60) : new Color(36, 40, 52));
                int w = Math.min(tile, arenaX + arenaW - gx);
                int h = Math.min(tile, arenaY + arenaH - gy);
                canvas.fillRectangle(gx, gy, w, h);
                canvas.setColor(new Color(30, 33, 44));
                canvas.drawRectangle(gx, gy, w, h);
            }
        }

        // 2. Marco neon morado
        canvas.setColor(new Color(130, 95, 220));
        canvas.drawRectangle(arenaX - 2, arenaY - 2, arenaW + 4, arenaH + 4);
        canvas.setColor(new Color(175, 145, 255));
        canvas.drawRectangle(arenaX, arenaY, arenaW, arenaH);

        // 3. Compuerta derecha
        boolean puertaAbierta = enemigos.isEmpty() && salaActual < ConfigJuego.TOTAL_SALAS;
        canvas.setColor(puertaAbierta ? new Color(70, 235, 130) : new Color(190, 60, 90));
        canvas.fillRectangle(arenaX + arenaW - 4, ConfigJuego.ALTO / 2.0 - 42, 10, 84);

        // 4. Entidades
        for (Obstaculo obs : obstaculos) obs.draw(canvas);
        if (cofreSala != null) cofreSala.draw(canvas);
        for (Enemigo e : enemigos) e.draw(canvas);
        for (Proyectil p : proyectiles) p.draw(canvas);
        jugador.draw(canvas);

        // 5. HUD y cartel superior
        dibujarHUD(canvas);

        if (estado == Estado.GAME_OVER) {
            dibujarPantallaFinal(canvas, "DERROTA - HAS CAIDO EN LA MAZMORRA", new Color(240, 75, 75));
        } else if (estado == Estado.VICTORIA) {
            dibujarPantallaFinal(canvas, "VICTORIA - MAZMORRA COMPLETADA", new Color(80, 240, 140));
        }
    }

    private void dibujarHUD(GameCanvas canvas) {
        canvas.setColor(new Color(24, 27, 36));
        canvas.fillRectangle(12, 10, 185, 74);
        canvas.setColor(new Color(95, 105, 135));
        canvas.drawRectangle(12, 10, 185, 74);

        dibujarBarraHUD(canvas, 20, 17, 135, 11, jugador.getVida(), jugador.getVidaMaxima(), new Color(220, 60, 65));
        dibujarBarraHUD(canvas, 20, 32, 135, 11, jugador.getEscudo(), ConfigJuego.ESCUDO_MAXIMO_JUGADOR, new Color(65, 155, 240));
        dibujarBarraHUD(canvas, 20, 47, 135, 11, jugador.getEnergia(), ConfigJuego.ENERGIA_MAXIMA_JUGADOR, new Color(215, 220, 230));

        canvas.setColor(Color.WHITE);
        canvas.drawText("1-" + salaActual + "   BAJAS: " + bajas, 20, 75, 12);

        canvas.setColor(new Color(24, 27, 36));
        canvas.fillRectangle(265, 14, 370, 32);
        canvas.setColor(enemigos.isEmpty() ? new Color(80, 230, 130) : new Color(150, 115, 235));
        canvas.drawRectangle(265, 14, 370, 32);

        canvas.setColor(Color.WHITE);
        String estadoSala = enemigos.isEmpty()
                ? "SALA DESPEJADA - AVANZA A LA PUERTA"
                : "SALA SELLADA - ENEMIGOS RESTANTES: " + enemigos.size();
        canvas.drawText(estadoSala, 292, 35, 13);

        canvas.setColor(new Color(24, 27, 36));
        canvas.fillRectangle(675, 14, 210, 46);
        canvas.setColor(new Color(95, 105, 135));
        canvas.drawRectangle(675, 14, 210, 46);
        canvas.setColor(Color.WHITE);
        canvas.drawText("Arma [Q]: " + jugador.getArmaActual().getNombre(), 685, 33, 12);
        canvas.drawText("Dash [ESPACIO]: " + (jugador.dashListo() ? "LISTO" : "CARGANDO"), 685, 51, 12);
    }

    private void dibujarBarraHUD(GameCanvas canvas, double x, double y, double w, double h, int actual, int max, Color color) {
        canvas.setColor(new Color(45, 48, 60));
        canvas.fillRectangle(x, y, w, h);
        double pct = Math.max(0, Math.min(1.0, (double) actual / max));
        canvas.setColor(color);
        canvas.fillRectangle(x, y, w * pct, h);
        canvas.setColor(Color.WHITE);
        canvas.drawText(String.valueOf(actual), x + w + 6, y + h - 1, 10);
    }

    private void dibujarPantallaFinal(GameCanvas canvas, String titulo, Color colorTitulo) {
        canvas.setColor(new Color(16, 18, 25));
        canvas.fillRectangle(200, 225, 500, 180);
        canvas.setColor(colorTitulo);
        canvas.drawRectangle(200, 225, 500, 180);
        canvas.drawText(titulo, 245, 280, 18);
        canvas.setColor(Color.WHITE);
        canvas.drawText("Enemigos eliminados: " + bajas, 355, 320, 15);
        canvas.drawText("Presiona R para reiniciar o ESC para salir", 295, 360, 14);
    }

    public static void main(String[] args) {
        new DungeonGame().run();
    }
}
