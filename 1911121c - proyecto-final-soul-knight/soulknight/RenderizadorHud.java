package soulknight;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.List;
import java.util.Locale;

public final class RenderizadorHud {

    private static final double DISTANCIA_AVISO_PORTAL = 56.0;

    private static final Color PANEL_FONDO = new Color(14, 16, 26);
    private static final Color PANEL_INTERIOR = new Color(22, 26, 40);
    private static final Color PANEL_BORDE = new Color(76, 90, 128);
    private static final Color PANEL_ACENTO_ORO = new Color(242, 198, 72);
    private static final Color PANEL_ACENTO_CIAN = new Color(82, 214, 250);
    private static final Color PANEL_ACENTO_PURPURA = new Color(176, 88, 248);

    private static final Color BARRA_FONDO_HP = new Color(48, 20, 28);
    private static final Color BARRA_HP = new Color(228, 56, 72);
    private static final Color BARRA_FONDO_ESCUDO = new Color(22, 38, 52);
    private static final Color BARRA_ESCUDO = new Color(78, 208, 246);
    private static final Color BARRA_FONDO_ENERGIA = new Color(20, 28, 56);
    private static final Color BARRA_ENERGIA = new Color(68, 132, 252);

    private static final Color TEXTO_BLANCO = new Color(238, 242, 252);
    private static final Color TEXTO_TENUE = new Color(168, 178, 204);
    private static final Color TEXTO_VERDE = new Color(92, 232, 152);
    private static final Color TEXTO_ROJO = new Color(248, 92, 104);

    private static final Color SALA_ACTUAL = new Color(250, 208, 64);
    private static final Color SALA_LIMPIA = new Color(52, 162, 124);
    private static final Color SALA_PENDIENTE = new Color(168, 64, 102);
    private static final Color SALA_DESCUBIERTA = new Color(36, 42, 62);
    private static final Color PASILLO_MAPA = new Color(118, 134, 174);

    public void drawHudJuego(
            GameCanvas canvas,
            Caballero caballero,
            MapaPiso mapaPiso,
            SpritesJuego sprites,
            String mensajeEstado) {
        if (canvas == null || caballero == null || mapaPiso == null) {
            return;
        }

        dibujarPanelEstadoCaballero(canvas, caballero, mapaPiso);
        dibujarPanelArmasYHabilidad(canvas, caballero, sprites);
        dibujarMinimapa(canvas, mapaPiso);

        SalaMazmorra sala = mapaPiso.salaActual();
        if (sala != null) {
            Enemigo jefeVivo = buscarJefeVivo(sala);
            if (jefeVivo != null) {
                dibujarBarraJefe(canvas, jefeVivo);
            }
            dibujarAvisosContextuales(canvas, caballero, mapaPiso, sala, mensajeEstado);
        }
    }

    private void dibujarPanelEstadoCaballero(
            GameCanvas canvas, Caballero caballero, MapaPiso mapaPiso) {
        double px = 14.0;
        double py = 10.0;
        double pw = 236.0;
        double ph = 98.0;

        dibujarCajaHud(canvas, px, py, pw, ph, PANEL_BORDE);

        dibujarBarraEstadistica(
                canvas,
                px + 10.0,
                py + 10.0,
                216.0,
                16.0,
                caballero.hp(),
                ConstantesJuego.HP_MAX_CABALLERO,
                BARRA_FONDO_HP,
                BARRA_HP,
                "HP " + caballero.hp() + "/" + ConstantesJuego.HP_MAX_CABALLERO);

        dibujarBarraEstadistica(
                canvas,
                px + 10.0,
                py + 31.0,
                216.0,
                16.0,
                caballero.escudo(),
                ConstantesJuego.ESCUDO_MAX_CABALLERO,
                BARRA_FONDO_ESCUDO,
                BARRA_ESCUDO,
                "ESCUDO " + caballero.escudo() + "/" + ConstantesJuego.ESCUDO_MAX_CABALLERO);

        dibujarBarraEstadistica(
                canvas,
                px + 10.0,
                py + 52.0,
                216.0,
                16.0,
                caballero.energia(),
                ConstantesJuego.ENERGIA_MAX_CABALLERO,
                BARRA_FONDO_ENERGIA,
                BARRA_ENERGIA,
                "ENERGIA " + caballero.energia() + "/" + ConstantesJuego.ENERGIA_MAX_CABALLERO);

        canvas.setColor(PANEL_ACENTO_ORO);
        canvas.fillCircle(px + 17.0, py + 82.0, 5.0);
        canvas.drawText("ORO: " + caballero.oro(), px + 27.0, py + 86.0, 12);

        canvas.setColor(PANEL_ACENTO_CIAN);
        canvas.drawText("PISO 1-" + mapaPiso.numeroPiso(), px + 98.0, py + 86.0, 12);

        canvas.setColor(TEXTO_TENUE);
        canvas.drawText("BAJAS: " + caballero.enemigosDerrotados(), px + 168.0, py + 86.0, 11);
    }

