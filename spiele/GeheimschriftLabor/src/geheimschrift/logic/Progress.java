package geheimschrift.logic;

/**
 * Der Spielfortschritt: die besten Sterne pro Level und ob der Ton an ist.
 */
public class Progress {

    public static final int LEVEL_COUNT = 3;
    public static final int MAX_STARS = 3;

    private final int[] stars = new int[LEVEL_COUNT];
    private boolean soundOn = true;

    /** Ein neuer Fortschritt hat 0 Sterne in allen Leveln und Ton an. */
    public Progress() {
    }

    /**
     * Gibt die Sterne eines Levels zurück.
     *
     * @param levelNumber 1 bis 3
     */
    public int getStars(int levelNumber) {
        checkLevelNumber(levelNumber);
        return stars[levelNumber - 1];
    }

    /**
     * Trägt ein neues Ergebnis ein. Es zählt immer der beste Wert,
     * ein schlechteres Ergebnis überschreibt nichts.
     *
     * @return true, wenn sich etwas geändert hat
     */
    public boolean updateStars(int levelNumber, int newStars) {
        checkLevelNumber(levelNumber);
        int value = limitStars(newStars);
        if (value > stars[levelNumber - 1]) {
            stars[levelNumber - 1] = value;
            return true;
        }
        return false;
    }

    /**
     * Setzt die Sterne direkt. Das brauche ich nur beim Laden aus der Datei.
     */
    public void setStars(int levelNumber, int value) {
        checkLevelNumber(levelNumber);
        stars[levelNumber - 1] = limitStars(value);
    }

    /** Level 1 ist immer frei, die anderen ab einem Stern im Level davor. */
    public boolean isLevelUnlocked(int levelNumber) {
        checkLevelNumber(levelNumber);
        if (levelNumber == 1) {
            return true;
        }
        return stars[levelNumber - 2] >= 1;
    }

    /** True, wenn alle Level 3 Sterne haben. Dann geht die Geheimtür auf. */
    public boolean allLevelsPerfect() {
        for (int i = 0; i < LEVEL_COUNT; i++) {
            if (stars[i] < MAX_STARS) {
                return false;
            }
        }
        return true;
    }

    /** True, wenn noch gar kein Stern gesammelt wurde */
    public boolean isEmpty() {
        for (int i = 0; i < LEVEL_COUNT; i++) {
            if (stars[i] > 0) {
                return false;
            }
        }
        return true;
    }

    public boolean isSoundOn() {
        return soundOn;
    }

    public void setSoundOn(boolean soundOn) {
        this.soundOn = soundOn;
    }

    private int limitStars(int value) {
        if (value < 0) {
            return 0;
        }
        if (value > MAX_STARS) {
            return MAX_STARS;
        }
        return value;
    }

    private void checkLevelNumber(int levelNumber) {
        if (levelNumber < 1 || levelNumber > LEVEL_COUNT) {
            throw new IllegalArgumentException("Ungültige Levelnummer: " + levelNumber);
        }
    }
}
