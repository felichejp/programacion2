package tetrismano.game;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MenuSelectorTest {
    private final MenuSelector menu = new MenuSelector();

    @Test
    @DisplayName("Por defecto esta seleccionada la mano derecha")
    void defaultIsRight() {
        assertEquals(PlayMode.RIGHT, menu.selected());
    }

    @Test
    @DisplayName("Izquierda/derecha recorren las opciones de forma circular")
    void wrapsAround() {
        menu.right();
        assertEquals(PlayMode.ANY, menu.selected());
        menu.right();
        assertEquals(PlayMode.LEFT, menu.selected());
        menu.left();
        assertEquals(PlayMode.ANY, menu.selected());
    }

    @Test
    @DisplayName("Mantener la pinza 30 frames elige la opcion")
    void pinchHoldSelects() {
        Optional<PlayMode> r = Optional.empty();
        for (int i = 0; i < MenuSelector.HOLD_FRAMES - 1; i++) r = menu.updatePinch(true, false);
        assertTrue(r.isEmpty());
        assertEquals(PlayMode.LEFT, menu.selected());
        assertTrue(menu.progress() > 0.9);
        assertEquals(Optional.of(PlayMode.LEFT), menu.updatePinch(true, false));
    }

    @Test
    @DisplayName("Soltar la pinza reinicia la carga")
    void releasingResets() {
        for (int i = 0; i < 20; i++) menu.updatePinch(false, true);
        menu.updatePinch(false, false);
        assertEquals(0, menu.progress(), 1e-9);
    }

    @Test
    @DisplayName("Pinza con las dos manos = cualquiera")
    void bothHandsSelectAny() {
        menu.updatePinch(true, true);
        assertEquals(PlayMode.ANY, menu.selected());
    }

    @Test
    @DisplayName("select() fuera de rango lanza excepcion")
    void selectOutOfRange() {
        assertThrows(IllegalArgumentException.class, () -> menu.select(3));
    }
}
