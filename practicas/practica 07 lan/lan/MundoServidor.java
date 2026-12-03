package lan;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Simulación autoritativa sin ventana (headless) para hasta 3 jugadores en red (drop-in / drop-out).
 * Todos los métodos públicos son synchronized para compartir estado de forma segura entre
 * los hilos de lectura de clientes y el hilo de simulación a 60 Hz.
 */
public final class MundoServidor {

    public static final double ANCHO = 800.0;
    public static final double ALTO = 600.0;
    public static final int MAX_JUGADORES = 3;

    private static final double RADIO_NAVE = 18.0;
    private static final double ACEL_ANGULAR = 0.25;
    private static final double VEL_ANGULAR_MAX = 4.5;
    private static final double AMORT_ANGULAR = 0.96;
    private static final double EMPUJE_AVANCE = 0.16;
    private static final double EMPUJE_REVERSA = 0.10;
    private static final double VEL_MAX_NAVE = 6.5;
    private static final int VIDAS_INICIALES = 3;
    private static final int DURACION_ESCUDO = 180;
    private static final int CADENCIA_AMETRALLADORA = 5;
    private static final double VEL_DISPARO = 9.0;
    private static final double RADIO_DISPARO_NORMAL = 4.0;
    private static final double RADIO_DISPARO_GRANDE = 8.0;
    private static final double RADIO_POWERUP = 16.0;
    private static final int INTERVALO_POWERUP_FRAMES = 240; // ~4 s a 60 Hz
    private static final int VIDA_POWERUP_FRAMES = 600;      // 10 s a 60 Hz

    public record JugadorConectado(int id, String callsign) {
    }

    private static final class NaveSrv {
        final int id;
        final String callsign;
        final double spawnX;
        final double spawnY;
        double x;
        double y;
        double vx;
        double vy;
        double angulo;
        double velAngular;
        int vidas = VIDAS_INICIALES;
        int framesEscudo = DURACION_ESCUDO;
        int municionEspecial;
        int enfriamientoDisparo;
        int puntos;
        EstadoTeclas teclas = EstadoTeclas.VACIO;
        boolean disparoUnicoPendiente;

        NaveSrv(int id, String callsign, double spawnX, double spawnY) {
            this.id = id;
            this.callsign = callsign;
            this.spawnX = spawnX;
            this.spawnY = spawnY;
            this.x = spawnX;
            this.y = spawnY;
        }
    }

    private static final class AsteroideSrv {
        double x;
        double y;
        double vx;
        double vy;
        double anguloVisual;
        final TamanoAsteroide tamano;

