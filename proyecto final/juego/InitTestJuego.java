package juego;

import gamelab.graphics.GameImage;
import gamelab.resources.Images;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Bateria de 38 pruebas automatizadas para "Atrapa la rosquilla"
 * con fondo, pelota enemiga que acelera segun el puntaje, Game Over y
 * persistencia.
 */
public final class InitTestJuego {

        @FunctionalInterface
        private interface Prueba {
                void ejecutar() throws Exception;
        }

        private static int aprobadas = 0;
        private static int fallidas = 0;

        public static void main(String[] args) {
                System.out.println("=== PRUEBAS AUTOMATIZADAS: ATRAPA LA ROSQUILLA ===");

                // --- Bloque 1: Direccion (Prueba 1) ---
                probar(1, "Direccion define desplazamientos correctos en ARRIBA, ABAJO, IZQUIERDA y DERECHA", () -> {
                        verificar(Direccion.ARRIBA.dx() == 0 && Direccion.ARRIBA.dy() == -1,
                                        "ARRIBA debe ser dx=0, dy=-1");
                        verificar(Direccion.ABAJO.dx() == 0 && Direccion.ABAJO.dy() == 1,
                                        "ABAJO debe ser dx=0, dy=1");
                        verificar(Direccion.IZQUIERDA.dx() == -1 && Direccion.IZQUIERDA.dy() == 0,
                                        "IZQUIERDA debe ser dx=-1, dy=0");
                        verificar(Direccion.DERECHA.dx() == 1 && Direccion.DERECHA.dy() == 0,
                                        "DERECHA debe ser dx=1, dy=0");
                });

                // --- Bloque 2: Jugador, Objetivo y Rebotes (Pruebas 2 a 14) ---
                probar(2, "EstadoJuego inicial ubica los 3 objetos dentro del area jugable sin pausa ni gameOver",
                                () -> {
                                        EstadoJuego e = new EstadoJuego();
                                        verificar(e.puntos() == 0 && !e.pausado() && !e.gameOver(),
                                                        "Debe iniciar en 0 puntos, sin pausa y sin gameOver");
                                        verificar(e.jugadorX() >= EstadoJuego.RADIO_JUGADOR
                                                        && e.jugadorX() <= EstadoJuego.ANCHO
                                                                        - EstadoJuego.RADIO_JUGADOR,
                                                        "Jugador X dentro de limites");
                                        verificar(e.jugadorY() >= EstadoJuego.MIN_Y + EstadoJuego.RADIO_JUGADOR
                                                        && e.jugadorY() <= EstadoJuego.ALTO - EstadoJuego.RADIO_JUGADOR,
                                                        "Jugador Y dentro de limites");
                                        verificar(e.objetivoX() >= EstadoJuego.RADIO_OBJETIVO
                                                        && e.objetivoX() <= EstadoJuego.ANCHO
                                                                        - EstadoJuego.RADIO_OBJETIVO,
                                                        "Objetivo X dentro de limites");
                                        verificar(e.enemigoX() >= EstadoJuego.RADIO_ENEMIGO
                                                        && e.enemigoX() <= EstadoJuego.ANCHO
                                                                        - EstadoJuego.RADIO_ENEMIGO,
                                                        "Enemigo X dentro de limites");
                                        verificar(e.jugVx() != 0 || e.jugVy() != 0,
                                                        "Jugador debe tener velocidad inicial");
                                        verificar(e.objVx() != 0 && e.objVy() != 0,
                                                        "Objetivo debe tener velocidad diagonal inicial");
                                        verificar(e.enemVx() != 0 && e.enemVy() != 0,
                                                        "Enemigo debe tener velocidad diagonal inicial");
                                });

                probar(3, "Movimiento constante 1: jugador avanza continuamente hacia DERECHA", () -> {
                        EstadoJuego e = crearEstadoBase(200, 300, EstadoJuego.VELOCIDAD_JUGADOR, 0,
                                        600, 300, 3, 2, 700, 500, -2.5, 2.0, 0, false, false);
                        e.actualizar();
                        e.actualizar();
                        verificar(Math.abs(e.jugadorX() - (200 + 2 * EstadoJuego.VELOCIDAD_JUGADOR)) < 0.001,
                                        "Jugador debio avanzar 2 pasos a la derecha");
                        verificar(Math.abs(e.jugadorY() - 300) < 0.001, "Y no debe cambiar");
                });

                probar(4, "cambiarDireccion actualiza movimiento hacia IZQUIERDA, ARRIBA y ABAJO", () -> {
                        EstadoJuego eIzq = crearEstadoBase(200, 300, 4, 0,
                                        600, 300, 3, 2, 700, 500, -2.5, 2.0, 0, false, false);
                        eIzq.cambiarDireccion(Direccion.IZQUIERDA);
                        eIzq.actualizar();
                        verificar(Math.abs(eIzq.jugadorX() - (200 - EstadoJuego.VELOCIDAD_JUGADOR)) < 0.001,
                                        "Jugador debio moverse a la izquierda");

                        EstadoJuego eArr = crearEstadoBase(200, 300, 4, 0,
                                        600, 300, 3, 2, 700, 500, -2.5, 2.0, 0, false, false);
                        eArr.cambiarDireccion(Direccion.ARRIBA);
                        eArr.actualizar();
                        verificar(Math.abs(eArr.jugadorY() - (300 - EstadoJuego.VELOCIDAD_JUGADOR)) < 0.001,
                                        "Jugador debio subir");

                        EstadoJuego eAba = crearEstadoBase(200, 300, 4, 0,
                                        600, 300, 3, 2, 700, 500, -2.5, 2.0, 0, false, false);
                        eAba.cambiarDireccion(Direccion.ABAJO);
                        eAba.actualizar();
                        verificar(Math.abs(eAba.jugadorY() - (300 + EstadoJuego.VELOCIDAD_JUGADOR)) < 0.001,
                                        "Jugador debio bajar");
                });

                probar(5, "Jugador rebota en bordes horizontales (izquierdo y derecho) y luego se aleja", () -> {
                        double limiteMaxX = EstadoJuego.ANCHO - EstadoJuego.RADIO_JUGADOR;
                        EstadoJuego eDer = crearEstadoBase(limiteMaxX - 1, 300, 4, 0,
                                        100, 300, 3, 2, 100, 500, 2.5, 2.0, 0, false, false);
                        eDer.actualizar();
                        verificar(eDer.jugadorX() == limiteMaxX && eDer.jugVx() < 0,
                                        "Debe ajustarse al borde derecho e invertir jugVx");
                        eDer.actualizar();
                        verificar(eDer.jugadorX() < limiteMaxX, "En el segundo paso debe alejarse del borde derecho");

                        double limiteMinX = EstadoJuego.RADIO_JUGADOR;
                        EstadoJuego eIzq = crearEstadoBase(limiteMinX + 1, 300, -4, 0,
                                        500, 300, 3, 2, 700, 500, -2.5, 2.0, 0, false, false);
                        eIzq.actualizar();
                        verificar(eIzq.jugadorX() == limiteMinX && eIzq.jugVx() > 0,
                                        "Debe ajustarse al borde izquierdo y rebotar a la derecha");
                        eIzq.actualizar();
                        verificar(eIzq.jugadorX() > limiteMinX, "En el segundo paso debe alejarse del borde izquierdo");
                });

                probar(6, "Jugador rebota en bordes verticales (MIN_Y e inferior) sin invadir el marcador", () -> {
                        double limiteMinY = EstadoJuego.MIN_Y + EstadoJuego.RADIO_JUGADOR;
                        EstadoJuego eSup = crearEstadoBase(200, limiteMinY + 1, 0, -4,
                                        500, 300, 3, 2, 700, 500, -2.5, 2.0, 0, false, false);
                        eSup.actualizar();
                        verificar(eSup.jugadorY() == limiteMinY && eSup.jugVy() > 0,
                                        "Debe rebotar debajo del HUD (MIN_Y)");

                        double limiteMaxY = EstadoJuego.ALTO - EstadoJuego.RADIO_JUGADOR;
                        EstadoJuego eInf = crearEstadoBase(200, limiteMaxY - 1, 0, 4,
                                        500, 300, 3, 2, 700, 200, -2.5, 2.0, 0, false, false);
                        eInf.actualizar();
                        verificar(eInf.jugadorY() == limiteMaxY && eInf.jugVy() < 0,
                                        "Debe rebotar en el borde inferior");
                });

                probar(7, "Movimiento constante 2: objetivo avanza en diagonal en cada frame", () -> {
                        EstadoJuego e = crearEstadoBase(100, 300, 4, 0,
                                        400, 250, 3, -2, 700, 500, -2.5, 2.0, 0, false, false);
                        e.actualizar();
                        verificar(Math.abs(e.objetivoX() - 403) < 0.001 && Math.abs(e.objetivoY() - 248) < 0.001,
                                        "Objetivo debe avanzar (vx=3, vy=-2)");
                });

                probar(8, "Objetivo rebota en los cuatro bordes (derecho, izquierdo, MIN_Y e inferior)", () -> {
                        double maxX = EstadoJuego.ANCHO - EstadoJuego.RADIO_OBJETIVO;
                        EstadoJuego eDer = crearEstadoBase(100, 300, 4, 0,
                                        maxX - 1, 250, 3, 2, 100, 500, 2.5, 2.0, 0, false, false);
                        eDer.actualizar();
                        verificar(eDer.objetivoX() == maxX && eDer.objVx() < 0,
                                        "Objetivo debe rebotar en borde derecho");

                        double minX = EstadoJuego.RADIO_OBJETIVO;
                        EstadoJuego eIzq = crearEstadoBase(500, 300, 4, 0,
                                        minX + 1, 250, -3, 2, 700, 500, -2.5, 2.0, 0, false, false);
                        eIzq.actualizar();
                        verificar(eIzq.objetivoX() == minX && eIzq.objVx() > 0,
                                        "Objetivo debe rebotar en borde izquierdo");

                        double minY = EstadoJuego.MIN_Y + EstadoJuego.RADIO_OBJETIVO;
                        EstadoJuego eSup = crearEstadoBase(500, 300, 4, 0,
                                        300, minY + 1, 3, -3, 700, 500, -2.5, 2.0, 0, false, false);
                        eSup.actualizar();
                        verificar(eSup.objetivoY() == minY && eSup.objVy() > 0,
                                        "Objetivo debe rebotar en borde superior MIN_Y");

                        double maxY = EstadoJuego.ALTO - EstadoJuego.RADIO_OBJETIVO;
                        EstadoJuego eInf = crearEstadoBase(500, 300, 4, 0,
                                        300, maxY - 1, 3, 3, 700, 200, -2.5, 2.0, 0, false, false);
                        eInf.actualizar();
                        verificar(eInf.objetivoY() == maxY && eInf.objVy() < 0,
                                        "Objetivo debe rebotar en borde inferior");
                });

                probar(9, "Los tres objetos mantienen movimiento constante al mismo tiempo", () -> {
                        EstadoJuego e = crearEstadoBase(150, 200, 4, 0,
                                        500, 350, -3, 2.5, 650, 450, -2.5, -2.0, 0, false, false);
                        double jx0 = e.jugadorX();
                        double ox0 = e.objetivoX();
                        double ex0 = e.enemigoX();
                        double ey0 = e.enemigoY();
                        e.actualizar();
                        verificar(e.jugadorX() != jx0 && e.objetivoX() != ox0
                                        && e.enemigoX() != ex0 && e.enemigoY() != ey0,
                                        "Jugador, objetivo y enemigo deben moverse en el mismo paso");
                });

                probar(10, "Atrapar al objetivo suma 10 puntos y lo reposiciona lejos del jugador", () -> {
                        EstadoJuego e = crearEstadoBase(300, 300, 4, 0,
                                        308, 300, -3, 2, 700, 500, -2.5, 2.0, 0, false, false);
                        e.actualizar();
                        verificar(e.puntos() == EstadoJuego.PUNTOS_POR_OBJETIVO,
                                        "Al tocar al objetivo debe sumar 10 puntos");
                        double dx = e.jugadorX() - e.objetivoX();
                        double dy = e.jugadorY() - e.objetivoY();
                        double distMinima = EstadoJuego.RADIO_JUGADOR + EstadoJuego.RADIO_OBJETIVO;
                        verificar(dx * dx + dy * dy > distMinima * distMinima,
                                        "El nuevo objetivo no debe aparecer encima del jugador");
                });

                probar(11, "Sin colision entre jugador y objetivo los puntos no cambian", () -> {
                        EstadoJuego e = crearEstadoBase(100, 200, 4, 0,
                                        600, 450, 3, 2, 700, 500, -2.5, 2.0, 30, false, false);
                        e.actualizar();
                        verificar(e.puntos() == 30, "Los puntos deben seguir en 30 sin colision");
                });

                probar(12, "alternarPausa congela todos los movimientos e ignora cambiarDireccion", () -> {
                        EstadoJuego e = crearEstadoBase(300, 300, 4, 0,
                                        305, 300, 3, 2, 650, 450, -2.5, 2.0, 10, false, false);
                        e.alternarPausa();
                        e.cambiarDireccion(Direccion.ARRIBA);
                        e.cambiarDireccion(null);
                        verificar(e.pausado(), "Debe quedar pausado=true");
                        e.actualizar();
                        verificar(e.jugadorX() == 300 && e.objetivoX() == 305 && e.enemigoX() == 650
                                        && e.puntos() == 10 && e.jugVx() == 4 && e.jugVy() == 0,
                                        "En pausa nada debe moverse ni cambiar direccion");
                });

                probar(13, "Al desactivar pausa todos los movimientos constantes se reanudan", () -> {
                        EstadoJuego e = crearEstadoBase(150, 250, 4, 0,
                                        500, 350, 3, 2, 650, 450, -2.5, 2.0, 10, true, false);
                        e.alternarPausa();
                        verificar(!e.pausado(), "Debe quedar pausado=false");
                        e.actualizar();
                        verificar(e.jugadorX() != 150 && e.objetivoX() != 500 && e.enemigoX() != 650,
                                        "Al despausar los 3 objetos deben avanzar");
                });

                probar(14, "reiniciar restaura 0 puntos, quita pausa/gameOver y reactiva movimientos", () -> {
                        EstadoJuego e = crearEstadoBase(150, 250, 4, 0,
                                        500, 350, 3, 2, 650, 450, -2.5, 2.0, 80, true, true);
                        e.reiniciar();
                        verificar(e.puntos() == 0 && !e.pausado() && !e.gameOver(),
                                        "Debe reiniciar puntos=0, pausado=false y gameOver=false");
                        double jx = e.jugadorX();
                        double ox = e.objetivoX();
                        double ex = e.enemigoX();
                        e.actualizar();
                        verificar(e.jugadorX() != jx && e.objetivoX() != ox && e.enemigoX() != ex,
                                        "Tras reiniciar los 3 objetos deben moverse");
                });

                // --- Bloque 3: Persistencia en archivo (Pruebas 15 a 21) ---
                probar(15, "RepositorioEstado.guardar crea un archivo de texto legible en UTF-8", () -> {
                        RepositorioEstado repo = new RepositorioEstado();
                        Path temp = Files.createTempFile("atrapa-test-15-", ".txt");
                        try {
                                repo.guardar(temp, new EstadoJuego());
                                verificar(Files.exists(temp), "El archivo debe existir");
                                String txt = Files.readString(temp, StandardCharsets.UTF_8);
                                verificar(txt.contains("puntos=") && txt.contains("jugadorX=")
                                                && txt.contains("objetivoX=") && txt.contains("enemigoX=")
                                                && txt.contains("gameOver="),
                                                "Debe guardar las claves legibles del estado incluyendo enemigo y gameOver");
                        } finally {
                                Files.deleteIfExists(temp);
                        }
                });

                probar(16, "Guardar y cargar en PAUSA preserva posiciones, velocidades, puntos y pausado", () -> {
                        RepositorioEstado repo = new RepositorioEstado();
                        Path temp = Files.createTempFile("atrapa-test-16-", ".txt");
                        try {
                                EstadoJuego original = crearEstadoBase(
                                                250.5, 310.25, 0.0, -4.0,
                                                615.0, 180.5, -3.0, 2.4,
                                                410.0, 490.5, 2.5, -2.0,
                                                70, true, false);
                                repo.guardar(temp, original);
                                EstadoJuego cargado = repo.cargar(temp);
                                verificar(cargado.puntos() == 70 && cargado.pausado() && !cargado.gameOver(),
                                                "Debe conservar puntos=70, pausado=true, gameOver=false");
                                verificar(Math.abs(cargado.jugadorX() - 250.5) < 0.001
                                                && Math.abs(cargado.jugadorY() - 310.25) < 0.001,
                                                "Debe conservar posicion jugador");
                                verificar(Math.abs(cargado.objetivoX() - 615.0) < 0.001
                                                && Math.abs(cargado.objetivoY() - 180.5) < 0.001,
                                                "Debe conservar posicion objetivo");
                                verificar(Math.abs(cargado.enemigoX() - 410.0) < 0.001
                                                && Math.abs(cargado.enemigoY() - 490.5) < 0.001,
                                                "Debe conservar posicion enemigo");
                                cargado.actualizar();
                                verificar(Math.abs(cargado.jugadorY() - 310.25) < 0.001,
                                                "Mientras siga pausado tras cargar no debe moverse");
                        } finally {
                                Files.deleteIfExists(temp);
                        }
                });

                probar(17, "Sobrescribir archivo reemplaza completamente el estado guardado anterior", () -> {
                        RepositorioEstado repo = new RepositorioEstado();
                        Path temp = Files.createTempFile("atrapa-test-17-", ".txt");
                        try {
                                repo.guardar(temp, crearEstadoBase(100, 200, 4, 0, 500, 300, 3, 2, 700, 500, -2.5, 2.0,
                                                10, false, false));
                                repo.guardar(temp, crearEstadoBase(420, 450, 0, 4, 220, 140, -3, -2, 600, 200, 2.5,
                                                -2.0, 90, true, false));
                                EstadoJuego cargado = repo.cargar(temp);
                                verificar(cargado.puntos() == 90 && cargado.pausado()
                                                && Math.abs(cargado.jugadorX() - 420) < 0.001
                                                && Math.abs(cargado.enemigoX() - 600) < 0.001,
                                                "Debe cargar los valores mas recientes");
                        } finally {
                                Files.deleteIfExists(temp);
                        }
                });

                probar(18, "cargar de un archivo inexistente devuelve un EstadoJuego inicial valido", () -> {
                        RepositorioEstado repo = new RepositorioEstado();
                        Path inexistente = Path.of("no-existe-atrapa-18.txt");
                        Files.deleteIfExists(inexistente);
                        EstadoJuego estado = repo.cargar(inexistente);
                        verificar(estado != null && estado.puntos() == 0 && !estado.pausado() && !estado.gameOver(),
                                        "Si no existe archivo debe iniciar partida nueva");
                });

                probar(19, "cargar rechaza archivo vacio o con claves faltantes", () -> {
                        RepositorioEstado repo = new RepositorioEstado();
                        String[] incompletos = { "", "   \n", "puntos=20\npausado=false\n" };
                        for (String contenido : incompletos) {
                                Path temp = Files.createTempFile("atrapa-test-19-", ".txt");
                                try {
                                        Files.writeString(temp, contenido, StandardCharsets.UTF_8);
                                        boolean lanzo = false;
                                        try {
                                                repo.cargar(temp);
                                        } catch (IllegalArgumentException esperado) {
                                                lanzo = true;
                                        }
                                        verificar(lanzo, "Debe rechazar archivo incompleto: " + contenido);
                                } finally {
                                        Files.deleteIfExists(temp);
                                }
                        }
                });

                probar(20, "cargar rechaza valores corruptos (NaN, Infinity, texto, negativos), fuera de limites y vel (0,0)",
                                () -> {
                                        RepositorioEstado repo = new RepositorioEstado();
                                        String base = "pausado=false\ngameOver=false\njugadorX=200\njugadorY=300\njugVx=4\njugVy=0\n"
                                                        + "objetivoX=500\nobjetivoY=300\nobjVx=3\nobjVy=2\n"
                                                        + "enemigoX=650\nenemigoY=450\nenemVx=-2.5\nenemVy=2\n";
                                        String[] invalidos = {
                                                        "puntos=-10\n" + base,
                                                        "puntos=abc\n" + base,
                                                        "puntos=10\npausado=false\ngameOver=false\njugadorX=NaN\njugadorY=300\njugVx=4\njugVy=0\n"
                                                                        + "objetivoX=500\nobjetivoY=300\nobjVx=3\nobjVy=2\nenemigoX=650\nenemigoY=450\nenemVx=-2.5\nenemVy=2",
                                                        "puntos=10\npausado=false\ngameOver=false\njugadorX=200\njugadorY=Infinity\njugVx=4\njugVy=0\n"
                                                                        + "objetivoX=500\nobjetivoY=300\nobjVx=3\nobjVy=2\nenemigoX=650\nenemigoY=450\nenemVx=-2.5\nenemVy=2",
                                                        "puntos=10\npausado=quizas\ngameOver=false\njugadorX=200\njugadorY=300\njugVx=4\njugVy=0\n"
                                                                        + "objetivoX=500\nobjetivoY=300\nobjVx=3\nobjVy=2\nenemigoX=650\nenemigoY=450\nenemVx=-2.5\nenemVy=2",
                                                        "puntos=0\npausado=false\ngameOver=false\njugadorX=200\njugadorY=20\njugVx=4\njugVy=0\n"
                                                                        + "objetivoX=500\nobjetivoY=300\nobjVx=3\nobjVy=2\nenemigoX=650\nenemigoY=450\nenemVx=-2.5\nenemVy=2",
                                                        "puntos=0\npausado=false\ngameOver=false\njugadorX=200\njugadorY=300\njugVx=4\njugVy=0\n"
                                                                        + "objetivoX=999\nobjetivoY=300\nobjVx=3\nobjVy=2\nenemigoX=650\nenemigoY=450\nenemVx=-2.5\nenemVy=2",
                                                        "puntos=0\npausado=false\ngameOver=false\njugadorX=200\njugadorY=300\njugVx=0\njugVy=0\n"
                                                                        + "objetivoX=500\nobjetivoY=300\nobjVx=3\nobjVy=2\nenemigoX=650\nenemigoY=450\nenemVx=-2.5\nenemVy=2",
                                                        "puntos=0\npausado=false\ngameOver=false\njugadorX=200\njugadorY=300\njugVx=4\njugVy=0\n"
                                                                        + "objetivoX=500\nobjetivoY=300\nobjVx=3\nobjVy=2\nenemigoX=650\nenemigoY=450\nenemVx=0\nenemVy=0"
                                        };
                                        for (String contenido : invalidos) {
                                                Path temp = Files.createTempFile("atrapa-test-20-", ".txt");
                                                try {
                                                        Files.writeString(temp, contenido, StandardCharsets.UTF_8);
                                                        boolean lanzo = false;
                                                        try {
                                                                repo.cargar(temp);
                                                        } catch (IllegalArgumentException esperado) {
                                                                lanzo = true;
                                                        }
                                                        verificar(lanzo, "Debio rechazar estado invalido:\n" + contenido);
                                                } finally {
                                                        Files.deleteIfExists(temp);
                                                }
                                        }
                                });

                probar(21, "guardar y cargar validan argumentos null con IllegalArgumentException", () -> {
                        RepositorioEstado repo = new RepositorioEstado();
                        Path temp = Files.createTempFile("atrapa-test-21-", ".txt");
                        try {
                                boolean lanzoGuardarArchivoNull = false;
                                try {
                                        repo.guardar(null, new EstadoJuego());
                                } catch (IllegalArgumentException esperado) {
                                        lanzoGuardarArchivoNull = true;
                                }
                                boolean lanzoGuardarEstadoNull = false;
                                try {
                                        repo.guardar(temp, null);
                                } catch (IllegalArgumentException esperado) {
                                        lanzoGuardarEstadoNull = true;
                                }
                                boolean lanzoCargarNull = false;
                                try {
                                        repo.cargar(null);
                                } catch (IllegalArgumentException esperado) {
                                        lanzoCargarNull = true;
                                }
                                verificar(lanzoGuardarArchivoNull && lanzoGuardarEstadoNull && lanzoCargarNull,
                                                "Debe rechazar parametros null en guardar y cargar");
                        } finally {
                                Files.deleteIfExists(temp);
                        }
                });

                // --- Bloque 4: Pelota enemiga, aceleracion por puntaje y Game Over (Pruebas 22 a 27) ---
                probar(22, "Pelota enemiga rebota en bordes sin salirse del area jugable", () -> {
                        double maxX = EstadoJuego.ANCHO - EstadoJuego.RADIO_ENEMIGO;
                        EstadoJuego e = crearEstadoBase(100, 300, 4, 0,
                                        200, 200, 3, 2,
                                        maxX - 0.5, 300, 2.5, 2.0,
                                        0, false, false);
                        e.actualizar();
                        verificar(e.enemigoX() == maxX && e.enemVx() < 0,
                                        "Enemigo debe ajustarse al borde derecho e invertir enemVx");
                        e.actualizar();
                        verificar(e.enemigoX() < maxX, "En el segundo paso el enemigo debe alejarse del borde");
                });

                probar(23, "factorVelocidadEnemigo escala segun INCREMENTO_VELOCIDAD_POR_ACIERTO y respeta el tope",
                                () -> {
                                        EstadoJuego base = crearEstadoBase(100, 300, 4, 0, 500, 300, 3, 2,
                                                        700, 500, -2.5, 2.0, 0, false, false);
                                        EstadoJuego diez = crearEstadoBase(100, 300, 4, 0, 500, 300, 3, 2,
                                                        700, 500, -2.5, 2.0, 10, false, false);
                                        EstadoJuego medio = crearEstadoBase(100, 300, 4, 0, 500, 300, 3, 2,
                                                        700, 500, -2.5, 2.0, 40, false, false);
                                        EstadoJuego alto = crearEstadoBase(100, 300, 4, 0, 500, 300, 3, 2,
                                                        700, 500, -2.5, 2.0, 5000, false, false);
                                        double esperadoDiez = Math.min(EstadoJuego.TOPE_FACTOR_VELOCIDAD,
                                                        1.0 + EstadoJuego.INCREMENTO_VELOCIDAD_POR_ACIERTO);
                                        double esperadoCuarenta = Math.min(EstadoJuego.TOPE_FACTOR_VELOCIDAD,
                                                        1.0 + 4 * EstadoJuego.INCREMENTO_VELOCIDAD_POR_ACIERTO);
                                        verificar(Math.abs(base.factorVelocidadEnemigo() - 1.0) < 0.001,
                                                        "Con 0 puntos el factor debe ser 1.0");
                                        verificar(Math.abs(diez.factorVelocidadEnemigo() - esperadoDiez) < 0.001,
                                                        "Con 10 puntos el factor debe coincidir con 1.0 + incremento");
                                        verificar(Math.abs(medio.factorVelocidadEnemigo() - esperadoCuarenta) < 0.001,
                                                        "Con 40 puntos el factor debe coincidir con 1.0 + 4 * incremento");
                                        verificar(Math.abs(alto.factorVelocidadEnemigo()
                                                        - EstadoJuego.TOPE_FACTOR_VELOCIDAD) < 0.001,
                                                        "El factor debe respetar TOPE_FACTOR_VELOCIDAD");
                                });

                probar(24, "Con mas puntaje el enemigo recorre mayor distancia por paso", () -> {
                        EstadoJuego lento = crearEstadoBase(100, 200, 4, 0, 500, 300, 3, 2,
                                        400, 350, 2.5, 2.0, 0, false, false);
                        EstadoJuego rapido = crearEstadoBase(100, 200, 4, 0, 500, 300, 3, 2,
                                        400, 350, 2.5, 2.0, 50, false, false);
                        lento.actualizar();
                        rapido.actualizar();
                        double avanceLento = lento.enemigoX() - 400;
                        double avanceRapido = rapido.enemigoX() - 400;
                        verificar(avanceRapido > avanceLento,
                                        "El enemigo con 50 puntos debe avanzar mas rapido que con 0 puntos");
                });

                probar(25, "Colision entre jugador y pelota enemiga activa gameOver", () -> {
                        EstadoJuego e = crearEstadoBase(300, 300, 4, 0,
                                        600, 450, 3, 2,
                                        312, 300, -2.5, 0.5,
                                        20, false, false);
                        e.actualizar();
                        verificar(e.gameOver(), "Al chocar con la pelota enemiga debe activarse gameOver");
                });

                probar(26, "En gameOver nada se mueve, alternarPausa no pausa y reiniciar limpia todo", () -> {
                        EstadoJuego e = crearEstadoBase(300, 300, 4, 0,
                                        600, 450, 3, 2,
                                        312, 300, -2.5, 0.5,
                                        30, false, false);
                        e.actualizar();
                        verificar(e.gameOver(), "Debe estar en gameOver");
                        double jx = e.jugadorX();
                        double ex = e.enemigoX();
                        e.actualizar();
                        e.alternarPausa();
                        verificar(e.jugadorX() == jx && e.enemigoX() == ex && !e.pausado(),
                                        "En gameOver no debe avanzar ni activarse la pausa");
                        e.reiniciar();
                        verificar(!e.gameOver() && !e.pausado() && e.puntos() == 0,
                                        "reiniciar() debe limpiar gameOver, pausa y puntos");
                });

                probar(27, "RepositorioEstado guarda y carga gameOver, enemigo y tolera BOM UTF-8", () -> {
                        RepositorioEstado repo = new RepositorioEstado();
                        Path temp = Files.createTempFile("atrapa-test-27-", ".txt");
                        try {
                                EstadoJuego perdido = crearEstadoBase(
                                                180, 240, 0, 4,
                                                520, 380, -3, 2,
                                                190, 245, 2.5, -2.0,
                                                40, false, true);
                                repo.guardar(temp, perdido);
                                String conBom = "\uFEFF" + Files.readString(temp, StandardCharsets.UTF_8);
                                Files.writeString(temp, conBom, StandardCharsets.UTF_8);

                                EstadoJuego cargado = repo.cargar(temp);
                                verificar(cargado.gameOver() && !cargado.pausado() && cargado.puntos() == 40,
                                                "Debe cargar gameOver=true con BOM UTF-8");
                                verificar(Math.abs(cargado.enemigoX() - 190) < 0.001
                                                && Math.abs(cargado.enemigoY() - 245) < 0.001,
                                                "Debe cargar posicion del enemigo");
                        } finally {
                                Files.deleteIfExists(temp);
                        }
                });

                // --- Bloque 5: Tabla de puntajes y Sprites (Pruebas 28 a 32) ---
                probar(28, "TablaPuntajes ordena de mayor a menor y top(n) limita resultados", () -> {
                        TablaPuntajes tabla = new TablaPuntajes();
                        tabla.registrar("ANA", 20);
                        tabla.registrar("LUIS", 50);
                        tabla.registrar("CARLOS", 30);
                        tabla.registrar("ELENA", 50);
                        List<TablaPuntajes.Registro> top3 = tabla.top(3);
                        verificar(top3.size() == 3, "top(3) debe devolver 3 registros");
                        verificar(top3.get(0).puntos() == 50 && "ELENA".equals(top3.get(0).jugador()),
                                        "Empate en 50 desempata alfabeticamente: ELENA primero");
                        verificar(top3.get(1).puntos() == 50 && "LUIS".equals(top3.get(1).jugador()),
                                        "Segundo lugar debe ser LUIS con 50");
                        verificar(top3.get(2).puntos() == 30 && "CARLOS".equals(top3.get(2).jugador()),
                                        "Tercer lugar debe ser CARLOS con 30");
                        verificar(tabla.mejorPuntaje() == 50, "mejorPuntaje debe ser 50");
                });

                probar(29, "TablaPuntajes rechaza jugador vacio/null y puntos negativos", () -> {
                        TablaPuntajes tabla = new TablaPuntajes();
                        boolean lanzoNombreVacio = false;
                        try {
                                tabla.registrar("   ", 10);
                        } catch (IllegalArgumentException esperado) {
                                lanzoNombreVacio = true;
                        }
                        boolean lanzoNegativo = false;
                        try {
                                tabla.registrar("JUG-01", -5);
                        } catch (IllegalArgumentException esperado) {
                                lanzoNegativo = true;
                        }
                        verificar(lanzoNombreVacio && lanzoNegativo,
                                        "Debe validar jugador no vacio y puntos >= 0");
                });

                probar(30, "TablaPuntajes persiste CSV ordenados y tolera BOM UTF-8, cabecera y lineas vacias", () -> {
                        TablaPuntajes original = new TablaPuntajes();
                        original.registrar("JUG-01", 40);
                        original.registrar("ACE-01", 90);
                        Path temp = Files.createTempFile("puntajes-test-30-", ".csv");
                        try {
                                original.guardar(temp);
                                TablaPuntajes cargada = TablaPuntajes.cargar(temp);
                                verificar(cargada.totalRegistros() == 2, "Debe cargar 2 registros");
                                verificar("ACE-01".equals(cargada.top(1).get(0).jugador())
                                                && cargada.mejorPuntaje() == 90,
                                                "Debe mantener el primer lugar con 90 puntos");

                                String csvConBom = "\uFEFFjugador,puntos\n\nJUG-01,60\n   \nJUG-02,80\n";
                                Files.writeString(temp, csvConBom, StandardCharsets.UTF_8);
                                TablaPuntajes cargadaBom = TablaPuntajes.cargar(temp);
                                verificar(cargadaBom.totalRegistros() == 2 && cargadaBom.mejorPuntaje() == 80,
                                                "Debe cargar 2 registros ordenados con BOM y cabecera");
                        } finally {
                                Files.deleteIfExists(temp);
                        }
                });

                probar(31, "TablaPuntajes.cargar de archivo inexistente devuelve tabla vacia", () -> {
                        Path inexistente = Path.of("no-existe-puntajes-31.csv");
                        Files.deleteIfExists(inexistente);
                        TablaPuntajes tabla = TablaPuntajes.cargar(inexistente);
                        verificar(tabla.totalRegistros() == 0 && tabla.mejorPuntaje() == 0,
                                        "Si no existe archivo la tabla debe iniciar vacia");
                });

                probar(32, "Los 4 sprites PNG genericos cargan con Images.load y dimensiones validas", () -> {
                        GameImage fondo = Images.load("/sprites/fondo.png");
                        GameImage jugador = Images.load("/sprites/jugador.png");
                        GameImage objetivo = Images.load("/sprites/objetivo.png");
                        GameImage enemigo = Images.load("/sprites/enemigo.png");
                        verificar(fondo.width() == 800 && fondo.height() == 600, "fondo.png debe ser 800x600");
                        verificar(jugador.width() > 0 && jugador.height() > 0, "jugador.png debe cargar valido");
                        verificar(objetivo.width() > 0 && objetivo.height() > 0, "objetivo.png debe cargar valido");
                        verificar(enemigo.width() > 0 && enemigo.height() > 0, "enemigo.png debe cargar valido");
                });

                // --- Bloque 6: 2 Hilos (Runnable), sincronizacion y fondo en movimiento (Pruebas 33 a 38) ---
                probar(33, "avanzarFondo desplaza el fondo continuamente y vuelve a 0 al llegar a ALTO", () -> {
                        EstadoJuego e = new EstadoJuego();
                        double inicio = e.fondoOffsetY();
                        e.avanzarFondo();
                        verificar(e.fondoOffsetY() > inicio, "El fondo debe desplazarse hacia abajo");
                        // Avanzamos suficientes pasos para dar al menos una vuelta completa (600 px)
                        for (int i = 0; i < 400; i++) {
                                e.avanzarFondo();
                        }
                        verificar(e.fondoOffsetY() >= 0 && e.fondoOffsetY() < EstadoJuego.ALTO,
                                        "El desplazamiento del fondo debe mantenerse ciclico entre 0 y ALTO");
                });

                probar(34, "avanzarEnemigo mueve solo al enemigo sin alterar jugador ni objetivo", () -> {
                        EstadoJuego e = crearEstadoBase(200, 300, 4, 0,
                                        500, 300, 3, 2,
                                        650, 400, -2.5, 2.0,
                                        0, false, false);
                        e.avanzarEnemigo();
                        verificar(e.jugadorX() == 200 && e.objetivoX() == 500,
                                        "avanzarEnemigo no debe mover jugador ni objetivo");
                        verificar(e.enemigoX() < 650 && e.enemigoY() > 400,
                                        "avanzarEnemigo debe mover al enemigo");
                });

                probar(35, "HiloFondo (Runnable) mueve el fondo en un hilo separado y se detiene limpio", () -> {
                        EstadoJuego e = new EstadoJuego();
                        double inicio = e.fondoOffsetY();
                        HiloFondo tareaFondo = new HiloFondo(e, 10L);
                        Thread hilo = new Thread(tareaFondo, "test-hilo-fondo");
                        hilo.start();
                        Thread.sleep(55L);
                        tareaFondo.detener();
                        hilo.interrupt();
                        hilo.join(300L);
                        verificar(!hilo.isAlive(), "HiloFondo debe terminar limpiamente tras detener()");
                        verificar(e.fondoOffsetY() != inicio, "HiloFondo debio mover el fondo automaticamente");
                });

                probar(36, "HiloEnemigo (Runnable) mueve al enemigo en un hilo separado y se detiene limpio", () -> {
                        EstadoJuego e = new EstadoJuego();
                        double ex0 = e.enemigoX();
                        double ey0 = e.enemigoY();
                        HiloEnemigo tareaEnemigo = new HiloEnemigo(e, 10L);
                        Thread hilo = new Thread(tareaEnemigo, "test-hilo-enemigo");
                        hilo.start();
                        Thread.sleep(55L);
                        tareaEnemigo.detener();
                        hilo.interrupt();
                        hilo.join(300L);
                        verificar(!hilo.isAlive(), "HiloEnemigo debe terminar limpiamente tras detener()");
                        verificar(e.enemigoX() != ex0 && e.enemigoY() != ey0,
                                        "HiloEnemigo debio mover al enemigo automaticamente");
                });

                probar(37, "En pausa HiloFondo y HiloEnemigo no mueven fondo ni enemigo mientras corren", () -> {
                        EstadoJuego e = new EstadoJuego();
                        e.alternarPausa();
                        double fondoPausa = e.fondoOffsetY();
                        double exPausa = e.enemigoX();
                        HiloFondo tf = new HiloFondo(e, 8L);
                        HiloEnemigo te = new HiloEnemigo(e, 8L);
                        Thread h1 = new Thread(tf);
                        Thread h2 = new Thread(te);
                        h1.start();
                        h2.start();
                        Thread.sleep(50L);
                        tf.detener();
                        te.detener();
                        h1.interrupt();
                        h2.interrupt();
                        h1.join(300L);
                        h2.join(300L);
                        verificar(e.fondoOffsetY() == fondoPausa && e.enemigoX() == exPausa,
                                        "En pausa ninguno de los dos hilos debe mover el juego");
                });

                probar(38, "Dos hilos concurrentes + avances del jugador mantienen limites seguros sin errores", () -> {
                        EstadoJuego e = new EstadoJuego();
                        HiloFondo tf = new HiloFondo(e, 5L);
                        HiloEnemigo te = new HiloEnemigo(e, 5L);
                        Thread h1 = new Thread(tf);
                        Thread h2 = new Thread(te);
                        h1.start();
                        h2.start();
                        for (int i = 0; i < 40; i++) {
                                e.avanzarJugador();
                                e.avanzarObjetivo();
                                Thread.sleep(2L);
                        }
                        tf.detener();
                        te.detener();
                        h1.interrupt();
                        h2.interrupt();
                        h1.join(300L);
                        h2.join(300L);
                        verificar(e.enemigoX() >= EstadoJuego.RADIO_ENEMIGO
                                        && e.enemigoX() <= EstadoJuego.ANCHO - EstadoJuego.RADIO_ENEMIGO,
                                        "Enemigo debe mantenerse dentro de los limites bajo concurrencia");
                        verificar(e.fondoOffsetY() >= 0 && e.fondoOffsetY() < EstadoJuego.ALTO,
                                        "Fondo debe mantenerse dentro de [0, ALTO) bajo concurrencia");
                });

                System.out.println("------------------------------------------------------");
                System.out.printf("Resumen: %d aprobadas, %d fallidas (Total: %d)%n",
                                aprobadas, fallidas, aprobadas + fallidas);
                if (fallidas > 0) {
                        System.exit(1);
                }
        }

        private static EstadoJuego crearEstadoBase(
                        double jx, double jy, double jvx, double jvy,
                        double ox, double oy, double ovx, double ovy,
                        double ex, double ey, double evx, double evy,
                        int puntos, boolean pausado, boolean gameOver) {
                return new EstadoJuego(jx, jy, jvx, jvy, ox, oy, ovx, ovy,
                                ex, ey, evx, evy, puntos, pausado, gameOver);
        }

        private static void probar(int numero, String nombre, Prueba prueba) {
                try {
                        prueba.ejecutar();
                        aprobadas++;
                        System.out.printf("[OK]   #%02d %s%n", numero, nombre);
                } catch (Throwable ex) {
                        fallidas++;
                        System.out.printf("[FAIL] #%02d %s -> %s%n", numero, nombre, ex.getMessage());
                }
        }

        private static void verificar(boolean condicion, String mensajeError) {
                if (!condicion) {
                        throw new AssertionError(mensajeError);
                }
        }
}
