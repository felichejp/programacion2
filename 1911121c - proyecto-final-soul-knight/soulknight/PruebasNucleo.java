package soulknight;

import gamelab.graphics.GameImage;

public final class PruebasNucleo {

    private PruebasNucleo() {
    }

    public static void main(String[] args) {
        try {
            int pasadas = ejecutarTodas();
            System.out.println("PruebasNucleo: " + pasadas + "/6 pruebas en VERDE.");
        } catch (AssertionError | RuntimeException e) {
            System.err.println("[ROJO] Fallo en PruebasNucleo: " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }

    public static int ejecutarTodas() {
        int pasadas = 0;

        prueba01DireccionesYConstantes();
        System.out.println("[VERDE] #01 Direccion.opuesta(), deltas cardinales y ConstantesJuego validos");
        pasadas++;

        prueba02CatalogoArmas();
        System.out.println("[VERDE] #02 TipoArma respeta estadisticas exactas de especificacion");
        pasadas++;

        prueba03CatalogoEnemigosBotinSalasYEstados();
        System.out.println("[VERDE] #03 TipoEnemigo, TipoBotin, TipoSala y EstadoJuego cumplen contratos");
        pasadas++;

        prueba04SpritesJuegoVacioYSelectores();
        System.out.println("[VERDE] #04 SpritesJuego.vacio() y selectores de sprites son seguros ante nulos");
        pasadas++;

        prueba05CargaDeLos15SpritesPng();
        System.out.println("[VERDE] #05 CargadorRecursos.cargarSprites() verifica los 15 sprites del juego");
        pasadas++;

        prueba06CargaSeguraAnteRutasInvalidas();
        System.out.println("[VERDE] #06 CargadorRecursos.cargarSeguro() retorna null limpiamente ante recursos faltantes");
        pasadas++;

        return pasadas;
    }

    private static void prueba01DireccionesYConstantes() {
        asegurar(Direccion.NORTE.dx() == 0 && Direccion.NORTE.dy() == -1, "NORTE debe ser (0, -1)");
        asegurar(Direccion.SUR.dx() == 0 && Direccion.SUR.dy() == 1, "SUR debe ser (0, 1)");
        asegurar(Direccion.ESTE.dx() == 1 && Direccion.ESTE.dy() == 0, "ESTE debe ser (1, 0)");
        asegurar(Direccion.OESTE.dx() == -1 && Direccion.OESTE.dy() == 0, "OESTE debe ser (-1, 0)");

        asegurar(Direccion.NORTE.opuesta() == Direccion.SUR, "Opuesta de NORTE debe ser SUR");
        asegurar(Direccion.SUR.opuesta() == Direccion.NORTE, "Opuesta de SUR debe ser NORTE");
        asegurar(Direccion.ESTE.opuesta() == Direccion.OESTE, "Opuesta de ESTE debe ser OESTE");
        asegurar(Direccion.OESTE.opuesta() == Direccion.ESTE, "Opuesta de OESTE debe ser ESTE");

        asegurar(ConstantesJuego.ANCHO_PANTALLA == 960, "ANCHO_PANTALLA debe ser 960");
        asegurar(ConstantesJuego.ALTO_PANTALLA == 640, "ALTO_PANTALLA debe ser 640");
        asegurar(ConstantesJuego.GROSOR_MURO == 48, "GROSOR_MURO debe ser 48");
        asegurar(ConstantesJuego.ANCHO_PUERTA == 96, "ANCHO_PUERTA debe ser 96");
        asegurar(Math.abs(ConstantesJuego.RADIO_CABALLERO - 16.0) < 1e-9, "RADIO_CABALLERO debe ser 16.0");
        asegurar(Math.abs(ConstantesJuego.RAPIDEZ_CABALLERO - 3.8) < 1e-9, "RAPIDEZ_CABALLERO debe ser 3.8");
        asegurar(ConstantesJuego.HP_MAX_CABALLERO == 6, "HP_MAX_CABALLERO debe ser 6");
        asegurar(ConstantesJuego.ESCUDO_MAX_CABALLERO == 5, "ESCUDO_MAX_CABALLERO debe ser 5");
        asegurar(ConstantesJuego.ENERGIA_MAX_CABALLERO == 180, "ENERGIA_MAX_CABALLERO debe ser 180");
        asegurar(ConstantesJuego.FRAMES_INVULNERABILIDAD_DANO == 35, "FRAMES_INVULNERABILIDAD_DANO debe ser 35");
        asegurar(ConstantesJuego.FRAMES_REGEN_ESCUDO_ESPERA == 180, "FRAMES_REGEN_ESCUDO_ESPERA debe ser 180");
        asegurar(ConstantesJuego.FRAMES_REGEN_ESCUDO_INTERVALO == 60, "FRAMES_REGEN_ESCUDO_INTERVALO debe ser 60");
        asegurar(ConstantesJuego.DURACION_DOBLE_ARMA == 240, "DURACION_DOBLE_ARMA debe ser 240");
        asegurar(ConstantesJuego.ENFRIAMIENTO_DOBLE_ARMA == 480, "ENFRIAMIENTO_DOBLE_ARMA debe ser 480");
        asegurar(Math.abs(ConstantesJuego.RADIO_IMAN_BOTIN - 130.0) < 1e-9, "RADIO_IMAN_BOTIN debe ser 130.0");
        asegurar(ConstantesJuego.PISOS_TOTALES == 3, "PISOS_TOTALES debe ser 3");
        asegurar(Math.abs(ConstantesJuego.MARGEN_APARICION_PUERTA - 58.0) < 1e-9, "MARGEN_APARICION_PUERTA debe ser 58.0");
        asegurar(ConstantesJuego.FRAMES_ENFRIAMIENTO_PUERTA == 15, "FRAMES_ENFRIAMIENTO_PUERTA debe ser 15");
    }

    private static void prueba02CatalogoArmas() {
        asegurar("Pistola Guardia".equals(TipoArma.PISTOLA_GUARDIA.nombreVisible()), "Nombre pistola");
        asegurar(TipoArma.PISTOLA_GUARDIA.costoEnergia() == 0, "Pistola costo 0");
        asegurar(TipoArma.PISTOLA_GUARDIA.dano() == 2, "Pistola dano 2");
        asegurar(TipoArma.PISTOLA_GUARDIA.cadenciaFrames() == 16, "Pistola cadencia 16");
        asegurar(TipoArma.PISTOLA_GUARDIA.proyectilesPorDisparo() == 1, "Pistola 1 proyectil");
        asegurar(Math.abs(TipoArma.PISTOLA_GUARDIA.dispersionGrados() - 0.0) < 1e-9, "Pistola dispersion 0.0");
        asegurar(Math.abs(TipoArma.PISTOLA_GUARDIA.rapidezProyectil() - 8.5) < 1e-9, "Pistola rapidez 8.5");
        asegurar(Math.abs(TipoArma.PISTOLA_GUARDIA.radioProyectil() - 5.0) < 1e-9, "Pistola radio 5.0");

        asegurar("Rifle Asalto".equals(TipoArma.RIFLE_ASALTO.nombreVisible()), "Nombre rifle");
        asegurar(TipoArma.RIFLE_ASALTO.costoEnergia() == 1, "Rifle costo 1");
        asegurar(TipoArma.RIFLE_ASALTO.dano() == 2, "Rifle dano 2");
        asegurar(TipoArma.RIFLE_ASALTO.cadenciaFrames() == 7, "Rifle cadencia 7");
        asegurar(TipoArma.RIFLE_ASALTO.proyectilesPorDisparo() == 1, "Rifle 1 proyectil");
        asegurar(Math.abs(TipoArma.RIFLE_ASALTO.dispersionGrados() - 4.0) < 1e-9, "Rifle dispersion 4.0");
        asegurar(Math.abs(TipoArma.RIFLE_ASALTO.rapidezProyectil() - 9.5) < 1e-9, "Rifle rapidez 9.5");
        asegurar(Math.abs(TipoArma.RIFLE_ASALTO.radioProyectil() - 4.5) < 1e-9, "Rifle radio 4.5");

        asegurar("Escopeta Runica".equals(TipoArma.ESCOPETA_RUNICA.nombreVisible()), "Nombre escopeta");
        asegurar(TipoArma.ESCOPETA_RUNICA.costoEnergia() == 3, "Escopeta costo 3");
        asegurar(TipoArma.ESCOPETA_RUNICA.dano() == 2, "Escopeta dano 2");
        asegurar(TipoArma.ESCOPETA_RUNICA.cadenciaFrames() == 28, "Escopeta cadencia 28");
        asegurar(TipoArma.ESCOPETA_RUNICA.proyectilesPorDisparo() == 5, "Escopeta 5 perdigones");
        asegurar(Math.abs(TipoArma.ESCOPETA_RUNICA.dispersionGrados() - 22.0) < 1e-9, "Escopeta dispersion 22.0");
        asegurar(Math.abs(TipoArma.ESCOPETA_RUNICA.rapidezProyectil() - 8.0) < 1e-9, "Escopeta rapidez 8.0");
        asegurar(Math.abs(TipoArma.ESCOPETA_RUNICA.radioProyectil() - 4.5) < 1e-9, "Escopeta radio 4.5");

        asegurar("Baston Arcano".equals(TipoArma.BASTON_ARCANO.nombreVisible()), "Nombre baston");
        asegurar(TipoArma.BASTON_ARCANO.costoEnergia() == 4, "Baston costo 4");
        asegurar(TipoArma.BASTON_ARCANO.dano() == 5, "Baston dano 5");
        asegurar(TipoArma.BASTON_ARCANO.cadenciaFrames() == 24, "Baston cadencia 24");
        asegurar(TipoArma.BASTON_ARCANO.proyectilesPorDisparo() == 1, "Baston 1 proyectil");
        asegurar(Math.abs(TipoArma.BASTON_ARCANO.dispersionGrados() - 0.0) < 1e-9, "Baston dispersion 0.0");
        asegurar(Math.abs(TipoArma.BASTON_ARCANO.rapidezProyectil() - 7.0) < 1e-9, "Baston rapidez 7.0");
        asegurar(Math.abs(TipoArma.BASTON_ARCANO.radioProyectil() - 8.0) < 1e-9, "Baston radio 8.0");
    }

    private static void prueba03CatalogoEnemigosBotinSalasYEstados() {
        for (TipoEnemigo enemigo : TipoEnemigo.values()) {
            asegurar(enemigo.hpMax() > 0, "hpMax debe ser positivo");
            asegurar(enemigo.radio() > 0.0, "radio debe ser positivo");
            asegurar(enemigo.rapidez() > 0.0, "rapidez debe ser positiva");
            asegurar(enemigo.cadenciaDisparo() > 0, "cadenciaDisparo debe ser positiva");
            asegurar(enemigo.puntosOro() > 0, "puntosOro debe ser positivo");
        }
        asegurar(TipoEnemigo.DUENDE_LANZADOR.hpMax() == 6 && TipoEnemigo.DUENDE_LANZADOR.puntosOro() == 5, "Stats duende");
        asegurar(TipoEnemigo.ESQUELETO_ESCUDERO.hpMax() == 9 && TipoEnemigo.ESQUELETO_ESCUDERO.puntosOro() == 7, "Stats esqueleto");
        asegurar(TipoEnemigo.MAGO_RUNICO.hpMax() == 8 && TipoEnemigo.MAGO_RUNICO.puntosOro() == 9, "Stats mago");
        asegurar(TipoEnemigo.JEFE_GUARDIAN.hpMax() == 60 && TipoEnemigo.JEFE_GUARDIAN.puntosOro() == 40, "Stats jefe");
        asegurar(TipoEnemigo.JEFE_GUARDIAN.hpMax() > TipoEnemigo.MAGO_RUNICO.hpMax(), "Jefe debe superar HP de mago");

        asegurar(TipoBotin.ORO.cantidad() == 5, "ORO debe valer 5");
        asegurar(TipoBotin.ENERGIA.cantidad() == 8, "ENERGIA debe valer 8");
        asegurar(TipoBotin.POCION_VIDA.cantidad() == 2, "POCION_VIDA debe valer 2");

        asegurar(TipoSala.values().length == 5, "Deben existir 5 tipos de sala");
        asegurar(TipoSala.valueOf("INICIO") == TipoSala.INICIO && TipoSala.valueOf("JEFE") == TipoSala.JEFE, "Tipos sala");

        asegurar(EstadoJuego.values().length == 5, "Deben existir 5 estados de juego");
        asegurar(EstadoJuego.valueOf("PAUSADO") == EstadoJuego.PAUSADO && EstadoJuego.valueOf("VICTORIA") == EstadoJuego.VICTORIA, "Estados juego");
    }

    private static void prueba04SpritesJuegoVacioYSelectores() {
        SpritesJuego vacio = SpritesJuego.vacio();
        asegurar(vacio != null, "SpritesJuego.vacio() no debe ser null");
        asegurar(vacio.caballero() == null && vacio.jefe() == null && vacio.portal() == null && vacio.orbe() == null,
                "Referencias de SpritesJuego.vacio() deben ser null");
        for (TipoArma arma : TipoArma.values()) {
            asegurar(vacio.spriteArma(arma) == null, "spriteArma en vacio debe ser null");
        }
        for (TipoEnemigo enemigo : TipoEnemigo.values()) {
            asegurar(vacio.spriteEnemigo(enemigo) == null, "spriteEnemigo en vacio debe ser null");
        }
        asegurar(vacio.spriteArma(null) == null, "spriteArma(null) debe ser null");
        asegurar(vacio.spriteEnemigo(null) == null, "spriteEnemigo(null) debe ser null");

        GameImage imgPistola = crearImagenFicticia(24, 12);
        GameImage imgRifle = crearImagenFicticia(28, 12);
        GameImage imgEscopeta = crearImagenFicticia(28, 12);
        GameImage imgBaston = crearImagenFicticia(28, 12);
        GameImage imgDuende = crearImagenFicticia(28, 28);
        GameImage imgEsqueleto = crearImagenFicticia(30, 30);
        GameImage imgMago = crearImagenFicticia(30, 30);
        GameImage imgJefe = crearImagenFicticia(56, 56);

        SpritesJuego poblado = new SpritesJuego(
                crearImagenFicticia(32, 32),
                imgDuende,
                imgEsqueleto,
                imgMago,
                imgJefe,
                imgPistola,
                imgRifle,
                imgEscopeta,
                imgBaston,
                crearImagenFicticia(12, 12),
                crearImagenFicticia(12, 12),
                crearImagenFicticia(32, 32),
                crearImagenFicticia(32, 28),
                crearImagenFicticia(48, 48),
                crearImagenFicticia(16, 16)
        );

        asegurar(poblado.spriteArma(TipoArma.PISTOLA_GUARDIA) == imgPistola, "Selector pistola");
        asegurar(poblado.spriteArma(TipoArma.RIFLE_ASALTO) == imgRifle, "Selector rifle");
        asegurar(poblado.spriteArma(TipoArma.ESCOPETA_RUNICA) == imgEscopeta, "Selector escopeta");
        asegurar(poblado.spriteArma(TipoArma.BASTON_ARCANO) == imgBaston, "Selector baston");

        asegurar(poblado.spriteEnemigo(TipoEnemigo.DUENDE_LANZADOR) == imgDuende, "Selector duende");
        asegurar(poblado.spriteEnemigo(TipoEnemigo.ESQUELETO_ESCUDERO) == imgEsqueleto, "Selector esqueleto");
        asegurar(poblado.spriteEnemigo(TipoEnemigo.MAGO_RUNICO) == imgMago, "Selector mago");
        asegurar(poblado.spriteEnemigo(TipoEnemigo.JEFE_GUARDIAN) == imgJefe, "Selector jefe");
    }

    private static void prueba05CargaDeLos15SpritesPng() {
        SpritesJuego sprites = CargadorRecursos.cargarSprites();
        asegurar(sprites != null, "CargadorRecursos.cargarSprites() nunca debe retornar null");

        boolean recursosEnClasspath = PruebasNucleo.class.getResource("/sprites/caballero.png") != null;
        if (recursosEnClasspath) {
            GameImage[] todas = {
                sprites.caballero(),
                sprites.duende(),
                sprites.esqueleto(),
                sprites.mago(),
                sprites.jefe(),
                sprites.pistola(),
                sprites.rifle(),
                sprites.escopeta(),
                sprites.baston(),
                sprites.balaJugador(),
                sprites.balaEnemiga(),
                sprites.sierra(),
                sprites.cofre(),
                sprites.portal(),
                sprites.orbe()
            };
            for (int i = 0; i < todas.length; i++) {
                asegurar(todas[i] != null, "El sprite #" + (i + 1) + " no debe ser null cuando /sprites esta en el classpath");
                asegurar(todas[i].width() > 0 && todas[i].height() > 0,
                        "El sprite #" + (i + 1) + " debe tener dimensiones positivas");
            }
        }
    }

    private static void prueba06CargaSeguraAnteRutasInvalidas() {
        asegurar(CargadorRecursos.cargarSeguro("/sprites/inexistente_no_existe_404.png") == null,
                "Ruta inexistente debe retornar null");
        asegurar(CargadorRecursos.cargarSeguro(null) == null,
                "Ruta null debe retornar null");
        asegurar(CargadorRecursos.cargarSeguro("") == null,
                "Ruta vacia debe retornar null");
        asegurar(CargadorRecursos.cargarSeguro("   ") == null,
                "Ruta en blanco debe retornar null");
    }

    private static GameImage crearImagenFicticia(int ancho, int alto) {
        return new GameImage() {
            @Override
            public int width() {
                return ancho;
            }

            @Override
            public int height() {
                return alto;
            }
        };
    }

    private static void asegurar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }
}
