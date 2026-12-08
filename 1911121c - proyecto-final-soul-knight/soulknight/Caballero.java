package soulknight;

import gamelab.geometry.Circle;
import gamelab.geometry.Collision;
import gamelab.geometry.Rectangle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.ArrayList;
import java.util.List;

public final class Caballero {

    private static final Color COLOR_SOMBRA = new Color(18, 20, 30);
    private static final Color COLOR_CAPA = new Color(195, 40, 55);
    private static final Color COLOR_ARMADURA = new Color(195, 208, 225);
    private static final Color COLOR_VISOR = new Color(40, 220, 245);
    private static final Color COLOR_AURA_ESCUDO = new Color(80, 210, 255);
    private static final Color COLOR_AURA_DOBLE = new Color(255, 205, 65);
    private static final Color COLOR_ARMA_RESPALDO = new Color(130, 145, 165);

    private double x;
    private double y;
    private double dirMiradaX;
    private double dirMiradaY;
    private int hp;
    private int escudo;
    private int framesSinDano;
    private int framesInvulnerabilidad;
    private int energia;
    private int oro;
    private TipoArma armaPrimaria;
    private TipoArma armaSecundaria;
    private int indiceArmaActiva;
    private int enfriamientoDisparo;
    private int framesDobleArma;
    private int enfriamientoHabilidad;
    private int enemigosDerrotados;
    private int contadorDisparos;
    private double faseAnimacion;

    public Caballero(double x, double y) {
        this.x = x;
        this.y = y;
        this.dirMiradaX = 1.0;
        this.dirMiradaY = 0.0;
        this.hp = ConstantesJuego.HP_MAX_CABALLERO;
        this.escudo = ConstantesJuego.ESCUDO_MAX_CABALLERO;
        this.framesSinDano = 0;
        this.framesInvulnerabilidad = 0;
        this.energia = ConstantesJuego.ENERGIA_MAX_CABALLERO;
        this.oro = 0;
        this.armaPrimaria = TipoArma.PISTOLA_GUARDIA;
        this.armaSecundaria = null;
        this.indiceArmaActiva = 0;
        this.enfriamientoDisparo = 0;
        this.framesDobleArma = 0;
        this.enfriamientoHabilidad = 0;
        this.enemigosDerrotados = 0;
        this.contadorDisparos = 0;
        this.faseAnimacion = 0.0;
    }

    public void mover(int ejeX, int ejeY, List<Rectangle> muros) {
        if (!estaVivo() || (ejeX == 0 && ejeY == 0)) {
            return;
        }

        double magnitud = Math.hypot(ejeX, ejeY);
        double nx = ejeX / magnitud;
        double ny = ejeY / magnitud;

        this.dirMiradaX = nx;
        this.dirMiradaY = ny;
        this.faseAnimacion += 0.28;

        double dx = nx * ConstantesJuego.RAPIDEZ_CABALLERO;
        double dy = ny * ConstantesJuego.RAPIDEZ_CABALLERO;

        this.x = resolverEje(this.x, dx, true, muros);
        this.y = resolverEje(this.y, dy, false, muros);
    }

    private double resolverEje(double actual, double delta, boolean esEjeX, List<Rectangle> muros) {
        double candidato = actual + delta;
        if (!colisionaEn(esEjeX ? candidato : this.x, esEjeX ? this.y : candidato, muros)) {
            return candidato;
        }
        double paso = delta * 0.5;
        double mejor = actual;
        for (int i = 0; i < 5; i++) {
            double prueba = mejor + paso;
            if (!colisionaEn(esEjeX ? prueba : this.x, esEjeX ? this.y : prueba, muros)) {
                mejor = prueba;
            }
            paso *= 0.5;
        }
        return mejor;
    }

    private boolean colisionaEn(double cx, double cy, List<Rectangle> muros) {
        if (muros == null || muros.isEmpty()) {
            return false;
        }
        Circle hitbox = new Circle(cx, cy, ConstantesJuego.RADIO_CABALLERO);
        for (Rectangle muro : muros) {
            if (muro != null && Collision.overlaps(hitbox, muro)) {
                return true;
            }
        }
        return false;
    }

