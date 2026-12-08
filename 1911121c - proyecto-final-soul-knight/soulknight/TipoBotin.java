package soulknight;

public enum TipoBotin {
    ORO(5),
    ENERGIA(8),
    POCION_VIDA(2);

    private final int cantidad;

    TipoBotin(int cantidad) {
        this.cantidad = cantidad;
    }

    public int cantidad() {
        return cantidad;
    }
}
