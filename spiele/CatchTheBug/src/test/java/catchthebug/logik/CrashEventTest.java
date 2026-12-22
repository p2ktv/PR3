package catchthebug.logik;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CrashEventTest {

    @Test
    void fuenfKlicksBehebenDenCrash() {
        CrashEvent crash = new CrashEvent();
        for (int i = 0; i < 4; i++) {
            crash.registriereKlick();
        }
        assertFalse(crash.istBehoben());
        assertEquals(1, crash.getFehlendeKlicks());

        crash.registriereKlick();
        assertTrue(crash.istBehoben());
        assertEquals(0, crash.getFehlendeKlicks());
    }

    @Test
    void nachDreiSekundenAbgelaufen() {
        CrashEvent crash = new CrashEvent();
        crash.altern(2950);
        assertFalse(crash.istAbgelaufen());
        crash.altern(50);
        assertTrue(crash.istAbgelaufen());

        crash.registriereKlick();
        assertEquals(5, crash.getFehlendeKlicks());
    }
}
