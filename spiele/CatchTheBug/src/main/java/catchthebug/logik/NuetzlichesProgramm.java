package catchthebug.logik;

public class NuetzlichesProgramm extends SpielElement {
    private final String erklaerung;

    public NuetzlichesProgramm(String name, String bild, int anzeigedauer, String erklaerung) {
        super(name, bild, anzeigedauer);
        this.erklaerung = erklaerung;
    }

    @Override
    public boolean istSchaedlich() {
        return false;
    }

    public String getErklaerung() {
        return erklaerung;
    }
}
