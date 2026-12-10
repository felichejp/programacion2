package juegozombies;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Suite de verificación automatizada (35 pruebas >= 30 requeridas) para el juego de zombies.
 */
public final class PruebasJuegoZombies {

    private static int pasadas;
    private static int fallidas;

    public static void main(String[] args) throws Exception {
        // 1-6: Movimiento constante y límites de pantalla
        probarMovimientoConstanteYLimites();
        // 7-13: Jugador, dirección, invulnerabilidad y vidas
        probarJugadorYVidas();
        // 14-19: Balas y límites de pantalla
        probarBalas();
        // 20-24: Persecución constante de zombies y oleadas
        probarZombiesYOleadas();
        // 25-35: Pausa, persistencia en archivo y tolerancia a datos corruptos
        probarPausaYPersistencia();

        int total = pasadas + fallidas;
        System.out.println("========================================");
        System.out.println("Pruebas ejecutadas: " + total + " | Pasadas: " + pasadas + " | Fallidas: " + fallidas);
        if (fallidas > 0) {
            System.exit(1);
        }
    }

    private static void probarMovimientoConstanteYLimites() {
        Zombie z = new Zombie(100.0, 100.0, 2.0, null);
        z.fijarVelocidad(3.0, -2.0);
        z.update();
        afirmar(Math.abs(z.x() - 103.0) < 1e-6, "01. Zombie avanza en X según vx");
        afirmar(Math.abs(z.y() - 98.0) < 1e-6, "02. Zombie avanza en Y según vy");

        z.fijarPosicion(-50.0, 900.0);
        z.limitarEnPantalla(z.radio());
        afirmar(Math.abs(z.x() - z.radio()) < 1e-6, "03. Limita X inferior al radio");
        afirmar(Math.abs(z.y() - (EntidadMovil.ALTO - z.radio())) < 1e-6, "04. Limita Y superior al alto menos radio");

        z.fijarPosicion(950.0, -20.0);
        z.limitarEnPantalla(z.radio());
        afirmar(Math.abs(z.x() - (EntidadMovil.ANCHO - z.radio())) < 1e-6, "05. Limita X superior al ancho menos radio");
        afirmar(Math.abs(z.y() - z.radio()) < 1e-6, "06. Limita Y inferior al radio");
    }

    private static void probarJugadorYVidas() {
        Jugador j = new Jugador(400.0, 300.0, null);
        afirmar(j.vidas() == Jugador.VIDAS_INICIALES, "07. Vidas iniciales correctas (3)");
        afirmar(!j.esInvulnerable(), "08. Inicia sin invulnerabilidad");

        j.aplicarControles(false, false, true, false);
        j.update();
        afirmar(j.y() < 300.0, "09. Mover arriba reduce coordenada Y");

        afirmar(j.recibirGolpe(), "10. Primer golpe resta vida y activa invulnerabilidad");
        afirmar(j.vidas() == 2, "11. Vidas bajan de 3 a 2 tras golpe válido");
        afirmar(j.esInvulnerable(), "12. Queda invulnerable tras recibir golpe");
        afirmar(!j.recibirGolpe(), "13. No recibe segundo golpe mientras es invulnerable");
    }

    private static void probarBalas() {
        Jugador j = new Jugador(400.0, 300.0, null);
        j.fijarAngulo(0.0);
        Bala b1 = j.intentarDisparar(true, null);
        afirmar(b1 != null, "14. Dispara bala cuando se solicita");
        afirmar(j.intentarDisparar(true, null) == null, "15. Respeta enfriamiento entre disparos");

        double xInicial = b1.x();
        b1.update();
        afirmar(b1.x() > xInicial, "16. Bala avanza en dirección 0 grados");
        afirmar(!b1.fueraDePantalla(), "17. Bala dentro de pantalla no marca fueraDePantalla");

        b1.fijarPosicion(EntidadMovil.ANCHO + 50.0, 300.0);
        afirmar(b1.fueraDePantalla(), "18. Bala fuera del borde derecho se detecta");

        b1.fijarPosicion(-50.0, 300.0);
        afirmar(b1.fueraDePantalla(), "19. Bala fuera del borde izquierdo se detecta");
    }

    private static void probarZombiesYOleadas() {
        Zombie z = new Zombie(100.0, 300.0, 3.0, null);
        z.perseguirYAvanzar(400.0, 300.0);
        afirmar(z.x() > 100.0, "20. Zombie persigue hacia la derecha aumentando X");
        afirmar(Math.abs(z.y() - 300.0) < 1e-6, "21. Zombie alineado en Y mantiene trayectoria horizontal");

        JuegoZombies juego = new JuegoZombies();
        juego.generarOleada(1);
        afirmar(juego.exportarEstado().oleada() == 1, "22. Oleada inicial en 1");
        juego.generarOleada(2);
        afirmar(juego.exportarEstado().oleada() == 2, "23. Permite generar oleada 2");
        afirmar(Zombie.PUNTOS_POR_BAJA == 25, "24. Puntaje por baja de zombie definido en 25");
    }

    private static void probarPausaYPersistencia() throws Exception {
        JuegoZombies juego = new JuegoZombies();
        afirmar(!juego.estaPausado(), "25. Inicia sin pausa");
        juego.alternarPausa();
        afirmar(juego.estaPausado(), "26. alternarPausa() activa pausa");
        juego.alternarPausa();
        afirmar(!juego.estaPausado(), "27. alternarPausa() desactiva pausa");

        Path temp = Files.createTempFile("estado-zombie-test-", ".csv");
        try {
            Files.deleteIfExists(temp);
            GestorPersistenciaEstado repo = new GestorPersistenciaEstado();
            EstadoJuego def = repo.cargar(temp);
            afirmar(def.oleada() == 1 && def.vidas() == Jugador.VIDAS_INICIALES, "28. Archivo inexistente devuelve estado por defecto");

            EstadoJuego guardado = new EstadoJuego(3, 450, 2, 320.5, 210.25, 45.0, true);
            repo.guardar(temp, guardado);
            EstadoJuego recuperado = repo.cargar(temp);
            afirmar(recuperado.oleada() == 3, "29. Persiste y recupera oleada");
            afirmar(recuperado.puntos() == 450, "30. Persiste y recupera puntos");
            afirmar(recuperado.vidas() == 2, "31. Persiste y recupera vidas");
            afirmar(Math.abs(recuperado.jugadorX() - 320.5) < 1e-2, "32. Persiste y recupera posición X");
            afirmar(recuperado.pausado(), "33. Persiste y recupera estado de pausa");

            Files.writeString(temp, "oleada,puntos,vidas,x,y,angulo,pausado\nLINEA_CORRUPTA\n2,100,3,400,300,0,false\n");
            EstadoJuego conCorrupta = repo.cargar(temp);
            afirmar(repo.lineasInvalidasOmitidas() == 1, "34. Omite línea corrupta sin fallar");
            afirmar(conCorrupta.puntos() == 100 && conCorrupta.oleada() == 2, "35. Conserva registros válidos tras línea corrupta");
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static void afirmar(boolean condicion, String descripcion) {
        if (condicion) {
            pasadas++;
            System.out.println("[OK] " + descripcion);
        } else {
            fallidas++;
            System.out.println("[FALLO] " + descripcion);
        }
    }
}