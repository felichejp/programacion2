package snake;

import gamelab.graphics.Color;
import gamelab.resources.Images;

public final class TestSnake {

    @FunctionalInterface
    private interface Prueba {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        System.out.println("=== Suite de Pruebas - Snake Competitivo ===");
        int verdes = 0;
        int total = 30;

        // 1 - 3: Celda
        if (ejecutar("Prueba 01: Celda igualdad por valor", () -> {
            Celda a = new Celda(3, 4);
            Celda b = new Celda(3, 4);
            assertTrue(a.equals(b), "Dos celdas con mismas coordenadas deben ser iguales");
        }))
            verdes++;

        if (ejecutar("Prueba 02: Celda desigualdad por coordenadas", () -> {
            Celda a = new Celda(3, 4);
            assertTrue(!a.equals(new Celda(3, 5)) && !a.equals(new Celda(2, 4)),
                    "Celdas con distintas coordenadas no deben ser iguales");
        }))
            verdes++;

        if (ejecutar("Prueba 03: Celda consistencia hashCode", () -> {
            Celda a = new Celda(7, 9);
            Celda b = new Celda(7, 9);
            assertTrue(a.hashCode() == b.hashCode(), "Celdas iguales deben tener igual hashCode");
        }))
            verdes++;

        // 4 - 6: Direccion
        if (ejecutar("Prueba 04: Direccion vectores dx/dy", () -> {
            assertTrue(Direccion.ARRIBA.dx == 0 && Direccion.ARRIBA.dy == -1, "ARRIBA inválido");
            assertTrue(Direccion.ABAJO.dx == 0 && Direccion.ABAJO.dy == 1, "ABAJO inválido");
            assertTrue(Direccion.IZQUIERDA.dx == -1 && Direccion.IZQUIERDA.dy == 0, "IZQUIERDA inválido");
            assertTrue(Direccion.DERECHA.dx == 1 && Direccion.DERECHA.dy == 0, "DERECHA inválido");
        }))
            verdes++;

        if (ejecutar("Prueba 05: Direccion esOpuesta verdadero en 180 grados", () -> {
            assertTrue(Direccion.ARRIBA.esOpuesta(Direccion.ABAJO), "ARRIBA y ABAJO son opuestas");
            assertTrue(Direccion.IZQUIERDA.esOpuesta(Direccion.DERECHA), "IZQUIERDA y DERECHA son opuestas");
        }))
            verdes++;

        if (ejecutar("Prueba 06: Direccion esOpuesta falso en 90 grados", () -> {
            assertTrue(!Direccion.ARRIBA.esOpuesta(Direccion.DERECHA), "ARRIBA y DERECHA no son opuestas");
            assertTrue(!Direccion.ABAJO.esOpuesta(Direccion.IZQUIERDA), "ABAJO e IZQUIERDA no son opuestas");
        }))
            verdes++;

