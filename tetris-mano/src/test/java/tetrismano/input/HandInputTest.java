package tetrismano.input;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HandInputTest {
    private final AtomicLong clock = new AtomicLong(10_000);
    private HandInput input;

    @BeforeEach
    void setUp() { input = new HandInput(clock::get); }

    @Test
    @DisplayName("Antes de recibir datos no hay rastreador")
    void nothingBeforeFirstPacket() {
        assertFalse(input.trackerSeen());
        assertFalse(input.trackerAlive());
        assertNull(input.hand(Side.RIGHT));
    }

    @Test
    @DisplayName("Una mano recibida esta disponible y caduca a los 300 ms")
    void handExpires() {
        input.accept(HandFixtures.block("R", 0, 0.5, 0.5));
        assertNotNull(input.hand(Side.RIGHT));
        assertNull(input.hand(Side.LEFT));
        clock.addAndGet(HandInput.STALE_MS);
        assertNull(input.hand(Side.RIGHT));
    }

    @Test
    @DisplayName("El rastreador se considera vivo durante 1 s tras el ultimo paquete")
    void trackerAliveWindow() {
        input.accept("");
        assertTrue(input.trackerSeen());
        assertTrue(input.trackerAlive());
        clock.addAndGet(HandInput.ALIVE_MS);
        assertFalse(input.trackerAlive());
        assertTrue(input.trackerSeen());
    }

    @Test
    @DisplayName("Un paquete sin manos borra las manos anteriores")
    void emptyPacketClearsHands() {
        input.accept(HandFixtures.block("L", 0, 0.5, 0.5));
        input.accept("");
        assertNull(input.hand(Side.LEFT));
    }

    @Test
    @DisplayName("Sin error al inicio")
    void noErrorInitially() {
        assertNull(input.error());
    }
}
