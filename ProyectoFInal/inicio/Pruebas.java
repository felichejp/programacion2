package inicio;

import gamelab.graphics.GameImage;

public final class Pruebas {
    @FunctionalInterface
    private interface PasoConExcepcion {
        void run() throws Exception;
    }

    // Secciones: A Config, B Base, C Player, D Enemy, E Colisiones, F Consumibles, G Generacion, H Puntajes.
    // Cada prueba solo usa partes que ya se probaron en las anteriores.
    public static void main(String[] args) {
        System.out.println("=== TDD Proyecto ===");

        int verdes = 0;
        int total = 33;

        CargaSprites cargar = new CargaSprites();

        GameImage playerImg = cargar.cargarEsencial("/sprites/player2.png","player");
        GameImage enemyIS = cargar.cargarEsencial("/sprites/enemigo_pequeno.png","enemigo");
        GameImage enemyIM = cargar.cargarEsencial("/sprites/enemigo_mediano.png","enemigo");
        GameImage enemyIG = cargar.cargarEsencial("/sprites/enemigo_grande.png","enemigo");

        // ================= A. CONFIG =================

        if (ejecutarPaso("Prueba 1: Config sin archivo usa los valores por defecto",() -> {
            java.util.Map<String, String> vacio = Config.cargarArchivo(java.nio.file.Path.of("no_existe_config.txt"));

            if (!vacio.isEmpty()) {
                throw new AssertionError("Un archivo inexistente debe dar una configuracion vacia, claves: " + vacio.keySet());
            }
            if (Config.leerEntero(vacio, "ancho", 1520, 400, 3840) != 1520) {
                throw new AssertionError("Sin la clave debe devolver el valor por defecto (entero)");
            }
            if (Config.leerDecimal(vacio, "radio_player", 20, 1, 200) != 20) {
                throw new AssertionError("Sin la clave debe devolver el valor por defecto (decimal)");
            }

            if (Config.WIDTH <= 0 || Config.HEIGHT <= 0) {
                throw new AssertionError("El mapa debe tener tamano positivo: " + Config.WIDTH + "x" + Config.HEIGHT);
            }
            if (Config.VIDAS_INICIALES < 1 || Config.VIDAS_INICIALES > Config.VIDAS_MAX) {
                throw new AssertionError("Las vidas iniciales deben estar entre 1 y VIDAS_MAX: "
                    + Config.VIDAS_INICIALES + " / " + Config.VIDAS_MAX);
            }
            if (Config.ESCUDOS_INICIALES < 0) {
                throw new AssertionError("Los escudos iniciales no pueden ser negativos: " + Config.ESCUDOS_INICIALES);
            }
            if (Config.TIEMPO_DE_APARICION <= 0 || Config.TIEMPO_ESCUDO < 0) {
                throw new AssertionError("Los tiempos no pueden ser negativos");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 2: Config lee los valores desde un archivo",() -> {
            java.nio.file.Path archivo = java.nio.file.Files.createTempFile("config_prueba", ".txt");
            try {
                java.nio.file.Files.writeString(archivo,
                    "# comentario\n" + "#tiempo_escudo=9\n" + "\n" + "linea sin igual\n"
                    + "ancho=800\n" + "alto = 600\n" + "vidas_max=7\n" + "radio_player=15.5\n");

                java.util.Map<String, String> conf = Config.cargarArchivo(archivo);

                if (Config.leerEntero(conf, "ancho", 1520, 400, 3840) != 800) {
                    throw new AssertionError("ancho debia ser 800, salida: " + Config.leerEntero(conf, "ancho", 1520, 400, 3840));
                }
                if (Config.leerEntero(conf, "alto", 800, 300, 2160) != 600) {
                    throw new AssertionError("alto debia ser 600 (aunque tenga espacios alrededor del =)");
                }
                if (Config.leerEntero(conf, "vidas_max", 5, 1, 99) != 7) {
                    throw new AssertionError("vidas_max debia ser 7");
                }
                if (Config.leerDecimal(conf, "radio_player", 20, 1, 200) != 15.5) {
                    throw new AssertionError("radio_player debia ser 15.5");
                }
                if (Config.leerEntero(conf, "tiempo_escudo", 3, 0, 30) != 3) {
                    throw new AssertionError("Una linea que empieza con # debe omitirse, tiempo_escudo debia quedar en 3");
                }
                if (conf.size() != 4) {
                    throw new AssertionError("Solo debian leerse 4 claves (se omiten #, vacias y sin '='), salida: " + conf.keySet());
                }
            } finally {
                java.nio.file.Files.deleteIfExists(archivo);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 3: Config con valores invalidos usa el valor por defecto",() -> {
            java.nio.file.Path archivo = java.nio.file.Files.createTempFile("config_prueba", ".txt");
            java.nio.file.Path danado = java.nio.file.Files.createTempFile("config_danada", ".txt");
            try {
                java.nio.file.Files.writeString(archivo,
                    "ancho=abc\n" + "alto=-5\n" + "vidas_max=9999\n" + "radio_player=NaN\n"
                    + "velocidad_player=\n" + "tiempo_escudo=  12  \n");

                java.util.Map<String, String> conf = Config.cargarArchivo(archivo);

                if (Config.leerEntero(conf, "ancho", 1520, 400, 3840) != 1520) {
                    throw new AssertionError("Texto en vez de numero debe dar el valor por defecto");
                }
                if (Config.leerEntero(conf, "alto", 800, 300, 2160) != 800) {
                    throw new AssertionError("Un valor negativo/fuera de rango debe dar el valor por defecto");
                }
                if (Config.leerEntero(conf, "vidas_max", 5, 1, 99) != 5) {
                    throw new AssertionError("Un valor mayor al maximo debe dar el valor por defecto");
                }
                if (Config.leerDecimal(conf, "radio_player", 20, 1, 200) != 20) {
                    throw new AssertionError("NaN debe dar el valor por defecto");
                }
                if (Config.leerDecimal(conf, "velocidad_player", 10, 1, 50) != 10) {
                    throw new AssertionError("Un valor vacio debe dar el valor por defecto");
                }
                if (Config.leerEntero(conf, "tiempo_escudo", 3, 0, 30) != 12) {
                    throw new AssertionError("Los espacios alrededor del valor deben ignorarse");
                }

                // Bytes que no son UTF-8 valido: no debe lanzar excepcion
                java.nio.file.Files.write(danado, new byte[] {(byte) 0xC3, (byte) 0x28, '\n'});
                if (!Config.cargarArchivo(danado).isEmpty()) {
                    throw new AssertionError("Un archivo danado debe dar configuracion vacia");
                }
            } finally {
                java.nio.file.Files.deleteIfExists(archivo);
                java.nio.file.Files.deleteIfExists(danado);
            }
        })) {
            verdes++;
        }

        // ================= B. BASE =================

        if (ejecutarPaso("Prueba 4: Carga de sprite sin que colapse el juego",() -> {
            CargaSprites cargar2 = new CargaSprites();

            boolean lanzoExcepcionEsperada = false;
            try {
                cargar2.cargarEsencial("/sprits/enemy.png", "Imagen Enemigo");
            } catch (RecursoEsencialException e) {
                lanzoExcepcionEsperada = true;
            }

            if (!lanzoExcepcionEsperada) {
                throw new AssertionError("Debió lanzar RecursoEsencialException al faltar un recurso esencial");
            }

            GameImage fondo = cargar.cargarDecorativo("/sprites/fondo_falso.png");
            if (fondo != null) {
                throw new AssertionError("Se esperaba null cuando falta un sprite decorativo");
            }
            if (cargar.ultimoFalloDecorativo() == null) {
                throw new AssertionError("Debió registrarse el mensaje de error en ultimoFalloDecorativo");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 5: Instanciar Player y Enemy dentro de mundo",() -> {
            Player p = new Player(99900, -500, playerImg);
            Enemy e = new Enemy(10000, 20000, enemyIS, Tamanos.PEQUENO);

            validarDentroDeLimites(p.getX(), p.getY(), p.getRadio(), "Player");
            validarDentroDeLimites(e.getX(), e.getY(), e.getRadio(), "Enemy");
        })) {
            verdes++;
        }

        // ================= C. PLAYER =================

        if (ejecutarPaso("Prueba 6: Player no sale por Derecha de la pantalla",() -> {
            Player p = new Player(400, 400, playerImg);

            for (int i = 0; i < 1000; i++) {
                p.movX(Config.DIRECCION_POSITIVA);
            }
            if (p.getX() > Config.WIDTH - p.getRadio()) {
                throw new AssertionError("Valor inesperado en X, valor esperado x=1510, valor obtenido x=" + p.getX());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 7: Player no sale por izquierda de la pantalla",() -> {
            Player p = new Player(400, 400, playerImg);
            for (int i = 0; i < 1000; i++) {
                p.movX(Config.DIRECCION_NEGATIVA);
            }

            if (p.getX() < p.getRadio()) {
                throw new AssertionError("Valor inesperado en X, valor esperado x=10, valor obtenido x=" + p.getX());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 8: Player no sale por arriba de la pantalla", () -> {
            Player p = new Player(400, 400, playerImg);
            for (int i = 0; i < 1000; i++) {
                p.movY(Config.DIRECCION_NEGATIVA);
            }
            if (p.getY() < p.getRadio()) {
                throw new AssertionError("Valor inesperado en Y, valor esperado y=10, valor obtenido y=" + p.getY());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 9: Player no sale por abajo de la pantalla",() -> {
            Player p = new Player(400, 400, playerImg);

            for (int i = 0; i < 1000; i++) {
                p.movY(Config.DIRECCION_POSITIVA);
            }

            if (p.getY() > Config.HEIGHT - p.getRadio()) {
                throw new AssertionError("Valor inesperado en Y, valor esperado y=790, valor obtenido y=" + p.getY());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 10: Player se teletransporta a cualquier parte del mapa",() -> {
            Player p = new Player(400, 400, playerImg);
            for (int i = 0; i < 10000; i++) {
                p.teletransportacion(true);
                if (!p.dentroPantalla()) {
                    throw new AssertionError("Player esta fuera del mapa ( " + p.getX() + " , " + p.getY() + " )");
                }
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 11: vidas no sobrepasan el maximo y no pueden ser negativas (ganar)", () -> {
            Player p = new Player(500, 500, playerImg);

            p.ganarVidas(-1);
            if (p.getVidas() != Config.VIDAS_INICIALES) {
                throw new AssertionError("No debe cambiar las vidas se esperaba: " + Config.VIDAS_INICIALES + " salida: " + p.getVidas());
            }

            p.ganarVidas(1);
            if (p.getVidas() != (Config.VIDAS_INICIALES + 1)) {
                throw new AssertionError("debe aumentar en 1 las vidas se esperaba: " + (Config.VIDAS_INICIALES + 1) + " salida: " + p.getVidas());
            }

            for (int i = 0; i < 100; i++) {
                p.ganarVidas(1);
                if (p.getVidas() > Config.VIDAS_MAX) {
                    throw new AssertionError("No debe haber mas vidas que el maximo, esperado: " + Config.VIDAS_MAX + " salida: " + p.getVidas());
                }
            }

            p.ganarVidas(90);

            if (p.getVidas() > Config.VIDAS_MAX) {
                throw new AssertionError("No debe haber mas vidas que el maximo, esperado: " + Config.VIDAS_MAX + " salida: " + p.getVidas());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 12: perdida de vidas no puede ser menor a 0", () -> {
            Player p = new Player(500, 500, playerImg);

            p.perderVidas(-1);

            if (p.getVidas() != Config.VIDAS_INICIALES) {
                throw new AssertionError("No debe cambiar las vidas se esperaba: " + Config.VIDAS_INICIALES + " salida: " + p.getVidas());
            }

            p.perderVidas(1);
            if (p.getVidas() != (Config.VIDAS_INICIALES - 1)) {
                throw new AssertionError("debe disminuir en 1 las vidas se esperaba: " + (Config.VIDAS_INICIALES - 1) + " salida: " + p.getVidas());
            }

            for (int i = 0; i < 100; i++) {
                p.perderVidas(1);
                if (p.getVidas() < 0) {
                    throw new AssertionError("No deben existir vidas negativas se esperaba: 0 , salida: " + p.getVidas());
                }
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 13: impacto a player (pierde vida y reaparece en lugar aleatorio)",() -> {
            Player p = new Player(200, 200, playerImg);
            p.setTiempoEscudo(0);

            if (!p.recibirImpacto()) {
                throw new AssertionError("recibirImpacto() debia devolver true al no tener escudo");
            }
            if (p.getVidas() != Config.VIDAS_INICIALES - 1) {
                throw new AssertionError("Al recibir impacto debe perder una vida, se esperaba: "
                    + (Config.VIDAS_INICIALES - 1) + " salida: " + p.getVidas());
            }
            if (!p.dentroPantalla()) {
                throw new AssertionError("Tras el impacto el player debe quedar dentro del mapa, salida: ( "
                    + p.getX() + " , " + p.getY() + " )");
            }
            if (!p.tieneEscudo()) {
                throw new AssertionError("Tras el impacto el player debe recibir escudo temporal");
            }

            // La posicion tras el impacto debe variar entre intentos
            java.util.Set<String> posiciones = new java.util.HashSet<>();
            for (int i = 0; i < 200; i++) {
                Player q = new Player(200, 200, playerImg);
                q.setTiempoEscudo(0);
                q.recibirImpacto();

                if (!q.dentroPantalla()) {
                    throw new AssertionError("Posicion fuera del mapa tras impacto: ( "
                        + q.getX() + " , " + q.getY() + " )");
                }
                posiciones.add(q.getX() + "," + q.getY());
            }
            if (posiciones.size() < 2) {
                throw new AssertionError("La posicion tras el impacto no es aleatoria, siempre cae en: " + posiciones);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 14: escudo durante un impacto",() -> {
            Player p = new Player(200, 200, playerImg);

            for (int i = 0; i < 2 * 60; i++) {
                p.update();
            }
            if (p.recibirImpacto()) {
                throw new AssertionError("No deberia tener un impacto");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 15: Player activa un escudo (gasta uno, protege un tiempo)",() -> {
            Player p = new Player(400, 400, playerImg);
            int inicial = p.getEscudos();
            if (inicial < 1) {
                throw new AssertionError("Esta prueba necesita al menos 1 escudo inicial (escudos_iniciales), salida: " + inicial);
            }

            // El player nace con escudo temporal: se apaga para probar
            p.setTiempoEscudo(0);

            if (!p.activarEscudo(true) || !p.tieneEscudo()) {
                throw new AssertionError("Debia activarse el escudo");
            }
            if (p.getEscudos() != inicial - 1) {
                throw new AssertionError("Activar debe gastar 1 escudo, esperado: " + (inicial - 1) + " salida: " + p.getEscudos());
            }
            if (p.recibirImpacto() || p.getVidas() != Config.VIDAS_INICIALES) {
                throw new AssertionError("Con el escudo activo el impacto no debe quitar vida");
            }

            if (p.activarEscudo(true) || p.getEscudos() != inicial - 1) {
                throw new AssertionError("Con escudo activo no debe gastar otro, escudos: " + p.getEscudos());
            }

            for (int i = 0; i < (int) Config.TIEMPO_ESCUDO; i++) {
                p.update();
            }
            if (p.tieneEscudo()) {
                throw new AssertionError("El escudo debio apagarse al terminar Config.TIEMPO_ESCUDO");
            }

            for (int i = 0; i < inicial - 1; i++) {
                if (!p.activarEscudo(true)) {
                    throw new AssertionError("Debia poder usar el escudo guardado numero " + (i + 2));
                }
                p.setTiempoEscudo(0);
            }
            if (p.getEscudos() != 0) {
                throw new AssertionError("Debian quedar 0 escudos, salida: " + p.getEscudos());
            }
            if (p.activarEscudo(true) || p.tieneEscudo() || p.getEscudos() != 0) {
                throw new AssertionError("Sin escudos no debe activarse ni bajar de 0");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 16: game over cuando el player llega a 0 vidas",() -> {
            Player p = new Player(400, 400, playerImg);

            if (p.estaMuerto()) {
                throw new AssertionError("Un player con vidas iniciales no debe estar en game over");
            }

            p.perderVidas(Config.VIDAS_INICIALES - 1);
            if (p.estaMuerto()) {
                throw new AssertionError("Con 1 vida restante aun no es game over, vidas: " + p.getVidas());
            }

            p.perderVidas(1);
            if (p.getVidas() != 0 || !p.estaMuerto()) {
                throw new AssertionError("Con 0 vidas debe ser game over, vidas: " + p.getVidas());
            }

            Player q = new Player(400, 400, playerImg);
            q.setVidas(1);
            q.setTiempoEscudo(0);
            q.recibirImpacto();
            if (q.getVidas() != 0 || !q.estaMuerto()) {
                throw new AssertionError("El ultimo impacto debe dejar 0 vidas y game over, vidas: " + q.getVidas());
            }

            q.setTiempoEscudo(0);
            q.recibirImpacto();
            if (q.getVidas() != 0) {
                throw new AssertionError("Las vidas no pueden ser negativas, vidas: " + q.getVidas());
            }
        })) {
            verdes++;
        }

        // ================= D. ENEMY =================

        if (ejecutarPaso("Prueba 17: asignacion de tiempo de aviso de aparicion de Enemy", () -> {
            Enemy e = new Enemy(400, 400, enemyIG, Tamanos.PEQUENO);
            int segundos = 3;
            int framesTotales = (int) (segundos * Config.SEGUNDO);

            e.setTiempoAparicion(segundos);

            if (e.estaActivo()) {
                throw new AssertionError("El enemigo no debe iniciar activo antes de cumplir su tiempo");
            }

            for (int i = 0; i < framesTotales - 1; i++) {
                e.update();
            }

            if (e.estaActivo() || e.getTime() <= 0) {
                throw new AssertionError("El enemigo se activó antes de tiempo. Tiempo restante: " + e.getTime());
            }

            e.update();

            if (e.getTime() != 0) {
                throw new AssertionError("Se esperaba tiempo 0, salida: " + e.getTime());
            }
            if (!e.estaActivo()) {
                throw new AssertionError("El enemigo debió activarse al llegar el tiempo a 0");
            }

            e.update();
            if (e.getTime() != 0) {
                throw new AssertionError("El tiempo no debe volverse negativo, salida: " + e.getTime());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 18: enemigos moviles y estaticos", () -> {
            Enemy movil = new Enemy(300, 300, enemyIG, Tamanos.PEQUENO);
            Enemy estatico = new Enemy(500, 500, enemyIG, Tamanos.PEQUENO);

            movil.setSeMueve(true);
            estatico.setSeMueve(false);

            movil.setTiempoAparicion(1);
            estatico.setTiempoAparicion(1);

            int framesAviso = (int) Config.SEGUNDO;

            for (int i = 0; i < framesAviso - 1; i++) {
                movil.update();
                estatico.update();
            }

            if (movil.getX() != 300 || movil.getY() != 300) {
                throw new AssertionError("El enemigo móvil no debe moverse durante el aviso");
            }

            for (int i = 0; i < framesAviso * 3; i++) {
                movil.update();
                estatico.update();
            }

            if (movil.getX() == 300 && movil.getY() == 300) {
                throw new AssertionError("El enemigo móvil debió desplazarse tras activarse");
            }
            if (!movil.dentroPantalla()) {
                throw new AssertionError("El enemigo móvil se salió de la pantalla");
            }

            if (estatico.getX() != 500 || estatico.getY() != 500) {
                throw new AssertionError("El enemigo estático no debió moverse. Posición: ("
                    + estatico.getX() + ", " + estatico.getY() + ")");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 19: setSeMueve(true) asigna velocidad y direccion aleatorias", () -> {
            int framesAviso = (int) Config.SEGUNDO;
            java.util.Set<Integer> velocidadesX = new java.util.HashSet<>();
            java.util.Set<Integer> velocidadesY = new java.util.HashSet<>();
            boolean vioXPositivo = false, vioXNegativo = false;
            boolean vioYPositivo = false, vioYNegativo = false;

            for (int n = 0; n < 500; n++) {
                // En el centro el primer paso nunca rebota, asi se puede medir la velocidad
                Enemy e = new Enemy(Config.WIDTH / 2.0, Config.HEIGHT / 2.0, enemyIG, Tamanos.PEQUENO);
                e.setSeMueve(true);

                if (!e.estaSeMueve()) {
                    throw new AssertionError("setSeMueve(true) debe marcar al enemigo como movil");
                }

                double vx = e.getVelocidadX();
                double vy = e.getVelocidadY();

                if (vx < 1 || vx > 5 || vx != Math.floor(vx)) {
                    throw new AssertionError("Velocidad X fuera de rango [1,5]: " + vx);
                }
                if (vy < 1 || vy > 5 || vy != Math.floor(vy)) {
                    throw new AssertionError("Velocidad Y fuera de rango [1,5]: " + vy);
                }
                velocidadesX.add((int) vx);
                velocidadesY.add((int) vy);

                e.setTiempoAparicion(1);
                for (int i = 0; i < framesAviso - 1; i++) {
                    e.update();
                }
                double x0 = e.getX();
                double y0 = e.getY();
                e.update();
                double dx = e.getX() - x0;
                double dy = e.getY() - y0;

                if (Math.abs(dx) != vx || Math.abs(dy) != vy) {
                    throw new AssertionError("El primer paso debe medir la velocidad asignada. Esperado ("
                            + vx + ", " + vy + "), obtenido (" + dx + ", " + dy + ")");
                }
                if (dx > 0) vioXPositivo = true; else vioXNegativo = true;
                if (dy > 0) vioYPositivo = true; else vioYNegativo = true;
            }

            // Con 500 intentos es practicamente imposible no ver todos los valores
            if (velocidadesX.size() < 5 || velocidadesY.size() < 5) {
                throw new AssertionError("Las velocidades no parecen aleatorias. X: "
                        + velocidadesX + ", Y: " + velocidadesY);
            }
            if (!(vioXPositivo && vioXNegativo && vioYPositivo && vioYNegativo)) {
                throw new AssertionError("Las direcciones iniciales no parecen aleatorias");
            }

            Enemy f = new Enemy(400, 400, enemyIG, Tamanos.PEQUENO);
            f.setSeMueve(true);
            f.setSeMueve(false);
            if (f.estaSeMueve() || f.getVelocidadX() != 0 || f.getVelocidadY() != 0) {
                throw new AssertionError("setSeMueve(false) debe dejar velocidades en 0");
            }
        })) {
            verdes++;
        }

        // ================= E. COLISIONES =================

        if (ejecutarPaso("Prueba 20: sin contacto no se destruye nada", () -> {
            Player p = new Player(400, 400, playerImg);
            p.setTiempoEscudo(0);
            Enemy a = new Enemy(1000, 100, enemyIS, Tamanos.PEQUENO);
            Enemy b = new Enemy(1200, 600, enemyIS, Tamanos.PEQUENO);
            activar(a); activar(b);

            java.util.List<Enemy> lista = new java.util.ArrayList<>(java.util.List.of(a, b));
            int destruidos = Colisiones.resolver(p, lista);

            if (destruidos != 0 || lista.size() != 2 || p.getVidas() != Config.VIDAS_INICIALES) {
                throw new AssertionError("No debio haber choques. Destruidos: " + destruidos);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 21: Enemy contra Enemy destruye a ambos", () -> {
            Enemy a = new Enemy(800, 300, enemyIS, Tamanos.MEDIANO);
            Enemy b = new Enemy(815, 300, enemyIS, Tamanos.MEDIANO);
            Enemy lejos = new Enemy(100, 700, enemyIS, Tamanos.MEDIANO);
            activar(a); activar(b); activar(lejos);

            java.util.List<Enemy> lista = new java.util.ArrayList<>(java.util.List.of(a, b, lejos));
            int destruidos = Colisiones.resolver(null, lista);

            if (destruidos != 2 || !a.estaDestruido() || !b.estaDestruido()) {
                throw new AssertionError("Ambos enemigos debian destruirse. Destruidos: " + destruidos);
            }
            if (lejos.estaDestruido() || lista.size() != 1 || lista.get(0) != lejos) {
                throw new AssertionError("Solo debia quedar el enemigo que no choco. Quedan: " + lista.size());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 22: Enemy contra Player destruye al Enemy y el Player pierde vida", () -> {
            Player p = new Player(400, 400, playerImg);
            p.setTiempoEscudo(0);
            Enemy e = new Enemy(410, 400, enemyIS, Tamanos.PEQUENO);
            activar(e);

            java.util.List<Enemy> lista = new java.util.ArrayList<>(java.util.List.of(e));
            Colisiones.resolver(p, lista);

            if (!e.estaDestruido() || !lista.isEmpty()) {
                throw new AssertionError("El enemigo debio destruirse al chocar con el player");
            }
            if (p.getVidas() != Config.VIDAS_INICIALES - 1) {
                throw new AssertionError("El player debio perder 1 vida, vidas: " + p.getVidas());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 23: con escudo el Enemy se destruye pero el Player no pierde vida", () -> {
            Player p = new Player(400, 400, playerImg);
            Enemy e = new Enemy(410, 400, enemyIS, Tamanos.PEQUENO);
            activar(e);

            java.util.List<Enemy> lista = new java.util.ArrayList<>(java.util.List.of(e));
            Colisiones.resolver(p, lista);

            if (!e.estaDestruido()) {
                throw new AssertionError("El enemigo debio destruirse aunque el player tenga escudo");
            }
            if (p.getVidas() != Config.VIDAS_INICIALES) {
                throw new AssertionError("Con escudo no debe perder vida, vidas: " + p.getVidas());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 24: Enemy en aviso (inactivo) no choca", () -> {
            Player p = new Player(400, 400, playerImg);
            p.setTiempoEscudo(0);
            Enemy enAviso = new Enemy(410, 400, enemyIS, Tamanos.PEQUENO);
            Enemy otro = new Enemy(415, 400, enemyIS, Tamanos.PEQUENO);
            activar(otro);

            java.util.List<Enemy> lista = new java.util.ArrayList<>(java.util.List.of(enAviso, otro));
            Colisiones.resolver(p, lista);

            if (enAviso.estaDestruido()) {
                throw new AssertionError("Un enemigo en aviso no debe destruirse");
            }
        })) {
            verdes++;
        }

        // ================= F. CONSUMIBLES =================

        if (ejecutarPaso("Prueba 25: ganar escudos no sobrepasa el maximo ni acepta negativos", () -> {
            Player p = new Player(400, 400, playerImg);
            int inicial = p.getEscudos();

            p.ganarEscudos(-1);
            if (p.getEscudos() != inicial) {
                throw new AssertionError("Un valor negativo no debe cambiar los escudos, salida: " + p.getEscudos());
            }
            if (inicial < Config.ESCUDOS_MAX) {
                p.ganarEscudos(1);
                if (p.getEscudos() != inicial + 1) {
                    throw new AssertionError("Debia ganar 1 escudo, esperado: " + (inicial + 1) + " salida: " + p.getEscudos());
                }
            }
            p.ganarEscudos(500);
            if (p.getEscudos() != Config.ESCUDOS_MAX) {
                throw new AssertionError("No debe pasar de ESCUDOS_MAX=" + Config.ESCUDOS_MAX + ", salida: " + p.getEscudos());
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 26: consumibles aparecen dentro del mapa y de ambos tipos", () -> {
            java.util.Random random = new java.util.Random();
            java.util.Set<TipoConsumible> tipos = java.util.EnumSet.noneOf(TipoConsumible.class);
            for (int i = 0; i < 1000; i++) {
                Consumible c = Consumible.aleatorio(random);
                if (!c.dentroPantalla()) {
                    throw new AssertionError("Consumible fuera del mapa ( " + c.getX() + " , " + c.getY() + " )");
                }
                tipos.add(c.getTipo());
            }
            if (tipos.size() != TipoConsumible.values().length) {
                throw new AssertionError("Debian aparecer todos los tipos, salida: " + tipos);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 27: el player recoge consumibles de vida y escudo", () -> {
            Player p = new Player(400, 400, playerImg);
            p.setVidas(1);
            int escudos = p.getEscudos();

            Consumible vida = new Consumible(405, 400, TipoConsumible.VIDA);
            Consumible escudo = new Consumible(395, 400, TipoConsumible.ESCUDO);
            Consumible lejos = new Consumible(1200, 700, TipoConsumible.VIDA);

            java.util.List<Consumible> lista = new java.util.ArrayList<>(java.util.List.of(vida, escudo, lejos));
            int recogidos = Colisiones.resolverConsumibles(p, lista);

            if (recogidos != 2 || lista.size() != 1 || lista.get(0) != lejos) {
                throw new AssertionError("Debian recogerse 2 y quedar el lejano. Recogidos: " + recogidos + " quedan: " + lista.size());
            }
            if (p.getVidas() != 2) {
                throw new AssertionError("El consumible de vida debia dar +1 vida, salida: " + p.getVidas());
            }
            if (p.getEscudos() != Math.min(escudos + 1, Config.ESCUDOS_MAX)) {
                throw new AssertionError("El consumible de escudo debia dar +1 escudo, salida: " + p.getEscudos());
            }
            if (vida.aplicar(p) || p.getVidas() != 2) {
                throw new AssertionError("Un consumible solo debe aplicarse una vez");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 28: un consumible sin recoger caduca y desaparece", () -> {
            Player p = new Player(100, 100, playerImg);
            Consumible c = new Consumible(800, 400, TipoConsumible.VIDA);
            java.util.List<Consumible> lista = new java.util.ArrayList<>(java.util.List.of(c));

            for (int i = 0; i < (int) Config.DURACION_CONSUMIBLE - 1; i++) {
                c.update();
            }
            Colisiones.resolverConsumibles(p, lista);
            if (c.estaCaducado() || lista.isEmpty()) {
                throw new AssertionError("No debia caducar antes de tiempo, restante: " + c.getTiempoRestante());
            }

            c.update();
            Colisiones.resolverConsumibles(p, lista);
            if (!c.estaCaducado() || !lista.isEmpty()) {
                throw new AssertionError("Debia caducar y quitarse de la lista");
            }
            int vidas = p.getVidas();
            if (c.aplicar(p) || p.getVidas() != vidas) {
                throw new AssertionError("Un consumible caducado no debe aplicarse");
            }
        })) {
            verdes++;
        }

        // ================= G. GENERACION =================

        if (ejecutarPaso("Prueba 29: el generador solo crea objetos cuando se cumple el intervalo", () -> {
            int intervalo = 10;
            Generador<String> g = new Generador<>(intervalo, intervalo, 1, 1, r -> "x", new java.util.Random());

            for (int ciclo = 0; ciclo < 3; ciclo++) {
                for (int i = 0; i < intervalo - 1; i++) {
                    if (!g.update().isEmpty()) {
                        throw new AssertionError("No debia generar antes de tiempo (ciclo " + ciclo + ", frame " + i + ")");
                    }
                }
                if (g.update().size() != 1) {
                    throw new AssertionError("Debia generar 1 al cumplirse el intervalo (ciclo " + ciclo + ")");
                }
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 30: el generador crea una cantidad aleatoria entre min y max", () -> {
            Generador<String> g = new Generador<>(1, 1, 2, 5, r -> "x", new java.util.Random());
            java.util.Set<Integer> cantidades = new java.util.HashSet<>();
            for (int i = 0; i < 500; i++) {
                int n = g.update().size();
                if (n < 2 || n > 5) {
                    throw new AssertionError("Cantidad fuera de [2,5]: " + n);
                }
                cantidades.add(n);
            }
            if (cantidades.size() != 4) {
                throw new AssertionError("La cantidad no parece aleatoria, salida: " + cantidades);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 31: enemigos aleatorios dentro del mapa y de todos los tamanos", () -> {
            java.util.Map<Tamanos, GameImage> sprites = new java.util.EnumMap<>(Tamanos.class);
            sprites.put(Tamanos.PEQUENO, enemyIS);
            sprites.put(Tamanos.MEDIANO, enemyIM);
            sprites.put(Tamanos.GRANDE, enemyIG);

            java.util.Random random = new java.util.Random();
            java.util.Set<Tamanos> tamanos = java.util.EnumSet.noneOf(Tamanos.class);
            int moviles = 0;
            for (int i = 0; i < 1000; i++) {
                Enemy e = Enemy.aleatorio(random, sprites);
                if (!e.dentroPantalla()) {
                    throw new AssertionError("Enemy fuera del mapa ( " + e.getX() + " , " + e.getY() + " )");
                }
                if (e.estaActivo()) {
                    throw new AssertionError("Un enemy nuevo debe empezar en aviso (inactivo)");
                }
                for (Tamanos t : Tamanos.values()) {
                    if (e.getRadio() == t.radio()) tamanos.add(t);
                }
                if (e.estaSeMueve()) moviles++;
            }
            if (tamanos.size() != Tamanos.values().length) {
                throw new AssertionError("Debian aparecer todos los tamanos, salida: " + tamanos);
            }
            if (Config.PROB_ENEMIGO_MOVIL > 0 && Config.PROB_ENEMIGO_MOVIL < 1 && (moviles == 0 || moviles == 1000)) {
                throw new AssertionError("Debia haber enemigos moviles y estaticos, moviles: " + moviles);
            }
        })) {
            verdes++;
        }

        // ================= H. PUNTAJES =================

        if (ejecutarPaso("Prueba 32: al morir se guarda el tiempo en el CSV", () -> {
            java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("puntajes_prueba");
            java.nio.file.Path archivo = dir.resolve("puntajes.csv");
            try {
                if (!Puntajes.guardar(archivo, 12.345) || !Puntajes.guardar(archivo, 7)) {
                    throw new AssertionError("guardar() debia devolver true");
                }
                java.util.List<String> lineas = java.nio.file.Files.readAllLines(archivo);
                if (lineas.size() != 3 || !lineas.get(0).equals(Puntajes.ENCABEZADO)) {
                    throw new AssertionError("Se esperaba encabezado + 2 partidas, salida: " + lineas);
                }
                if (!lineas.get(1).endsWith(",12.35") || !lineas.get(2).endsWith(",7.00")) {
                    throw new AssertionError("Los segundos deben guardarse con 2 decimales y punto, salida: " + lineas);
                }
                if (lineas.get(1).split(",").length != 2) {
                    throw new AssertionError("Cada linea debe tener 2 columnas (fecha,segundos): " + lineas.get(1));
                }
            } finally {
                java.nio.file.Files.deleteIfExists(archivo);
                java.nio.file.Files.deleteIfExists(dir);
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Prueba 33: el mejor tiempo se lee del CSV", () -> {
            java.nio.file.Path archivo = java.nio.file.Files.createTempFile("puntajes_prueba", ".csv");
            try {
                if (Puntajes.mejor(java.nio.file.Path.of("no_existe_puntajes.csv")) != 0) {
                    throw new AssertionError("Sin archivo el mejor tiempo debe ser 0");
                }
                java.nio.file.Files.writeString(archivo, Puntajes.ENCABEZADO + "\n"
                        + "2026-01-01 10:00:00,15.50\n" + "linea danada\n"
                        + "2026-01-02 10:00:00,40.25\n" + "2026-01-03 10:00:00,abc\n"
                        + "2026-01-04 10:00:00,3.00\n");
                if (Puntajes.mejor(archivo) != 40.25) {
                    throw new AssertionError("El mejor debia ser 40.25 (omitiendo lineas danadas), salida: " + Puntajes.mejor(archivo));
                }
            } finally {
                java.nio.file.Files.deleteIfExists(archivo);
            }
        })) {
            verdes++;
        }

        System.out.println("=== Resultado: " + verdes + "/" + total + " verdes ===");
    }

    /** Termina el aviso de aparicion del enemigo sin moverlo. */
    private static void activar(Enemy e) {
        e.setTiempoAparicion(1);
        for (int i = 0; i < (int) Config.SEGUNDO; i++) {
            e.update();
        }
    }

    private static boolean ejecutarPaso(String titulo, PasoConExcepcion prueba) {
        try {
            prueba.run();
            System.out.println("[VERDE] " + titulo);
            return true;
        } catch (Throwable e) {
            System.out.println("[ROJO]  " + titulo);
            System.out.println("        -> " + e.getMessage());
            return false;
        }
    }

    private static void validarDentroDeLimites(double x, double y, double radio, String entidad) {
        boolean fueraX = x < radio || x > Config.WIDTH - radio;
        boolean fueraY = y < radio || y > Config.HEIGHT - radio;
        if (fueraX || fueraY) {
            throw new AssertionError(entidad + " no debería instanciarse fuera de la pantalla");
        }
    }
}
