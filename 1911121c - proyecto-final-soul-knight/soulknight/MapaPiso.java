package soulknight;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MapaPiso {

    private final int numeroPiso;
    private final long semilla;
    private final Map<String, SalaMazmorra> salasPorClave;
    private int colActual;
    private int filaActual;
    private int enfriamientoPuerta;

    public MapaPiso(
            int numeroPiso,
            long semilla,
            Map<String, SalaMazmorra> salasPorClave,
            int colActual,
            int filaActual) {
        this.numeroPiso = Math.max(1, numeroPiso);
        this.semilla = semilla;
        this.salasPorClave = new LinkedHashMap<>();
        if (salasPorClave != null) {
            this.salasPorClave.putAll(salasPorClave);
        }
        this.colActual = colActual;
        this.filaActual = filaActual;
        this.enfriamientoPuerta = 0;
    }

    public static String clave(int col, int fila) {
        return col + "," + fila;
    }

    public SalaMazmorra salaActual() {
        return salasPorClave.get(clave(colActual, filaActual));
    }

    public List<SalaMazmorra> todasLasSalas() {
        return Collections.unmodifiableList(new ArrayList<>(salasPorClave.values()));
    }

    public SalaMazmorra obtenerSala(int col, int fila) {
        return salasPorClave.get(clave(col, fila));
    }

    public int numeroPiso() {
        return numeroPiso;
    }

    public long semilla() {
        return semilla;
    }

    public int colActual() {
        return colActual;
    }

    public int filaActual() {
        return filaActual;
    }

    public void fijarSalaActual(int col, int fila) {
        if (salasPorClave.containsKey(clave(col, fila))) {
            this.colActual = col;
            this.filaActual = fila;
        }
    }

    public boolean actualizarTransicionPuertas(Caballero caballero) {
        if (caballero == null || !caballero.estaVivo()) {
            return false;
        }
        if (enfriamientoPuerta > 0) {
            enfriamientoPuerta--;
            return false;
        }

        SalaMazmorra actual = salaActual();
        if (actual == null || actual.bloqueada()) {
            return false;
        }

        Direccion dirCruzada = detectarPuertaCruzada(actual, caballero);
        if (dirCruzada == null) {
            return false;
        }

        int nuevaCol = colActual + dirCruzada.dx();
        int nuevaFila = filaActual + dirCruzada.dy();
        SalaMazmorra destino = obtenerSala(nuevaCol, nuevaFila);
        if (destino == null) {
            return false;
        }

        actual.proyectiles().clear();
        this.colActual = nuevaCol;
        this.filaActual = nuevaFila;

        double ancho = ConstantesJuego.ANCHO_PANTALLA;
        double alto = ConstantesJuego.ALTO_PANTALLA;
        double g = ConstantesJuego.GROSOR_MURO;
        double margen = ConstantesJuego.MARGEN_APARICION_PUERTA;

        double nuevoX = ancho / 2.0;
        double nuevoY = alto / 2.0;
        switch (dirCruzada.opuesta()) {
            case OESTE -> {
                nuevoX = g + margen;
                nuevoY = alto / 2.0;
            }
            case ESTE -> {
                nuevoX = ancho - g - margen;
                nuevoY = alto / 2.0;
            }
            case NORTE -> {
                nuevoX = ancho / 2.0;
                nuevoY = g + margen;
            }
            case SUR -> {
                nuevoX = ancho / 2.0;
                nuevoY = alto - g - margen;
            }
        }

        caballero.restaurarEstado(
                nuevoX,
                nuevoY,
                caballero.dirMiradaX(),
                caballero.dirMiradaY(),
                caballero.hp(),
                caballero.escudo(),
                caballero.framesSinDano(),
                caballero.energia(),
                caballero.oro(),
                caballero.armaPrimaria(),
                caballero.armaSecundaria(),
                caballero.indiceArmaActiva(),
                caballero.framesDobleArma(),
                caballero.enfriamientoHabilidad(),
                caballero.enemigosDerrotados());

        this.enfriamientoPuerta = ConstantesJuego.FRAMES_ENFRIAMIENTO_PUERTA;
        destino.entrarSala();
        return true;
    }

    private Direccion detectarPuertaCruzada(SalaMazmorra sala, Caballero caballero) {
        double ancho = ConstantesJuego.ANCHO_PANTALLA;
        double alto = ConstantesJuego.ALTO_PANTALLA;
        double g = ConstantesJuego.GROSOR_MURO;
        double mediaPuerta = ConstantesJuego.ANCHO_PUERTA / 2.0;
        double cx = ancho / 2.0;
        double cy = alto / 2.0;

        if (sala.tienePuerta(Direccion.NORTE)
                && Math.abs(caballero.x() - cx) <= mediaPuerta
                && caballero.y() <= g + 4.0) {
            return Direccion.NORTE;
        }
        if (sala.tienePuerta(Direccion.SUR)
                && Math.abs(caballero.x() - cx) <= mediaPuerta
                && caballero.y() >= alto - g - 4.0) {
            return Direccion.SUR;
        }
        if (sala.tienePuerta(Direccion.OESTE)
                && Math.abs(caballero.y() - cy) <= mediaPuerta
                && caballero.x() <= g + 4.0) {
            return Direccion.OESTE;
        }
        if (sala.tienePuerta(Direccion.ESTE)
                && Math.abs(caballero.y() - cy) <= mediaPuerta
                && caballero.x() >= ancho - g - 4.0) {
            return Direccion.ESTE;
        }
        return null;
    }
}