        // 7 - 14: Construcción y movimiento básico de Serpiente
        if (ejecutar("Prueba 07: Serpiente cabeza y longitud inicial", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 4, Direccion.DERECHA);
            assertTrue(s.cabeza().equals(new Celda(10, 10)), "Cabeza inicial incorrecta");
            assertTrue(s.longitud() == 4, "Longitud inicial esperada 4");
        }))
            verdes++;

        if (ejecutar("Prueba 08: Serpiente cuerpo inicial alineado", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 4, Direccion.DERECHA);
            assertTrue(s.ocupa(new Celda(9, 10)) && s.ocupa(new Celda(8, 10)) && s.ocupa(new Celda(7, 10)),
                    "El cuerpo inicial debe extenderse detrás de la cabeza");
        }))
            verdes++;

        if (ejecutar("Prueba 09: Avanzar hacia DERECHA", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 4, Direccion.DERECHA);
            boolean borde = s.avanzar(40, 27);
            assertTrue(!borde && s.cabeza().equals(new Celda(11, 10)) && s.longitud() == 4,
                    "Debe avanzar a (11,10) manteniendo longitud 4");
        }))
            verdes++;

        if (ejecutar("Prueba 10: Avanzar hacia IZQUIERDA", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 4, Direccion.IZQUIERDA);
            boolean borde = s.avanzar(40, 27);
            assertTrue(!borde && s.cabeza().equals(new Celda(9, 10)),
                    "Debe avanzar a (9,10)");
        }))
            verdes++;

        if (ejecutar("Prueba 11: Avanzar hacia ARRIBA", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 4, Direccion.ARRIBA);
            boolean borde = s.avanzar(40, 27);
            assertTrue(!borde && s.cabeza().equals(new Celda(10, 9)),
                    "Debe avanzar a (10,9)");
        }))
            verdes++;

        if (ejecutar("Prueba 12: Avanzar hacia ABAJO", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 4, Direccion.ABAJO);
            boolean borde = s.avanzar(40, 27);
            assertTrue(!borde && s.cabeza().equals(new Celda(10, 11)),
                    "Debe avanzar a (10,11)");
        }))
            verdes++;

        if (ejecutar("Prueba 13: Ignorar giro opuesto de 180 grados", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 4, Direccion.DERECHA);
            s.cambiarDireccion(Direccion.IZQUIERDA);
            s.avanzar(40, 27);
            assertTrue(s.direccionActual() == Direccion.DERECHA && s.cabeza().equals(new Celda(11, 10)),
                    "No debe permitir girar 180 grados");
        }))
            verdes++;

        if (ejecutar("Prueba 14: Aceptar giro perpendicular de 90 grados", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 4, Direccion.DERECHA);
            s.cambiarDireccion(Direccion.ARRIBA);
            s.avanzar(40, 27);
            assertTrue(s.direccionActual() == Direccion.ARRIBA && s.cabeza().equals(new Celda(10, 9)),
                    "Debe girar hacia ARRIBA y avanzar a (10,9)");
        }))
            verdes++;

        // 15 - 17: Crecimiento (manzana normal +1 y especial +5)
        if (ejecutar("Prueba 15: Crecer +1 por manzana normal", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 4, Direccion.DERECHA);
            s.crecer(1);
            s.avanzar(40, 27);
            assertTrue(s.longitud() == 5, "La longitud debe subir a 5 tras avanzar");
        }))
            verdes++;

        if (ejecutar("Prueba 16: Crecer +5 por manzana especial", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 4, Direccion.DERECHA);
            s.crecer(5);
            for (int i = 0; i < 5; i++) {
                s.avanzar(40, 27);
            }
            assertTrue(s.longitud() == 9, "La longitud debe subir de 4 a 9 tras 5 avances");
        }))
            verdes++;

        if (ejecutar("Prueba 17: Ignorar crecimiento cero o negativo", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 4, Direccion.DERECHA);
            s.crecer(0);
            s.crecer(-3);
            s.avanzar(40, 27);
            assertTrue(s.longitud() == 4, "No debe crecer con valores <= 0");
        }))
            verdes++;

        // 18 - 22: Pérdida de cola e invulnerabilidad
        if (ejecutar("Prueba 18: perderCola quita 2 segmentos", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 5, Direccion.DERECHA);
            int perdidos = s.perderCola(2, 2);
            assertTrue(perdidos == 2 && s.longitud() == 3, "Debía perder 2 y quedar con 3");
        }))
            verdes++;

        if (ejecutar("Prueba 19: perderCola respeta longitud minima", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 3, Direccion.DERECHA);
            int perdidos = s.perderCola(5, 2);
            assertTrue(perdidos == 1 && s.longitud() == 2, "Solo debía quitar 1 para respetar mínimo 2");
        }))
            verdes++;

        if (ejecutar("Prueba 20: perderCola activa invulnerabilidad", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 5, Direccion.DERECHA);
            s.perderCola(2, 2);
            assertTrue(s.esInvulnerable(), "Debe quedar invulnerable tras perder cola");
        }))
            verdes++;

        if (ejecutar("Prueba 21: Invulnerabilidad bloquea segunda perdida inmediata", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 6, Direccion.DERECHA);
            s.perderCola(2, 2);
            int segundoIntento = s.perderCola(2, 2);
            assertTrue(segundoIntento == 0 && s.longitud() == 4,
                    "No debe volver a perder cola mientras es invulnerable");
        }))
            verdes++;

        if (ejecutar("Prueba 22: Invulnerabilidad expira tras 10 avances", () -> {
            Serpiente s = nuevaSerpiente(5, 10, 6, Direccion.DERECHA);
            s.perderCola(2, 2);
            for (int i = 0; i < 10; i++) {
                s.avanzar(40, 27);
            }
            assertTrue(!s.esInvulnerable() && s.perderCola(2, 2) == 2,
                    "Tras 10 avances debe poder volver a perder cola");
        }))
            verdes++;

        // 23 - 26: Límites del mapa en los 4 bordes
        if (ejecutar("Prueba 23: Limite borde izquierdo rebota hacia adentro", () -> {
            Serpiente s = nuevaSerpiente(0, 5, 3, Direccion.IZQUIERDA);
            boolean borde = s.avanzar(40, 27);
            assertTrue(borde && s.cabeza().col() == 0
                    && (s.direccionActual() == Direccion.ARRIBA || s.direccionActual() == Direccion.ABAJO),
                    "Debe detectar borde izquierdo y redirigir verticalmente");
        }))
            verdes++;

        if (ejecutar("Prueba 24: Limite borde derecho rebota hacia adentro", () -> {
            Serpiente s = nuevaSerpiente(39, 20, 3, Direccion.DERECHA);
            boolean borde = s.avanzar(40, 27);
            assertTrue(borde && s.cabeza().col() == 39
                    && (s.direccionActual() == Direccion.ARRIBA || s.direccionActual() == Direccion.ABAJO),
                    "Debe detectar borde derecho y redirigir verticalmente");
        }))
            verdes++;

        if (ejecutar("Prueba 25: Limite borde superior rebota hacia adentro", () -> {
            Serpiente s = nuevaSerpiente(10, 0, 3, Direccion.ARRIBA);
            boolean borde = s.avanzar(40, 27);
            assertTrue(borde && s.cabeza().fila() == 0
                    && (s.direccionActual() == Direccion.IZQUIERDA || s.direccionActual() == Direccion.DERECHA),
                    "Debe detectar borde superior y redirigir horizontalmente");
        }))
            verdes++;

        if (ejecutar("Prueba 26: Limite borde inferior rebota hacia adentro", () -> {
            Serpiente s = nuevaSerpiente(30, 26, 3, Direccion.ABAJO);
            boolean borde = s.avanzar(40, 27);
            assertTrue(borde && s.cabeza().fila() == 26
                    && (s.direccionActual() == Direccion.IZQUIERDA || s.direccionActual() == Direccion.DERECHA),
                    "Debe detectar borde inferior y redirigir horizontalmente");
        }))
            verdes++;

        // 27 - 28: Ocupación de celdas y colisiones
        if (ejecutar("Prueba 27: ocupa detecta segmentos y celdas libres", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 4, Direccion.DERECHA);
            assertTrue(s.ocupa(new Celda(10, 10)) && s.ocupa(new Celda(7, 10))
                    && !s.ocupa(new Celda(20, 20)),
                    "ocupa() falló al distinguir celdas ocupadas y libres");
        }))
            verdes++;

        if (ejecutar("Prueba 28: ocupaCuerpoSinCabeza detecta auto-choque", () -> {
            Serpiente s = nuevaSerpiente(10, 10, 5, Direccion.DERECHA);
            assertTrue(!s.ocupaCuerpoSinCabeza(s.cabeza()),
                    "Sin girar, la cabeza no debe estar en el cuerpo");
            s.cambiarDireccion(Direccion.ABAJO);
            s.avanzar(40, 27);
            s.cambiarDireccion(Direccion.IZQUIERDA);
            s.avanzar(40, 27);
            s.cambiarDireccion(Direccion.ARRIBA);
            s.avanzar(40, 27);
            assertTrue(s.ocupaCuerpoSinCabeza(s.cabeza()),
                    "Tras girar en U sobre sí misma, debe detectar auto-choque");
        }))
            verdes++;

        // 29 - 30: Recursos y juego
        if (ejecutar("Prueba 29: Carga de sprites y fondo desde classpath", () -> {
            assertTrue(Images.load("/fondo.png") != null, "No cargó /fondo.png");
            assertTrue(Images.load("/manzana.png") != null, "No cargó /manzana.png");
            assertTrue(Images.load("/manzana_especial.png") != null, "No cargó /manzana_especial.png");
        }))
            verdes++;

        if (ejecutar("Prueba 30: Instanciacion de SnakeGame y colision entre dos serpientes", () -> {
            SnakeGame juego = new SnakeGame();
            Serpiente j1 = nuevaSerpiente(10, 10, 4, Direccion.DERECHA);
            Serpiente j2 = nuevaSerpiente(12, 10, 4, Direccion.IZQUIERDA);
            j1.avanzar(40, 27);
            j2.avanzar(40, 27);
            boolean choqueFrontal = j1.cabeza().equals(j2.cabeza());
            assertTrue(juego != null && choqueFrontal,
                    "SnakeGame debe instanciarse y dos serpientes enfrentadas deben chocar en (11,10)");
        }))
            verdes++;

        System.out.println("----------------------------------------");
        System.out.println("Resumen Snake: " + verdes + "/" + total + " pruebas en VERDE.");
        if (verdes == total) {
            System.out.println("PASS: Todas las pruebas de Snake verificadas.");
        } else {
            System.exit(1);
        }
    }

    private static Serpiente nuevaSerpiente(int col, int fila, int longitud, Direccion dir) {
        return new Serpiente("Test", col, fila, longitud, dir, Color.GREEN, Color.GREEN);
    }

    private static void assertTrue(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    private static boolean ejecutar(String titulo, Prueba prueba) {
        try {
            prueba.run();
            System.out.println("[VERDE] " + titulo);
            return true;
        } catch (Throwable e) {
            System.out.println("[ROJO]  " + titulo + " -> " + e.getMessage());
            return false;
        }
    }
}
