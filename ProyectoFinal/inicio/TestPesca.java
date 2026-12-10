package inicio;

import gamelab.input.Input;
import gamelab.input.Key;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * 30 pruebas en Java puro (sin JUnit) del juego de pesca.
 * Cada prueba imprime [VERDE] o [ROJO]; si alguna falla termina con código 1.
 */
public final class TestPesca {

    @FunctionalInterface
    private interface Prueba {
        void run() throws Exception;
    }

    private static int total;
    private static int verdes;

    public static void main(String[] args) {
        System.out.println("=== Pruebas Pesca Tranquila (30 pruebas) ===");

        // --- 1. Ambiente (4 pruebas) ---
        probar("1. Ambiente: segundo 0 inicia en DIA",
                () -> igual(Ambiente.DIA, Ambiente.segunTiempo(0)));
        probar("2. Ambiente: cambia a NOCHE en un ciclo y vuelve a DIA en dos", () -> {
            igual(Ambiente.NOCHE, Ambiente.segunTiempo(Ambiente.SEGUNDOS_POR_CICLO));
            igual(Ambiente.DIA, Ambiente.segunTiempo(Ambiente.SEGUNDOS_POR_CICLO * 2));
        });
        probar("3. Ambiente: tiempo negativo devuelve DIA",
                () -> igual(Ambiente.DIA, Ambiente.segunTiempo(-5)));
        probar("4. Ambiente: siguiente() alterna DIA y NOCHE", () -> {
            igual(Ambiente.NOCHE, Ambiente.DIA.siguiente());
            igual(Ambiente.DIA, Ambiente.NOCHE.siguiente());
        });

        // --- 2. Enums TipoPez y TipoPeligro (4 pruebas) ---
        probar("5. TipoPez: calcularProfundidad respeta min, max y recorta extremos", () -> {
            TipoPez t = TipoPez.PEZ_PAYASO;
            cercano(t.profundidadMin(), t.calcularProfundidad(-1.0));
            cercano(t.profundidadMax(), t.calcularProfundidad(2.0));
        });
        probar("6. TipoPez: todos nadan bajo LINEA_AGUA con datos válidos", () -> {
            for (TipoPez t : TipoPez.values()) {
                cierto(t.profundidadMin() > EntidadMovil.LINEA_AGUA);
                cierto(t.radio() > 0 && t.rapidez() > 0 && t.rutaSprite().endsWith(".png"));
            }
        });
        probar("7. TipoPeligro: existen los 6 peligros con mensaje de derrota", () -> {
            igual(6, TipoPeligro.values().length);
            for (TipoPeligro t : TipoPeligro.values()) {
                cierto(!t.mensajeDerrota().isBlank());
            }
        });
        probar("8. TipoPeligro: nadan bajo LINEA_AGUA y Tiburón Ballena es el mayor", () -> {
            for (TipoPeligro t : TipoPeligro.values()) {
                cierto(t.profundidadMin() > EntidadMovil.LINEA_AGUA);
                cierto(TipoPeligro.TIBURON_BALLENA.radio() >= t.radio());
            }
        });

        // --- 3. Elementos marinos (5 pruebas) ---
        probar("9. Pez: dirección define el signo de velocidadX", () -> {
            Pez der = new Pez(TipoPez.PEZ_PAYASO, 100, 320, true, null);
            Pez izq = new Pez(TipoPez.PEZ_PAYASO, 100, 320, false, null);
            cierto(der.velocidadX() > 0 && izq.velocidadX() < 0);
        });
        probar("10. Pez: update() lo desplaza según su rapidez", () -> {
            Pez p = new Pez(TipoPez.HUACHINANGO, 100, 410, true, null);
            p.update();
            cercano(100 + TipoPez.HUACHINANGO.rapidez(), p.x());
        });
        probar("11. ElementoMarino: haSalido() solo al cruzar el borde de salida", () -> {
            Pez entrando = new Pez(TipoPez.TORTUGA, -40, 400, true, null);
            Pez saliendo = new Pez(TipoPez.TORTUGA, EntidadMovil.ANCHO + 100, 400, true, null);
            cierto(!entrando.haSalido() && saliendo.haSalido());
        });
        probar("12. ElementoMarino: enganchado deja de nadar y no se elimina", () -> {
            Pez p = new Pez(TipoPez.PEZ_PAYASO, EntidadMovil.ANCHO + 100, 320, true, null);
            p.engancharse();
            p.update();
            cercano(EntidadMovil.ANCHO + 100, p.x());
            cierto(p.estaEnganchado() && !p.haSalido());
        });
        probar("13. Peligro y Basura: exponen nombre, radio y mensaje", () -> {
            Peligro pel = new Peligro(TipoPeligro.ORCA, 50, 460, true, null);
            Basura bas = new Basura(Basura.Tipo.LATA, 50, 360, false, null);
            igual(TipoPeligro.ORCA.mensajeDerrota(), pel.mensajeDerrota());
            igual("Lata", bas.nombre());
            cercano(Basura.Tipo.LATA.radio(), bas.radio());
        });

        // --- 4. Barca y caña (9 pruebas) ---
        probar("14. Barca: inicia en LINEA_AGUA con anzuelo arriba y libre", () -> {
            Barca b = new Barca(300, null);
            cercano(EntidadMovil.LINEA_AGUA, b.y());
            cierto(b.anzueloArriba() && !b.tieneEnganchado() && !b.estaBloqueada());
        });
        probar("15. Barca: responde a flechas con Input actualizado cada frame", () -> {
            Barca b = new Barca(300, null);
            b.fijarInput(new Input(Set.of(Key.RIGHT, Key.DOWN), Set.of()));
            b.update();
            cercano(300 + Barca.VELOCIDAD_BARCA, b.x());
            cercano(Barca.ANZUELO_Y_MIN + Barca.VELOCIDAD_ANZUELO, b.anzueloY());
            b.fijarInput(new Input(Set.of(Key.LEFT, Key.UP), Set.of()));
            b.update();
            cercano(300, b.x());
            cercano(Barca.ANZUELO_Y_MIN, b.anzueloY());
        });
        probar("16. Barca: no se sale por los bordes izquierdo ni derecho", () -> {
            Barca b = new Barca(300, null);
            for (int i = 0; i < 500; i++) b.mover(true, false, false, false);
            cierto(b.x() >= Barca.ANCHO_SPRITE / 2.0 - 0.001);
            for (int i = 0; i < 500; i++) b.mover(false, true, false, false);
            cierto(b.anzueloX() <= EntidadMovil.ANCHO);
        });
        probar("17. Barca: el anzuelo respeta los límites superior e inferior", () -> {
            Barca b = new Barca(300, null);
            b.mover(false, false, false, true);
            cercano(Barca.ANZUELO_Y_MIN, b.anzueloY());
            for (int i = 0; i < 500; i++) b.mover(false, false, true, false);
            cercano(Barca.ANZUELO_Y_MAX, b.anzueloY());
        });
        probar("18. Barca: engancha un pez en contacto e ignora uno lejano", () -> {
            Barca b = new Barca(300, null);
            bajarHasta(b, 330);
            Pez lejos = new Pez(TipoPez.PEZ_PAYASO, 40, 520, true, null);
            Pez cerca = new Pez(TipoPez.PEZ_PAYASO, b.anzueloX(), b.anzueloY(), true, null);
            cierto(!b.intentarEngancharElemento(lejos));
            cierto(b.intentarEngancharElemento(cerca) && b.tieneEnganchado());
        });
        probar("19. Barca: solo puede llevar un elemento enganchado a la vez", () -> {
            Barca b = new Barca(300, null);
            bajarHasta(b, 330);
            Pez p1 = new Pez(TipoPez.PEZ_PAYASO, b.anzueloX(), b.anzueloY(), true, null);
            Pez p2 = new Pez(TipoPez.HUACHINANGO, b.anzueloX(), b.anzueloY(), true, null);
            cierto(b.intentarEngancharElemento(p1));
            cierto(!b.intentarEngancharElemento(p2));
        });
        probar("20. Barca: con pez enganchado no baja más y el pez sube con el anzuelo", () -> {
            Barca b = new Barca(300, null);
            bajarHasta(b, 330);
            Pez p = new Pez(TipoPez.PEZ_PAYASO, b.anzueloX(), b.anzueloY(), true, null);
            b.intentarEngancharElemento(p);
            double yAntes = b.anzueloY();
            b.mover(false, false, true, false);
            cercano(yAntes, b.anzueloY());
            b.mover(false, false, false, true);
            cercano(b.anzueloY(), p.y());
        });
        probar("21. Barca: recoge el pez únicamente al llegar a la superficie", () -> {
            Barca b = new Barca(300, null);
            bajarHasta(b, 330);
            Pez p = new Pez(TipoPez.PEZ_PAYASO, b.anzueloX(), b.anzueloY(), true, null);
            b.intentarEngancharElemento(p);
            cierto(b.recogerSiLlegoArriba() == null);
            subirTodo(b);
            cierto(b.recogerSiLlegoArriba() == p && !b.tieneEnganchado());
        });
        probar("22. Barca: sacar basura bloquea la caña 5 s (300 frames) y luego libera", () -> {
            Barca b = new Barca(300, null);
            bajarHasta(b, 330);
            Basura bas = new Basura(b.anzueloX(), b.anzueloY(), true, null);
            b.intentarEngancharElemento(bas);
            subirTodo(b);
            b.recogerSiLlegoArriba();
            cierto(b.estaBloqueada() && b.framesBloqueo() == 300);
            b.mover(false, false, true, false);
            cercano(Barca.ANZUELO_Y_MIN, b.anzueloY());
            for (int i = 0; i < 300; i++) b.update();
            cierto(!b.estaBloqueada());
        });

        // --- 5. Hilos y Sprites (4 pruebas) ---
        probar("23. BuzonMarino: deposita, vacía pendientes al extraer y rechaza null", () -> {
            BuzonMarino buzon = new BuzonMarino();
            buzon.depositar(new Basura(0, 320, true, null));
            igual(1, buzon.extraerPendientes().size());
            cierto(buzon.extraerPendientes().isEmpty());
            lanza(IllegalArgumentException.class, () -> buzon.depositar(null));
        });
        probar("24. BuzonMarino: 4 hilos x 250 depósitos no pierden elementos", () -> {
            BuzonMarino buzon = new BuzonMarino();
            List<Thread> hilos = new ArrayList<>();
            for (int h = 0; h < 4; h++) {
                Thread t = new Thread(() -> {
                    for (int i = 0; i < 250; i++) buzon.depositar(new Basura(0, 320, true, null));
                });
                hilos.add(t);
                t.start();
            }
            for (Thread t : hilos) t.join();
            igual(1000, buzon.totalDepositados());
            igual(1000, buzon.extraerPendientes().size());
        });
        probar("25. GeneradorMarino: genera en hilo en zonas válidas y detiene limpio", () -> {
            BuzonMarino buzon = new BuzonMarino();
            GeneradorMarino gen = new GeneradorMarino(buzon, new CargadorDeSprites(), 10L, new Random(7));
            Thread hilo = new Thread(gen);
            hilo.start();
            Thread.sleep(60L);
            gen.detener();
            hilo.join(500L);
            cierto(!hilo.isAlive() && buzon.totalDepositados() > 0);
            for (ElementoMarino e : buzon.extraerPendientes()) {
                cierto(e.y() > EntidadMovil.LINEA_AGUA && e.y() < EntidadMovil.ALTO);
            }
        });
        probar("26. CargadorDeSprites: carga los 19 PNG y registra rutas inválidas", () -> {
            CargadorDeSprites c = new CargadorDeSprites();
            c.cargarTodo();
            cierto(c.rutasFaltantes().isEmpty() && c.barca() != null && c.fondo(Ambiente.DIA) != null);
            cierto(c.basura(Basura.Tipo.BOTA) != null && c.basura(Basura.Tipo.LATA) != null);
            cierto(c.cargarDecorativo("/sprites/inexistente.png") == null);
            igual(1, c.rutasFaltantes().size());
        });

        // --- 6. Ranking (4 pruebas) ---
        probar("27. RegistroPesca: normaliza nombre a mayúsculas y recorta a 10 letras", () -> {
            igual("JUAN", new RegistroPesca("  juan ", 12, 1).nombre());
            igual(10, new RegistroPesca("abcdefghijklmn", 12, 1).nombre().length());
        });
        probar("28. RegistroPesca: rechaza nombre vacío o números negativos", () -> {
            lanza(IllegalArgumentException.class, () -> new RegistroPesca(" ", 10, 1));
            lanza(IllegalArgumentException.class, () -> new RegistroPesca("ANA", -1, 1));
            lanza(IllegalArgumentException.class, () -> new RegistroPesca("ANA", 10, -1));
        });
        probar("29. RankingPesca: ordena por peces vistos y desempata por tiempo", () -> {
            RankingPesca r = new RankingPesca();
            r.registrar(new RegistroPesca("ANA", 50, 1));
            r.registrar(new RegistroPesca("LUIS", 30, 2));
            r.registrar(new RegistroPesca("EVA", 90, 1));
            igual("LUIS", r.top(3).get(0).nombre());
            igual("EVA", r.top(3).get(1).nombre());
        });
        probar("30. RankingPesca: top limita cantidad y formatearTiempo da MM:SS", () -> {
            RankingPesca r = new RankingPesca();
            for (int i = 0; i < 6; i++) r.registrar(new RegistroPesca("P" + i, i, 1));
            igual(5, r.top(5).size());
            igual("01:15", RankingPesca.formatearTiempo(75.4));
        });

        System.out.println("----------------------------------------");
        System.out.println("Resumen: " + verdes + "/" + total + " pruebas en VERDE.");
        if (verdes != total) {
            System.exit(1);
        }
        System.out.println("PASS: todas las pruebas pasaron.");
    }

