package geheimschrift.logic;

import java.util.List;

/**
 * Level 2: Das Kind bekommt ein normales Wort und den Schlüssel
 * und muss es selbst verschlüsseln.
 */
public class EncryptLevel extends Level {

    private final CaesarCipher cipher = new CaesarCipher();

    public EncryptLevel(List<Task> tasks) {
        super(2, tasks);
    }

    @Override
    public String getExpectedAnswer(Task task) {
        return task.getCipherWord();
    }

    @Override
    public String getExplanation(Task task) {
        String text = "Mit Schlüssel " + task.getKey() + " gehst du " + task.getKey()
                + " Buchstaben weiter: " + task.getPlainWord() + " wird zu " + task.getCipherWord() + ".";
        if (needsZHint(task)) {
            text = text + " Denk dran: Nach Z kommt wieder A.";
        }
        return text;
    }

    /** Gleiche Sterne-Regel wie in Level 1. */
    @Override
    public int calculateStars() {
        return DecryptLevel.starsForCorrectAnswers(getCorrectAnswers());
    }

    @Override
    public String getTitle() {
        return "Level 2: Verschlüsseln";
    }

    @Override
    public String getInstruction() {
        return "Schreib das Wort in Geheimschrift. Suche jeden Buchstaben außen und lies innen ab.";
    }

    /** Ob bei dieser Aufgabe ein Buchstabe über Z hinausgeht. Dann zeigt die GUI einen Tipp. */
    public boolean needsZHint(Task task) {
        return cipher.passesZ(task.getPlainWord(), task.getKey());
    }
}
