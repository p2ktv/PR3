package geheimschrift.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Hier stehen alle Wörter und Texte des Spiels an einer Stelle.
 */
public class WordList {

    // Kurze Wörter für Level 1 (entschlüsseln, Schlüssel 1 bis 3)
    private static final String[] LEVEL1_WORDS = {
        "HALLO", "HAUS", "BAUM", "MAUS", "BALL", "SONNE", "BUCH", "HUND",
        "KATZE", "BROT", "FISCH", "BLUME", "TIGER", "APFEL", "KEKS"
    };

    // Wörter für Level 2 (verschlüsseln, Schlüssel 1 bis 5).
    // Einige enden mit Buchstaben weit hinten im Alphabet, damit das Kind über Z hinaus muss.
    private static final String[] LEVEL2_WORDS = {
        "KATZE", "ZEBRA", "PIZZA", "WOLKE", "TURM", "VOGEL", "ZUG", "STERN",
        "PIRAT", "SCHUH", "ROBOTER", "WALD", "TASSE", "ZIRKUS", "MUSIK"
    };

    // Wörter für Level 3 (Code knacken). Sie sollen bekannt und gut erkennbar sein.
    private static final String[] LEVEL3_WORDS = {
        "HAUS", "AUTO", "SCHULE", "COMPUTER", "PAUSE", "ROSE", "GARTEN", "MOND",
        "TELEFON", "LAMPE", "FREUND", "SPIEL", "WASSER", "INSEL", "DRACHE"
    };

    /** Die Botschaft auf dem Agentenausweis hinter der Geheimtür. */
    public static final String SECRET_MESSAGE = "BRAVO";
    public static final int SECRET_KEY = 7;

    public static final String WELCOME_TEXT =
            "Hallo, ich bin Professor Eule! Hilf mir, geheime Nachrichten zu lesen und zu schreiben.";

    public static final String WHEEL_EXPLANATION =
            "So funktioniert die Caesar-Scheibe:\n\n"
            + "- Außen steht das normale Alphabet.\n"
            + "- Innen steht die Geheimschrift.\n"
            + "- Der Schlüssel in der Mitte sagt, wie weit verschoben wird.\n\n"
            + "Beispiel mit Schlüssel 2: Aus A wird C, aus B wird D.\n"
            + "Zum Entschlüsseln liest du innen und schaust, was außen steht.";

    public static final String LEARN_HINT_LEVEL3 =
            "Gut gemacht, Agent!\n\n"
            + "Hast du gemerkt? Es gibt nur 25 Schlüssel.\n"
            + "Wer einfach alle ausprobiert, knackt die Caesar-Schrift ganz schnell.\n"
            + "Echte Verschlüsselung im Internet ist deshalb viel komplizierter.";

    public static final String LOCKED_HINT =
            "Dieses Level ist noch gesperrt. Hol dir zuerst mindestens einen Stern im Level davor!";

    private final Random random;

    /** Normaler Konstruktor für das Spiel. */
    public WordList() {
        this(new Random());
    }

    /** Damit die Wörter immer gleich sind. */
    public WordList(Random random) {
        this.random = random;
    }

    /**
     * Sucht zufällig verschiedene Wörter für ein Level aus.
     *
     * @param levelNumber 1, 2 oder 3
     * @param count       wie viele Wörter gebraucht werden
     * @return Liste ohne doppelte Wörter
     */
    public List<String> getRandomWords(int levelNumber, int count) {
        String[] source = getWords(levelNumber);
        List<String> available = new ArrayList<>();
        for (String word : source) {
            available.add(word);
        }
        List<String> result = new ArrayList<>();
        while (result.size() < count && !available.isEmpty()) {
            int index = random.nextInt(available.size());
            result.add(available.remove(index));
        }
        return result;
    }

    /**
     * Liefert einen zufälligen Schlüssel für das Level.
     * Level 1: 1 bis 3, Level 2: 1 bis 5, Level 3: 1 bis 25.
     */
    public int getRandomKey(int levelNumber) {
        int max;
        if (levelNumber == 1) {
            max = 3;
        } else if (levelNumber == 2) {
            max = 5;
        } else {
            max = 25;
        }
        return random.nextInt(max) + 1;
    }

    /** Gibt alle Wörter eines Levels zurück. */
    public String[] getWords(int levelNumber) {
        if (levelNumber == 1) {
            return LEVEL1_WORDS;
        } else if (levelNumber == 2) {
            return LEVEL2_WORDS;
        } else if (levelNumber == 3) {
            return LEVEL3_WORDS;
        }
        throw new IllegalArgumentException("Dieses Level gibt es nicht: " + levelNumber);
    }
}
