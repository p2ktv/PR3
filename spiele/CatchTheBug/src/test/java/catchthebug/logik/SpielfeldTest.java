package catchthebug.logik;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class SpielfeldTest {

    @Test
    void spawntNichtMehrAlsErlaubt() {
        Spielfeld feld = new Spielfeld(new Random(3));
        for (int i = 0; i < 20; i++) {
            feld.spawneElement(Schwierigkeit.MITTEL);
        }
        int belegt = 0;
        for (int i = 0; i < Spielfeld.ANZAHL_SLOTS; i++) {
            if (feld.getElement(i) != null) {
                belegt++;
            }
        }
        assertEquals(Schwierigkeit.MITTEL.getMaxGleichzeitig(), belegt);
    }

    @Test
    void abgelaufeneElementeVerschwinden() {
        Spielfeld feld = new Spielfeld();
        feld.setzeElement(1, new Schaedling("Virus", "virus.png", 100, 10));
        feld.setzeElement(2, new Schaedling("Virus", "virus.png", 500, 10));

        List<SpielElement> weg = feld.altern(100);

        assertEquals(1, weg.size());
        assertNull(feld.getElement(1));
        assertTrue(feld.getElement(2) != null);
    }

    @Test
    void leerenEntferntAlles() {
        Spielfeld feld = new Spielfeld(new Random(1));
        for (int i = 0; i < 5; i++) {
            feld.spawneElement(Schwierigkeit.SCHWER);
        }
        feld.leeren();
        for (int i = 0; i < Spielfeld.ANZAHL_SLOTS; i++) {
            assertNull(feld.getElement(i));
        }
    }

    @Test
    void erzeugtGuteUndBoeseElemente() {
        Spielfeld feld = new Spielfeld(new Random(9));
        boolean gut = false;
        boolean boese = false;
        for (int i = 0; i < 200; i++) {
            feld.leeren();
            feld.spawneElement(Schwierigkeit.LEICHT);
            for (int j = 0; j < Spielfeld.ANZAHL_SLOTS; j++) {
                SpielElement element = feld.getElement(j);
                if (element != null) {
                    gut |= !element.istSchaedlich();
                    boese |= element.istSchaedlich();
                }
            }
        }
        assertTrue(gut);
        assertTrue(boese);
    }
}