    private void dibujarPanelArmasYHabilidad(
            GameCanvas canvas, Caballero caballero, SpritesJuego sprites) {
        double px = 14.0;
        double py = ConstantesJuego.ALTO_PANTALLA - 74.0;
        double pw = 264.0;
        double ph = 62.0;

        Color colorBorde = caballero.dobleArmaActiva() ? PANEL_ACENTO_ORO : PANEL_BORDE;
        dibujarCajaHud(canvas, px, py, pw, ph, colorBorde);

        TipoArma activa = caballero.armaActiva();
        GameImage iconoArma = (sprites != null) ? sprites.spriteArma(activa) : null;
        if (iconoArma != null) {
            canvas.drawImage(iconoArma, px + 10.0, py + 10.0);
        } else {
            canvas.setColor(PANEL_ACENTO_CIAN);
            canvas.fillRectangle(px + 10.0, py + 12.0, 22.0, 8.0);
        }

        canvas.setColor(TEXTO_BLANCO);
        canvas.drawText(
                activa.nombreVisible() + " (E:" + activa.costoEnergia() + " D:" + activa.dano() + ")",
                px + 44.0,
                py + 21.0,
                12);

        String textoSecundaria = (caballero.armaSecundaria() != null)
                ? "[Q] Alt: " + otroSlotNombre(caballero)
                : "[Q] Ranura 2: vacia";
        canvas.setColor(TEXTO_TENUE);
        canvas.drawText(textoSecundaria, px + 10.0, py + 39.0, 11);

        if (caballero.dobleArmaActiva()) {
            canvas.setColor(PANEL_ACENTO_ORO);
            canvas.drawText(
                    "[E] DOBLE ARMA ACTIVA (" + caballero.framesDobleArma() + "f)",
                    px + 10.0,
                    py + 55.0,
                    11);
        } else if (caballero.enfriamientoHabilidad() > 0) {
            double seg = caballero.enfriamientoHabilidad() / 60.0;
            canvas.setColor(PANEL_ACENTO_PURPURA);
            canvas.drawText(
                    String.format(Locale.ROOT, "[E] Recarga Doble Arma: %.1fs", seg),
                    px + 10.0,
                    py + 55.0,
                    11);
        } else {
            canvas.setColor(TEXTO_VERDE);
            canvas.drawText("[E / SHIFT] Doble Arma LISTA", px + 10.0, py + 55.0, 11);
        }
    }

    private static String otroSlotNombre(Caballero caballero) {
        if (caballero.indiceArmaActiva() == 0 && caballero.armaSecundaria() != null) {
            return caballero.armaSecundaria().nombreVisible();
        }
        return caballero.armaPrimaria().nombreVisible();
    }

