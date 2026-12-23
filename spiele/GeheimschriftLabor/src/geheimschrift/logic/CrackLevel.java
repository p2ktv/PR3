package geheimschrift.logic;

import java.util.List;

/**
 * Level 3: Der Schlüssel ist geheim. Das Kind dreht die Scheibe,
 * sieht sofort eine Vorschau und hat 3 Leben.
 */
public class CrackLevel extends Level {

    public static final int START_LIVES = 3;

    private final CaesarCipher cipher = new CaesarCipher();
    private int lives = START_LIVES;
    private int wheelSetting = 0;
    private boolean hintUsed = false;

    public CrackLevel(List<Task> tasks) {
        super(3, tasks);
    }

    @Override
    public String getExpectedAnswer(Task task) {
        return task.getPlainWord();
    }

    @Override
    public String getExplanation(Task task) {
        return "Der geheime Schlüssel war " + task.getKey() + ".";
    }

    /** Hier bei einer falschen Antwort ein Leben abziehen. */
    @Override
    protected void onWrongAnswer() {
        if (lives > 0) {
            lives--;
        }
    }

    /**
     * Bei jeder neuen Aufgabe darf der Tipp wieder einmal benutzt werden
     * und die Scheibe steht wieder auf 0.
     */
    @Override
    protected void onTaskStarted() {
        hintUsed = false;
        wheelSetting = 0;
    }

    /**
     * Sterne nach übrigen Leben: 3 Leben = 3 Sterne usw.
     * Wenn das Level verloren ist, gibt es 0 Sterne.
     */
    @Override
    public int calculateStars() {
        if (isLost()) {
            return 0;
        }
        return lives;
    }

    @Override
    public boolean isLost() {
        return lives <= 0;
    }

    @Override
    public boolean isKeyVisible() {
        return false;
    }

    @Override
    public String getTitle() {
        return "Level 3: Code knacken";
    }

    @Override
    public String getInstruction() {
        return "Den Schlüssel kennt niemand! Dreh die Scheibe, bis in der Vorschau ein echtes Wort steht.";
    }

    /**
     * Dreht die Scheibe um einen Schritt nach links (-1) oder rechts (+1).
     * Die Einstellung bleibt immer zwischen 0 und 25.
     *
     * @return die neue Vorschau
     */
    public String rotateWheel(int direction) {
        if (direction > 0) {
            wheelSetting = cipher.normalizeKey(wheelSetting + 1);
        } else if (direction < 0) {
            wheelSetting = cipher.normalizeKey(wheelSetting - 1);
        }
        return getPreview();
    }

    /** Das geheime Wort mit der aktuellen Scheibeneinstellung entschlüsselt. */
    public String getPreview() {
        return cipher.decrypt(getCurrentTask().getCipherWord(), wheelSetting);
    }

    /**
     * Gibt den ersten Buchstaben der Lösung zurück, aber nur einmal pro Aufgabe.
     *
     * @return der Buchstabe als Text oder null, wenn der Tipp schon benutzt wurde
     */
    public String useHint() {
        if (hintUsed) {
            return null;
        }
        hintUsed = true;
        return getCurrentTask().getPlainWord().substring(0, 1);
    }

    public boolean isHintUsed() {
        return hintUsed;
    }

    public int getLives() {
        return lives;
    }

    public int getWheelSetting() {
        return wheelSetting;
    }
}
