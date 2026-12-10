package inicio;

public final class Configuraciones {
    private Configuraciones() { }

    public static final class Juego {
        public static final int ANCHO = 800;
        public static final int ALTO = 600;
        public static final int FPS = 60;
        public static final int COLUMNAS = (int) (ANCHO / Entidad.DIAMETRO);
        public static final int FILAS = (int) (ALTO / Entidad.DIAMETRO);
        public static final int HONGOS_INICIALES = 36;
        public static final int SALTARINES_INICIALES = 4;
        public static final int SEGMENTOS_INICIALES = 10;
        public static final int PUNTOS_POR_VIDA = 1000;
        public static final int FRAMES_ENTRE_OLEADAS = 1800;
        private Juego() { }
    }

    public static final class Entidad {
        public static final double DIAMETRO = 32.0;
        public static final double RADIO = DIAMETRO / 2.0;
        private Entidad() { }
    }

    public static final class Jugador {
        public static final int VIDAS_INICIALES = 3;
        public static final int VIDAS_MAXIMAS = 5;
        public static final double VELOCIDAD_MINIMA = 1.5;
        public static final double VELOCIDAD_MAXIMA = 6.0;
        public static final int INVULNERABILIDAD_FRAMES = 75;
        public static final double FACTOR_DIAGONAL = Math.sqrt(0.5);
        private Jugador() { }
    }

    public static final class Bala {
        public static final double RADIO = Entidad.RADIO / 10.0;
        public static final double VELOCIDAD = 8.0;
        public static final int CADENCIA_FRAMES = 12;
        private Bala() { }
    }

    public static final class Guzano {
        public static final double VELOCIDAD_MINIMA = 2.0;
        public static final double VELOCIDAD_MAXIMA = Bala.VELOCIDAD;
        public static final int PUNTOS_POR_SEGMENTO = 50;
        private Guzano() { }
    }

    public static final class Hongo {
        public static final int PUNTOS = 10;
        private Hongo() { }
    }

    public static final class InsectoSaltarin {
        public static final int PUNTOS = 20;
        public static final int INTERVALO_SALTO_FRAMES = 4 * Juego.FPS;
        public static final int RADIO_BUSQUEDA_CELDAS = 4;
        public static final double VELOCIDAD = 1.0;
        private InsectoSaltarin() { }
    }

}
