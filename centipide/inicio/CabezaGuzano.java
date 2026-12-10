package inicio;

import gamelab.graphics.GameImage;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class CabezaGuzano extends Guzano {
    private boolean direccionHorizontal;
    private boolean direccionVertical;
    private boolean bajadaPendiente;
    private boolean congelada;
    private double velocidad = Configuraciones.Guzano.VELOCIDAD_MINIMA;

    public CabezaGuzano(double x, double y, List<Hongo> hongos,
                        List<Guzano> nodosCuerpo, GameImage sprite) {
        super(x, y, nodosCuerpo, hongos, sprite);
        fijarAnterior(null);
        fijarSiguiente(null);
        if (!nodosCuerpo.contains(this)) nodosCuerpo.add(this);
    }

    public CabezaGuzano(double x, double y, GameImage sprite) {
        this(x, y, new java.util.ArrayList<>(), new java.util.ArrayList<>(), sprite);
    }

    public int direccionHorizontal() { return direccionHorizontal ? 1 : -1; }
    public int direccionVertical() { return direccionVertical ? 1 : 0; }
    public boolean congelada() { return congelada; }

    public void fijarVelocidad(double velocidad) {
        this.velocidad = Math.max(0.0, velocidad);
    }

    public void fijarDireccionHorizontal() {
        direccionHorizontal = !direccionHorizontal;
    }

    public void fijarDireccionHorizontal(int direccion) {
        direccionHorizontal = direccion >= 0;
    }

    public void fijarDireccionVertical() {
        direccionVertical = !direccionVertical;
    }

    public boolean centroCelda() {
        return estaEnCentro(x()) && estaEnCentro(y());
    }

    private boolean estaEnCentro(double coordenada) {
        double paso = Configuraciones.Entidad.DIAMETRO;
        double desdeCentroInicial = coordenada - Configuraciones.Entidad.RADIO;
        double diferencia = desdeCentroInicial - Math.rint(desdeCentroInicial / paso) * paso;
        return Math.abs(diferencia) < 0.01;
    }

    private boolean direccion(int llamada) {
        if (congelada || !centroCelda()) return !congelada;

        if (bajadaPendiente) {
            bajadaPendiente = false;
            direccionVertical = false;
            fijarDireccionHorizontal();
            return true;
        }
        if (direccionVertical) return intentarBajar();

        if (llamada < 2) {
            double siguienteX = x() + direccionHorizontal() * Configuraciones.Entidad.DIAMETRO;
            if (celdaLibre(siguienteX, y())) return true;
            fijarDireccionHorizontal();
            return direccion(llamada + 1);
        }

        direccionVertical = true;
        return intentarBajar();
    }

    private void movimientoCabeza() {
        double dx = direccionVertical ? 0.0 : direccionHorizontal();
        double dy = direccionVertical ? 1.0 : 0.0;
        double destinoX = dx == 0.0 ? x() : siguienteCentro(x(), (int) dx);
        double destinoY = dy == 0.0 ? y() : siguienteCentro(y(), (int) dy);
        double distancia = Math.hypot(destinoX - x(), destinoY - y());
        if (distancia <= velocidad + 0.001) {
            fijarPosicion(destinoX, destinoY);
            if (direccionVertical) bajadaPendiente = true;
            return;
        }
        if (distancia > 0.0) fijarPosicion(x() + dx * velocidad, y() + dy * velocidad);
    }

    private double siguienteCentro(double coordenada, int direccion) {
        double base = Configuraciones.Entidad.RADIO;
        double diametro = Configuraciones.Entidad.DIAMETRO;
        double indice = (coordenada - base) / diametro;
        double proximoIndice = direccion > 0 ? Math.floor(indice + 1e-9) + 1.0
                : Math.ceil(indice - 1e-9) - 1.0;
        return base + proximoIndice * diametro;
    }

    private void movimientoCuerpo() {
        Guzano cola = this;
        while (cola.siguiente() != null) cola = cola.siguiente();
        Guzano anterior;
        while ((anterior = cola.anterior()) != null) {
            cola.fijarPosicion(anterior.x(), anterior.y());
            cola = anterior;
        }
    }

    public Guzano dividirGuzano(Guzano impacto) {
        if (impacto == null || impacto.lider() != this) return null;
        Guzano anterior = impacto.anterior();
        Guzano siguiente = impacto.siguiente();

        if (impacto == this) {
            fijarSiguiente(null);
            nodosCuerpo.remove(this);
            if (siguiente != null) {
                siguiente.fijarAnterior(null);
                nodosCuerpo.remove(siguiente);
            }
            return siguiente;
        }

        if (anterior == this) {
            fijarSiguiente(siguiente);
            if (siguiente != null) siguiente.fijarAnterior(this);
            nodosCuerpo.remove(impacto);
            impacto.fijarAnterior(null);
            impacto.fijarSiguiente(null);
            return null;
        }

        if (anterior != null) {
            Guzano anteriorDelAnterior = anterior.anterior();
            if (anteriorDelAnterior != null) anteriorDelAnterior.fijarSiguiente(null);
            anterior.fijarAnterior(null);
            anterior.fijarSiguiente(siguiente);
            if (siguiente != null) siguiente.fijarAnterior(anterior);
            nodosCuerpo.remove(anterior);
        }
        impacto.fijarAnterior(null);
        impacto.fijarSiguiente(null);
        nodosCuerpo.remove(impacto);
        return anterior;
    }

    public void crearFila(int longitud, GameImage spriteCuerpo) {
        double yCuerpo = y();
        Guzano anterior = this;
        for (int i = 0; i < longitud; i++) {
            yCuerpo -= Configuraciones.Entidad.DIAMETRO;
            CuerpoGuzano cuerpo = new CuerpoGuzano(x(), yCuerpo, anterior, spriteCuerpo);
            anterior.fijarSiguiente(cuerpo);
            anterior = cuerpo;
        }
    }

    public void adoptarCadena(Guzano primero) {
        fijarSiguiente(primero);
        Guzano anterior = this;
        for (Guzano nodo = primero; nodo != null; nodo = nodo.siguiente()) {
            nodo.fijarAnterior(anterior);
            if (!nodosCuerpo.contains(nodo)) nodosCuerpo.add(nodo);
            anterior = nodo;
        }
    }

    private boolean intentarBajar() {
        double abajoY = y() + Configuraciones.Entidad.DIAMETRO;
        if (!dentroDePantalla(x(), abajoY)) {
            boolean izquierdaLibre = dentroDePantalla(x() - Configuraciones.Entidad.DIAMETRO, y())
                    && celdaLibre(x() - Configuraciones.Entidad.DIAMETRO, y());
            boolean derechaLibre = dentroDePantalla(x() + Configuraciones.Entidad.DIAMETRO, y())
                    && celdaLibre(x() + Configuraciones.Entidad.DIAMETRO, y());
            if (!izquierdaLibre && !derechaLibre) congelada = true;
            direccionVertical = false;
            if (izquierdaLibre || derechaLibre) {
                direccionHorizontal = derechaLibre;
                return true;
            }
            return false;
        }

        if (BuscadorColisiones.hayGuzanoEnCelda(x(), abajoY, nodosCuerpo, this)) return false;
        Hongo hongoAbajo = BuscadorColisiones.buscarHongoEnCelda(x(), abajoY, hongos);
        if (hongoAbajo != null) hongos.remove(hongoAbajo);
        bajadaPendiente = true;
        return true;
    }

    private boolean celdaLibre(double candidatoX, double candidatoY) {
        if (!dentroDePantalla(candidatoX, candidatoY)) return false;
        if (BuscadorColisiones.buscarHongoEnCelda(candidatoX, candidatoY, hongos) != null) return false;
        return !BuscadorColisiones.hayGuzanoEnCelda(candidatoX, candidatoY, nodosCuerpo, this);
    }

    private boolean dentroDePantalla(double candidatoX, double candidatoY) {
        return candidatoX >= radio() && candidatoX <= Configuraciones.Juego.ANCHO - radio()
                && candidatoY >= radio() && candidatoY <= Configuraciones.Juego.ALTO - radio();
    }

    public static int direccionInicialAleatoria() {
        return ThreadLocalRandom.current().nextBoolean() ? -1 : 1;
    }

    public static CabezaGuzano crearFila(double x, double y, int cantidad,
                                         GameImage spriteCabeza, GameImage spriteCuerpo,
                                         int direccion, List<Hongo> hongos, List<Guzano> nodos) {
        CabezaGuzano cabeza = new CabezaGuzano(x, y, hongos, nodos, spriteCabeza);
        cabeza.fijarDireccionHorizontal(direccion);
        cabeza.crearFila(Math.max(0, cantidad - 1), spriteCuerpo);
        return cabeza;
    }

    @Override
    public void update() {
        if (congelada || !direccion(0)) return;
        movimientoCuerpo();
        movimientoCabeza();
    }
}