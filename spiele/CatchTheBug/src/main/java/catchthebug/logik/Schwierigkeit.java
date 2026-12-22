package catchthebug.logik;

public enum Schwierigkeit {
    LEICHT("Leicht", 2200, 1000, 2, false),
    MITTEL("Mittel", 1600, 750, 3, false),
    SCHWER("Schwer", 1100, 550, 4, true);

    private final String anzeigename;
    private final int anzeigedauer;
    private final int spawnIntervall;
    private final int maxGleichzeitig;
    private final boolean crashMoeglich;

    Schwierigkeit(String anzeigename, int anzeigedauer, int spawnIntervall, int maxGleichzeitig, boolean crashMoeglich) {
        this.anzeigename = anzeigename;
        this.anzeigedauer = anzeigedauer;
        this.spawnIntervall = spawnIntervall;
        this.maxGleichzeitig = maxGleichzeitig;
        this.crashMoeglich = crashMoeglich;
    }

    public int getAnzeigedauer() {
        return anzeigedauer;
    }

    public int getSpawnIntervall() {
        return spawnIntervall;
    }

    public int getMaxGleichzeitig() {
        return maxGleichzeitig;
    }

    public boolean istCrashMoeglich() {
        return crashMoeglich;
    }

    @Override
    public String toString() {
        return anzeigename;
    }
}
