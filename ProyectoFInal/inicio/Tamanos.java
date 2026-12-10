package inicio;

public enum Tamanos {
    PEQUENO(10),
    MEDIANO(20),
    GRANDE(30);

    private final double radio;

    Tamanos(double radio) {
        this.radio = radio;
    }

    public double radio() {
        return radio;
    }
}

