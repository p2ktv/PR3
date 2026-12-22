package catchthebug.logik;

public class Schaedling extends SpielElement {
    private final int punkte;

    public Schaedling(String name, String bild, int anzeigedauer, int punkte) {
        super(name, bild, anzeigedauer);
        this.punkte = punkte;
    }

    @Override
    public boolean istSchaedlich() {
        return true;
    }

    public int getPunkte() {
        return punkte;
    }
}
