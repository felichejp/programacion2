package soulknight;

public enum TipoArma {
    PISTOLA_GUARDIA("Pistola Guardia", 0, 2, 16, 1, 0.0, 8.5, 5.0),
    RIFLE_ASALTO("Rifle Asalto", 1, 2, 7, 1, 4.0, 9.5, 4.5),
    ESCOPETA_RUNICA("Escopeta Runica", 3, 2, 28, 5, 22.0, 8.0, 4.5),
    BASTON_ARCANO("Baston Arcano", 4, 5, 24, 1, 0.0, 7.0, 8.0);

    private final String nombreVisible;
    private final int costoEnergia;
    private final int dano;
    private final int cadenciaFrames;
    private final int proyectilesPorDisparo;
    private final double dispersionGrados;
    private final double rapidezProyectil;
    private final double radioProyectil;

    TipoArma(
            String nombreVisible,
            int costoEnergia,
            int dano,
            int cadenciaFrames,
            int proyectilesPorDisparo,
            double dispersionGrados,
            double rapidezProyectil,
            double radioProyectil) {
        this.nombreVisible = nombreVisible;
        this.costoEnergia = costoEnergia;
        this.dano = dano;
        this.cadenciaFrames = cadenciaFrames;
        this.proyectilesPorDisparo = proyectilesPorDisparo;
        this.dispersionGrados = dispersionGrados;
        this.rapidezProyectil = rapidezProyectil;
        this.radioProyectil = radioProyectil;
    }

    public String nombreVisible() {
        return nombreVisible;
    }

    public int costoEnergia() {
        return costoEnergia;
    }

    public int dano() {
        return dano;
    }

    public int cadenciaFrames() {
        return cadenciaFrames;
    }

    public int proyectilesPorDisparo() {
        return proyectilesPorDisparo;
    }

    public double dispersionGrados() {
        return dispersionGrados;
    }

    public double rapidezProyectil() {
        return rapidezProyectil;
    }

    public double radioProyectil() {
        return radioProyectil;
    }
}