    public void actualizarTimers() {
        faseAnimacion += 0.08;
        if (framesInvulnerabilidad > 0) {
            framesInvulnerabilidad--;
        }
        if (enfriamientoDisparo > 0) {
            enfriamientoDisparo--;
        }
        if (framesDobleArma > 0) {
            framesDobleArma--;
        }
        if (enfriamientoHabilidad > 0) {
            enfriamientoHabilidad--;
        }
        if (estaVivo()) {
            framesSinDano++;
            if (framesSinDano >= ConstantesJuego.FRAMES_REGEN_ESCUDO_ESPERA) {
                int desdeEspera = framesSinDano - ConstantesJuego.FRAMES_REGEN_ESCUDO_ESPERA;
                if (desdeEspera % ConstantesJuego.FRAMES_REGEN_ESCUDO_INTERVALO == 0
                        && escudo < ConstantesJuego.ESCUDO_MAX_CABALLERO) {
                    escudo++;
                }
            }
        }
    }

    public boolean recibirDano(int cantidad) {
        if (cantidad <= 0 || !estaVivo() || framesInvulnerabilidad > 0) {
            return false;
        }
        framesSinDano = 0;
        framesInvulnerabilidad = ConstantesJuego.FRAMES_INVULNERABILIDAD_DANO;

        int absorbido = Math.min(escudo, cantidad);
        escudo -= absorbido;
        int restante = cantidad - absorbido;
        if (restante > 0) {
            hp = Math.max(0, hp - restante);
        }
        return true;
    }

    public boolean activarDobleArma() {
        if (!estaVivo() || framesDobleArma > 0 || enfriamientoHabilidad > 0) {
            return false;
        }
        framesDobleArma = ConstantesJuego.DURACION_DOBLE_ARMA;
        enfriamientoHabilidad = ConstantesJuego.ENFRIAMIENTO_DOBLE_ARMA;
        return true;
    }

    public void alternarArma() {
        if (armaSecundaria != null) {
            indiceArmaActiva = (indiceArmaActiva == 0) ? 1 : 0;
        }
    }

    public void recogerArma(TipoArma nueva) {
        if (nueva == null) {
            return;
        }
        if (armaSecundaria == null) {
            armaSecundaria = nueva;
            indiceArmaActiva = 1;
        } else if (indiceArmaActiva == 0) {
            armaPrimaria = nueva;
        } else {
            armaSecundaria = nueva;
        }
    }

    public void aplicarBotin(TipoBotin tipo) {
        if (tipo == null || !estaVivo()) {
            return;
        }
        switch (tipo) {
            case ORO -> oro += tipo.cantidad();
            case ENERGIA -> energia = Math.min(
                    ConstantesJuego.ENERGIA_MAX_CABALLERO, energia + tipo.cantidad());
            case POCION_VIDA -> hp = Math.min(
                    ConstantesJuego.HP_MAX_CABALLERO, hp + tipo.cantidad());
        }
    }

    public void restaurarEstado(
            double x,
            double y,
            int hp,
            int escudo,
            int framesSinDano,
            int energia,
            int oro,
            TipoArma arma1,
            TipoArma arma2,
            int indiceActiva,
            int framesDobleArma,
            int enfriamientoHab,
            int derrotados) {
        restaurarEstado(
                x,
                y,
                1.0,
                0.0,
                hp,
                escudo,
                framesSinDano,
                energia,
                oro,
                arma1,
                arma2,
                indiceActiva,
                framesDobleArma,
                enfriamientoHab,
                derrotados);
    }

    public void restaurarEstado(
            double x,
            double y,
            double dirX,
            double dirY,
            int hp,
            int escudo,
            int framesSinDano,
            int energia,
            int oro,
            TipoArma arma1,
            TipoArma arma2,
            int indiceActiva,
            int framesDobleArma,
            int enfriamientoHab,
            int derrotados) {
        this.x = x;
        this.y = y;
        double mag = Math.hypot(dirX, dirY);
        if (mag > 1e-9 && !Double.isNaN(mag)) {
            this.dirMiradaX = dirX / mag;
            this.dirMiradaY = dirY / mag;
        } else {
            this.dirMiradaX = 1.0;
            this.dirMiradaY = 0.0;
        }
        this.hp = Math.max(0, Math.min(ConstantesJuego.HP_MAX_CABALLERO, hp));
        this.escudo = Math.max(0, Math.min(ConstantesJuego.ESCUDO_MAX_CABALLERO, escudo));
        this.framesSinDano = Math.max(0, framesSinDano);
        this.framesInvulnerabilidad = 0;
        this.energia = Math.max(0, Math.min(ConstantesJuego.ENERGIA_MAX_CABALLERO, energia));
        this.oro = Math.max(0, oro);
        this.armaPrimaria = (arma1 != null) ? arma1 : TipoArma.PISTOLA_GUARDIA;
        this.armaSecundaria = arma2;
        this.indiceArmaActiva = (indiceActiva == 1 && arma2 != null) ? 1 : 0;
        this.enfriamientoDisparo = 0;
        this.framesDobleArma = Math.max(0, framesDobleArma);
        this.enfriamientoHabilidad = Math.max(0, enfriamientoHab);
        this.enemigosDerrotados = Math.max(0, derrotados);
    }

