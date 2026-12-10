package inicio;

/**
 * Ambientes del juego de pesca. Alternan automáticamente entre DIA y NOCHE
 */
public enum Ambiente {

    DIA("Dia", "/sprites/fondo-dia.png"),
    NOCHE("Noche", "/sprites/fondo-noche.png");

    /** Segundos que dura cada dia */
    public static final double SEGUNDOS_POR_CICLO = 20.0;

    private final String nombre;
    private final String rutaFondo;

    Ambiente(String nombre, String rutaFondo) {
        this.nombre = nombre;
        this.rutaFondo = rutaFondo;
    }

    public String nombre() {
        return nombre;
    }

    public String rutaFondo() {
        return rutaFondo;
    }

    /** Devuelve el ambiente contrario */
    public Ambiente siguiente() {
        return this == DIA ? NOCHE : DIA;
    }

    /**
     * Calcula qué ambiente corresponde según los segundos jugados.
     */
    public static Ambiente segunTiempo(double segundosTranscurridos) {
        if (segundosTranscurridos < 0) {
            return DIA;
        }
        long ciclo = (long) (segundosTranscurridos / SEGUNDOS_POR_CICLO);
        return (ciclo % 2 == 0) ? DIA : NOCHE;
    }
}
