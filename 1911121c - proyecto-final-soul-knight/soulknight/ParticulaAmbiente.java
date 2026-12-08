package soulknight;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;

public final class ParticulaAmbiente {

    private final double xBase;
    private double xActual;
    private double y;
    private final double vy;
    private final double amplitudX;
    private double fase;
    private final double radio;
    private final Color color;
    private final Color colorNucleo;

    public ParticulaAmbiente(
            double xBase,
            double y,
            double vy,
            double amplitudX,
            double fase,
            double radio,
            Color color) {
        this.xBase = xBase;
        this.y = y;
        this.vy = vy > 0.0 ? vy : 0.6;
        this.amplitudX = amplitudX;
        this.fase = fase;
        this.radio = radio > 0.0 ? radio : 2.0;
        this.color = color != null ? color : new Color(165, 105, 255);
        this.colorNucleo = new Color(
                Math.min(255, this.color.red() + 55),
                Math.min(255, this.color.green() + 55),
                Math.min(255, this.color.blue() + 55));
        this.xActual = this.xBase + Math.sin(this.fase) * this.amplitudX;
    }

    public void update() {
        this.fase += 0.07;
        this.y -= this.vy;
        this.xActual = this.xBase + Math.sin(this.fase) * this.amplitudX;
        if (this.y < 0.0) {
            this.y = ConstantesJuego.ALTO_PANTALLA - 2.0;
        }
    }

    public double x() {
        return this.xActual;
    }

    public double y() {
        return this.y;
    }

    public double vy() {
        return this.vy;
    }

    public double radio() {
        return this.radio;
    }

    public Color color() {
        return this.color;
    }

    public void draw(GameCanvas canvas) {
        if (canvas == null) {
            return;
        }
        canvas.setColor(this.color);
        canvas.fillCircle(this.xActual, this.y, this.radio);
        if (this.radio >= 1.8) {
            canvas.setColor(this.colorNucleo);
            canvas.fillCircle(this.xActual, this.y, Math.max(1.0, this.radio * 0.45));
        }
    }
}