    public void registrarBaja() {
        enemigosDerrotados++;
    }

    public void fijarApuntado(double dx, double dy) {
        double mag = Math.hypot(dx, dy);
        if (mag > 1e-9 && !Double.isNaN(mag)) {
            this.dirMiradaX = dx / mag;
            this.dirMiradaY = dy / mag;
        }
    }

    public List<Proyectil> intentarDisparar(double dirX, double dirY, SpritesJuego sprites) {
        if (!estaVivo() || enfriamientoDisparo > 0) {
            return List.of();
        }
        TipoArma arma = armaActiva();
        if (energia < arma.costoEnergia()) {
            return List.of();
        }

        double nx = dirX;
        double ny = dirY;
        double mag = Math.hypot(nx, ny);
        if (mag <= 1e-9 || Double.isNaN(mag)) {
            nx = dirMiradaX;
            ny = dirMiradaY;
            mag = Math.hypot(nx, ny);
            if (mag <= 1e-9 || Double.isNaN(mag)) {
                nx = 1.0;
                ny = 0.0;
                mag = 1.0;
            }
        }
        nx /= mag;
        ny /= mag;
        fijarApuntado(nx, ny);

        energia -= arma.costoEnergia();
        enfriamientoDisparo = arma.cadenciaFrames();
        contadorDisparos++;

        GameImage spriteBala = (sprites != null) ? sprites.balaJugador() : null;
        List<Proyectil> generados = new ArrayList<>();

        if (dobleArmaActiva()) {
            double perpX = -ny * 5.5;
            double perpY = nx * 5.5;
            generarRafaga(generados, arma, x + perpX, y + perpY, nx, ny, spriteBala);
            generarRafaga(generados, arma, x - perpX, y - perpY, nx, ny, spriteBala);
        } else {
            generarRafaga(generados, arma, x, y, nx, ny, spriteBala);
        }
        return generados;
    }