        AsteroideSrv(double x, double y, double vx, double vy, TamanoAsteroide tamano) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.tamano = tamano;
        }
    }

    private static final class DisparoSrv {
        final int duenoId;
        double x;
        double y;
        final double vx;
        final double vy;
        final boolean grande;
        int framesRestantes = 55;

        DisparoSrv(int duenoId, double x, double y, double vx, double vy, boolean grande) {
            this.duenoId = duenoId;
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.grande = grande;
        }

        double radio() {
            return grande ? RADIO_DISPARO_GRANDE : RADIO_DISPARO_NORMAL;
        }
    }

    private static final class PowerUpSrv {
        final String tipo; // "E" estrella, "A" ametralladora
        final double x;
        final double y;
        int framesRestantes = VIDA_POWERUP_FRAMES;

        PowerUpSrv(String tipo, double x, double y) {
            this.tipo = tipo;
            this.x = x;
            this.y = y;
        }
    }

    private final Map<Integer, NaveSrv> jugadores = new TreeMap<>();
    private final List<AsteroideSrv> asteroides = new ArrayList<>();
    private final List<DisparoSrv> disparos = new ArrayList<>();
    private final List<PowerUpSrv> powerUps = new ArrayList<>();

    private int oleada = 1;
    private int contadorFramesPowerUp;
    private int contadorPowerUpsGenerados;

    public MundoServidor() {
        iniciarOleada(oleada);
    }

    public synchronized JugadorConectado conectarJugador(String callsignSolicitado) {
        int idLibre = -1;
        for (int candidato = 1; candidato <= MAX_JUGADORES; candidato++) {
            if (!jugadores.containsKey(candidato)) {
                idLibre = candidato;
                break;
            }
        }
        if (idLibre == -1) {
            return null;
        }
        String callsign = ProtocoloRed.normalizarCallsign(callsignSolicitado, idLibre);
        double spawnX = switch (idLibre) {
            case 1 -> 260.0;
            case 2 -> 400.0;
            default -> 540.0;
        };
        double spawnY = ALTO / 2.0;
        jugadores.put(idLibre, new NaveSrv(idLibre, callsign, spawnX, spawnY));
        return new JugadorConectado(idLibre, callsign);
    }

    public synchronized void desconectarJugador(int id) {
        jugadores.remove(id);
    }

    public synchronized int cantidadJugadores() {
        return jugadores.size();
    }

    public synchronized void actualizarTeclas(int id, EstadoTeclas teclas) {
        NaveSrv nave = jugadores.get(id);
        if (nave == null || teclas == null) {
            return;
        }
        nave.teclas = teclas;
        if (teclas.spacePressed()) {
            nave.disparoUnicoPendiente = true;
        }
    }

    /**
     * Método auxiliar útil para pruebas unitarias (permite colocar un asteroide en posición exacta).
     */
    public synchronized void agregarAsteroideParaPrueba(
            double x, double y, double vx, double vy, TamanoAsteroide tamano) {
        asteroides.add(new AsteroideSrv(x, y, vx, vy, tamano));
    }

    public synchronized void limpiarAsteroidesParaPrueba() {
        asteroides.clear();
    }

    public synchronized void tick() {
        if (jugadores.isEmpty()) {
            return;
        }

        for (NaveSrv n : jugadores.values()) {
            actualizarNave(n);
        }

        actualizarPowerUps();
        actualizarDisparos();
        actualizarAsteroides();
        resolverColisiones();

        if (asteroides.isEmpty()) {
            oleada++;
            iniciarOleada(oleada);
        }
    }

    public synchronized SnapshotMundo tomarSnapshot() {
        List<SnapshotMundo.DtoNave> dtoNaves = new ArrayList<>(jugadores.size());
        for (NaveSrv n : jugadores.values()) {
            dtoNaves.add(new SnapshotMundo.DtoNave(
                    n.id, n.callsign, n.x, n.y, n.angulo,
                    n.vidas, n.framesEscudo > 0, n.municionEspecial, n.puntos));
        }

        List<SnapshotMundo.DtoAsteroide> dtoAsteroides = new ArrayList<>(asteroides.size());
        for (AsteroideSrv a : asteroides) {
            dtoAsteroides.add(new SnapshotMundo.DtoAsteroide(a.x, a.y, a.anguloVisual, a.tamano));
        }

        List<SnapshotMundo.DtoDisparo> dtoDisparos = new ArrayList<>(disparos.size());
        for (DisparoSrv d : disparos) {
            dtoDisparos.add(new SnapshotMundo.DtoDisparo(d.x, d.y, d.grande));
        }

        List<SnapshotMundo.DtoPowerUp> dtoPowerUps = new ArrayList<>(powerUps.size());
        for (PowerUpSrv p : powerUps) {
            dtoPowerUps.add(new SnapshotMundo.DtoPowerUp(p.tipo, p.x, p.y));
        }

        return new SnapshotMundo(oleada, dtoNaves, dtoAsteroides, dtoDisparos, dtoPowerUps);
    }

    private void iniciarOleada(int numeroOleada) {
        int cantidad = 2 + Math.max(1, numeroOleada);
        for (int i = 0; i < cantidad; i++) {
            double x = (i % 2 == 0) ? 90.0 + i * 35.0 : 710.0 - i * 35.0;
            double y = 80.0 + (i * 115.0) % 440.0;
            double vx = (i % 2 == 0 ? 1.4 : -1.4);
            double vy = (i % 3 == 0 ? 1.2 : -1.1);
            asteroides.add(new AsteroideSrv(x, y, vx, vy, TamanoAsteroide.GRANDE));
        }
    }

    private void actualizarNave(NaveSrv n) {
        if (n.vidas <= 0) {
            n.disparoUnicoPendiente = false;
            return;
        }
        if (n.framesEscudo > 0) {
            n.framesEscudo--;
        }
        if (n.enfriamientoDisparo > 0) {
            n.enfriamientoDisparo--;
        }

        EstadoTeclas t = n.teclas;
        if (t.left()) {
            n.velAngular = Math.max(-VEL_ANGULAR_MAX, n.velAngular - ACEL_ANGULAR);
        } else if (t.right()) {
            n.velAngular = Math.min(VEL_ANGULAR_MAX, n.velAngular + ACEL_ANGULAR);
        } else {
            n.velAngular *= AMORT_ANGULAR;
            if (Math.abs(n.velAngular) < 0.02) {
                n.velAngular = 0.0;
            }
        }
        n.angulo = normalizarAngulo(n.angulo + n.velAngular);

        double[] dir = vectorDireccion(n.angulo);
        if (t.up()) {
            n.vx += dir[0] * EMPUJE_AVANCE;
            n.vy += dir[1] * EMPUJE_AVANCE;
        }
        if (t.down()) {
            n.vx -= dir[0] * EMPUJE_REVERSA;
            n.vy -= dir[1] * EMPUJE_REVERSA;
        }

        double rapidez = Math.hypot(n.vx, n.vy);
        if (rapidez > VEL_MAX_NAVE && rapidez > 1e-9) {
            double esc = VEL_MAX_NAVE / rapidez;
            n.vx *= esc;
            n.vy *= esc;
        }

        n.x = envolver(n.x + n.vx, ANCHO, RADIO_NAVE);
        n.y = envolver(n.y + n.vy, ALTO, RADIO_NAVE);

        boolean disparar = false;
        boolean grande = false;
        if (n.municionEspecial > 0) {
            if ((t.spaceDown() || n.disparoUnicoPendiente) && n.enfriamientoDisparo == 0) {
                disparar = true;
                grande = true;
                n.municionEspecial--;
                n.enfriamientoDisparo = CADENCIA_AMETRALLADORA;
            }
        } else if (n.disparoUnicoPendiente && n.enfriamientoDisparo == 0) {
            disparar = true;
            n.enfriamientoDisparo = 10;
        }
        n.disparoUnicoPendiente = false;

        if (disparar) {
            double puntaX = n.x + dir[0] * (RADIO_NAVE + 6.0);
            double puntaY = n.y + dir[1] * (RADIO_NAVE + 6.0);
            disparos.add(new DisparoSrv(
                    n.id, puntaX, puntaY, dir[0] * VEL_DISPARO, dir[1] * VEL_DISPARO, grande));
        }
    }

    private void actualizarPowerUps() {
        contadorFramesPowerUp++;
        if (contadorFramesPowerUp >= INTERVALO_POWERUP_FRAMES && powerUps.size() < 3) {
            contadorFramesPowerUp = 0;
            double x = 120.0 + ((contadorPowerUpsGenerados * 137) % 560);
            double y = 100.0 + ((contadorPowerUpsGenerados * 97) % 400);
            String tipo = (contadorPowerUpsGenerados % 2 == 0) ? "E" : "A";
            powerUps.add(new PowerUpSrv(tipo, x, y));
            contadorPowerUpsGenerados++;
        }

        Iterator<PowerUpSrv> it = powerUps.iterator();
        while (it.hasNext()) {
            PowerUpSrv p = it.next();
            p.framesRestantes--;
            if (p.framesRestantes <= 0) {
                it.remove();
                continue;
            }
            for (NaveSrv n : jugadores.values()) {
                if (n.vidas > 0 && solapan(n.x, n.y, RADIO_NAVE, p.x, p.y, RADIO_POWERUP)) {
                    if ("E".equals(p.tipo)) {
                        n.vidas++;
                    } else {
                        n.municionEspecial = 100;
                        n.enfriamientoDisparo = 0;
                    }
                    it.remove();
                    break;
                }
            }
        }
    }

    private void actualizarDisparos() {
        Iterator<DisparoSrv> it = disparos.iterator();
        while (it.hasNext()) {
            DisparoSrv d = it.next();
            d.x += d.vx;
            d.y += d.vy;
            d.framesRestantes--;
            if (d.framesRestantes <= 0 || d.x < -10 || d.x > ANCHO + 10 || d.y < -10 || d.y > ALTO + 10) {
                it.remove();
            }
        }
    }

    private void actualizarAsteroides() {
        for (AsteroideSrv a : asteroides) {
            a.x = envolver(a.x + a.vx, ANCHO, a.tamano.radio());
            a.y = envolver(a.y + a.vy, ALTO, a.tamano.radio());
            a.anguloVisual = normalizarAngulo(a.anguloVisual + 0.8);
        }

        for (int i = 0; i < asteroides.size(); i++) {
            for (int j = i + 1; j < asteroides.size(); j++) {
                rebotarAsteroides(asteroides.get(i), asteroides.get(j));
            }
        }
    }

    private void resolverColisiones() {
        for (NaveSrv n : jugadores.values()) {
            if (n.vidas <= 0 || n.framesEscudo > 0) {
                continue;
            }
            for (AsteroideSrv a : asteroides) {
                if (solapan(n.x, n.y, RADIO_NAVE, a.x, a.y, a.tamano.radio())) {
                    n.vidas--;
                    n.x = n.spawnX;
                    n.y = n.spawnY;
                    n.vx = 0.0;
                    n.vy = 0.0;
                    n.velAngular = 0.0;
                    n.angulo = 0.0;
                    n.framesEscudo = DURACION_ESCUDO;
                    break;
                }
            }
        }

        List<AsteroideSrv> fragmentos = new ArrayList<>();
        Iterator<DisparoSrv> itD = disparos.iterator();
        while (itD.hasNext()) {
            DisparoSrv d = itD.next();
            Iterator<AsteroideSrv> itA = asteroides.iterator();
            while (itA.hasNext()) {
                AsteroideSrv a = itA.next();
                if (solapan(d.x, d.y, d.radio(), a.x, a.y, a.tamano.radio())) {
                    itD.remove();
                    itA.remove();
                    NaveSrv dueno = jugadores.get(d.duenoId);
                    if (dueno != null) {
                        dueno.puntos += a.tamano.puntos();
                    }
                    dividirAsteroide(a, d, fragmentos);
                    break;
                }
            }
        }
        asteroides.addAll(fragmentos);
    }

    private void dividirAsteroide(AsteroideSrv padre, DisparoSrv disparo, List<AsteroideSrv> salida) {
        TamanoAsteroide hijo = padre.tamano.siguienteTamano();
        if (hijo == null) {
            return;
        }
        double angImpacto = normalizarAngulo(Math.toDegrees(Math.atan2(disparo.vx, -disparo.vy)));
        double rapidezHijo = Math.max(1.8, Math.hypot(padre.vx, padre.vy) * 1.2);
        double sep = hijo.radio() * 1.15;
        for (double desvio : padre.tamano.angulosFragmentacion()) {
            double angSalida = normalizarAngulo(angImpacto + desvio);
            double[] dir = vectorDireccion(angSalida);
            salida.add(new AsteroideSrv(
                    padre.x + dir[0] * sep,
                    padre.y + dir[1] * sep,
                    dir[0] * rapidezHijo,
                    dir[1] * rapidezHijo,
                    hijo));
        }
    }

    private static void rebotarAsteroides(AsteroideSrv a, AsteroideSrv b) {
        double dx = b.x - a.x;
        double dy = b.y - a.y;
        double d = Math.hypot(dx, dy);
        double sumaRadios = a.tamano.radio() + b.tamano.radio();
        if (d > sumaRadios) {
            return;
        }
        double nx = (d > 1e-6) ? (dx / d) : 1.0;
        double ny = (d > 1e-6) ? (dy / d) : 0.0;
        double mA = a.tamano.masa();
        double mB = b.tamano.masa();
        double mTot = mA + mB;

        double traslape = sumaRadios - d;
        if (traslape > 0.0) {
            a.x -= nx * traslape * (mB / mTot);
            a.y -= ny * traslape * (mB / mTot);
            b.x += nx * traslape * (mA / mTot);
            b.y += ny * traslape * (mA / mTot);
        }

        double vn = (a.vx - b.vx) * nx + (a.vy - b.vy) * ny;
        if (vn <= 0.0) {
            return;
        }
        double j = (2.0 * vn) / mTot;
        a.vx -= j * mB * nx;
        a.vy -= j * mB * ny;
        b.vx += j * mA * nx;
        b.vy += j * mA * ny;
    }

    private static boolean solapan(double x1, double y1, double r1, double x2, double y2, double r2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double suma = r1 + r2;
        return dx * dx + dy * dy <= suma * suma;
    }

    private static double normalizarAngulo(double grados) {
        return ((grados % 360.0) + 360.0) % 360.0;
    }

    private static double[] vectorDireccion(double anguloGrados) {
        double rad = Math.toRadians(anguloGrados);
        return new double[]{Math.sin(rad), -Math.cos(rad)};
    }

    private static double envolver(double pos, double limite, double radio) {
        if (pos < -radio) return limite + radio;
        if (pos > limite + radio) return -radio;
        return pos;
    }
}