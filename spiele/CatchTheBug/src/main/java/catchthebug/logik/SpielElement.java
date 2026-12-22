package catchthebug.logik;

public abstract class SpielElement {
    private final String name;
    private final String bild;
    private int verbleibendeZeit;

    public SpielElement(String name, String bild, int anzeigedauer) {
        this.name = name;
        this.bild = bild;
        this.verbleibendeZeit = anzeigedauer;
    }

    public void altern(int ms) {
        verbleibendeZeit -= ms;
    }

    public boolean istAbgelaufen() {
        return verbleibendeZeit <= 0;
    }

    public String getName() {
        return name;
    }

    public String getBild() {
        return bild;
    }

    public abstract boolean istSchaedlich();
}
