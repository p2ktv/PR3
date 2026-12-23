package geheimschrift.logic;

/**
 * Über dieses Interface meldet die Logik Änderungen an die GUI.
 * So kennt die Logikschicht keine einzige Swing-Klasse.
 */
public interface GameListener {

    /** Eine neue Aufgabe beginnt (taskNumber zählt ab 1). */
    void onTaskChanged(Task task, int taskNumber);

    /** In Level 3 hat sich die Anzahl der Leben geändert. */
    void onLivesChanged(int lives);

    /** Ein Level wurde mit allen Aufgaben beendet. */
    void onLevelFinished(int levelNumber, int stars);

    /** In Level 3 sind alle Leben weg. */
    void onLevelLost();

    /** Alle Level haben 3 Sterne, die Geheimtür geht auf. */
    void onSurpriseUnlocked();

    /** Die GUI soll einen Ton abspielen. */
    void onSoundRequested(SoundType sound);
}
