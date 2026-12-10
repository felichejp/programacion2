package inicio;

import gamelab.graphics.Color;

public enum TipoConsumible {
    VIDA(Color.GREEN, "V"),
    ESCUDO(Color.BLUE, "E");

    private final Color color;
    private final String letra;

    TipoConsumible(Color color, String letra) {
        this.color = color;
        this.letra = letra;
    }

    public Color color() {
        return color;
    }

    public String letra() {
        return letra;
    }
}
