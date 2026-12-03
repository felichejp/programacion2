package lan;

import gamelab.core.Game;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Key;
import gamelab.resources.Images;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

/**
 * Cliente gráfico en gamelab para Asteroids Multijugador LAN (hasta 3 jugadores).
 * Solo envía teclas al servidor y dibuja la última instantánea recibida.
 */
public final class AsteroidsClienteGame extends Game {

    private final String host;
    private final int puerto;
    private final String callsignSolicitado;

    private final Map<TamanoAsteroide, GameImage> spritesAsteroide = new EnumMap<>(TamanoAsteroide.class);
    private GameImage fondo;
    private GameImage spriteNave;
    private GameImage spriteDisparo;
    private GameImage spriteDisparoAmetralladora;
    private GameImage spriteEstrella;
    private GameImage spriteArmaEspecial;

    private ClienteRed cliente;
    private EstadoTeclas ultimoEnviado = EstadoTeclas.VACIO;
    private int contadorFrames;
    private String errorConexion;

    public AsteroidsClienteGame(String host, int puerto, String callsign) {
        super("Asteroids LAN - " + callsign + " (" + host + ":" + puerto + ")", 800, 600);
        this.host = host;
        this.puerto = puerto;
        this.callsignSolicitado = callsign;
    }

    @Override
    public void start() {
        fondo = Images.load("/resources/sprites/fondo.png");
        spriteNave = Images.load("/resources/sprites/nave.png");
        spriteDisparo = Images.load("/resources/sprites/disparo.png");
        spriteDisparoAmetralladora = Images.load("/resources/sprites/disparo-ametralladora.png");
        spriteEstrella = Images.load("/resources/sprites/estrella.png");
        spriteArmaEspecial = Images.load("/resources/sprites/arma-especial.png");
        spritesAsteroide.put(TamanoAsteroide.GRANDE, Images.load("/resources/sprites/asteroide-grande.png"));
        spritesAsteroide.put(TamanoAsteroide.MEDIANO, Images.load("/resources/sprites/asteroide-mediano.png"));
        spritesAsteroide.put(TamanoAsteroide.PEQUENO, Images.load("/resources/sprites/asteroide-pequeno.png"));

        try {
            cliente = new ClienteRed(host, puerto, callsignSolicitado);
        } catch (IOException e) {
            errorConexion = "No se pudo conectar a " + host + ":" + puerto + " -> " + e.getMessage();
        }
    }

    @Override
    public void update() {
        if (input().isKeyPressed(Key.ESCAPE)) {
            cerrarCliente();
            stop();
            return;
        }
        if (cliente == null || !cliente.estaConectado()) {
            return;
        }

        EstadoTeclas actual = new EstadoTeclas(
                input().isKeyDown(Key.UP),
                input().isKeyDown(Key.DOWN),
                input().isKeyDown(Key.LEFT),
                input().isKeyDown(Key.RIGHT),
                // input().isKeyDown(Key.W),
                input().isKeyPressed(Key.SPACE),
                input().isKeyDown(Key.SPACE));

        contadorFrames++;
        if (!actual.equals(ultimoEnviado) || actual.spacePressed() || contadorFrames % 2 == 0) {
            cliente.enviarTeclas(actual);
            ultimoEnviado = actual;
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        if (fondo != null) {
            canvas.drawImage(fondo, 0, 0, canvas.width(), canvas.height());
        } else {
            canvas.clear(Color.BLACK);
        }

        if (errorConexion != null) {
            canvas.setColor(Color.RED);
            canvas.drawText(errorConexion, 40, 280, 16);
            canvas.setColor(Color.WHITE);
            canvas.drawText("Presiona ESC para salir.", 40, 310, 14);
            return;
        }
        if (cliente == null) {
            return;
        }

        SnapshotMundo snap = cliente.ultimoEstado();

        for (SnapshotMundo.DtoPowerUp p : snap.powerUps()) {
            GameImage img = "E".equals(p.tipo()) ? spriteEstrella : spriteArmaEspecial;
            canvas.drawImage(img, p.x() - 16, p.y() - 16);
        }

        for (SnapshotMundo.DtoDisparo d : snap.disparos()) {
            GameImage img = d.grande() ? spriteDisparoAmetralladora : spriteDisparo;
            double offset = d.grande() ? 8.0 : 4.0;
            canvas.drawImage(img, d.x() - offset, d.y() - offset);
        }

        for (SnapshotMundo.DtoAsteroide a : snap.asteroides()) {
            GameImage img = spritesAsteroide.get(a.tamano());
            canvas.drawImageRotated(img, a.x(), a.y(), a.angulo());
        }

        for (SnapshotMundo.DtoNave n : snap.naves()) {
            if (n.vidas() <= 0) {
                continue;
            }
            canvas.drawImageRotated(spriteNave, n.x(), n.y(), n.angulo());
            Color colorJugador = colorDeJugador(n.id());
            if (n.escudo()) {
                canvas.setColor(colorJugador);
                canvas.drawCircle(n.x(), n.y(), 24.0);
            }
            canvas.setColor(colorJugador);
            canvas.drawText(n.callsign(), n.x() - 24, n.y() - 26, 12);
        }

        canvas.setColor(Color.WHITE);
        canvas.drawText("LAN OLEADA: " + snap.oleada()
                + " | JUGADORES: " + snap.naves().size() + "/3 | TU: " + cliente.callsign(),
                16, 24, 14);

        int yHud = 46;
        for (SnapshotMundo.DtoNave n : snap.naves()) {
            canvas.setColor(colorDeJugador(n.id()));
            String estado = (n.vidas() > 0)
                    ? String.format("J%d %s | %d pts | Vidas: %d | Mun: %d",
                            n.id(), n.callsign(), n.puntos(), n.vidas(), n.municion())
                    : String.format("J%d %s | %d pts | ELIMINADO", n.id(), n.callsign(), n.puntos());
            canvas.drawText(estado, 16, yHud, 13);
            yHud += 18;
        }
    }

    private static Color colorDeJugador(int id) {
        return switch (id) {
            case 1 -> new Color(0, 220, 255);
            case 2 -> Color.GREEN;
            default -> Color.YELLOW;
        };
    }

    private void cerrarCliente() {
        if (cliente != null) {
            try {
                cliente.close();
            } catch (IOException ignored) {
            }
        }
    }

    public static void main(String[] args) {
        String host = (args.length > 0) ? args[0] : "172.16.61.22";
        int puerto = (args.length > 1) ? Integer.parseInt(args[1]) : ServidorAsteroids.PUERTO_DEFECTO;
        String callsign = (args.length > 2) ? args[2] : "HOL-01";
        new AsteroidsClienteGame(host, puerto, callsign).run();
    }
}