    private void generarRafaga(
            List<Proyectil> destino,
            TipoArma arma,
            double origenX,
            double origenY,
            double nx,
            double ny,
            GameImage spriteBala) {
        double anguloBase = Math.atan2(ny, nx);
        int cantidad = arma.proyectilesPorDisparo();

        if (cantidad <= 1) {
            double desvioRad = 0.0;
            if (arma.dispersionGrados() > 0.0) {
                desvioRad = Math.sin(contadorDisparos * 1.7)
                        * Math.toRadians(arma.dispersionGrados() * 0.5);
            }
            double angulo = anguloBase + desvioRad;
            double vx = Math.cos(angulo) * arma.rapidezProyectil();
            double vy = Math.sin(angulo) * arma.rapidezProyectil();
            destino.add(new Proyectil(
                    origenX, origenY, vx, vy, arma.radioProyectil(), arma.dano(), true, spriteBala));
            return;
        }

        for (int i = 0; i < cantidad; i++) {
            double fraccion = (i / (double) (cantidad - 1)) - 0.5;
            double angulo = anguloBase + Math.toRadians(fraccion * arma.dispersionGrados());
            double vx = Math.cos(angulo) * arma.rapidezProyectil();
            double vy = Math.sin(angulo) * arma.rapidezProyectil();
            destino.add(new Proyectil(
                    origenX, origenY, vx, vy, arma.radioProyectil(), arma.dano(), true, spriteBala));
        }
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double dirMiradaX() {
        return dirMiradaX;
    }

    public double dirMiradaY() {
        return dirMiradaY;
    }

    public double anguloArmaGrados() {
        return Math.toDegrees(Math.atan2(dirMiradaY, dirMiradaX));
    }

    public int hp() {
        return hp;
    }

    public int escudo() {
        return escudo;
    }

    public int framesSinDano() {
        return framesSinDano;
    }

    public int framesInvulnerabilidad() {
        return framesInvulnerabilidad;
    }

    public int energia() {
        return energia;
    }

    public int oro() {
        return oro;
    }

    public TipoArma armaActiva() {
        return (indiceArmaActiva == 1 && armaSecundaria != null) ? armaSecundaria : armaPrimaria;
    }

    public TipoArma armaPrimaria() {
        return armaPrimaria;
    }

    public TipoArma armaSecundaria() {
        return armaSecundaria;
    }

    public int indiceArmaActiva() {
        return indiceArmaActiva;
    }

    public boolean dobleArmaActiva() {
        return framesDobleArma > 0;
    }

    public int framesDobleArma() {
        return framesDobleArma;
    }

    public int enfriamientoHabilidad() {
        return enfriamientoHabilidad;
    }

    public int enemigosDerrotados() {
        return enemigosDerrotados;
    }

    public boolean estaVivo() {
        return hp > 0;
    }

    public Circle circulo() {
        return new Circle(x, y, ConstantesJuego.RADIO_CABALLERO);
    }

    public void draw(GameCanvas canvas, SpritesJuego sprites) {
        if (canvas == null || !estaVivo()) {
            return;
        }
        if (framesInvulnerabilidad > 0 && (framesInvulnerabilidad / 3) % 2 == 1) {
            return;
        }

        double reboteY = Math.sin(faseAnimacion) * 1.5;

        canvas.setColor(COLOR_SOMBRA);
        canvas.fillCircle(x, y + ConstantesJuego.RADIO_CABALLERO - 2.0, ConstantesJuego.RADIO_CABALLERO * 0.85);

        if (dobleArmaActiva()) {
            canvas.setColor(COLOR_AURA_DOBLE);
            canvas.drawCircle(x, y, ConstantesJuego.RADIO_CABALLERO + 6.0);
        }
        if (escudo > 0) {
            canvas.setColor(COLOR_AURA_ESCUDO);
            canvas.drawCircle(x, y, ConstantesJuego.RADIO_CABALLERO + 3.0);
        }

        GameImage spriteCaballero = (sprites != null) ? sprites.caballero() : null;
        if (spriteCaballero != null) {
            canvas.drawImage(
                    spriteCaballero,
                    x - spriteCaballero.width() / 2.0,
                    y - spriteCaballero.height() / 2.0 + reboteY);
        } else {
            canvas.setColor(COLOR_CAPA);
            canvas.fillCircle(x - dirMiradaX * 4.0, y + 3.0 + reboteY, ConstantesJuego.RADIO_CABALLERO * 0.9);
            canvas.setColor(COLOR_ARMADURA);
            canvas.fillCircle(x, y + reboteY, ConstantesJuego.RADIO_CABALLERO * 0.85);
            canvas.setColor(COLOR_VISOR);
            canvas.fillRectangle(x + dirMiradaX * 3.0 - 5.0, y - 3.0 + reboteY, 10.0, 4.0);
        }

        dibujarArma(canvas, sprites, x + dirMiradaX * 14.0, y + dirMiradaY * 14.0 + 2.0);
        if (dobleArmaActiva()) {
            double perpX = -dirMiradaY * 9.0;
            double perpY = dirMiradaX * 9.0;
            dibujarArma(canvas, sprites, x + dirMiradaX * 13.0 + perpX, y + dirMiradaY * 13.0 + perpY);
        }
    }

    private void dibujarArma(GameCanvas canvas, SpritesJuego sprites, double wx, double wy) {
        GameImage spriteArma = (sprites != null) ? sprites.spriteArma(armaActiva()) : null;
        if (spriteArma != null) {
            canvas.drawImageRotated(spriteArma, wx, wy, anguloArmaGrados());
        } else {
            canvas.setColor(COLOR_ARMA_RESPALDO);
            canvas.drawLine(x, y, wx + dirMiradaX * 8.0, wy + dirMiradaY * 8.0);
        }
    }
}
