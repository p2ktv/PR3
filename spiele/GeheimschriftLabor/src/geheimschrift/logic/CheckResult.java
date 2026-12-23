package geheimschrift.logic;

/**
 * Ergebnis einer Prüfung. Die GUI liest hier ab, was sie anzeigen soll.
 */
public class CheckResult {

    private final boolean valid;
    private final boolean correct;
    private final String message;
    private final String solution;

    private CheckResult(boolean valid, boolean correct, String message, String solution) {
        this.valid = valid;
        this.correct = correct;
        this.message = message;
        this.solution = solution;
    }

    /** Die Eingabe war ungültig (leer, Zahlen, Umlaute ...). Es wird nichts gewertet. */
    public static CheckResult invalid(String message) {
        return new CheckResult(false, false, message, null);
    }

    /** Die Antwort ist richtig. */
    public static CheckResult correct(String message, String solution) {
        return new CheckResult(true, true, message, solution);
    }

    /** Die Antwort war falsch. Die richtige Lösung wird mitgegeben, damit das Kind daraus lernt. */
    public static CheckResult wrong(String message, String solution) {
        return new CheckResult(true, false, message, solution);
    }

    public boolean isValid() {
        return valid;
    }

    public boolean isCorrect() {
        return correct;
    }

    public String getMessage() {
        return message;
    }

    public String getSolution() {
        return solution;
    }
}
