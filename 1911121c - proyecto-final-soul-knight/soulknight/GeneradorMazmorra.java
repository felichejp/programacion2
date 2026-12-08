package soulknight;

import gamelab.geometry.Rectangle;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

public final class GeneradorMazmorra {

    private static final TipoArma[] ARMAS_COFRE = {
        TipoArma.RIFLE_ASALTO,
        TipoArma.ESCOPETA_RUNICA,
        TipoArma.BASTON_ARCANO
    };

    private GeneradorMazmorra() {
    }

    public static MapaPiso generarPiso(int numeroPiso, long semilla) {
        int piso = Math.max(1, numeroPiso);
        Random rng = new Random(semilla ^ (piso * 0x9E3779B97F4A7C15L));

        SalaMazmorra salaInicio = new SalaMazmorra(0, 0, TipoSala.INICIO);
        SalaMazmorra salaCombate1 = new SalaMazmorra(1, 0, TipoSala.COMBATE);
        SalaMazmorra salaCofre = new SalaMazmorra(1, -1, TipoSala.COFRE);
        SalaMazmorra salaCombate2 = new SalaMazmorra(2, 0, TipoSala.COMBATE);

        TipoSala tipoFinal = (piso >= ConstantesJuego.PISOS_TOTALES)
                ? TipoSala.JEFE
                : TipoSala.PORTAL;
        SalaMazmorra salaFinal = new SalaMazmorra(3, 0, tipoFinal);

        conectarSimetrico(salaInicio, Direccion.ESTE, salaCombate1);
        conectarSimetrico(salaCombate1, Direccion.NORTE, salaCofre);
        conectarSimetrico(salaCombate1, Direccion.ESTE, salaCombate2);
        conectarSimetrico(salaCombate2, Direccion.ESTE, salaFinal);

        configurarSalaInicio(salaInicio);
        configurarSalaCombateUno(salaCombate1, piso, rng);
        configurarSalaCofre(salaCofre, piso, rng);
        configurarSalaCombateDos(salaCombate2, piso, rng);
        configurarSalaFinal(salaFinal, piso, tipoFinal);

        salaInicio.entrarSala();

        Map<String, SalaMazmorra> mapaSalas = new LinkedHashMap<>();
        registrar(mapaSalas, salaInicio);
        registrar(mapaSalas, salaCombate1);
        registrar(mapaSalas, salaCofre);
        registrar(mapaSalas, salaCombate2);
        registrar(mapaSalas, salaFinal);

        return new MapaPiso(piso, semilla, mapaSalas, 0, 0);
    }

    private static void conectarSimetrico(SalaMazmorra origen, Direccion dir, SalaMazmorra destino) {
        origen.conectar(dir);
        destino.conectar(dir.opuesta());
    }

    private static void registrar(Map<String, SalaMazmorra> mapa, SalaMazmorra sala) {
        mapa.put(MapaPiso.clave(sala.col(), sala.fila()), sala);
    }

    private static void configurarSalaInicio(SalaMazmorra sala) {
        sala.agregarObstaculoInterior(new Rectangle(220.0, 170.0, 48.0, 48.0));
        sala.agregarObstaculoInterior(new Rectangle(692.0, 422.0, 48.0, 48.0));
    }

    private static void configurarSalaCombateUno(SalaMazmorra sala, int piso, Random rng) {
        sala.agregarObstaculoInterior(new Rectangle(230.0, 175.0, 52.0, 48.0));
        sala.agregarObstaculoInterior(new Rectangle(678.0, 417.0, 52.0, 48.0));

        double rapidezSierra = 2.2 + piso * 0.25;
        sala.sierras().add(new SierraMovil(595.0, 195.0, 765.0, 195.0, rapidezSierra));
        sala.sierras().add(new SierraMovil(195.0, 445.0, 365.0, 445.0, rapidezSierra));

        sala.enemigos().add(new Enemigo(TipoEnemigo.DUENDE_LANZADOR, 640.0, 250.0));
        sala.enemigos().add(new Enemigo(TipoEnemigo.ESQUELETO_ESCUDERO, 660.0, 390.0));
        if (piso >= 2 || rng.nextBoolean()) {
            sala.enemigos().add(new Enemigo(TipoEnemigo.DUENDE_LANZADOR, 330.0, 210.0));
        }
    }

    private static void configurarSalaCofre(SalaMazmorra sala, int piso, Random rng) {
        TipoArma recompensa = ARMAS_COFRE[rng.nextInt(ARMAS_COFRE.length)];
        sala.fijarCofre(new Cofre(
                ConstantesJuego.ANCHO_PANTALLA / 2.0,
                ConstantesJuego.ALTO_PANTALLA / 2.0,
                recompensa,
                false));

        double rapidez = 2.1 + piso * 0.2;
        sala.sierras().add(new SierraMovil(195.0, 195.0, 365.0, 195.0, rapidez));
        sala.sierras().add(new SierraMovil(595.0, 445.0, 765.0, 445.0, rapidez));
    }

    private static void configurarSalaCombateDos(SalaMazmorra sala, int piso, Random rng) {
        sala.agregarObstaculoInterior(new Rectangle(678.0, 175.0, 52.0, 48.0));
        sala.agregarObstaculoInterior(new Rectangle(230.0, 417.0, 52.0, 48.0));

        double rapidezSierra = 2.4 + piso * 0.25;
        sala.sierras().add(new SierraMovil(195.0, 195.0, 365.0, 195.0, rapidezSierra));
        sala.sierras().add(new SierraMovil(595.0, 445.0, 765.0, 445.0, rapidezSierra));

        sala.enemigos().add(new Enemigo(TipoEnemigo.MAGO_RUNICO, 650.0, 260.0));
        sala.enemigos().add(new Enemigo(TipoEnemigo.ESQUELETO_ESCUDERO, 610.0, 385.0));
        sala.enemigos().add(new Enemigo(
                rng.nextBoolean() ? TipoEnemigo.MAGO_RUNICO : TipoEnemigo.DUENDE_LANZADOR,
                350.0,
                360.0));
        if (piso >= 2) {
            sala.enemigos().add(new Enemigo(TipoEnemigo.ESQUELETO_ESCUDERO, 720.0, 320.0));
        }
    }

    private static void configurarSalaFinal(SalaMazmorra sala, int piso, TipoSala tipoFinal) {
        sala.agregarObstaculoInterior(new Rectangle(230.0, 175.0, 48.0, 48.0));
        sala.agregarObstaculoInterior(new Rectangle(230.0, 417.0, 48.0, 48.0));

        double rapidezSierra = 2.6 + piso * 0.2;
        sala.sierras().add(new SierraMovil(600.0, 195.0, 760.0, 195.0, rapidezSierra));
        sala.sierras().add(new SierraMovil(600.0, 445.0, 760.0, 445.0, rapidezSierra));

        if (tipoFinal == TipoSala.JEFE) {
            sala.enemigos().add(new Enemigo(TipoEnemigo.JEFE_GUARDIAN, 680.0, 320.0));
            sala.enemigos().add(new Enemigo(TipoEnemigo.MAGO_RUNICO, 610.0, 240.0));
        } else {
            sala.enemigos().add(new Enemigo(TipoEnemigo.MAGO_RUNICO, 670.0, 250.0));
            sala.enemigos().add(new Enemigo(TipoEnemigo.ESQUELETO_ESCUDERO, 670.0, 390.0));
            if (piso >= 2) {
                sala.enemigos().add(new Enemigo(TipoEnemigo.MAGO_RUNICO, 580.0, 320.0));
            }
        }
    }
}