    private void dibujarMinimapa(GameCanvas canvas, MapaPiso mapaPiso) {
        double mx = ConstantesJuego.ANCHO_PANTALLA - 194.0;
        double my = 10.0;
        double mw = 180.0;
        double mh = 118.0;

        dibujarCajaHud(canvas, mx, my, mw, mh, PANEL_BORDE);
        canvas.setColor(TEXTO_TENUE);
        canvas.drawText("MINIMAPA [P: Pausa]", mx + 10.0, my + 16.0, 11);

        List<SalaMazmorra> salas = mapaPiso.todasLasSalas();
        if (salas.isEmpty()) {
            return;
        }

        int minCol = Integer.MAX_VALUE;
        int maxCol = Integer.MIN_VALUE;
        int minFila = Integer.MAX_VALUE;
        int maxFila = Integer.MIN_VALUE;
        for (SalaMazmorra s : salas) {
            minCol = Math.min(minCol, s.col());
            maxCol = Math.max(maxCol, s.col());
            minFila = Math.min(minFila, s.fila());
            maxFila = Math.max(maxFila, s.fila());
        }

        double pasoX = 34.0;
        double pasoY = 26.0;
        double celdaW = 22.0;
        double celdaH = 16.0;
        double centroCols = (minCol + maxCol) / 2.0;
        double centroFilas = (minFila + maxFila) / 2.0;
        double origenX = mx + mw / 2.0;
        double origenY = my + 66.0;

        canvas.setColor(PASILLO_MAPA);
        for (SalaMazmorra s : salas) {
            if (!s.visitada()) {
                continue;
            }
            double cx1 = origenX + (s.col() - centroCols) * pasoX;
            double cy1 = origenY + (s.fila() - centroFilas) * pasoY;
            for (Direccion dir : s.puertasConectadas()) {
                SalaMazmorra vecina = mapaPiso.obtenerSala(s.col() + dir.dx(), s.fila() + dir.dy());
                if (vecina != null) {
                    double cx2 = origenX + (vecina.col() - centroCols) * pasoX;
                    double cy2 = origenY + (vecina.fila() - centroFilas) * pasoY;
                    canvas.drawLine(cx1, cy1, cx2, cy2);
                }
            }
        }

        SalaMazmorra actual = mapaPiso.salaActual();
        for (SalaMazmorra s : salas) {
            boolean descubierta = s.visitada() || esAdyacenteAVisitada(s, mapaPiso);
            if (!descubierta) {
                continue;
            }

            double rx = origenX + (s.col() - centroCols) * pasoX - celdaW / 2.0;
            double ry = origenY + (s.fila() - centroFilas) * pasoY - celdaH / 2.0;

            Color relleno;
            if (s == actual) {
                relleno = SALA_ACTUAL;
            } else if (!s.visitada()) {
                relleno = SALA_DESCUBIERTA;
            } else if (s.limpia()) {
                relleno = SALA_LIMPIA;
            } else {
                relleno = SALA_PENDIENTE;
            }

            canvas.setColor(relleno);
            canvas.fillRectangle(rx, ry, celdaW, celdaH);
            canvas.setColor(s == actual ? Color.WHITE : PANEL_BORDE);
            canvas.drawRectangle(rx, ry, celdaW, celdaH);

            String marca = switch (s.tipo()) {
                case INICIO -> "I";
                case COFRE -> "C";
                case PORTAL -> "P";
                case JEFE -> "J";
                case COMBATE -> "";
            };
            if (!marca.isEmpty()) {
                canvas.setColor(s == actual ? PANEL_FONDO : TEXTO_BLANCO);
                canvas.drawText(marca, rx + 7.0, ry + 12.0, 10);
            }
        }
    }

    private static boolean esAdyacenteAVisitada(SalaMazmorra sala, MapaPiso mapaPiso) {
        for (Direccion dir : sala.puertasConectadas()) {
            SalaMazmorra vecina = mapaPiso.obtenerSala(sala.col() + dir.dx(), sala.fila() + dir.dy());
            if (vecina != null && vecina.visitada()) {
                return true;
            }
        }
        return false;
    }

    private void dibujarBarraJefe(GameCanvas canvas, Enemigo jefe) {
        double bx = 292.0;
        double by = ConstantesJuego.ALTO_PANTALLA - 58.0;
        double bw = 376.0;
        double bh = 46.0;

        dibujarCajaHud(canvas, bx, by, bw, bh, PANEL_ACENTO_PURPURA);
        canvas.setColor(PANEL_ACENTO_ORO);
        canvas.drawText(
                "GUARDIAN RUNICO - HP " + jefe.hp() + " / " + jefe.hpMax(),
                bx + 14.0,
                by + 17.0,
                12);

        double barraW = bw - 28.0;
        double proporcion = Math.max(0.0, Math.min(1.0, jefe.hp() / (double) jefe.hpMax()));
        canvas.setColor(BARRA_FONDO_HP);
        canvas.fillRectangle(bx + 14.0, by + 24.0, barraW, 13.0);
        canvas.setColor(BARRA_HP);
        canvas.fillRectangle(bx + 14.0, by + 24.0, barraW * proporcion, 13.0);
        canvas.setColor(TEXTO_BLANCO);
        canvas.drawRectangle(bx + 14.0, by + 24.0, barraW, 13.0);
    }

