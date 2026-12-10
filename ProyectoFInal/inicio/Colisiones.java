package inicio;

import gamelab.geometry.Collision;

import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public final class Colisiones {
    private Colisiones() {}

    public static int resolver(Player player, List<Enemy> enemigos) {
        ListIterator<Enemy> itA = enemigos.listIterator();
        while (itA.hasNext()) {
            Enemy a = itA.next();
            if (!a.estaActivo()) continue;

            if (player != null && Collision.overlaps(player.circulo(), a.circulo())) {
                a.destruir();
                player.recibirImpacto();
            }

            // Empieza despues de a para revisar cada par una sola vez
            ListIterator<Enemy> itB = enemigos.listIterator(itA.nextIndex());
            while (itB.hasNext()) {
                Enemy b = itB.next();
                if (!b.estaActivo()) continue;
                if (Collision.overlaps(a.circulo(), b.circulo())) {
                    a.destruir();
                    b.destruir();
                }
            }
        }

        // Se quitan al final con Iterator para no modificar la lista mientras se recorre
        int destruidos = 0;
        Iterator<Enemy> it = enemigos.iterator();
        while (it.hasNext()) {
            if (it.next().estaDestruido()) {
                it.remove();
                destruidos++;
            }
        }
        return destruidos;
    }

    /** Aplica los consumibles que toca el player y quita los recogidos o caducados. */
    public static int resolverConsumibles(Player player, List<Consumible> consumibles) {
        int recogidos = 0;
        Iterator<Consumible> it = consumibles.iterator();
        while (it.hasNext()) {
            Consumible c = it.next();
            if (player != null && !player.estaMuerto()
                    && Collision.overlaps(player.circulo(), c.circulo()) && c.aplicar(player)) {
                recogidos++;
            }
            if (c.estaRecogido() || c.estaCaducado()) {
                it.remove();
            }
        }
        return recogidos;
    }
}
