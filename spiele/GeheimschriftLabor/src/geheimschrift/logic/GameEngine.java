package geheimschrift.logic;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Die zentrale Steuerung des Spiels. Die GUI ruft nur Methoden dieser Klasse auf
 * und bekommt Änderungen über den GameListener mitgeteilt.
 */
public class GameEngine {

    private final ProgressStorage storage;
    private final WordList wordList;
    private final CaesarCipher cipher = new CaesarCipher();
    private final Progress progress;

    private GameListener listener;
    private GameState state = GameState.LEVEL_SELECTION;
    private Level currentLevel;

    /** Konstruktor für das echte Spiel. */
    public GameEngine() {
        this(new ProgressStorage(), new WordList());
    }

    /** Konstruktor für die Tests */
    public GameEngine(ProgressStorage storage, WordList wordList) {
        this.storage = storage;
        this.wordList = wordList;
        // Beim Start lade ich den Fortschritt. load() stürzt nie ab.
        this.progress = storage.load();
    }

    public void setListener(GameListener listener) {
        this.listener = listener;
    }

    /**
     * Startet ein Level, aber nur wenn es freigeschaltet ist.
     *
     * @return true, wenn das Level gestartet wurde
     */
    public boolean startLevel(int levelNumber) {
        if (levelNumber < 1 || levelNumber > Progress.LEVEL_COUNT) {
            return false;
        }
        if (!progress.isLevelUnlocked(levelNumber)) {
            return false;
        }
        List<Task> tasks = createTasks(levelNumber);
        if (levelNumber == 1) {
            currentLevel = new DecryptLevel(tasks);
        } else if (levelNumber == 2) {
            currentLevel = new EncryptLevel(tasks);
        } else {
            currentLevel = new CrackLevel(tasks);
        }
        state = GameState.PLAYING;
        if (listener != null) {
            listener.onTaskChanged(currentLevel.getCurrentTask(), 1);
            if (currentLevel instanceof CrackLevel) {
                listener.onLivesChanged(((CrackLevel) currentLevel).getLives());
            }
        }
        return true;
    }

    /**
     * Erzeugt die 5 Aufgaben für ein Level. Jedes Wort bekommt einen eigenen Schlüssel.
     */
    public List<Task> createTasks(int levelNumber) {
        List<String> words = wordList.getRandomWords(levelNumber, Level.TASKS_PER_LEVEL);
        List<Task> tasks = new ArrayList<>();
        for (String word : words) {
            int key = wordList.getRandomKey(levelNumber);
            String cipherWord = cipher.encrypt(word, key);
            tasks.add(new Task(word, cipherWord, key));
        }
        return tasks;
    }

    /**
     * Prüft die Antwort des Kindes und meldet Ton und Leben an die GUI.
     *
     * @return das Ergebnis oder null, wenn gerade nichts zu prüfen ist
     */
    public CheckResult checkAnswer(String input) {
        if (state != GameState.PLAYING || currentLevel == null) {
            return null;
        }
        CheckResult result = currentLevel.checkAnswer(input);
        if (result == null || !result.isValid()) {
            // Ungültige Eingabe: kein Ton, kein Leben weg
            return result;
        }
        if (result.isCorrect()) {
            requestSound(SoundType.CORRECT);
        } else {
            requestSound(SoundType.WRONG);
            if (currentLevel instanceof CrackLevel) {
                CrackLevel crack = (CrackLevel) currentLevel;
                if (listener != null) {
                    listener.onLivesChanged(crack.getLives());
                }
                if (crack.isLost()) {
                    state = GameState.LEVEL_FINISHED;
                    requestSound(SoundType.LEVEL_LOST);
                    if (listener != null) {
                        listener.onLevelLost();
                    }
                }
            }
        }
        return result;
    }

