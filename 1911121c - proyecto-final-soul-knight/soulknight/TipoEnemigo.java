package soulknight;

public enum TipoEnemigo {
    DUENDE_LANZADOR(6, 14.0, 1.7, 70, 5),
    ESQUELETO_ESCUDERO(9, 15.0, 2.1, 85, 7),
    MAGO_RUNICO(8, 14.0, 1.5, 95, 9),
    JEFE_GUARDIAN(60, 28.0, 1.6, 55, 40);

    private final int hpMax;
    private final double radio;
    private final double rapidez;
    private final int cadenciaDisparo;
    private final int puntosOro;

    TipoEnemigo(int hpMax, double radio, double rapidez, int cadenciaDisparo, int puntosOro) {
        this.hpMax = hpMax;
        this.radio = radio;
        this.rapidez = rapidez;
        this.cadenciaDisparo = cadenciaDisparo;
        this.puntosOro = puntosOro;
    }

    public int hpMax() {
        return hpMax;
    }

    public double radio() {
        return radio;
    }

    public double rapidez() {
        return rapidez;
    }

    public int cadenciaDisparo() {
        return cadenciaDisparo;
    }

    public int puntosOro() {
        return puntosOro;
    }
}
