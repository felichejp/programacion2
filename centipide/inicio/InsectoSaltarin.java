package inicio;

import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class InsectoSaltarin extends EntidadMovil {
    private final GameImage sprite;
    private final List<Hongo> hongos;
    private Hongo hongoActual;
    private Hongo hongoObjetivo;
    private int framesDesdeSalto;

    public InsectoSaltarin(Hongo hongo, GameImage sprite, List<Hongo> hongos) {
        super(hongo.x(), hongo.y(), Configuraciones.Entidad.RADIO);
        this.hongoActual = hongo;
        this.sprite = sprite;
        this.hongos = hongos;
    }

    public Hongo hongoActual() { return hongoActual; }
    public boolean estaSaltando() { return hongoObjetivo != null; }

    private void escogerHongo() {
        List<Hongo> cercanos = new ArrayList<>();
        for (Hongo hongo : hongos) {
            if (hongo == hongoActual) continue;
            double dx = (hongo.x() - x()) / Configuraciones.Entidad.DIAMETRO;
            double dy = (hongo.y() - y()) / Configuraciones.Entidad.DIAMETRO;
            if (Math.hypot(dx, dy) <= Configuraciones.InsectoSaltarin.RADIO_BUSQUEDA_CELDAS) {
                cercanos.add(hongo);
            }
        }
        if (!cercanos.isEmpty()) {
            hongoObjetivo = cercanos.get(ThreadLocalRandom.current().nextInt(cercanos.size()));
            hongoActual = null;
        }
    }

    private void saltar() {
        if (hongoObjetivo == null) return;
        double dx = hongoObjetivo.x() - x();
        double dy = hongoObjetivo.y() - y();
        double distancia = Math.hypot(dx, dy);
        double paso = Configuraciones.InsectoSaltarin.VELOCIDAD;
        if (distancia <= paso) {
            fijarPosicion(hongoObjetivo.x(), hongoObjetivo.y());
            hongoActual = hongoObjetivo;
            hongoObjetivo = null;
            return;
        }
        desplazar(dx / distancia * paso, dy / distancia * paso);
    }

    @Override
    public void update() {
        if (hongoObjetivo != null) {
            saltar();
            return;
        }

        if (hongoActual == null) return;
        framesDesdeSalto++;
        if (framesDesdeSalto < Configuraciones.InsectoSaltarin.INTERVALO_SALTO_FRAMES) return;
        framesDesdeSalto = 0;
        escogerHongo();
        saltar();
    }

    @Override
    public void draw(GameCanvas canvas) {
        dibujarCentrada(canvas, sprite);
    }
}
