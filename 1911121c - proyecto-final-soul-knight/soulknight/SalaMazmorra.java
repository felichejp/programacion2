package soulknight;

import gamelab.geometry.Collision;
import gamelab.geometry.Rectangle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class SalaMazmorra {

    private static final double DISTANCIA_INTERACCION_PORTAL = 56.0;

    private static final Color COLOR_MURO_BASE = new Color(36, 40, 58);
    private static final Color COLOR_MURO_BISEL = new Color(56, 62, 88);
    private static final Color COLOR_MURO_BORDE = new Color(18, 20, 32);
    private static final Color COLOR_UMBRAL_ABIERTO = new Color(46, 52, 72);
    private static final Color COLOR_BARROTE_LASER = new Color(195, 70, 255);
    private static final Color COLOR_BARROTE_NUCLEO = new Color(245, 190, 255);
    private static final Color COLOR_PILAR = new Color(48, 54, 76);
    private static final Color COLOR_PILAR_RUNA = new Color(95, 185, 235);
    private static final Color COLOR_PORTAL_EXTERIOR = new Color(135, 55, 235);
    private static final Color COLOR_PORTAL_INTERIOR = new Color(85, 225, 255);
    private static final Color COLOR_RETICULA_AUTOAIM = new Color(255, 90, 95);

    private final int col;
    private final int fila;
    private final TipoSala tipo;
    private final EnumSet<Direccion> puertas;
    private final List<Rectangle> obstaculosInteriores;
    private final List<Enemigo> enemigos;
    private final List<Proyectil> proyectiles;
    private final List<SierraMovil> sierras;
    private final List<OrbeBotin> orbes;

    private Cofre cofre;
    private boolean visitada;
    private boolean limpia;
    private boolean bloqueada;
    private double fasePortal;

    public SalaMazmorra(int col, int fila, TipoSala tipo) {
        this.col = col;
        this.fila = fila;
        this.tipo = (tipo != null) ? tipo : TipoSala.COMBATE;
        this.puertas = EnumSet.noneOf(Direccion.class);
        this.obstaculosInteriores = new ArrayList<>();
        this.enemigos = new ArrayList<>();
        this.proyectiles = new ArrayList<>();
        this.sierras = new ArrayList<>();
        this.orbes = new ArrayList<>();
        this.cofre = null;
        this.visitada = false;
        this.limpia = (this.tipo == TipoSala.INICIO || this.tipo == TipoSala.COFRE);
        this.bloqueada = false;
        this.fasePortal = 0.0;
    }

    public int col() {
        return col;
    }

    public int fila() {
        return fila;
    }

    public TipoSala tipo() {
        return tipo;
    }

    public void conectar(Direccion dir) {
        if (dir != null) {
            puertas.add(dir);
        }
    }

    public boolean tienePuerta(Direccion dir) {
        return dir != null && puertas.contains(dir);
    }

    public Set<Direccion> puertasConectadas() {
        return Collections.unmodifiableSet(puertas);
    }

    public boolean visitada() {
        return visitada;
    }

    public void marcarVisitada() {
        this.visitada = true;
    }

    public void marcarVisitada(boolean valor) {
        this.visitada = valor;
    }

    public boolean limpia() {
        return limpia;
    }

    public void marcarLimpia(boolean valor) {
        this.limpia = valor;
        if (valor) {
            this.bloqueada = false;
            this.enemigos.clear();
        }
    }

    public boolean bloqueada() {
        return bloqueada;
    }

    public void entrarSala() {
        this.visitada = true;
        this.proyectiles.clear();
        if (!limpia && tieneEnemigosVivos()) {
            this.bloqueada = true;
        } else {
            this.limpia = true;
            this.bloqueada = false;
        }
    }

    public void agregarObstaculoInterior(Rectangle obstaculo) {
        if (obstaculo != null) {
            obstaculosInteriores.add(obstaculo);
        }
    }

    public List<Rectangle> obstaculosInteriores() {
        return obstaculosInteriores;
    }

    public List<Rectangle> murosPerimetralesYObstaculos() {
        List<Rectangle> muros = new ArrayList<>(12 + obstaculosInteriores.size());
        double ancho = ConstantesJuego.ANCHO_PANTALLA;
        double alto = ConstantesJuego.ALTO_PANTALLA;
        double g = ConstantesJuego.GROSOR_MURO;
        double p = ConstantesJuego.ANCHO_PUERTA;

        double xIzqPuerta = (ancho - p) / 2.0;
        double xDerPuerta = xIzqPuerta + p;
        double yArrPuerta = (alto - p) / 2.0;
        double yAbaPuerta = yArrPuerta + p;

        if (tienePuerta(Direccion.NORTE) && !bloqueada) {
            muros.add(new Rectangle(0.0, 0.0, xIzqPuerta, g));
            muros.add(new Rectangle(xDerPuerta, 0.0, ancho - xDerPuerta, g));
        } else {
            muros.add(new Rectangle(0.0, 0.0, ancho, g));
        }

        if (tienePuerta(Direccion.SUR) && !bloqueada) {
            muros.add(new Rectangle(0.0, alto - g, xIzqPuerta, g));
            muros.add(new Rectangle(xDerPuerta, alto - g, ancho - xDerPuerta, g));
        } else {
            muros.add(new Rectangle(0.0, alto - g, ancho, g));
        }

        if (tienePuerta(Direccion.OESTE) && !bloqueada) {
            muros.add(new Rectangle(0.0, 0.0, g, yArrPuerta));
            muros.add(new Rectangle(0.0, yAbaPuerta, g, alto - yAbaPuerta));
        } else {
            muros.add(new Rectangle(0.0, 0.0, g, alto));
        }

        if (tienePuerta(Direccion.ESTE) && !bloqueada) {
            muros.add(new Rectangle(ancho - g, 0.0, g, yArrPuerta));
            muros.add(new Rectangle(ancho - g, yAbaPuerta, g, alto - yAbaPuerta));
        } else {
            muros.add(new Rectangle(ancho - g, 0.0, g, alto));
        }

        muros.addAll(obstaculosInteriores);
        return muros;
    }

    public List<Enemigo> enemigos() {
        return enemigos;
    }

    public List<Proyectil> proyectiles() {
        return proyectiles;
    }

    public List<SierraMovil> sierras() {
        return sierras;
    }

    public List<OrbeBotin> orbes() {
        return orbes;
    }

    public Cofre cofre() {
        return cofre;
    }

    public void fijarCofre(Cofre cofre) {
        this.cofre = cofre;
    }

    public void actualizarCombateYSala(Caballero caballero, SpritesJuego sprites) {
        fasePortal += 0.09;

        for (SierraMovil sierra : sierras) {
            sierra.update();
            if (caballero != null
                    && caballero.estaVivo()
                    && Collision.overlaps(sierra.circulo(), caballero.circulo())) {
                caballero.recibirDano(1);
            }
        }

        List<Rectangle> muros = murosPerimetralesYObstaculos();

        Iterator<Enemigo> itPrevio = enemigos.iterator();
        while (itPrevio.hasNext()) {
            Enemigo enemigo = itPrevio.next();
            if (!enemigo.estaVivo()) {
                procesarBajaEnemigo(enemigo, caballero);
                itPrevio.remove();
            }
        }

        List<Proyectil> nuevosDisparos = new ArrayList<>();
        for (Enemigo enemigo : enemigos) {
            nuevosDisparos.addAll(enemigo.actualizarIA(caballero, muros, sprites));
            if (caballero != null
                    && caballero.estaVivo()
                    && Collision.overlaps(enemigo.circulo(), caballero.circulo())) {
                caballero.recibirDano(1);
            }
        }
        proyectiles.addAll(nuevosDisparos);

        Iterator<Proyectil> itProyectil = proyectiles.iterator();
        while (itProyectil.hasNext()) {
            Proyectil p = itProyectil.next();
            p.update(muros);
            if (!p.activo()) {
                itProyectil.remove();
                continue;
            }

            if (p.delJugador()) {
                for (Enemigo enemigo : enemigos) {
                    if (enemigo.estaVivo() && Collision.overlaps(p.circulo(), enemigo.circulo())) {
                        enemigo.recibirDano(p.dano());
                        p.desactivar();
                        itProyectil.remove();
                        break;
                    }
                }
            } else if (caballero != null
                    && caballero.estaVivo()
                    && Collision.overlaps(p.circulo(), caballero.circulo())) {
                caballero.recibirDano(p.dano());
                p.desactivar();
                itProyectil.remove();
            }
        }

        Iterator<Enemigo> itPosterior = enemigos.iterator();
        while (itPosterior.hasNext()) {
            Enemigo enemigo = itPosterior.next();
            if (!enemigo.estaVivo()) {
                procesarBajaEnemigo(enemigo, caballero);
                itPosterior.remove();
            }
        }

        Iterator<OrbeBotin> itOrbe = orbes.iterator();
        while (itOrbe.hasNext()) {
            OrbeBotin orbe = itOrbe.next();
            if (orbe.recolectado()) {
                itOrbe.remove();
                continue;
            }
            orbe.update(caballero);
            if (caballero != null
                    && caballero.estaVivo()
                    && Collision.overlaps(orbe.circulo(), caballero.circulo())) {
                caballero.aplicarBotin(orbe.tipo());
                orbe.marcarRecolectado();
                itOrbe.remove();
            }
        }

        if (!tieneEnemigosVivos()) {
            if (!limpia) {
                limpia = true;
                bloqueada = false;
                orbes.add(new OrbeBotin(
                        TipoBotin.ENERGIA,
                        ConstantesJuego.ANCHO_PANTALLA / 2.0,
                        ConstantesJuego.ALTO_PANTALLA / 2.0 + 36.0));
            } else {
                bloqueada = false;
            }
        }
    }

    private void procesarBajaEnemigo(Enemigo enemigo, Caballero caballero) {
        if (caballero != null) {
            caballero.registrarBaja();
        }
        orbes.add(new OrbeBotin(TipoBotin.ORO, enemigo.x() - 7.0, enemigo.y()));
        orbes.add(new OrbeBotin(TipoBotin.ENERGIA, enemigo.x() + 7.0, enemigo.y()));
        if (enemigo.tipo() == TipoEnemigo.JEFE_GUARDIAN) {
            orbes.add(new OrbeBotin(TipoBotin.POCION_VIDA, enemigo.x(), enemigo.y() - 10.0));
        }
    }

    private boolean tieneEnemigosVivos() {
        for (Enemigo e : enemigos) {
            if (e != null && e.estaVivo()) {
                return true;
            }
        }
        return false;
    }

    public boolean portalActivo() {
        return (tipo == TipoSala.PORTAL || tipo == TipoSala.JEFE) && limpia && !bloqueada;
    }

    public boolean intentarInteractuar(Caballero caballero) {
        if (caballero == null || !caballero.estaVivo()) {
            return false;
        }

        if (cofre != null && !cofre.abierto() && cofre.cercaDe(caballero)) {
            cofre.abrir().ifPresent(caballero::recogerArma);
            orbes.add(new OrbeBotin(TipoBotin.POCION_VIDA, cofre.x(), cofre.y() + 26.0));
            return false;
        }

        if (portalActivo()) {
            double cx = ConstantesJuego.ANCHO_PANTALLA / 2.0;
            double cy = ConstantesJuego.ALTO_PANTALLA / 2.0;
            if (Math.hypot(caballero.x() - cx, caballero.y() - cy) <= DISTANCIA_INTERACCION_PORTAL) {
                return true;
            }
        }
        return false;
    }

    public void drawContenido(GameCanvas canvas, SpritesJuego sprites) {
        drawContenido(canvas, sprites, null);
    }

    public void drawContenido(GameCanvas canvas, SpritesJuego sprites, Caballero caballero) {
        if (canvas == null) {
            return;
        }

        dibujarMurosYPuertas(canvas);
        dibujarObstaculosInteriores(canvas);

        if (portalActivo()) {
            dibujarPortal(canvas, sprites);
        }

        if (cofre != null) {
            cofre.draw(canvas, sprites);
        }

        for (SierraMovil sierra : sierras) {
            sierra.draw(canvas, sprites);
        }

        for (OrbeBotin orbe : orbes) {
            orbe.draw(canvas, sprites);
        }

        double refX = (caballero != null) ? caballero.x() : ConstantesJuego.ANCHO_PANTALLA / 2.0;
        double refY = (caballero != null) ? caballero.y() : ConstantesJuego.ALTO_PANTALLA / 2.0;
        Optional<Enemigo> blancoAutoAim = SistemaAutoAim.buscarObjetivoMasCercano(
                refX, refY, enemigos, obstaculosInteriores);
        if (blancoAutoAim.isPresent()) {
            Enemigo b = blancoAutoAim.get();
            double r = b.tipo().radio() + 5.0 + Math.sin(fasePortal * 2.0) * 2.0;
            canvas.setColor(COLOR_RETICULA_AUTOAIM);
            canvas.drawCircle(b.x(), b.y(), r);
        }

        for (Enemigo enemigo : enemigos) {
            enemigo.draw(canvas, sprites);
        }

        for (Proyectil proyectil : proyectiles) {
            proyectil.draw(canvas);
        }
    }

    private void dibujarMurosYPuertas(GameCanvas canvas) {
        double ancho = ConstantesJuego.ANCHO_PANTALLA;
        double alto = ConstantesJuego.ALTO_PANTALLA;
        double g = ConstantesJuego.GROSOR_MURO;
        double p = ConstantesJuego.ANCHO_PUERTA;
        double xIzq = (ancho - p) / 2.0;
        double yArr = (alto - p) / 2.0;

        for (Direccion dir : puertas) {
            canvas.setColor(COLOR_UMBRAL_ABIERTO);
            switch (dir) {
                case NORTE -> canvas.fillRectangle(xIzq, 0.0, p, g);
                case SUR -> canvas.fillRectangle(xIzq, alto - g, p, g);
                case OESTE -> canvas.fillRectangle(0.0, yArr, g, p);
                case ESTE -> canvas.fillRectangle(ancho - g, yArr, g, p);
            }
        }

        List<Rectangle> perimetrales = new ArrayList<>();
        if (tienePuerta(Direccion.NORTE)) {
            perimetrales.add(new Rectangle(0.0, 0.0, xIzq, g));
            perimetrales.add(new Rectangle(xIzq + p, 0.0, ancho - (xIzq + p), g));
        } else {
            perimetrales.add(new Rectangle(0.0, 0.0, ancho, g));
        }
        if (tienePuerta(Direccion.SUR)) {
            perimetrales.add(new Rectangle(0.0, alto - g, xIzq, g));
            perimetrales.add(new Rectangle(xIzq + p, alto - g, ancho - (xIzq + p), g));
        } else {
            perimetrales.add(new Rectangle(0.0, alto - g, ancho, g));
        }
        if (tienePuerta(Direccion.OESTE)) {
            perimetrales.add(new Rectangle(0.0, 0.0, g, yArr));
            perimetrales.add(new Rectangle(0.0, yArr + p, g, alto - (yArr + p)));
        } else {
            perimetrales.add(new Rectangle(0.0, 0.0, g, alto));
        }
        if (tienePuerta(Direccion.ESTE)) {
            perimetrales.add(new Rectangle(ancho - g, 0.0, g, yArr));
            perimetrales.add(new Rectangle(ancho - g, yArr + p, g, alto - (yArr + p)));
        } else {
            perimetrales.add(new Rectangle(ancho - g, 0.0, g, alto));
        }

        for (Rectangle m : perimetrales) {
            canvas.setColor(COLOR_MURO_BASE);
            canvas.fillRectangle(m.x(), m.y(), m.width(), m.height());
            canvas.setColor(COLOR_MURO_BISEL);
            canvas.drawRectangle(m.x() + 2.0, m.y() + 2.0, Math.max(2.0, m.width() - 4.0), Math.max(2.0, m.height() - 4.0));
            canvas.setColor(COLOR_MURO_BORDE);
            canvas.drawRectangle(m.x(), m.y(), m.width(), m.height());
        }

        if (bloqueada) {
            for (Direccion dir : puertas) {
                dibujarBarrotesPuerta(canvas, dir, ancho, alto, g, p, xIzq, yArr);
            }
        }
    }

    private void dibujarBarrotesPuerta(
            GameCanvas canvas,
            Direccion dir,
            double ancho,
            double alto,
            double g,
            double p,
            double xIzq,
            double yArr) {
        switch (dir) {
            case NORTE, SUR -> {
                double py = (dir == Direccion.NORTE) ? g - 10.0 : alto - g + 6.0;
                for (int i = 1; i <= 4; i++) {
                    double bx = xIzq + (p / 5.0) * i;
                    canvas.setColor(COLOR_BARROTE_LASER);
                    canvas.fillRectangle(bx - 3.0, (dir == Direccion.NORTE) ? 4.0 : alto - g + 4.0, 6.0, g - 8.0);
                }
                canvas.setColor(COLOR_BARROTE_NUCLEO);
                canvas.drawLine(xIzq, py, xIzq + p, py);
            }
            case OESTE, ESTE -> {
                double px = (dir == Direccion.OESTE) ? g - 10.0 : ancho - g + 6.0;
                for (int i = 1; i <= 4; i++) {
                    double by = yArr + (p / 5.0) * i;
                    canvas.setColor(COLOR_BARROTE_LASER);
                    canvas.fillRectangle((dir == Direccion.OESTE) ? 4.0 : ancho - g + 4.0, by - 3.0, g - 8.0, 6.0);
                }
                canvas.setColor(COLOR_BARROTE_NUCLEO);
                canvas.drawLine(px, yArr, px, yArr + p);
            }
        }
    }

    private void dibujarObstaculosInteriores(GameCanvas canvas) {
        for (Rectangle obs : obstaculosInteriores) {
            canvas.setColor(COLOR_PILAR);
            canvas.fillRectangle(obs.x(), obs.y(), obs.width(), obs.height());
            canvas.setColor(COLOR_MURO_BISEL);
            canvas.drawRectangle(obs.x() + 2.0, obs.y() + 2.0, obs.width() - 4.0, obs.height() - 4.0);
            canvas.setColor(COLOR_PILAR_RUNA);
            canvas.fillRectangle(
                    obs.x() + obs.width() / 2.0 - 4.0,
                    obs.y() + obs.height() / 2.0 - 4.0,
                    8.0,
                    8.0);
            canvas.setColor(COLOR_MURO_BORDE);
            canvas.drawRectangle(obs.x(), obs.y(), obs.width(), obs.height());
        }
    }

    private void dibujarPortal(GameCanvas canvas, SpritesJuego sprites) {
        double cx = ConstantesJuego.ANCHO_PANTALLA / 2.0;
        double cy = ConstantesJuego.ALTO_PANTALLA / 2.0;
        double pulso = Math.sin(fasePortal * 2.2) * 4.0;

        canvas.setColor(COLOR_PORTAL_EXTERIOR);
        canvas.drawCircle(cx, cy, 28.0 + pulso);
        canvas.setColor(COLOR_PORTAL_INTERIOR);
        canvas.drawCircle(cx, cy, 20.0 - pulso * 0.5);

        GameImage spritePortal = (sprites != null) ? sprites.portal() : null;
        if (spritePortal != null) {
            canvas.drawImageRotated(spritePortal, cx, cy, (fasePortal * 45.0) % 360.0);
        } else {
            canvas.setColor(COLOR_PORTAL_EXTERIOR);
            canvas.fillCircle(cx, cy, 22.0);
            canvas.setColor(COLOR_PORTAL_INTERIOR);
            canvas.fillCircle(cx, cy, 11.0);
        }
    }
}
