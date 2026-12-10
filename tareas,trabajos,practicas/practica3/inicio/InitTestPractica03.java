package inicio;

import gamelab.geometry.Collision;
import gamelab.graphics.GameImage;
import gamelab.resources.Images;

/**
 * Verificador TDD (sin stack trace) para la Práctica 3.
 * Evalúa los 8 pasos de la práctica: Choque elástico 2D, masas, separación anti-overlap,
 * conservación de energía en choque oblicuo, vidas de la nave y escudo temporal de reinicio.
 */
public final class InitTestPractica03 {

    private static final double EPSILON = 1e-4;

    public static void main(String[] args) {
        System.out.println("=== Tablero INIT-TEST (inicio) - Práctica 3 ===");
        int verdes = 0;
        int total = 8;

        GameImage imgG = Images.load("/sprites/asteroide-grande.png");
        GameImage imgM = Images.load("/sprites/asteroide-mediano.png");
        GameImage imgP = Images.load("/sprites/asteroide-pequeno.png");
        GameImage imgNave = Images.load("/sprites/nave.png");

        if (ejecutarPaso("Paso 1: Choque elástico frontal entre masas iguales (m=4 vs m=4) e intercambio de velocidades", () -> {
            Asteroide a1 = new Asteroide(100.0, 200.0, 3.0, 0.0, TamanoAsteroide.GRANDE, imgG);
            Asteroide a2 = new Asteroide(170.0, 200.0, -2.0, 0.0, TamanoAsteroide.GRANDE, imgG);
            FisicaEspacial.rebotarAsteroides(a1, a2);
            assertCerca(-2.0, a1.velocidadX(), "mismo tamaño: a1 debe adoptar la velocidad de a2 (-2.0)");
            assertCerca(3.0, a2.velocidadX(), "mismo tamaño: a2 debe adoptar la velocidad de a1 (3.0)");
            assertCerca(0.0, a1.velocidadY(), "velocidad Y de a1 debe mantenerse en 0.0");
            assertCerca(0.0, a2.velocidadY(), "velocidad Y de a2 debe mantenerse en 0.0");
        })) {
            verdes++;
        }
        if (ejecutarPaso("Paso 2: Choque elástico frontal entre masas desiguales (mG=4 vs mP=1 y mG=4 vs mM=2)", () -> {
            // Caso 1: Grande (m=4, vx=2.0) vs Pequeño (m=1, vx=-3.0) acercándose -> vn = 2.0 - (-3.0) = 5.0
            // j = (2 * 5.0) / (4 + 1) = 2.0 -> vxG' = 2.0 - 2.0*1 = 0.0, vxP' = -3.0 + 2.0*4 = 5.0
            Asteroide g = new Asteroide(100.0, 200.0, 2.0, 0.0, TamanoAsteroide.GRANDE, imgG);
            Asteroide p = new Asteroide(146.0, 200.0, -3.0, 0.0, TamanoAsteroide.PEQUENO, imgP);
            FisicaEspacial.rebotarAsteroides(g, p);
            assertCerca(0.0, g.velocidadX(), "grande m=4 vs pequeño m=1 -> vxG debe ser 0.0");
            assertCerca(5.0, p.velocidadX(), "grande m=4 vs pequeño m=1 -> vxP debe ser 5.0");

            // Caso 2: Grande (m=4, vx=3.0) vs Mediano (m=2, vx=-3.0) acercándose -> vn = 6.0
            // j = (2 * 6.0) / (4 + 2) = 2.0 -> vxG2' = 3.0 - 2.0*2 = -1.0, vxM2' = -3.0 + 2.0*4 = 5.0
            Asteroide g2 = new Asteroide(100.0, 200.0, 3.0, 0.0, TamanoAsteroide.GRANDE, imgG);
            Asteroide m2 = new Asteroide(155.0, 200.0, -3.0, 0.0, TamanoAsteroide.MEDIANO, imgM);
            FisicaEspacial.rebotarAsteroides(g2, m2);
            assertCerca(-1.0, g2.velocidadX(), "grande m=4 vs mediano m=2 -> vxG debe ser -1.0");
            assertCerca(5.0, m2.velocidadX(), "grande m=4 vs mediano m=2 -> vxM debe ser 5.0");
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 3: Separación posicional anti-traslape ponderada por masa y salvaguarda d=0", () -> {
            Asteroide s1 = new Asteroide(100.0, 200.0, 1.0, 0.0, TamanoAsteroide.GRANDE, imgG);
            Asteroide s2 = new Asteroide(140.0, 200.0, 1.0, 0.0, TamanoAsteroide.PEQUENO, imgP);
            FisicaEspacial.rebotarAsteroides(s1, s2);
            assertCerca(98.4, s1.x(), "s1 desplazado en proporción inversa a masa");
            assertCerca(146.4, s2.x(), "s2 desplazado en proporción inversa a masa");

            double dFinal = Math.hypot(s2.x() - s1.x(), s2.y() - s1.y());
            if (dFinal < s1.radio() + s2.radio() - 1e-4) {
                throw new AssertionError("La distancia final debe ser al menos la suma de radios");
            }

            Asteroide c1 = new Asteroide(300.0, 300.0, 1.0, 0.0, TamanoAsteroide.PEQUENO, imgP);
            Asteroide c2 = new Asteroide(300.0, 300.0, 1.0, 0.0, TamanoAsteroide.PEQUENO, imgP);
            FisicaEspacial.rebotarAsteroides(c1, c2);
            if (Double.isNaN(c1.x()) || Double.isNaN(c1.velocidadX())
                    || Double.isNaN(c2.x()) || Double.isNaN(c2.velocidadX())) {
                throw new AssertionError("División entre cero (NaN) producida cuando d<=1e-6");
            }
        })) {
            verdes++;
        }
        if (ejecutarPaso("Paso 4: Condición de alejamiento (vn<=0) no altera velocidades de asteroides en fuga", () -> {
            Asteroide sep1 = new Asteroide(100.0, 200.0, 2.0, 0.0, TamanoAsteroide.MEDIANO, imgM);
            Asteroide sep2 = new Asteroide(130.0, 200.0, 3.0, 0.0, TamanoAsteroide.MEDIANO, imgM);
            FisicaEspacial.rebotarAsteroides(sep1, sep2);
            assertCerca(2.0, sep1.velocidadX(), "sep1 no debe cambiar velocidad si ya se aleja");
            assertCerca(3.0, sep2.velocidadX(), "sep2 no debe cambiar velocidad si ya se aleja");
            if (Math.hypot(sep2.x() - sep1.x(), sep2.y() - sep1.y()) < sep1.radio() + sep2.radio() - 1e-4) {
                throw new AssertionError("Aunque se alejen, debe corregirse el traslape geométrico existente");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 5: Choque oblicuo 2D en ángulo arbitrario conserva energía cinética y componente tangencial", () -> {
            // En eje a 45 deg: n = (1/sqrt(2), 1/sqrt(2)), t = (-1/sqrt(2), 1/sqrt(2)), masas iguales (2.0 y 2.0)
            // Con vA = (2.0, 1.0) y vB = (-1.0, -2.0): vn = ((2 - (-1)) + (1 - (-2))) / sqrt(2) = 6 / sqrt(2)
            // j = 2 * vn / 4 = vn / 2 -> vA' = (-1.0, -2.0) y vB' = (2.0, 1.0)
            Asteroide obA = new Asteroide(200.0, 200.0, 2.0, 1.0, TamanoAsteroide.MEDIANO, imgM);
            Asteroide obB = new Asteroide(230.0, 230.0, -1.0, -2.0, TamanoAsteroide.MEDIANO, imgM);

            double ekInicial = 0.5 * obA.masa() * (Math.pow(obA.velocidadX(), 2) + Math.pow(obA.velocidadY(), 2))
                    + 0.5 * obB.masa() * (Math.pow(obB.velocidadX(), 2) + Math.pow(obB.velocidadY(), 2));

            double dx = obB.x() - obA.x();
            double dy = obB.y() - obA.y();
            double dist = Math.hypot(dx, dy);
            double nx = dx / dist;
            double ny = dy / dist;
            double tx = -ny;
            double ty = nx;

            double vtAInicial = obA.velocidadX() * tx + obA.velocidadY() * ty;
            double vtBInicial = obB.velocidadX() * tx + obB.velocidadY() * ty;

            FisicaEspacial.rebotarAsteroides(obA, obB);

            assertCerca(-1.0, obA.velocidadX(), "obA velocidad X desviada por impulso normal");
            assertCerca(-2.0, obA.velocidadY(), "obA velocidad Y desviada por impulso normal");
            assertCerca(2.0, obB.velocidadX(), "obB velocidad X desviada por impulso normal");
            assertCerca(1.0, obB.velocidadY(), "obB velocidad Y desviada por impulso normal");

            double ekFinal = 0.5 * obA.masa() * (Math.pow(obA.velocidadX(), 2) + Math.pow(obA.velocidadY(), 2))
                    + 0.5 * obB.masa() * (Math.pow(obB.velocidadX(), 2) + Math.pow(obB.velocidadY(), 2));
            assertCerca(ekInicial, ekFinal, "Conservación de energía cinética total en choque 2D");

            double vtAFinal = obA.velocidadX() * tx + obA.velocidadY() * ty;
            double vtBFinal = obB.velocidadX() * tx + obB.velocidadY() * ty;
            assertCerca(vtAInicial, vtAFinal, "Velocidad tangencial de A no debe cambiar en choque normal");
            assertCerca(vtBInicial, vtBFinal, "Velocidad tangencial de B no debe cambiar en choque normal");
        })) {
            verdes++;
        }
      
        if (ejecutarPaso("Paso 6: Nave.recibirImpacto descuenta vidas y reposiciona al centro con velocidad cero", () -> {
            Nave nave = new Nave(100.0, 150.0, imgNave);
            nave.fijarVelocidad(4.5, -3.2);
            if (nave.vidas() != 3 || nave.tieneEscudo()) {
                throw new AssertionError("Estado inicial incorrecto: vidas debe ser 3 y tieneEscudo false");
            }
            boolean perdio = nave.recibirImpacto();
            if (!perdio) {
                throw new AssertionError("recibirImpacto debe retornar true al recibir daño");
            }
            if (nave.vidas() != 2) {
                throw new AssertionError("vidas debe decrementar a 2 | obtenido: " + nave.vidas());
            }
            assertCerca(EntidadMovil.ANCHO / 2.0, nave.x(), "Nave debe reaparecer en centro X");
            assertCerca(EntidadMovil.ALTO / 2.0, nave.y(), "Nave debe reaparecer en centro Y");
            assertCerca(0.0, nave.velocidadX(), "Velocidad X debe reiniciarse a 0.0");
            assertCerca(0.0, nave.velocidadY(), "Velocidad Y debe reiniciarse a 0.0");
            assertCerca(0.0, nave.velocidadAngular(), "Velocidad angular debe reiniciarse a 0.0");
            assertCerca(0.0, nave.anguloGrados(), "Ángulo de la nave debe reiniciarse a 0.0");
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 7: Escudo de inmunidad temporal dura 180 frames y expira en Nave.update", () -> {
            Nave nave = new Nave(400.0, 300.0, imgNave);
            nave.recibirImpacto();
            if (!nave.tieneEscudo() || nave.framesEscudo() != 180) {
                throw new AssertionError("El escudo debe durar 180 frames tras el impacto");
            }
            boolean danoInmune = nave.recibirImpacto();
            if (danoInmune || nave.vidas() != 2) {
                throw new AssertionError("El escudo debe proteger a la nave contra impactos consecutivos");
            }
            for (int i = 0; i < 179; i++) {
                nave.update();
                if (!nave.tieneEscudo()) {
                    throw new AssertionError("El escudo expiró prematuramente en el frame " + (i + 1));
                }
            }
            nave.update(); // frame 180
            if (nave.tieneEscudo() || nave.framesEscudo() != 0) {
                throw new AssertionError("El escudo debe expirar exactamente tras 180 frames");
            }
        })) {
            verdes++;
        }

        if (ejecutarPaso("Paso 8: Integración colisión Nave-Asteroide con escudo e inmunidad consecutiva", () -> {
            Nave nave = new Nave(400.0, 300.0, imgNave);
            Asteroide ast = new Asteroide(420.0, 300.0, 0.0, 0.0, TamanoAsteroide.GRANDE, imgG);
            if (!Collision.overlaps(nave.circulo(), ast.circulo())) {
                throw new AssertionError("Nave y asteroide deben solaparse geométricamente");
            }
            boolean primerImpacto = nave.recibirImpacto();
            if (!primerImpacto || !nave.tieneEscudo() || nave.vidas() != 2) {
                throw new AssertionError("El primer impacto debe procesarse y activar el escudo");
            }
            boolean segundoImpacto = nave.recibirImpacto();
            if (segundoImpacto || nave.vidas() != 2) {
                throw new AssertionError("El escudo debe bloquear impactos subsiguientes");
            }
        })) {
            verdes++;
        }

        System.out.println("--- Extra puntos ---");
        int extrasVerdes = 0;
        int extrasTotal = 3;

        if (ejecutarPaso("Extra 1: Sin colisión (d>Ra+Rb) no altera posición ni velocidad", () -> {
            // TODO (Extra 1): Crea dos asteroides separados (d>Ra+Rb), llama a rebotarAsteroides
            // y verifica que ni sus posiciones ni sus velocidades cambian.
            Asteroide a = new Asteroide(100.0, 200.0, 1.5, -0.5, TamanoAsteroide.GRANDE, imgG);
            Asteroide b = new Asteroide(220.0, 200.0, -1.2, 0.8, TamanoAsteroide.GRANDE, imgG);
            FisicaEspacial.rebotarAsteroides(a, b);
            assertCerca(100.0, a.x(), "a.x sin cambio");
            assertCerca(200.0, a.y(), "a.y sin cambio");
            assertCerca(1.5, a.velocidadX(), "a.vx sin cambio");
            assertCerca(-0.5, a.velocidadY(), "a.vy sin cambio");
            assertCerca(220.0, b.x(), "b.x sin cambio");
            assertCerca(200.0, b.y(), "b.y sin cambio");
            assertCerca(-1.2, b.velocidadX(), "b.vx sin cambio");
            assertCerca(0.8, b.velocidadY(), "b.vy sin cambio");
        })) {
            extrasVerdes++;
        }

        if (ejecutarPaso("Extra 2: Límite Game Over (vidas==0) retorna false y no baja a negativo", () -> {
            // TODO (Extra 2): Consume las 3 vidas de la nave (avanzando 180 frames entre cada impacto)
            // y verifica que un 4.º impacto retorne false y mantenga vidas == 0.
            Nave nave = new Nave(400.0, 300.0, imgNave);
            for (int golpe = 0; golpe < 3; golpe++) {
                if (!nave.recibirImpacto()) {
                    throw new AssertionError("Impacto " + (golpe + 1) + " debería ser válido");
                }
                for (int f = 0; f < Nave.DURACION_ESCUDO; f++) {
                    nave.update();
                }
            }
            if (nave.vidas() != 0) {
                throw new AssertionError("Vidas deben ser 0 tras 3 impactos | obtenido: " + nave.vidas());
            }
            if (nave.recibirImpacto() || nave.vidas() != 0) {
                throw new AssertionError("4.º impacto debe retornar false y mantener vidas en 0");
            }
        })) {
            extrasVerdes++;
        }

        if (ejecutarPaso("Extra 3: Conservación del momento lineal (Px, Py) en choque oblicuo desigual", () -> {
            // TODO (Extra 3): Calcula Px=mA*vxA+mB*vxB y Py = mA*vyA + mB*vyB antes y después
            // de un choque oblicuo entre GRANDE y PEQUENO, y verifica que se conservan.
            Asteroide grande = new Asteroide(200.0, 200.0, 2.5, 1.2, TamanoAsteroide.GRANDE, imgG);
            Asteroide pequeno = new Asteroide(225.0, 225.0, -1.8, -2.4, TamanoAsteroide.PEQUENO, imgP);

            double pxAntes = grande.masa() * grande.velocidadX() + pequeno.masa() * pequeno.velocidadX();
            double pyAntes = grande.masa() * grande.velocidadY() + pequeno.masa() * pequeno.velocidadY();

            FisicaEspacial.rebotarAsteroides(grande, pequeno);

            double pxDespues = grande.masa() * grande.velocidadX() + pequeno.masa() * pequeno.velocidadX();
            double pyDespues = grande.masa() * grande.velocidadY() + pequeno.masa() * pequeno.velocidadY();

            assertCerca(pxAntes, pxDespues, "Conservación de momento lineal en X");
            assertCerca(pyAntes, pyDespues, "Conservación de momento lineal en Y");
        })) {
            extrasVerdes++;
        }

        System.out.println("----------------------------------------");
        System.out.println("Resumen TDD: " + verdes + "/" + total + " pasos en VERDE.");
        System.out.println("Extra puntos: " + extrasVerdes + "/" + extrasTotal + " en VERDE.");
        if (verdes == total) {
            System.out.println("PASS: Práctica 3 verificada.");
        } else {
            System.out.println("Siguiente acción: resuelve el primer paso marcado en [ROJO] y vuelve a ejecutar.");
            System.exit(1);
        }
    }

    private static boolean ejecutarPaso(String titulo, Runnable prueba) {
        try {
            prueba.run();
            System.out.println("[VERDE] " + titulo);
            return true;
        } catch (Throwable e) {
            System.out.println("[ROJO]  " + titulo);
            System.out.println("        -> " + e.getMessage());
            return false;
        }
    }

    private static void assertCerca(double esp, double real, String msg) {
        if (Math.abs(esp - real) > EPSILON) {
            throw new AssertionError(msg + " | esperado: " + esp + ", obtenido: " + real);
        }
    }
}