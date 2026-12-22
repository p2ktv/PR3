package catchthebug.logik;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CatchTheBugSpielTest {
    private CatchTheBugSpiel spiel;
    private TestListener listener;

    @BeforeEach
    void vorbereiten() {
        spiel = new CatchTheBugSpiel(new Random(1));
        listener = new TestListener();
        spiel.setListener(listener);
    }

    @Test
    void startSetztAllesZurueck() {
        spiel.starteSpiel(Schwierigkeit.LEICHT);
        spiel.getSpielfeld().setzeElement(0, virus());
        spiel.klickeSlot(0);
        spiel.starteSpiel(Schwierigkeit.MITTEL);

        assertEquals(0, spiel.getPunkte());
        assertEquals(CatchTheBugSpiel.START_LEBEN, spiel.getLeben());
        assertEquals(CatchTheBugSpiel.SPIELZEIT, spiel.getRestzeit());
        assertEquals(SpielZustand.LAEUFT, spiel.getZustand());
    }

    @Test
    void virusTreffenGibtPunkte() {
        spiel.starteSpiel(Schwierigkeit.LEICHT);
        spiel.getSpielfeld().setzeElement(4, virus());

        spiel.klickeSlot(4);

        assertEquals(10, spiel.getPunkte());
        assertEquals(1, spiel.getGefangeneBugs());
        assertNull(spiel.getSpielfeld().getElement(4));
        assertEquals(List.of(4), listener.treffer);
    }

    @Test
    void leeresLochTutNichts() {
        spiel.starteSpiel(Schwierigkeit.LEICHT);
        spiel.klickeSlot(3);
        spiel.klickeSlot(-1);
        spiel.klickeSlot(99);

        assertEquals(0, spiel.getPunkte());
        assertEquals(3, spiel.getLeben());
        assertEquals(SpielZustand.LAEUFT, spiel.getZustand());
    }

    @Test
    void gutesProgrammKostetLebenUndPausiert() {
        spiel.starteSpiel(Schwierigkeit.LEICHT);
        spiel.getSpielfeld().setzeElement(2, firewall());

        spiel.klickeSlot(2);

        assertEquals(2, spiel.getLeben());
        assertEquals(SpielZustand.LERNFEEDBACK, spiel.getZustand());
        assertEquals("Firewall", listener.fehlklick.getName());

        int zeitVorher = spiel.getRestzeit();
        spiel.tick(1000);
        assertEquals(zeitVorher, spiel.getRestzeit());

        spiel.bestaetigeFeedback();
        assertEquals(SpielZustand.LAEUFT, spiel.getZustand());
    }

    @Test
    void letztesLebenBeendetNachFeedback() {
        spiel.starteSpiel(Schwierigkeit.LEICHT);
        for (int i = 0; i < 3; i++) {
            spiel.getSpielfeld().setzeElement(0, firewall());
            spiel.klickeSlot(0);
            if (i < 2) {
                spiel.bestaetigeFeedback();
            }
        }
        assertEquals(SpielZustand.LERNFEEDBACK, spiel.getZustand());
        assertTrue(listener.endPunkte < 0);

        spiel.bestaetigeFeedback();

        assertEquals(SpielZustand.BEENDET, spiel.getZustand());
        assertEquals(0, listener.endPunkte);
    }

    @Test
    void spielEndetNachSechzigSekunden() {
        spiel.starteSpiel(Schwierigkeit.MITTEL);
        for (int i = 0; i < 1200; i++) {
            spiel.tick(50);
        }
        assertEquals(SpielZustand.BEENDET, spiel.getZustand());
        assertEquals(0, spiel.getRestzeit());
        assertEquals(1, listener.anzahlEnde);
    }

    @Test
    void elementeTauchenAufUndVerschwinden() {
        spiel.starteSpiel(Schwierigkeit.LEICHT);
        spiel.tick(500);
        assertEquals(1, belegteSlots());

        for (int i = 0; i < 100; i++) {
            spiel.tick(50);
            assertTrue(belegteSlots() <= Schwierigkeit.LEICHT.getMaxGleichzeitig());
        }
    }

    @Test
    void pauseHaeltZeitAn() {
        spiel.starteSpiel(Schwierigkeit.LEICHT);
        spiel.pausieren();
        spiel.tick(5000);
        assertEquals(CatchTheBugSpiel.SPIELZEIT, spiel.getRestzeit());

        spiel.getSpielfeld().setzeElement(0, virus());
        spiel.klickeSlot(0);
        assertEquals(0, spiel.getPunkte());

        spiel.fortsetzen();
        spiel.tick(1000);
        assertEquals(CatchTheBugSpiel.SPIELZEIT - 1000, spiel.getRestzeit());
    }

    @Test
    void crashKommtNurImLevelSchwer() {
        spiel.starteSpiel(Schwierigkeit.MITTEL);
        for (int i = 0; i < 1199; i++) {
            spiel.tick(50);
            assertTrue(spiel.getZustand() != SpielZustand.CRASH);
        }

        spiel.starteSpiel(Schwierigkeit.SCHWER);
        boolean crashGesehen = false;
        for (int i = 0; i < 1199 && !crashGesehen; i++) {
            spiel.tick(50);
            crashGesehen = spiel.getZustand() == SpielZustand.CRASH;
        }
        assertTrue(crashGesehen);
    }

    @Test
    void crashBehebenGibtBonus() {
        starteCrash();
        assertNotNull(listener.crash);
        assertNull(spiel.getSpielfeld().getElement(0));

        for (int i = 0; i < 5; i++) {
            spiel.klickeReboot();
        }

        assertEquals(CatchTheBugSpiel.CRASH_BONUS, spiel.getPunkte());
        assertEquals(3, spiel.getLeben());
        assertEquals(SpielZustand.LAEUFT, spiel.getZustand());
        assertEquals(Boolean.TRUE, listener.crashBehoben);
    }

    @Test
    void crashNichtBehobenKostetLeben() {
        starteCrash();
        spiel.klickeReboot();
        spiel.klickeReboot();
        int zeitVorher = spiel.getRestzeit();

        for (int i = 0; i < 60; i++) {
            spiel.tick(50);
        }

        assertEquals(0, spiel.getPunkte());
        assertEquals(2, spiel.getLeben());
        assertEquals(SpielZustand.LAEUFT, spiel.getZustand());
        assertEquals(Boolean.FALSE, listener.crashBehoben);
        assertEquals(zeitVorher, spiel.getRestzeit());
    }

    @Test
    void wildesKlickenStuerztNichtAb() {
        spiel.starteSpiel(Schwierigkeit.SCHWER);
        Random zufall = new Random(5);
        for (int i = 0; i < 2000; i++) {
            spiel.tick(50);
            spiel.klickeSlot(zufall.nextInt(9));
            spiel.klickeReboot();
            spiel.bestaetigeFeedback();
        }
        assertEquals(SpielZustand.BEENDET, spiel.getZustand());
        assertTrue(spiel.getPunkte() >= 0);
        assertEquals(1, listener.anzahlEnde);
    }

    private void starteCrash() {
        spiel.starteSpiel(Schwierigkeit.SCHWER);
        spiel.setCrashZeitpunkt(CatchTheBugSpiel.SPIELZEIT - 100);
        spiel.getSpielfeld().setzeElement(0, firewall());
        spiel.tick(50);
        spiel.tick(50);
        assertEquals(SpielZustand.CRASH, spiel.getZustand());
    }

    private int belegteSlots() {
        int anzahl = 0;
        for (int i = 0; i < Spielfeld.ANZAHL_SLOTS; i++) {
            if (spiel.getSpielfeld().getElement(i) != null) {
                anzahl++;
            }
        }
        return anzahl;
    }

    private Schaedling virus() {
        return new Schaedling("Virus", "virus.png", 2000, 10);
    }

    private NuetzlichesProgramm firewall() {
        return new NuetzlichesProgramm("Firewall", "firewall.png", 2000, "Test");
    }

    private static class TestListener implements SpielListener {
        List<Integer> treffer = new ArrayList<>();
        NuetzlichesProgramm fehlklick;
        CrashEvent crash;
        Boolean crashBehoben;
        int endPunkte = -1;
        int anzahlEnde;

        @Override
        public void spielstandGeaendert() {
        }

        @Override
        public void virusGetroffen(int slot) {
            treffer.add(slot);
        }

        @Override
        public void fehlklick(NuetzlichesProgramm p) {
            fehlklick = p;
        }

        @Override
        public void crashGestartet(CrashEvent c) {
            crash = c;
        }

        @Override
        public void crashBeendet(boolean behoben) {
            crashBehoben = behoben;
        }

        @Override
        public void spielBeendet(int punkte, int bugs, int daten) {
            endPunkte = punkte;
            anzahlEnde++;
        }
    }
}