    private void dibujarAvisosContextuales(
            GameCanvas canvas,
            Caballero caballero,
            MapaPiso mapaPiso,
            SalaMazmorra sala,
            String mensajeEstado) {
        if (sala.bloqueada()) {
            int vivos = contarEnemigosVivos(sala);
            dibujarPastillaTexto(
                    canvas,
                    312.0,
                    12.0,
                    336.0,
                    26.0,
                    PANEL_ACENTO_PURPURA,
                    TEXTO_ROJO,
                    "SALA SELLADA - Enemigos restantes: " + vivos);
        } else if (mensajeEstado != null && !mensajeEstado.isBlank()) {
            dibujarPastillaTexto(
                    canvas,
                    290.0,
                    12.0,
                    380.0,
                    24.0,
                    PANEL_BORDE,
                    TEXTO_TENUE,
                    mensajeEstado);
        }

        Cofre cofre = sala.cofre();
        if (cofre != null && !cofre.abierto() && cofre.cercaDe(caballero)) {
            dibujarPastillaTexto(
                    canvas,
                    ConstantesJuego.ANCHO_PANTALLA / 2.0 - 170.0,
                    ConstantesJuego.ALTO_PANTALLA / 2.0 - 66.0,
                    340.0,
                    26.0,
                    PANEL_ACENTO_ORO,
                    PANEL_ACENTO_ORO,
                    "[F / ENTER] Abrir Cofre: " + cofre.armaContenido().nombreVisible());
        } else if (sala.portalActivo()) {
            double cx = ConstantesJuego.ANCHO_PANTALLA / 2.0;
            double cy = ConstantesJuego.ALTO_PANTALLA / 2.0;
            if (Math.hypot(caballero.x() - cx, caballero.y() - cy) <= DISTANCIA_AVISO_PORTAL) {
                String accion = (mapaPiso.numeroPiso() >= ConstantesJuego.PISOS_TOTALES)
                        ? "[F / ENTER] Cruzar Portal de Victoria!"
                        : "[F / ENTER] Avanzar al Piso 1-" + (mapaPiso.numeroPiso() + 1);
                dibujarPastillaTexto(
                        canvas,
                        cx - 165.0,
                        cy - 68.0,
                        330.0,
                        26.0,
                        PANEL_ACENTO_CIAN,
                        PANEL_ACENTO_CIAN,
                        accion);
            }
        }
    }

    public void drawMenuInicio(
            GameCanvas canvas,
            SpritesJuego sprites,
            boolean tienePartidaGuardada,
            String mensajeEstado) {
        if (canvas == null) {
            return;
        }

        double px = 170.0;
        double py = 86.0;
        double pw = 620.0;
        double ph = 468.0;

        dibujarCajaHud(canvas, px, py, pw, ph, PANEL_ACENTO_ORO);

        canvas.setColor(PANEL_ACENTO_PURPURA);
        canvas.fillRectangle(px + 18.0, py + 18.0, pw - 36.0, 68.0);
        canvas.setColor(PANEL_ACENTO_ORO);
        canvas.drawRectangle(px + 18.0, py + 18.0, pw - 36.0, 68.0);

        canvas.setColor(TEXTO_BLANCO);
        canvas.drawText("SOUL KNIGHT DUNGEON", px + 148.0, py + 52.0, 26);
        canvas.setColor(PANEL_ACENTO_CIAN);
        canvas.drawText("Roguelite 2D de Salas Conectadas - GameLab Engine", px + 146.0, py + 74.0, 13);

        if (sprites != null && sprites.caballero() != null) {
            canvas.drawImage(sprites.caballero(), px + 54.0, py + 36.0);
        }
        if (sprites != null && sprites.jefe() != null) {
            canvas.drawImage(sprites.jefe(), px + pw - 96.0, py + 24.0);
        }

        double yOpcion = py + 124.0;
        if (tienePartidaGuardada) {
            canvas.setColor(TEXTO_VERDE);
            canvas.drawText("[ENTER] Continuar partida guardada en disco (UTF-8)", px + 88.0, yOpcion, 16);
            yOpcion += 32.0;
            canvas.setColor(PANEL_ACENTO_ORO);
            canvas.drawText("[N / ESPACIO] Iniciar nueva campana (Piso 1-1)", px + 88.0, yOpcion, 15);
        } else {
            canvas.setColor(PANEL_ACENTO_ORO);
            canvas.drawText("[ENTER / N / ESPACIO] Iniciar nueva campana (Piso 1-1)", px + 88.0, yOpcion, 16);
        }

        yOpcion += 32.0;
        canvas.setColor(TEXTO_BLANCO);
        canvas.drawText("[C] Cargar archivo partida_guardada.txt   |   [X] Salir", px + 88.0, yOpcion, 14);

        double yControles = py + 236.0;
        canvas.setColor(PANEL_INTERIOR);
        canvas.fillRectangle(px + 36.0, yControles, pw - 72.0, 168.0);
        canvas.setColor(PANEL_BORDE);
        canvas.drawRectangle(px + 36.0, yControles, pw - 72.0, 168.0);

        canvas.setColor(PANEL_ACENTO_CIAN);
        canvas.drawText("CONTROLES POR TECLADO", px + 56.0, yControles + 24.0, 14);
        canvas.setColor(TEXTO_BLANCO);
        canvas.drawText("WASD / Flechas : Mover en 8 direcciones", px + 56.0, yControles + 50.0, 13);
        canvas.drawText("ESPACIO        : Disparar con Auto-Aim al enemigo mas cercano", px + 56.0, yControles + 74.0, 13);
        canvas.drawText("E / SHIFT      : Habilidad especial Doble Arma", px + 56.0, yControles + 98.0, 13);
        canvas.drawText("Q              : Cambiar arma equipada   |   F / ENTER : Cofre / Portal", px + 56.0, yControles + 122.0, 13);
        canvas.drawText("P / ESCAPE     : Menu de Pausa + Auto-guardado inmediato", px + 56.0, yControles + 146.0, 13);

        if (mensajeEstado != null && !mensajeEstado.isBlank()) {
            canvas.setColor(TEXTO_TENUE);
            canvas.drawText(mensajeEstado, px + 44.0, py + ph - 24.0, 12);
        }
    }

