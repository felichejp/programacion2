package soulknight;

import gamelab.geometry.Collision;
import gamelab.geometry.Rectangle;
import java.util.List;
import java.util.Optional;

public final class PruebasCombate {

    private PruebasCombate() {
    }

    public static void main(String[] args) {
        try {
            int pasadas = ejecutarTodas();
            System.out.println("PruebasCombate: " + pasadas + "/14 pruebas en VERDE.");
        } catch (AssertionError | RuntimeException e) {
            System.err.println("[ROJO] Fallo en PruebasCombate: " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }

    public static int ejecutarTodas() {
        int pasadas = 0;

        prueba07MovimientoCardinal();
        System.out.println("[VERDE] #07 Caballero avanza en direcciones cardinales con rapidez exacta");
        pasadas++;

        prueba08NormalizacionDiagonal();
        System.out.println("[VERDE] #08 Movimiento diagonal normaliza velocidad sin exceder rapidez maxima");
        pasadas++;

        prueba09ColisionContraMuro();
        System.out.println("[VERDE] #09 Colision del caballero contra muro Rectangle impide atravesarlo");
        pasadas++;

        prueba10DanoAbsorbidoPorEscudo();
        System.out.println("[VERDE] #10 Dano recibido se absorbe primero en escudo dejando HP intacto");
        pasadas++;

        prueba11DanoExcedenteEInvulnerabilidad();
        System.out.println("[VERDE] #11 Dano excedente reduce HP y activa ventana de invulnerabilidad");
        pasadas++;

        prueba12RegeneracionAutomaticaEscudo();
        System.out.println("[VERDE] #12 Escudo se regenera automaticamente tras espera sin recibir dano");
        pasadas++;

        prueba13ConsumoEnergiaYPistolaGratuita();
        System.out.println("[VERDE] #13 Energia 0 bloquea armas con costo pero permite PISTOLA_GUARDIA");
        pasadas++;

        prueba14HabilidadDobleArmaYEnfriamiento();
        System.out.println("[VERDE] #14 Habilidad Doble Arma duplica proyectiles sin sobrecosto y respeta enfriamiento");
        pasadas++;

        prueba15SistemaAutoAimYGuardaDistanciaCero();
        System.out.println("[VERDE] #15 SistemaAutoAim elige vivo mas cercano, ignora muertos y evita NaN en dist 0");
        pasadas++;

        prueba16EscopetaCincoPerdigonesYRanurasArma();
        System.out.println("[VERDE] #16 ESCOPETA_RUNICA dispara 5 proyectiles y gestiona 2 ranuras de arma");
        pasadas++;

        prueba17ProyectilColisionMuroYBando();
        System.out.println("[VERDE] #17 Proyectil avanza, respeta bando y se desactiva al chocar con muro");
        pasadas++;

        prueba18SierraMovilPatrullaRiel();
        System.out.println("[VERDE] #18 SierraMovil avanza continuamente e invierte sentido en extremos del riel");
        pasadas++;

        prueba19EnemigoComunYJefeAnilloRadial();
        System.out.println("[VERDE] #19 Enemigo comun dispara y JEFE_GUARDIAN emite anillo radial >= 8 balas");
        pasadas++;

        prueba20OrbeBotinImanYCofreUnico();
        System.out.println("[VERDE] #20 OrbeBotin se imanta dentro de 130 px y Cofre.abrir() entrega una sola vez");
        pasadas++;

        return pasadas;
    }

    private static void prueba07MovimientoCardinal() {
        Caballero c = new Caballero(200.0, 200.0);
        c.mover(1, 0, List.of());
        asegurar(Math.abs(c.x() - (200.0 + ConstantesJuego.RAPIDEZ_CABALLERO)) < 1e-6, "Avance ESTE exacto");
        asegurar(Math.abs(c.y() - 200.0) < 1e-6, "Y sin cambio al mover al ESTE");

        c.mover(0, -1, List.of());
        asegurar(Math.abs(c.y() - (200.0 - ConstantesJuego.RAPIDEZ_CABALLERO)) < 1e-6, "Avance NORTE exacto");
    }

    private static void prueba08NormalizacionDiagonal() {
        Caballero c = new Caballero(300.0, 300.0);
        c.mover(1, 1, List.of());
        double distRecorrida = Math.hypot(c.x() - 300.0, c.y() - 300.0);
        asegurar(Math.abs(distRecorrida - ConstantesJuego.RAPIDEZ_CABALLERO) < 1e-6,
                "Desplazamiento diagonal debe igualar RAPIDEZ_CABALLERO");
    }

    private static void prueba09ColisionContraMuro() {
        Caballero c = new Caballero(100.0, 100.0);
        Rectangle muro = new Rectangle(120.0, 60.0, 40.0, 80.0);
        for (int i = 0; i < 30; i++) {
            c.mover(1, 0, List.of(muro));
        }
        asegurar(!Collision.overlaps(c.circulo(), muro), "El caballero no debe solaparse con el muro");
        asegurar(c.x() + ConstantesJuego.RADIO_CABALLERO <= muro.x() + 1e-6, "El caballero no debe cruzar el muro");
    }

    private static void prueba10DanoAbsorbidoPorEscudo() {
        Caballero c = new Caballero(200.0, 200.0);
        boolean aplicado = c.recibirDano(3);
        asegurar(aplicado, "El dano inicial debe aplicarse");
        asegurar(c.escudo() == ConstantesJuego.ESCUDO_MAX_CABALLERO - 3, "Escudo debe reducirse en 3");
        asegurar(c.hp() == ConstantesJuego.HP_MAX_CABALLERO, "HP debe permanecer intacto");
    }

    private static void prueba11DanoExcedenteEInvulnerabilidad() {
        Caballero c = new Caballero(200.0, 200.0);
        boolean aplicado = c.recibirDano(7);
        asegurar(aplicado, "Dano de 7 debe aplicarse");
        asegurar(c.escudo() == 0, "Escudo debe quedar en 0");
        asegurar(c.hp() == ConstantesJuego.HP_MAX_CABALLERO - 2, "Excedente de 2 debe descontarse del HP");

        boolean duranteInvuln = c.recibirDano(2);
        asegurar(!duranteInvuln, "No debe recibir dano durante ventana de invulnerabilidad");
        asegurar(c.hp() == ConstantesJuego.HP_MAX_CABALLERO - 2, "HP no cambia durante invulnerabilidad");

        for (int i = 0; i < ConstantesJuego.FRAMES_INVULNERABILIDAD_DANO; i++) {
            c.actualizarTimers();
        }
        boolean trasInvuln = c.recibirDano(1);
        asegurar(trasInvuln, "Debe volver a recibir dano tras expirar invulnerabilidad");
        asegurar(c.hp() == ConstantesJuego.HP_MAX_CABALLERO - 3, "HP baja en 1 tras expirar invulnerabilidad");
    }

    private static void prueba12RegeneracionAutomaticaEscudo() {
        Caballero c = new Caballero(200.0, 200.0);
        c.recibirDano(2);
        asegurar(c.escudo() == 3, "Escudo baja a 3");

        for (int i = 0; i < ConstantesJuego.FRAMES_REGEN_ESCUDO_ESPERA - 1; i++) {
            c.actualizarTimers();
        }
        asegurar(c.escudo() == 3, "Escudo aun no regenera antes de FRAMES_REGEN_ESCUDO_ESPERA");

        c.actualizarTimers();
        asegurar(c.escudo() == 4, "Escudo regenera +1 al cumplir espera sin dano");

        for (int i = 0; i < ConstantesJuego.FRAMES_REGEN_ESCUDO_INTERVALO; i++) {
            c.actualizarTimers();
        }
        asegurar(c.escudo() == 5, "Escudo regenera hasta ESCUDO_MAX_CABALLERO tras intervalo");

        for (int i = 0; i < ConstantesJuego.FRAMES_REGEN_ESCUDO_INTERVALO * 2; i++) {
            c.actualizarTimers();
        }
        asegurar(c.escudo() == ConstantesJuego.ESCUDO_MAX_CABALLERO, "Escudo nunca supera maximo");
    }

    private static void prueba13ConsumoEnergiaYPistolaGratuita() {
        Caballero c = new Caballero(200.0, 200.0);
        c.restaurarEstado(200.0, 200.0, 6, 5, 0, 0, 0,
                TipoArma.PISTOLA_GUARDIA, TipoArma.BASTON_ARCANO, 1, 0, 0, 0);
        asegurar(c.armaActiva() == TipoArma.BASTON_ARCANO, "Arma activa debe ser BASTON_ARCANO");

        List<Proyectil> falloPorEnergia = c.intentarDisparar(1.0, 0.0, SpritesJuego.vacio());
        asegurar(falloPorEnergia.isEmpty(), "No debe disparar BASTON_ARCANO con 0 energia");

        c.alternarArma();
        asegurar(c.armaActiva() == TipoArma.PISTOLA_GUARDIA, "Alterna a PISTOLA_GUARDIA");
        List<Proyectil> tiroGratis = c.intentarDisparar(1.0, 0.0, SpritesJuego.vacio());
        asegurar(tiroGratis.size() == 1, "PISTOLA_GUARDIA debe disparar aun con 0 energia");
    }

    private static void prueba14HabilidadDobleArmaYEnfriamiento() {
        Caballero c = new Caballero(200.0, 200.0);
        c.recogerArma(TipoArma.BASTON_ARCANO);
        int energiaAntes = c.energia();

        asegurar(c.activarDobleArma(), "Doble Arma debe activarse inicialmente");
        asegurar(c.dobleArmaActiva(), "Estado dobleArmaActiva debe ser true");
        asegurar(!c.activarDobleArma(), "No debe reactivarse mientras esta en enfriamiento");

        List<Proyectil> rafagaDoble = c.intentarDisparar(1.0, 0.0, SpritesJuego.vacio());
        asegurar(rafagaDoble.size() == 2, "Doble Arma debe duplicar proyectiles de BASTON_ARCANO");
        asegurar(c.energia() == energiaAntes - TipoArma.BASTON_ARCANO.costoEnergia(),
                "Segundo disparo de Doble Arma no debe cobrar energia extra");

        for (int i = 0; i < ConstantesJuego.DURACION_DOBLE_ARMA; i++) {
            c.actualizarTimers();
        }
        asegurar(!c.dobleArmaActiva(), "Doble Arma debe expirar tras DURACION_DOBLE_ARMA");
        asegurar(c.enfriamientoHabilidad() > 0, "Debe seguir en enfriamiento tras expirar duracion");
        asegurar(!c.activarDobleArma(), "No debe activarse antes de terminar enfriamiento total");

        while (c.enfriamientoHabilidad() > 0) {
            c.actualizarTimers();
        }
        asegurar(c.activarDobleArma(), "Debe poder reactivarse al llegar enfriamiento a 0");
    }

    private static void prueba15SistemaAutoAimYGuardaDistanciaCero() {
        Caballero c = new Caballero(100.0, 100.0);
        Enemigo muertoCercano = new Enemigo(TipoEnemigo.DUENDE_LANZADOR, 110.0, 100.0, 0);
        Enemigo vivoCercano = new Enemigo(TipoEnemigo.ESQUELETO_ESCUDERO, 200.0, 100.0);
        Enemigo vivoLejano = new Enemigo(TipoEnemigo.MAGO_RUNICO, 400.0, 100.0);

        Optional<Enemigo> elegido = SistemaAutoAim.buscarObjetivoMasCercano(
                c.x(), c.y(), List.of(muertoCercano, vivoLejano, vivoCercano), List.of());
        asegurar(elegido.isPresent() && elegido.get() == vivoCercano,
                "Debe elegir al enemigo vivo mas cercano ignorando muertos");

        Enemigo superpuesto = new Enemigo(TipoEnemigo.DUENDE_LANZADOR, 100.0, 100.0);
        double[] vecCero = SistemaAutoAim.calcularVectorDisparo(c, List.of(superpuesto), List.of());
        asegurar(vecCero.length == 2 && !Double.isNaN(vecCero[0]) && !Double.isNaN(vecCero[1]),
                "Vector a distancia 0 nunca debe contener NaN");
        asegurar(Math.abs(vecCero[0] - 1.0) < 1e-6 && Math.abs(vecCero[1] - 0.0) < 1e-6,
                "Vector a distancia 0 debe retornar {1.0, 0.0}");

        c.mover(0, -1, List.of());
        double[] vecSinEnemigos = SistemaAutoAim.calcularVectorDisparo(c, List.of(muertoCercano), List.of());
        asegurar(Math.abs(vecSinEnemigos[0] - 0.0) < 1e-6 && Math.abs(vecSinEnemigos[1] + 1.0) < 1e-6,
                "Sin enemigos vivos debe apuntar en la ultima direccion del caballero");
    }

    private static void prueba16EscopetaCincoPerdigonesYRanurasArma() {
        Caballero c = new Caballero(250.0, 250.0);
        asegurar(c.armaPrimaria() == TipoArma.PISTOLA_GUARDIA && c.armaSecundaria() == null,
                "Inicia con pistola primaria y secundaria vacia");

        c.recogerArma(TipoArma.ESCOPETA_RUNICA);
        asegurar(c.armaSecundaria() == TipoArma.ESCOPETA_RUNICA, "Segunda ranura recibe ESCOPETA_RUNICA");
        asegurar(c.armaActiva() == TipoArma.ESCOPETA_RUNICA, "Equipa la nueva arma recogida");

        List<Proyectil> perdigones = c.intentarDisparar(1.0, 0.0, SpritesJuego.vacio());
        asegurar(perdigones.size() == 5, "ESCOPETA_RUNICA debe generar exactamente 5 proyectiles");

        c.alternarArma();
        asegurar(c.armaActiva() == TipoArma.PISTOLA_GUARDIA, "alternarArma vuelve a ranura primaria");
        c.alternarArma();
        asegurar(c.armaActiva() == TipoArma.ESCOPETA_RUNICA, "alternarArma regresa a ranura secundaria");

        c.recogerArma(TipoArma.RIFLE_ASALTO);
        asegurar(c.armaActiva() == TipoArma.RIFLE_ASALTO && c.armaPrimaria() == TipoArma.PISTOLA_GUARDIA,
                "Con ambas ranuras llenas reemplaza el arma activa");
    }

    private static void prueba17ProyectilColisionMuroYBando() {
        Proyectil pJugador = new Proyectil(100.0, 100.0, 10.0, 0.0, 5.0, 3, true, null);
        Proyectil pEnemigo = new Proyectil(100.0, 150.0, -6.0, 0.0, 5.0, 1, false, null);
        asegurar(pJugador.delJugador() && !pEnemigo.delJugador(), "Bandos de proyectil correctos");
        asegurar(pJugador.activo() && pJugador.dano() == 3, "Proyectil inicia activo con su dano");

        Rectangle muro = new Rectangle(115.0, 80.0, 20.0, 40.0);
        pJugador.update(List.of(muro));
        asegurar(!pJugador.activo(), "Proyectil debe desactivarse al impactar contra un muro Rectangle");

        pEnemigo.update(List.of(muro));
        asegurar(pEnemigo.activo() && Math.abs(pEnemigo.x() - 94.0) < 1e-6,
                "Proyectil libre de muros avanza normalmente");
    }

    private static void prueba18SierraMovilPatrullaRiel() {
        SierraMovil sierra = new SierraMovil(100.0, 200.0, 120.0, 200.0, 8.0);
        asegurar(sierra.haciaExtremo2(), "Inicia avanzando hacia extremo 2");

        sierra.update();
        asegurar(Math.abs(sierra.x() - 108.0) < 1e-6, "Avanza 8 px en primer tick");
        sierra.update();
        sierra.update();
        asegurar(Math.abs(sierra.x() - 120.0) < 1e-6, "Alcanza extremo 2 sin pasarse");
        asegurar(!sierra.haciaExtremo2(), "Invierte direccion al llegar al extremo 2");

        sierra.update();
        asegurar(Math.abs(sierra.x() - 112.0) < 1e-6, "Retrocede hacia extremo 1");
    }

    private static void prueba19EnemigoComunYJefeAnilloRadial() {
        Caballero objetivo = new Caballero(480.0, 320.0);
        Enemigo duende = new Enemigo(TipoEnemigo.DUENDE_LANZADOR, 200.0, 320.0);
        double xInicial = duende.x();
        List<Proyectil> disparosDuende = List.of();
        for (int i = 0; i < TipoEnemigo.DUENDE_LANZADOR.cadenciaDisparo(); i++) {
            List<Proyectil> nuevos = duende.actualizarIA(objetivo, List.of(), SpritesJuego.vacio());
            if (!nuevos.isEmpty()) {
                disparosDuende = nuevos;
            }
        }
        asegurar(Math.abs(duende.x() - xInicial) > 0.1, "Enemigo comun debe desplazarse con su IA");
        asegurar(!disparosDuende.isEmpty() && !disparosDuende.get(0).delJugador(),
                "Enemigo comun debe emitir proyectiles enemigos al cumplir cadencia");

        Enemigo jefe = new Enemigo(TipoEnemigo.JEFE_GUARDIAN, 480.0, 160.0);
        List<Proyectil> anilloJefe = List.of();
        for (int i = 0; i < TipoEnemigo.JEFE_GUARDIAN.cadenciaDisparo(); i++) {
            List<Proyectil> nuevos = jefe.actualizarIA(objetivo, List.of(), SpritesJuego.vacio());
            if (!nuevos.isEmpty()) {
                anilloJefe = nuevos;
            }
        }
        asegurar(anilloJefe.size() >= 8,
                "JEFE_GUARDIAN debe disparar anillo radial de al menos 8 proyectiles (obtenido: "
                        + anilloJefe.size() + ")");
    }

    private static void prueba20OrbeBotinImanYCofreUnico() {
        Caballero c = new Caballero(300.0, 300.0);
        OrbeBotin orbeCercano = new OrbeBotin(TipoBotin.ORO, 400.0, 300.0);
        OrbeBotin orbeLejano = new OrbeBotin(TipoBotin.ENERGIA, 500.0, 300.0);

        orbeCercano.update(c);
        orbeLejano.update(c);
        asegurar(orbeCercano.x() < 400.0, "Orbe dentro de 130 px debe acercarse al caballero");
        asegurar(Math.abs(orbeLejano.x() - 500.0) < 1e-6, "Orbe fuera de 130 px no se imanta");

        c.aplicarBotin(TipoBotin.ORO);
        asegurar(c.oro() == TipoBotin.ORO.cantidad(), "Aplicar botin ORO suma oro");

        Cofre cofre = new Cofre(310.0, 300.0, TipoArma.RIFLE_ASALTO, false);
        asegurar(cofre.cercaDe(c), "Cofre a 10 px debe detectar cercania del caballero");
        Optional<TipoArma> primeraApertura = cofre.abrir();
        Optional<TipoArma> segundaApertura = cofre.abrir();
        asegurar(primeraApertura.isPresent() && primeraApertura.get() == TipoArma.RIFLE_ASALTO,
                "Primera apertura entrega el arma contenida");
        asegurar(cofre.abierto() && segundaApertura.isEmpty(),
                "Segunda apertura de cofre ya abierto debe retornar Optional.empty()");
    }

    private static void asegurar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }
}