    private static void bajarHasta(Barca b, double y) {
        while (b.anzueloY() < y) b.mover(false, false, true, false);
    }

    private static void subirTodo(Barca b) {
        for (int i = 0; i < 500; i++) b.mover(false, false, false, true);
    }

    private static void probar(String titulo, Prueba prueba) {
        total++;
        try {
            prueba.run();
            verdes++;
            System.out.println("[VERDE] " + titulo);
        } catch (Throwable e) {
            System.out.println("[ROJO]  " + titulo);
            System.out.println("        -> " + e.getMessage());
        }
    }

    private static void cierto(boolean condicion) {
        if (!condicion) throw new AssertionError("la condición era falsa");
    }

    private static void igual(Object esperado, Object obtenido) {
        if (!esperado.equals(obtenido)) {
            throw new AssertionError("esperado=" + esperado + " obtenido=" + obtenido);
        }
    }

    private static void cercano(double esperado, double obtenido) {
        if (Math.abs(esperado - obtenido) > 1e-6) {
            throw new AssertionError("esperado=" + esperado + " obtenido=" + obtenido);
        }
    }

    private static void lanza(Class<? extends Throwable> tipo, Prueba codigo) {
        try {
            codigo.run();
        } catch (Throwable e) {
            if (tipo.isInstance(e)) return;
            throw new AssertionError("se esperaba " + tipo.getSimpleName() + " pero fue " + e);
        }
        throw new AssertionError("se esperaba " + tipo.getSimpleName() + " y no se lanzó nada");
    }
}
