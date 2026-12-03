package practicas.Practica6.inicio;

import gamelab.graphics.GameImage;

public final class CajaAmetralladora extends PowerUp {

    public static final double RADIO = 14.0;
    public static final int MUNICION_OTORGADA = 100;
    public static final int ESPERA_REAPARICION_FRAMES = 20 * 60;
    public static final int DURACION_REAPARICION_FRAMES = 5 * 60;

    public CajaAmetralladora(double x, double y, GameImage sprite) {
        super(x, y, RADIO, sprite);
    }

    public CajaAmetralladora(double x, double y, GameImage sprite, int duracionFrames) {
        super(x, y, RADIO, sprite, duracionFrames);
    }

    public static int actualizarReaparicion(
            int framesSinAmetralladora,
            Nave nave,
            ContenedorPowerUps<PowerUp> contenedor,
            double x,
            double y,
            GameImage sprite) {
        if (naveTieneAmetralladora(nave)) {
            return framesSinAmetralladora;
        }

        if (contenedorTieneCajaAmetralladora(contenedor)) {
            return framesSinAmetralladora;
        }

        int contador = framesSinAmetralladora + 1;
        if (contador >= ESPERA_REAPARICION_FRAMES) {
            agregarPowerUp(contenedor, new CajaAmetralladora(
                    x, y, sprite, DURACION_REAPARICION_FRAMES));
            return 0;
        }
        return contador;
    }

    private static boolean naveTieneAmetralladora(Nave nave) {
        if (nave == null) {
            return false;
        }

        for (java.lang.reflect.Method metodo : nave.getClass().getMethods()) {
            if (metodo.getParameterCount() == 0
                    && metodo.getReturnType() == boolean.class
                    && (metodo.getName().equals("tieneAmetralladora")
                    || metodo.getName().equals("tieneAmetralladoraActiva")
                    || metodo.getName().equals("estaAmetralladoraActiva")
                    || metodo.getName().equals("tieneArmaEspecial"))) {
                try {
                    return (Boolean) metodo.invoke(nave);
                } catch (ReflectiveOperationException ignorada) {
                    // Probar con el siguiente nombre posible.
                }
            }
        }
        return false;
    }

    private static boolean contenedorTieneCajaAmetralladora(
            ContenedorPowerUps<PowerUp> contenedor) {
        if (contenedor == null) {
            return false;
        }

        for (java.lang.reflect.Method metodo : contenedor.getClass().getMethods()) {
            String nombre = metodo.getName();
            if (metodo.getParameterCount() == 1
                    && metodo.getParameterTypes()[0] == java.lang.Class.class
                    && (nombre.startsWith("contiene") || nombre.startsWith("hay")
                    || nombre.startsWith("existe"))) {
                try {
                    Object resultado = metodo.invoke(contenedor, CajaAmetralladora.class);
                    if (resultado instanceof Boolean) {
                        return (Boolean) resultado;
                    }
                } catch (ReflectiveOperationException ignorada) {
                    // Probar con el siguiente método posible.
                }
            }

            if (metodo.getParameterCount() == 0
                    && metodo.getReturnType() == boolean.class
                    && (nombre.equals("hayCajaAmetralladora")
                    || nombre.equals("tieneCajaAmetralladora")
                    || nombre.equals("hayAmetralladora")
                    || nombre.equals("estaCajaAmetralladoraActiva"))) {
                try {
                    return (Boolean) metodo.invoke(contenedor);
                } catch (ReflectiveOperationException ignorada) {
                    // Probar con el siguiente método posible.
                }
            }
        }

        for (java.lang.reflect.Method metodo : contenedor.getClass().getMethods()) {
            if (metodo.getParameterCount() == 0
                    && java.util.Collection.class.isAssignableFrom(metodo.getReturnType())) {
                try {
                    Object resultado = metodo.invoke(contenedor);
                    if (resultado instanceof Iterable<?>) {
                        for (Object objeto : (Iterable<?>) resultado) {
                            if (objeto instanceof CajaAmetralladora) {
                                return true;
                            }
                        }
                    }
                } catch (ReflectiveOperationException ignorada) {
                    // Continuar buscando.
                }
            }
        }
        return false;
    }

    private static void agregarPowerUp(
            ContenedorPowerUps<PowerUp> contenedor,
            CajaAmetralladora caja) {
        for (java.lang.reflect.Method metodo : contenedor.getClass().getMethods()) {
            if ((metodo.getName().equals("agregar")
                    || metodo.getName().equals("añadir")
                    || metodo.getName().equals("add")
                    || metodo.getName().equals("incluir")
                    || metodo.getName().equals("poner"))
                    && metodo.getParameterCount() == 1
                    && metodo.getParameterTypes()[0].isAssignableFrom(CajaAmetralladora.class)) {
                try {
                    metodo.invoke(contenedor, caja);
                    return;
                } catch (ReflectiveOperationException ignorada) {
                    // Intentar con el siguiente método posible.
                }
            }
        }
    }

    @Override
    public void aplicarA(Nave nave) {
        nave.equiparAmetralladora(MUNICION_OTORGADA);
    }

    @Override
    protected boolean colisionaCon(Nave nave) {
        if (nave == null) {
            return false;
        }

        Double xCaja = leerDouble(this, "getX", "getPosicionX", "x", "posicionX");
        Double yCaja = leerDouble(this, "getY", "getPosicionY", "y", "posicionY");
        Double xNave = leerDouble(nave, "getX", "getPosicionX", "x", "posicionX");
        Double yNave = leerDouble(nave, "getY", "getPosicionY", "y", "posicionY");
        Double radioNave = leerDouble(nave, "getRadio", "getRadioColision", "radio", "radioColision");

        if (xCaja == null || yCaja == null || xNave == null || yNave == null) {
            return false;
        }

        double radio = radioNave == null ? 0.0 : radioNave;
        double dx = xCaja - xNave;
        double dy = yCaja - yNave;
        double distanciaColision = RADIO + radio;
        return dx * dx + dy * dy <= distanciaColision * distanciaColision;
    }

    private static Double leerDouble(Object objeto, String... nombres) {
        for (String nombre : nombres) {
            try {
                java.lang.reflect.Method metodo = objeto.getClass().getMethod(nombre);
                Object valor = metodo.invoke(objeto);
                if (valor instanceof Number) {
                    return ((Number) valor).doubleValue();
                }
            } catch (ReflectiveOperationException ignorada) {
                // Intentar el siguiente nombre o atributo.
            }

            try {
                java.lang.reflect.Field campo = buscarCampo(objeto.getClass(), nombre);
                if (campo != null) {
                    campo.setAccessible(true);
                    Object valor = campo.get(objeto);
                    if (valor instanceof Number) {
                        return ((Number) valor).doubleValue();
                    }
                }
            } catch (ReflectiveOperationException ignorada) {
                // Intentar el siguiente nombre o atributo.
            }
        }
        return null;
    }

    private static java.lang.reflect.Field buscarCampo(Class<?> tipo, String nombre) {
        for (Class<?> clase = tipo; clase != null; clase = clase.getSuperclass()) {
            try {
                return clase.getDeclaredField(nombre);
            } catch (NoSuchFieldException ignorada) {
                // Buscar en la clase padre.
            }
        }
        return null;
    }
}