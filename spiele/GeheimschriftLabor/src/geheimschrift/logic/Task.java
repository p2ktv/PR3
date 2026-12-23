package geheimschrift.logic;

/**
 * Eine einzelne Aufgabe: ein normales Wort, das passende Geheimwort und der Schlüssel.
 */
public class Task {

    private final String plainWord;
    private final String cipherWord;
    private final int key;

    public Task(String plainWord, String cipherWord, int key) {
        this.plainWord = plainWord;
        this.cipherWord = cipherWord;
        this.key = key;
    }

    public String getPlainWord() {
        return plainWord;
    }

    public String getCipherWord() {
        return cipherWord;
    }

    public int getKey() {
        return key;
    }

    @Override
    public String toString() {
        return plainWord + " -> " + cipherWord + " (Schlüssel " + key + ")";
    }
}
