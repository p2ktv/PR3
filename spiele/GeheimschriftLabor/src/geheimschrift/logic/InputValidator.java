package geheimschrift.logic;

/**
 * Prüft die Eingaben des Kindes, bevor sie gewertet werden.
 * Erlaubt sind nur die Buchstaben A bis Z (groß oder klein), höchstens 12 Zeichen.
 */
public class InputValidator {

    public static final int MAX_LENGTH = 12;

    /**
     * Prüft, ob die Eingabe gültig ist.
     *
     * @param input Text aus dem Eingabefeld (darf auch null sein)
     * @return true, wenn nur Buchstaben A bis Z enthalten sind
     */
    public boolean isValid(String input) {
        return getErrorMessage(input) == null;
    }

    /**
     * Liefert einen kindgerechten Hinweis, was an der Eingabe falsch ist.
     * Wenn alles passt, gebe ich null zurück.
     */
    public String getErrorMessage(String input) {
        if (input == null) {
            return "Bitte tippe zuerst ein Wort ein.";
        }
        // Umlaute prüfen, weil toUpperCase aus "ß" einfach "SS" macht.
        if (containsUmlaut(input)) {
            return "Umlaute und ß kommen auf der Scheibe nicht vor. Bitte nur A bis Z.";
        }
        String text = normalize(input);
        if (text.isEmpty()) {
            return "Bitte tippe zuerst ein Wort ein.";
        }
        if (text.length() > MAX_LENGTH) {
            return "Das Wort ist zu lang. Es dürfen höchstens " + MAX_LENGTH + " Buchstaben sein.";
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '0' && c <= '9') {
                return "Zahlen gibt es in der Geheimschrift nicht. Bitte nur Buchstaben.";
            }
            if (c == ' ') {
                return "Bitte nur ein Wort ohne Leerzeichen eintippen.";
            }
            if (c < 'A' || c > 'Z') {
                return "Bitte nur Buchstaben von A bis Z eintippen.";
            }
        }
        return null;
    }

    /** Sucht nach ä, ö, ü und ß (klein und groß). */
    private boolean containsUmlaut(String text) {
        String umlaute = "äöüÄÖÜßẞ";
        for (int i = 0; i < text.length(); i++) {
            if (umlaute.indexOf(text.charAt(i)) >= 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Entfernt Leerzeichen am Anfang und Ende und macht alles groß.
     * So ist die Groß- und Kleinschreibung egal.
     */
    public String normalize(String input) {
        if (input == null) {
            return "";
        }
        return input.trim().toUpperCase();
    }
}
