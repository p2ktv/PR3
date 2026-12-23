package geheimschrift.logic;

import java.util.List;

/**
 * Level 1: Das Kind bekommt ein geheimes Wort und den Schlüssel
 * und muss das normale Wort herausfinden.
 */
public class DecryptLevel extends Level {

    public DecryptLevel(List<Task> tasks) {
        super(1, tasks);
    }

    @Override
    public String getExpectedAnswer(Task task) {
        return task.getPlainWord();
    }

    @Override
    public String getExplanation(Task task) {
        return "Mit Schlüssel " + task.getKey() + " gehst du auf der Scheibe "
                + task.getKey() + " Buchstaben zurück: " + task.getCipherWord()
                + " wird zu " + task.getPlainWord() + ".";
    }

    /** 5 richtig = 3 Sterne, 4 richtig = 2 Sterne, 3 richtig = 1 Stern, sonst 0. */
    @Override
    public int calculateStars() {
        return starsForCorrectAnswers(getCorrectAnswers());
    }

    @Override
    public String getTitle() {
        return "Level 1: Entschlüsseln";
    }

    @Override
    public String getInstruction() {
        return "Lies das geheime Wort mit der Scheibe. Innen steht die Geheimschrift, außen das normale Alphabet.";
    }

    /**
     * Diese Umrechnung wird genutzt in Level 1 und Level 2.
     * Deshalb ist sie static und Level 2 kann sie auch aufrufen.
     */
    static int starsForCorrectAnswers(int correct) {
        if (correct >= 5) {
            return 3;
        } else if (correct == 4) {
            return 2;
        } else if (correct == 3) {
            return 1;
        }
        return 0;
    }
}
