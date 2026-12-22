package catchthebug.logik;

public class CrashEvent {
    private final int benoetigteKlicks = 5;
    private int klicks;
    private int restzeit = 3000;

    public void registriereKlick() {
        if (!istBehoben() && !istAbgelaufen()) {
            klicks++;
        }
    }

    public void altern(int ms) {
        restzeit -= ms;
    }

    public boolean istBehoben() {
        return klicks >= benoetigteKlicks;
    }

    public boolean istAbgelaufen() {
        return restzeit <= 0;
    }

    public int getFehlendeKlicks() {
        return Math.max(0, benoetigteKlicks - klicks);
    }

    public int getRestzeit() {
        return Math.max(0, restzeit);
    }
}
