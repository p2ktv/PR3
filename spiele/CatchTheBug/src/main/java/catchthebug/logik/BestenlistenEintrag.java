package catchthebug.logik;

import java.time.LocalDate;

public class BestenlistenEintrag {
    private final String name;
    private final int punkte;
    private final LocalDate datum;

    public BestenlistenEintrag(String name, int punkte, LocalDate datum) {
        this.name = name;
        this.punkte = punkte;
        this.datum = datum;
    }

    public String getName() {
        return name;
    }

    public int getPunkte() {
        return punkte;
    }

    public LocalDate getDatum() {
        return datum;
    }

    public String alsZeile() {
        return name + ";" + punkte + ";" + datum;
    }

    public static BestenlistenEintrag ausZeile(String zeile) {
        String[] teile = zeile.split(";");
        if (teile.length != 3) {
            throw new IllegalArgumentException("Ungültige Zeile: " + zeile);
        }
        return new BestenlistenEintrag(teile[0], Integer.parseInt(teile[1].trim()), LocalDate.parse(teile[2].trim()));
    }
}