    public void drawSuperposicionPausa(
            GameCanvas canvas,
            MapaPiso mapaPiso,
            Caballero caballero,
            String mensajeEstado) {
        if (canvas == null) {
            return;
        }

        double px = 210.0;
        double py = 128.0;
        double pw = 540.0;
        double ph = 384.0;

        dibujarCajaHud(canvas, px, py, pw, ph, PANEL_ACENTO_CIAN);

        canvas.setColor(PANEL_ACENTO_ORO);
        canvas.drawText("JUEGO EN PAUSA (SIMULACION CONGELADA)", px + 76.0, py + 42.0, 18);

        if (mapaPiso != null && caballero != null) {
            canvas.setColor(TEXTO_TENUE);
            canvas.drawText(
                    "Piso 1-" + mapaPiso.numeroPiso()
                            + " | Sala (" + mapaPiso.colActual() + "," + mapaPiso.filaActual() + ")"
                            + " | HP " + caballero.hp() + "/" + ConstantesJuego.HP_MAX_CABALLERO
                            + " | Oro " + caballero.oro(),
                    px + 68.0,
                    py + 70.0,
                    13);
        }

        canvas.setColor(PANEL_INTERIOR);
        canvas.fillRectangle(px + 34.0, py + 88.0, pw - 68.0, 34.0);
        canvas.setColor(TEXTO_VERDE);
        canvas.drawRectangle(px + 34.0, py + 88.0, pw - 68.0, 34.0);
        String confirmacion = (mensajeEstado != null && !mensajeEstado.isBlank())
                ? mensajeEstado
                : "PARTIDA GUARDADA EN DISCO (UTF-8)";
        canvas.drawText(confirmacion, px + 48.0, py + 110.0, 12);

        canvas.setColor(TEXTO_BLANCO);
        canvas.drawText("[P / ESCAPE]  Reanudar partida", px + 84.0, py + 164.0, 15);
        canvas.drawText("[G]           Guardar partida manualmente (UTF-8)", px + 84.0, py + 198.0, 15);
        canvas.drawText("[C]           Cargar ultima partida guardada", px + 84.0, py + 232.0, 15);
        canvas.drawText("[N]           Iniciar nueva partida desde 1-1", px + 84.0, py + 266.0, 15);
        canvas.setColor(TEXTO_ROJO);
        canvas.drawText("[X]           Salir del juego", px + 84.0, py + 300.0, 15);

        canvas.setColor(TEXTO_TENUE);
        canvas.drawText("Archivo: partida_guardada.txt (SOULKNIGHT_SAVE_V1)", px + 92.0, py + 354.0, 12);
    }

