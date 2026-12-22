package catchthebug.logik;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Spielfeld {
    public static final int ANZAHL_SLOTS = 9;

    private final SpielElement[] slots = new SpielElement[ANZAHL_SLOTS];
    private final Random zufall;

    public Spielfeld() {
        this(new Random());
    }

    public Spielfeld(Random zufall) {
        this.zufall = zufall;
    }

    public List<SpielElement> altern(int ms) {
        List<SpielElement> abgelaufen = new ArrayList<>();
        for (int i = 0; i < ANZAHL_SLOTS; i++) {
            if (slots[i] != null) {
                slots[i].altern(ms);
                if (slots[i].istAbgelaufen()) {
                    abgelaufen.add(slots[i]);
                    slots[i] = null;
                }
            }
        }
        return abgelaufen;
    }

    public void spawneElement(Schwierigkeit s) {
        if (anzahlBelegt() >= s.getMaxGleichzeitig()) {
            return;
        }
        List<Integer> frei = new ArrayList<>();
        for (int i = 0; i < ANZAHL_SLOTS; i++) {
            if (slots[i] == null) {
                frei.add(i);
            }
        }
        int slot = frei.get(zufall.nextInt(frei.size()));
        slots[slot] = erzeugeElement(s);
    }

    public SpielElement getElement(int index) {
        if (index < 0 || index >= ANZAHL_SLOTS) {
            return null;
        }
        return slots[index];
    }

    public void entferne(int index) {
        if (index >= 0 && index < ANZAHL_SLOTS) {
            slots[index] = null;
        }
    }

    public void leeren() {
        for (int i = 0; i < ANZAHL_SLOTS; i++) {
            slots[i] = null;
        }
    }

    void setzeElement(int index, SpielElement element) {
        slots[index] = element;
    }

    private int anzahlBelegt() {
        int anzahl = 0;
        for (SpielElement element : slots) {
            if (element != null) {
                anzahl++;
            }
        }
        return anzahl;
    }

    private SpielElement erzeugeElement(Schwierigkeit s) {
        int dauer = s.getAnzeigedauer();
        int wurf = zufall.nextInt(10);
        switch (wurf) {
            case 0, 1, 2:
                return new Schaedling("Virus", "virus.png", dauer, 10);
            case 3, 4:
                return new Schaedling("Trojaner", "trojaner.png", dauer, 15);
            case 5, 6:
                return new Schaedling("Phishing-Link", "phishing.png", dauer, 20);
            case 7:
                return new NuetzlichesProgramm("Firewall", "firewall.png", dauer,
                        "Die Firewall ist wie ein Türsteher für deinen Computer. "
                                + "Sie passt auf, dass keine Fremden über das Internet hereinkommen.");
            case 8:
                return new NuetzlichesProgramm("Virenscanner", "virenscanner.png", dauer,
                        "Der Virenscanner sucht auf deinem Computer nach Viren und Trojanern "
                                + "und macht sie unschädlich. Er ist also auf deiner Seite!");
            default:
                return new NuetzlichesProgramm("Eigene Datei", "datei.png", dauer,
                        "Das war eine deiner eigenen Dateien, zum Beispiel ein Foto oder deine Hausaufgaben. "
                                + "Wenn sie kaputt geht, ist sie vielleicht für immer weg.");
        }
    }
}
