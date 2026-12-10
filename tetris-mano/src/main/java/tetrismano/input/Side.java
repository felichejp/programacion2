package tetrismano.input;

/** Lado de la mano, tal como se ve en la imagen espejada de la camara. */
public enum Side {
    LEFT("L"), RIGHT("R");

    private final String code;

    Side(String code) { this.code = code; }

    /** @return codigo de una letra usado en el protocolo UDP ("L" o "R"). */
    public String code() { return code; }

    public Side other() { return this == LEFT ? RIGHT : LEFT; }

    /** @return el lado para "L"/"R", o {@code null} si el codigo no es valido. */
    public static Side fromCode(String code) {
        for (Side s : values()) if (s.code.equals(code)) return s;
        return null;
    }
}
