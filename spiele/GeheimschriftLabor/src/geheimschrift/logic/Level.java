package geheimschrift.logic;

import java.util.ArrayList;
import java.util.List;

/**
 * Oberklasse für alle drei Level. Hier steht alles, was die Level gemeinsam haben:
 * Aufgabenliste, Punkte, Anzahl richtiger Antworten und das Weiterschalten.
 * Was genau die richtige Antwort ist, legen die Unterklassen fest.
 */
public abstract class Level {

    public static final int TASKS_PER_LEVEL = 5;
    public static final int POINTS_PER_TASK = 10;

    private final int number;
    private final List<Task> tasks;
    private final InputValidator validator = new InputValidator();

    private int currentIndex = 0;
    private int points = 0;
    private int correctAnswers = 0;

    // So zählt ein Doppelklick auf "Prüfen" nicht zweimal.
    private boolean currentAnswered = false;

    protected Level(int number, List<Task> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            throw new IllegalArgumentException("Ein Level braucht mindestens eine Aufgabe.");
        }
        this.number = number;
        this.tasks = new ArrayList<>(tasks);
    }

    /**
     * Prüft die Eingabe des Kindes.
     * Ungültige Eingaben werden nicht gewertet und kosten nichts.
     *
     * @return das Ergebnis oder null, wenn die Aufgabe schon gewertet wurde
     */
    public CheckResult checkAnswer(String input) {
        if (currentAnswered || isLost()) {
            return null;
        }
        String error = validator.getErrorMessage(input);
        if (error != null) {
            return CheckResult.invalid(error);
        }
        String answer = validator.normalize(input);
        Task task = getCurrentTask();
        String expected = getExpectedAnswer(task);
        currentAnswered = true;

        if (answer.equals(expected)) {
            points = points + POINTS_PER_TASK;
            correctAnswers++;
            return CheckResult.correct("Richtig! " + getExplanation(task), expected);
        } else {
            onWrongAnswer();
            return CheckResult.wrong("Leider falsch. Richtig ist " + expected + ". " + getExplanation(task), expected);
        }
    }

    /** Wird bei einer falschen Antwort aufgerufen. Level 3 zieht hier ein Leben ab. */
    protected void onWrongAnswer() {
        // In Level 1 und 2 passiert hier nichts.
    }

    /** Die Antwort, die das Kind eintippen muss. */
    public abstract String getExpectedAnswer(Task task);

    /** Kurze Erklärung, die nach jeder Antwort angezeigt wird. */
    public abstract String getExplanation(Task task);

    /** Berechnet die Sterne am Ende des Levels (0 bis 3). */
    public abstract int calculateStars();

    /** Titel für die Anzeige, z. B. "Level 1: Entschlüsseln". */
    public abstract String getTitle();

    /** Kurzer Auftrag für das Kind. */
    public abstract String getInstruction();

    /** Ob in diesem Level der Schlüssel angezeigt wird. In Level 3 ist er geheim. */
    public boolean isKeyVisible() {
        return true;
    }

    /** Ob das Level verloren ist. Nur Level 3 kann verloren werden. */
    public boolean isLost() {
        return false;
    }

    public boolean hasNextTask() {
        return currentIndex < tasks.size() - 1;
    }

    /**
     * Schaltet zur nächsten Aufgabe. Das geht nur, wenn die aktuelle
     * Aufgabe schon gewertet wurde.
     *
     * @return true, wenn es weitergeht
     */
    public boolean nextTask() {
        if (!currentAnswered || !hasNextTask()) {
            return false;
        }
        currentIndex++;
        currentAnswered = false;
        onTaskStarted();
        return true;
    }

    /** Wird beim Start jeder neuen Aufgabe aufgerufen . */
    protected void onTaskStarted() {
    }

    /** Ein Level ist fertig, wenn die letzte Aufgabe gewertet wurde. */
    public boolean isFinished() {
        return currentAnswered && !hasNextTask();
    }

    public Task getCurrentTask() {
        return tasks.get(currentIndex);
    }

    /** Nummer der aktuellen Aufgabe, ab 1 gezählt. */
    public int getTaskNumber() {
        return currentIndex + 1;
    }

    public int getTaskCount() {
        return tasks.size();
    }

    public boolean isCurrentAnswered() {
        return currentAnswered;
    }

    public int getNumber() {
        return number;
    }

    public int getPoints() {
        return points;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }
}