    /**
     * Geht zur nächsten Aufgabe oder beendet das Level nach der letzten Aufgabe.
     */
    public void nextTask() {
        if (state != GameState.PLAYING || currentLevel == null) {
            return;
        }
        if (!currentLevel.isCurrentAnswered()) {
            return;
        }
        if (currentLevel.hasNextTask()) {
            currentLevel.nextTask();
            if (listener != null) {
                listener.onTaskChanged(currentLevel.getCurrentTask(), currentLevel.getTaskNumber());
            }
        } else {
            finishLevel();
        }
    }

    /**
     * Berechnet die Sterne, speichert sie und prüft, ob die Geheimtür aufgeht.
     */
    private void finishLevel() {
        int stars = currentLevel.calculateStars();
        progress.updateStars(currentLevel.getNumber(), stars);
        state = GameState.LEVEL_FINISHED;
        try {
            storage.save(progress);
        } catch (IOException e) {
            // Wenn das Speichern hier nicht klappt, versuche ich es beim Beenden noch einmal.
            System.err.println("Fortschritt konnte nicht gespeichert werden: " + e.getMessage());
        }
        requestSound(SoundType.LEVEL_DONE);
        if (listener != null) {
            listener.onLevelFinished(currentLevel.getNumber(), stars);
        }
        if (progress.allLevelsPerfect()) {
            state = GameState.SURPRISE;
            requestSound(SoundType.SURPRISE);
            if (listener != null) {
                listener.onSurpriseUnlocked();
            }
        }
    }

    /**
     * Dreht in Level 3 die Scheibe.
     *
     * @return die neue Vorschau oder ein leerer Text, wenn gerade kein Level 3 läuft
     */
    public String rotateWheel(int direction) {
        if (state != GameState.PLAYING || !(currentLevel instanceof CrackLevel)) {
            return "";
        }
        requestSound(SoundType.ROTATE);
        return ((CrackLevel) currentLevel).rotateWheel(direction);
    }

    /** Tipp in Level 3: erster Buchstabe der Lösung, einmal pro Aufgabe. */
    public String useHint() {
        if (state != GameState.PLAYING || !(currentLevel instanceof CrackLevel)) {
            return null;
        }
        return ((CrackLevel) currentLevel).useHint();
    }

    /** Zurück zur Levelauswahl, z. B. über den Menü-Button. */
    public void backToSelection() {
        currentLevel = null;
        state = GameState.LEVEL_SELECTION;
    }

    /**
     * Speichert den Fortschritt, bevor das Spiel geschlossen wird.
     *
     * @throws IOException wenn das Speichern nicht klappt
     */
    public void saveProgress() throws IOException {
        storage.save(progress);
    }

    public void setSoundOn(boolean on) {
        progress.setSoundOn(on);
    }

    public boolean isSoundOn() {
        return progress.isSoundOn();
    }

    public int getStars(int levelNumber) {
        return progress.getStars(levelNumber);
    }

    public boolean isLevelUnlocked(int levelNumber) {
        return progress.isLevelUnlocked(levelNumber);
    }

    public boolean allLevelsPerfect() {
        return progress.allLevelsPerfect();
    }

    /** Ob das Erklärfenster zur Scheibe gezeigt werden soll (noch kein Stern gesammelt). */
    public boolean isFirstStart() {
        return progress.isEmpty();
    }

    /** Entschlüsselt die Geheimbotschaft für die Überraschung. */
    public String decrypt(String text, int key) {
        return cipher.decrypt(text, key);
    }

    /** Verschlüsselt die Geheimbotschaft für den Agentenausweis. */
    public String encrypt(String text, int key) {
        return cipher.encrypt(text, key);
    }

    /** Sagt der GUI, dass ein Ton gespielt werden soll. */
    private void requestSound(SoundType sound) {
        if (listener != null) {
            listener.onSoundRequested(sound);
        }
    }

    public Level getCurrentLevel() {
        return currentLevel;
    }

    public GameState getState() {
        return state;
    }

    public Progress getProgress() {
        return progress;
    }
}
