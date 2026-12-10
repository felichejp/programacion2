package inicio;

import gamelab.geometry.Circle;
import gamelab.geometry.Collision;
import java.util.List;

/** Centraliza búsquedas y reglas de colisión del juego. */
public final class BuscadorColisiones {
    private static final double TOLERANCIA = 1e-6;

    private BuscadorColisiones() { }

    public static boolean hayHongo(Circle hitbox, List<Hongo> hongos) {
        return buscarHongo(hitbox, hongos) != null;
    }

    public static Hongo buscarHongo(Circle hitbox, List<Hongo> hongos) {
        for (Hongo hongo : hongos) {
            if (Collision.overlaps(hitbox, hongo.circulo())) return hongo;
        }
        return null;
    }

    /** Busca un hongo cuyo centro coincide con el centro de la celda indicada. */
    public static Hongo buscarHongoEnCelda(double x, double y, List<Hongo> hongos) {
        for (Hongo hongo : hongos) {
            if (Math.abs(hongo.x() - x) < TOLERANCIA
                    && Math.abs(hongo.y() - y) < TOLERANCIA) return hongo;
        }
        return null;
    }

    /** Un saltarín que está recorriendo un salto es intangible. */
    public static boolean hayInsectoTocando(Circle hitbox, List<InsectoSaltarin> insectos) {
        for (InsectoSaltarin insecto : insectos) {
            if (!insecto.estaSaltando() && Collision.overlaps(hitbox, insecto.circulo())) return true;
        }
        return false;
    }

    public static boolean hayJugadorImpactado(Circle hitbox, List<EntidadMovil> enemigos) {
        return buscarGuzano(hitbox, enemigos) != null || buscarInsecto(hitbox, enemigos) != null;
    }

    public static InsectoSaltarin buscarInsecto(Circle hitbox, List<EntidadMovil> enemigos) {
        for (EntidadMovil enemigo : enemigos) {
            if (enemigo instanceof InsectoSaltarin insecto && !insecto.estaSaltando()
                    && Collision.overlaps(hitbox, insecto.circulo())) return insecto;
        }
        return null;
    }

    public static Guzano buscarGuzano(Circle hitbox, List<EntidadMovil> enemigos) {
        for (EntidadMovil enemigo : enemigos) {
            if (enemigo instanceof Guzano gusano && Collision.overlaps(hitbox, gusano.circulo())) {
                return gusano;
            }
        }
        return null;
    }

    /** Contacto de gusanos que se mueven por celdas; se ignora el mero contacto tangencial. */
    public static boolean hayGuzanoEnCelda(double x, double y, List<Guzano> gusanos, Guzano excluir) {
        for (Guzano gusano : gusanos) {
            if (gusano == excluir) continue;
            double distancia = Math.hypot(x - gusano.x(), y - gusano.y());
            if (distancia < Configuraciones.Entidad.DIAMETRO - TOLERANCIA) return true;
        }
        return false;
    }
}
