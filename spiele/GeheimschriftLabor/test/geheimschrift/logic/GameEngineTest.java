package geheimschrift.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests fuer die GameEngine.
 */
class GameEngineTest {

    @TempDir
    File tempFolder;

    private ProgressStorage storage;
    private GameEngine engine;
    private TestListener listener;

    /** Merkt sich, was die Engine gemeldet hat. */
    private static class TestListener implements GameListener {
        int taskChanges = 0;
        int lastLives = -1;
        int finishedLevel = 0;
        int finishedStars = -1;
        boolean lost = false;
        boolean surprise = false;
        List<SoundType> sounds = new ArrayList<>();

        @Override
        public void onTaskChanged(Task task, int taskNumber) {
            taskChanges++;
        }

        @Override
        public void onLivesChanged(int lives) {
            lastLives = lives;
        }

        @Override
        public void onLevelFinished(int levelNumber, int stars) {
            finishedLevel = levelNumber;
            finishedStars = stars;
        }

        @Override
        public void onLevelLost() {
            lost = true;
        }

        @Override
        public void onSurpriseUnlocked() {
            surprise = true;
        }

        @Override
        public void onSoundRequested(SoundType sound) {
            sounds.add(sound);
        }
    }

    @BeforeEach
    void setUp() {
        storage = new ProgressStorage(new File(tempFolder, "fortschritt.properties"));
        engine = new GameEngine(storage, new WordList(new Random(42)));
        listener = new TestListener();
        engine.setListener(listener);
    }

    /** Beantwortet alle Aufgaben des laufenden Levels, die ersten "richtig" davon korrekt. */
    private void playCurrentLevel(int richtig) {
        for (int i = 0; i < Level.TASKS_PER_LEVEL; i++) {
            Level level = engine.getCurrentLevel();
            if (level == null || engine.getState() != GameState.PLAYING) {
                return;
            }
            String answer = "FALSCH";
            if (i < richtig) {
                answer = level.getExpectedAnswer(level.getCurrentTask());
            }
            engine.checkAnswer(answer);
            engine.nextTask();
        }
    }

    @Test
    void erstellt5AufgabenMitPassendemGeheimwort() {
        List<Task> tasks = engine.createTasks(2);
        assertEquals(5, tasks.size());
        CaesarCipher cipher = new CaesarCipher();
        for (Task task : tasks) {
            assertEquals(task.getCipherWord(), cipher.encrypt(task.getPlainWord(), task.getKey()));
            assertTrue(task.getKey() >= 1 && task.getKey() <= 5);
        }
    }

    @Test
    void gesperrtesLevelStartetNicht() {
        // Testfall T3 / A-05
        assertFalse(engine.startLevel(2));
        assertEquals(GameState.LEVEL_SELECTION, engine.getState());
        assertFalse(engine.startLevel(7));
    }

    @Test
    void level1DurchspielenSpeichertSterne() throws IOException {
        assertTrue(engine.startLevel(1));
        assertEquals(1, listener.taskChanges);
        playCurrentLevel(4);
        assertEquals(1, listener.finishedLevel);
        assertEquals(2, listener.finishedStars);
        assertTrue(engine.isLevelUnlocked(2));
        assertTrue(listener.sounds.contains(SoundType.LEVEL_DONE));

        // Neu laden wie bei einem neuen Spielstart (T10)
        GameEngine neu = new GameEngine(storage, new WordList());
        assertEquals(2, neu.getStars(1));
    }

    @Test
    void schlechteresErgebnisUeberschreibtNicht() {
        engine.startLevel(1);
        playCurrentLevel(5);
        engine.backToSelection();
        engine.startLevel(1);
        playCurrentLevel(3);
        assertEquals(3, engine.getStars(1));
    }

    @Test
    void ungueltigeEingabeSpieltKeinenTon() {
        engine.startLevel(1);
        engine.checkAnswer("");
        assertTrue(listener.sounds.isEmpty());
    }

    @Test
    void level3VerlierenMeldetLevelLost() {
        engine.getProgress().updateStars(1, 1);
        engine.getProgress().updateStars(2, 1);
        assertTrue(engine.startLevel(3));
        assertEquals(3, listener.lastLives);
        playCurrentLevel(0);
        assertTrue(listener.lost);
        assertEquals(0, listener.lastLives);
        assertEquals(0, engine.getStars(3));
        // Nach dem Verlieren wird nichts mehr angenommen
        assertNull(engine.checkAnswer("HAUS"));
    }

    @Test
    void scheibeDrehenNurInLevel3() {
        engine.startLevel(1);
        assertEquals("", engine.rotateWheel(1));
        assertNull(engine.useHint());
    }

    @Test
    void ueberraschungBeiDreiSternenInAllenLeveln() {
        // Testfall T11 / A-15
        engine.startLevel(1);
        playCurrentLevel(5);
        assertFalse(listener.surprise);
        engine.backToSelection();
        engine.startLevel(2);
        playCurrentLevel(5);
        assertFalse(listener.surprise);
        engine.backToSelection();
        engine.startLevel(3);
        playCurrentLevel(5);
        assertTrue(listener.surprise);
        assertEquals(GameState.SURPRISE, engine.getState());
        assertTrue(listener.sounds.contains(SoundType.SURPRISE));
    }

    @Test
    void keineUeberraschungMitWenigerAlsDreiSternen() {
        engine.startLevel(1);
        playCurrentLevel(5);
        engine.backToSelection();
        engine.startLevel(2);
        playCurrentLevel(5);
        engine.backToSelection();
        engine.startLevel(3);
        playCurrentLevel(4);
        assertFalse(listener.surprise);
    }

    @Test
    void neuerStartBeginntMitFrischemZustand() {
        // Testfall T14: jede Runde startet ohne alte Punkte
        engine.startLevel(1);
        engine.checkAnswer(engine.getCurrentLevel().getExpectedAnswer(engine.getCurrentLevel().getCurrentTask()));
        assertEquals(10, engine.getCurrentLevel().getPoints());
        engine.backToSelection();
        engine.startLevel(1);
        assertEquals(0, engine.getCurrentLevel().getPoints());
        assertEquals(1, engine.getCurrentLevel().getTaskNumber());
    }

    @Test
    void tonstatusWirdGespeichert() throws IOException {
        engine.setSoundOn(false);
        engine.saveProgress();
        GameEngine neu = new GameEngine(storage, new WordList());
        assertFalse(neu.isSoundOn());
    }

    @Test
    void ohneLaufendesLevelPassiertBeimPruefenNichts() {
        assertNull(engine.checkAnswer("HALLO"));
        engine.nextTask();
        assertEquals(GameState.LEVEL_SELECTION, engine.getState());
    }
}
