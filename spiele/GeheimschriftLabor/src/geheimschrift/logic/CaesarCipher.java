package geheimschrift.logic;

/**
 * Verschlüsselt und entschlüsselt Wörter mit der Caesar-Verschiebung.
 * Jeder Buchstabe wird um den Schlüssel im Alphabet verschoben.
 * Nach Z kommt wieder A.
 */
public class CaesarCipher {

    public static final int ALPHABET_LENGTH = 26;

    /**
     * Verschlüsselt ein Wort mit dem angegebenen Schlüssel.
     *
     * @param text Wort aus Großbuchstaben A bis Z
     * @param key  Schlüssel (wird auf 0 bis 25 gebracht)
     * @return das verschlüsselte Wort
     */
    public String encrypt(String text, int key) {
        return shiftText(text, key);
    }

    /**
     * Entschlüsselt ein Wort. Dafür verschiebe in andere richtung
     *
     * @param text geheimes Wort aus Großbuchstaben
     * @param key  Schlüssel, mit dem verschlüsselt wurde
     * @return das Klartext Wort
     */
    public String decrypt(String text, int key) {
        return shiftText(text, -key);
    }

    /**
     * Verschiebt einen einzelnen Buchstaben. Zeichen, die keine Großbuchstaben
     * sind bleiben unverändern um abstürze zu vermeiden
     */
    public char shiftChar(char c, int key) {
        if (c < 'A' || c > 'Z') {
            return c;
        }
        int position = c - 'A';
        int newPosition = (position + normalizeKey(key)) % ALPHABET_LENGTH;
        return (char) ('A' + newPosition);
    }

    /**
     * Bringt jeden Schlüssel in den Bereich 0 bis 25.
     * Beispiel: -3 wird zu 23 und 27 wird zu 1.
     */
    public int normalizeKey(int key) {
        int result = key % ALPHABET_LENGTH;
        if (result < 0) {
            result = result + ALPHABET_LENGTH;
        }
        return result;
    }

    /**
     * Prüft, ob beim Verschlüsseln mindestens ein Buchstabe über Z hinaus geht.
     */
    public boolean passesZ(String text, int key) {
        if (text == null) {
            return false;
        }
        int k = normalizeKey(key);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= 'A' && c <= 'Z' && (c - 'A') + k >= ALPHABET_LENGTH) {
                return true;
            }
        }
        return false;
    }

    private String shiftText(String text, int key) {
        if (text == null) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            result.append(shiftChar(text.charAt(i), key));
        }
        return result.toString();
    }
}