    public void drawPantallaFin(
            GameCanvas canvas,
            EstadoJuego estado,
            MapaPiso mapaPiso,
            Caballero caballero,
            boolean tienePartidaGuardada,
            String mensajeEstado) {
        if (canvas == null) {
            return;
        }

        boolean victoria = (estado == EstadoJuego.VICTORIA);
        double px = 200.0;
        double py = 140.0;
        double pw = 560.0;
        double ph = 360.0;

        Color acento = victoria ? PANEL_ACENTO_ORO : TEXTO_ROJO;
        dibujarCajaHud(canvas, px, py, pw, ph, acento);

        canvas.setColor(acento);
        String titulo = victoria
                ? "VICTORIA! MAZMORRA PURIFICADA"
                : "DERROTA - HAS CAIDO EN COMBATE";
        canvas.drawText(titulo, px + 86.0, py + 52.0, 22);

        if (mapaPiso != null && caballero != null) {
            canvas.setColor(TEXTO_BLANCO);
            canvas.drawText("Piso alcanzado       : 1-" + mapaPiso.numeroPiso(), px + 96.0, py + 108.0, 15);
            canvas.drawText("Oro recolectado      : " + caballero.oro(), px + 96.0, py + 138.0, 15);
            canvas.drawText("Enemigos derrotados  : " + caballero.enemigosDerrotados(), px + 96.0, py + 168.0, 15);
            canvas.drawText("Arma equipada        : " + caballero.armaActiva().nombreVisible(), px + 96.0, py + 198.0, 15);
        }

        canvas.setColor(PANEL_ACENTO_ORO);
        canvas.drawText("[N / ENTER]  Iniciar nueva partida (Piso 1-1)", px + 96.0, py + 252.0, 15);
        if (tienePartidaGuardada) {
            canvas.setColor(PANEL_ACENTO_CIAN);
            canvas.drawText("[C]          Cargar ultima partida guardada", px + 96.0, py + 282.0, 14);
        }
        canvas.setColor(TEXTO_TENUE);
        canvas.drawText("[X]          Salir del juego", px + 96.0, py + 312.0, 14);

        if (mensajeEstado != null && !mensajeEstado.isBlank()) {
            canvas.drawText(mensajeEstado, px + 60.0, py + ph - 18.0, 11);
        }
    }

    private static void dibujarBarraEstadistica(
            GameCanvas canvas,
            double x,
            double y,
            double ancho,
            double alto,
            int actual,
            int maximo,
            Color colorFondo,
            Color colorRelleno,
            String etiqueta) {
        double proporcion = (maximo > 0) ? Math.max(0.0, Math.min(1.0, actual / (double) maximo)) : 0.0;
        canvas.setColor(colorFondo);
        canvas.fillRectangle(x, y, ancho, alto);
        canvas.setColor(colorRelleno);
        canvas.fillRectangle(x, y, ancho * proporcion, alto);
        canvas.setColor(PANEL_BORDE);
        canvas.drawRectangle(x, y, ancho, alto);
        canvas.setColor(TEXTO_BLANCO);
        canvas.drawText(etiqueta, x + 6.0, y + 12.0, 11);
    }

    private static void dibujarCajaHud(
            GameCanvas canvas, double x, double y, double w, double h, Color borde) {
        canvas.setColor(PANEL_FONDO);
        canvas.fillRectangle(x, y, w, h);
        canvas.setColor(PANEL_INTERIOR);
        canvas.drawRectangle(x + 2.0, y + 2.0, Math.max(2.0, w - 4.0), Math.max(2.0, h - 4.0));
        canvas.setColor(borde);
        canvas.drawRectangle(x, y, w, h);
    }

    private static void dibujarPastillaTexto(
            GameCanvas canvas,
            double x,
            double y,
            double w,
            double h,
            Color borde,
            Color colorTexto,
            String texto) {
        canvas.setColor(PANEL_FONDO);
        canvas.fillRectangle(x, y, w, h);
        canvas.setColor(borde);
        canvas.drawRectangle(x, y, w, h);
        canvas.setColor(colorTexto);
        canvas.drawText(texto, x + 10.0, y + 17.0, 12);
    }

    private static Enemigo buscarJefeVivo(SalaMazmorra sala) {
        for (Enemigo e : sala.enemigos()) {
            if (e != null && e.estaVivo() && e.tipo() == TipoEnemigo.JEFE_GUARDIAN) {
                return e;
            }
        }
        return null;
    }

    private static int contarEnemigosVivos(SalaMazmorra sala) {
        int cuenta = 0;
        for (Enemigo e : sala.enemigos()) {
            if (e != null && e.estaVivo()) {
                cuenta++;
            }
        }
        return cuenta;
    }
}
