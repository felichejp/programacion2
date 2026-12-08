package soulknight;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class FondoMazmorra {

    private static final int TOTAL_PARTICULAS = 30;
    private static final double PASO_LOSA = 64.0;
    private static final double PASO_CORRIENTE = 64.0;

    private static final Color PIEDRA_BASE_NORMAL = new Color(20, 22, 34);
    private static final Color LOSA_PAR_NORMAL = new Color(28, 31, 46);
    private static final Color LOSA_IMPAR_NORMAL = new Color(24, 27, 40);
    private static final Color JUNTA_LOSA_NORMAL = new Color(15, 17, 26);
    private static final Color BISEL_LOSA_NORMAL = new Color(36, 40, 58);

    private static final Color PIEDRA_BASE_JEFE = new Color(28, 18, 28);
    private static final Color LOSA_PAR_JEFE = new Color(38, 24, 38);
    private static final Color LOSA_IMPAR_JEFE = new Color(32, 20, 33);
    private static final Color JUNTA_LOSA_JEFE = new Color(19, 11, 20);
    private static final Color BISEL_LOSA_JEFE = new Color(52, 32, 52);

    private static final Color CANAL_BORDE = new Color(14, 12, 22);
    private static final Color CANAL_RUNICO_OSCURO = new Color(74, 32, 132);
    private static final Color CANAL_RUNICO_MEDIO = new Color(138, 64, 220);
    private static final Color CANAL_RUNICO_BRILLO = new Color(110, 228, 255);

    private static final Color CANAL_MAGMA_OSCURO = new Color(118, 24, 48);
    private static final Color CANAL_MAGMA_MEDIO = new Color(212, 54, 82);
    private static final Color CANAL_MAGMA_BRILLO = new Color(255, 178, 76);

    private static final Color SOPORTE_ANTORCHA = new Color(76, 62, 54);

    private final List<ParticulaAmbiente> particulas;
    private final List<ParticulaAmbiente> vistaParticulas;
    private double offsetCorriente;
    private double faseAntorcha;

    public FondoMazmorra() {
        this.offsetCorriente = 0.0;
        this.faseAntorcha = 0.0;
        List<ParticulaAmbiente> lista = new ArrayList<>(TOTAL_PARTICULAS);
        Color[] paleta = new Color[] {
            new Color(168, 96, 255),
            new Color(92, 220, 255),
            new Color(236, 120, 255),
            new Color(255, 186, 88)
        };
        double margenX = ConstantesJuego.GROSOR_MURO + 24.0;
        double anchoUtil = ConstantesJuego.ANCHO_PANTALLA - 2.0 * margenX;
        for (int i = 0; i < TOTAL_PARTICULAS; i++) {
            double fraccionX = ((i * 37) % TOTAL_PARTICULAS) / (double) TOTAL_PARTICULAS;
            double xBase = margenX + fraccionX * anchoUtil + (i % 3) * 7.0;
            double yInicial = 18.0 + ((i * 53) % (ConstantesJuego.ALTO_PANTALLA - 36));
            double vy = 0.55 + (i % 5) * 0.24;
            double amplitudX = 6.0 + (i % 4) * 3.5;
            double faseInicial = i * 0.62;
            double radio = 1.6 + (i % 3) * 0.75;
            Color color = paleta[i % paleta.length];
            lista.add(new ParticulaAmbiente(xBase, yInicial, vy, amplitudX, faseInicial, radio, color));
        }
        this.particulas = lista;
        this.vistaParticulas = Collections.unmodifiableList(this.particulas);
    }

    public void update() {
        this.offsetCorriente += 1.8;
        this.faseAntorcha += 0.09;
        for (ParticulaAmbiente particula : this.particulas) {
            particula.update();
        }
    }

    public double offsetCorriente() {
        return this.offsetCorriente;
    }

    public double faseAntorcha() {
        return this.faseAntorcha;
    }

    public List<ParticulaAmbiente> particulas() {
        return this.vistaParticulas;
    }

    public void draw(GameCanvas canvas, int numeroPiso) {
        if (canvas == null) {
            return;
        }
        boolean esPisoJefe = numeroPiso >= ConstantesJuego.PISOS_TOTALES;
        Color piedraBase = esPisoJefe ? PIEDRA_BASE_JEFE : PIEDRA_BASE_NORMAL;
        Color losaPar = esPisoJefe ? LOSA_PAR_JEFE : LOSA_PAR_NORMAL;
        Color losaImpar = esPisoJefe ? LOSA_IMPAR_JEFE : LOSA_IMPAR_NORMAL;
        Color juntaLosa = esPisoJefe ? JUNTA_LOSA_JEFE : JUNTA_LOSA_NORMAL;
        Color biselLosa = esPisoJefe ? BISEL_LOSA_JEFE : BISEL_LOSA_NORMAL;

        canvas.clear(piedraBase);

        int muro = ConstantesJuego.GROSOR_MURO;
        int xFin = ConstantesJuego.ANCHO_PANTALLA - muro;
        int yFin = ConstantesJuego.ALTO_PANTALLA - muro;

        int filaIdx = 0;
        for (double y = muro; y < yFin; y += PASO_LOSA) {
            double alto = Math.min(PASO_LOSA, yFin - y);
            int colIdx = 0;
            for (double x = muro; x < xFin; x += PASO_LOSA) {
                double ancho = Math.min(PASO_LOSA, xFin - x);
                canvas.setColor(((filaIdx + colIdx) & 1) == 0 ? losaPar : losaImpar);
                canvas.fillRectangle(x, y, ancho, alto);
                canvas.setColor(biselLosa);
                canvas.drawLine(x + 2.0, y + 2.0, x + ancho - 3.0, y + 2.0);
                canvas.setColor(juntaLosa);
                canvas.drawRectangle(x, y, ancho, alto);
                colIdx++;
            }
            filaIdx++;
        }

        dibujarCanalesSubterraneos(canvas, esPisoJefe, muro, xFin, yFin);
        dibujarAntorchasMurales(canvas, muro, xFin, yFin);

        for (ParticulaAmbiente particula : this.particulas) {
            particula.draw(canvas);
        }
    }

    private void dibujarCanalesSubterraneos(
            GameCanvas canvas, boolean esPisoJefe, int muro, int xFin, int yFin) {
        Color canalOscuro = esPisoJefe ? CANAL_MAGMA_OSCURO : CANAL_RUNICO_OSCURO;
        Color canalMedio = esPisoJefe ? CANAL_MAGMA_MEDIO : CANAL_RUNICO_MEDIO;
        Color canalBrillo = esPisoJefe ? CANAL_MAGMA_BRILLO : CANAL_RUNICO_BRILLO;

        double despl = ((this.offsetCorriente % PASO_CORRIENTE) + PASO_CORRIENTE) % PASO_CORRIENTE;
        double anchoInterior = xFin - muro;
        double altoInterior = yFin - muro;

        double[] canalesY = new double[] {176.0, ConstantesJuego.ALTO_PANTALLA - 188.0};
        for (double cy : canalesY) {
            canvas.setColor(CANAL_BORDE);
            canvas.fillRectangle(muro, cy - 2.0, anchoInterior, 16.0);
            canvas.setColor(canalOscuro);
            canvas.fillRectangle(muro, cy, anchoInterior, 12.0);
            canvas.setColor(canalMedio);
            canvas.fillRectangle(muro, cy + 3.0, anchoInterior, 6.0);

            canvas.setColor(canalBrillo);
            for (double px = muro - PASO_CORRIENTE + despl; px < xFin; px += PASO_CORRIENTE) {
                double inicio = Math.max(muro, px);
                double fin = Math.min(xFin, px + 22.0);
                if (fin > inicio) {
                    canvas.fillRectangle(inicio, cy + 4.0, fin - inicio, 4.0);
                }
            }
        }

        double[] canalesX = new double[] {224.0, ConstantesJuego.ANCHO_PANTALLA - 236.0};
        for (double cx : canalesX) {
            canvas.setColor(CANAL_BORDE);
            canvas.fillRectangle(cx - 2.0, muro, 16.0, altoInterior);
            canvas.setColor(canalOscuro);
            canvas.fillRectangle(cx, muro, 12.0, altoInterior);
            canvas.setColor(canalMedio);
            canvas.fillRectangle(cx + 3.0, muro, 6.0, altoInterior);

            canvas.setColor(canalBrillo);
            for (double py = muro - PASO_CORRIENTE + despl; py < yFin; py += PASO_CORRIENTE) {
                double inicio = Math.max(muro, py);
                double fin = Math.min(yFin, py + 22.0);
                if (fin > inicio) {
                    canvas.fillRectangle(cx + 4.0, inicio, 4.0, fin - inicio);
                }
            }
        }
    }

    private void dibujarAntorchasMurales(GameCanvas canvas, int muro, int xFin, int yFin) {
        double[][] posiciones = new double[][] {
            {muro + 26.0, muro + 26.0},
            {xFin - 26.0, muro + 26.0},
            {muro + 26.0, yFin - 26.0},
            {xFin - 26.0, yFin - 26.0}
        };

        for (int i = 0; i < posiciones.length; i++) {
            double tx = posiciones[i][0];
            double ty = posiciones[i][1];
            double pulso = 0.5 + 0.5 * Math.sin(this.faseAntorcha + i * 1.35);
            double radioExterior = 24.0 + pulso * 7.0;
            double radioMedio = 13.0 + pulso * 4.0;
            double radioLlama = 5.0 + pulso * 2.0;

            int calidez = clampColor(46 + (int) Math.round(pulso * 22.0));
            canvas.setColor(new Color(calidez + 28, calidez, 34));
            canvas.fillCircle(tx, ty, radioExterior);

            canvas.setColor(new Color(168, clampColor(82 + (int) Math.round(pulso * 34.0)), 36));
            canvas.fillCircle(tx, ty, radioMedio);

            canvas.setColor(SOPORTE_ANTORCHA);
            canvas.fillRectangle(tx - 3.0, ty + 2.0, 6.0, 9.0);

            canvas.setColor(new Color(255, clampColor(175 + (int) Math.round(pulso * 55.0)), 64));
            canvas.fillCircle(tx, ty - 1.0, radioLlama);

            canvas.setColor(new Color(255, 244, 190));
            canvas.fillCircle(tx, ty - 1.5, Math.max(2.0, radioLlama * 0.45));
        }
    }

    private static int clampColor(int valor) {
        if (valor < 0) {
            return 0;
        }
        if (valor > 255) {
            return 255;
        }
        return valor;
    }
}
