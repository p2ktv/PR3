package geheimschrift.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests für die drei Level: Punkte, Sterne, Leben, Tipp und Scheibe.
 */
class LevelTest {

    private final CaesarCipher cipher = new CaesarCipher();

    /** Baut 5 Aufgaben mit festen Woertern, damit die Tests immer gleich laufen. */
    private List<Task> createTasks(int key) {
        String[] words = {"HALLO", "HAUS", "KATZE", "BAUM", "ZUG"};
        List<Task> tasks = new ArrayList<>();
        for (String word : words) {
            tasks.add(new Task(word, cipher.encrypt(word, key), key));
        }
        return tasks;
    }

    /** Spielt ein Level durch: die ersten "richtig" Antworten stimmen, der Rest ist falsch. */
    private void playLevel(Level level, int richtig) {
        for (int i = 0; i < level.getTaskCount(); i++) {
            String answer;
            if (i < richtig) {
                answer = level.getExpectedAnswer(level.getCurrentTask());
            } else {
                answer = "FALSCH";
            }
            level.checkAnswer(answer);
            level.nextTask();
        }
    }

    @Test
    void level1RichtigeAntwortGibtZehnPunkte() {
        DecryptLevel level = new DecryptLevel(createTasks(2));
        CheckResult result = level.checkAnswer("hallo");
        assertTrue(result.isValid());
        assertTrue(result.isCorrect());
        assertEquals(10, level.getPoints());
    }

    @Test
    void falscheAntwortZeigtDieLoesung() {
        DecryptLevel level = new DecryptLevel(createTasks(2));
        CheckResult result = level.checkAnswer("HALLE");
        assertFalse(result.isCorrect());
        assertEquals("HALLO", result.getSolution());
        assertEquals(0, level.getPoints());
    }

    @Test
    void ungueltigeEingabeWirdNichtGewertet() {
        DecryptLevel level = new DecryptLevel(createTasks(2));
        CheckResult result = level.checkAnswer("H4LLO");
        assertFalse(result.isValid());
        assertFalse(level.isCurrentAnswered());
        // Danach kann man ganz normal weiterspielen
        assertTrue(level.checkAnswer("HALLO").isCorrect());
    }

    @Test
    void doppeltesPruefenZaehltNurEinmal() {
        // Testfall T15: Mehrfachklick auf "Prüfen"
        DecryptLevel level = new DecryptLevel(createTasks(2));
        assertNotNull(level.checkAnswer("HALLO"));
        assertNull(level.checkAnswer("HALLO"));
        assertEquals(10, level.getPoints());
    }

    @Test
    void weiterGehtErstNachDerAntwort() {
        DecryptLevel level = new DecryptLevel(createTasks(2));
        assertFalse(level.nextTask());
        level.checkAnswer("HALLO");
        assertTrue(level.nextTask());
        assertEquals(2, level.getTaskNumber());
    }

    @Test
    void sterneInLevel1() {
        // Testfall T9: 5/4/3/2 richtig -> 3/2/1/0 Sterne
        int[] richtig = {5, 4, 3, 2};
        int[] sterne = {3, 2, 1, 0};
        for (int i = 0; i < richtig.length; i++) {
            DecryptLevel level = new DecryptLevel(createTasks(2));
            playLevel(level, richtig[i]);
            assertTrue(level.isFinished());
            assertEquals(sterne[i], level.calculateStars(), "bei " + richtig[i] + " richtigen");
        }
    }

    @Test
    void level2ErwartetDasGeheimwort() {
        EncryptLevel level = new EncryptLevel(createTasks(3));
        // Die erste Aufgabe ist HALLO, mit Schlüssel 3 also KDOOR
        assertTrue(level.checkAnswer("kdoor").isCorrect());
    }

    @Test
    void level2ZeigtTippBeiZ() {
        EncryptLevel level = new EncryptLevel(createTasks(3));
        Task zug = new Task("ZUG", cipher.encrypt("ZUG", 3), 3);
        Task baum = new Task("BAUM", cipher.encrypt("BAUM", 1), 1);
        assertTrue(level.needsZHint(zug));
        assertFalse(level.needsZHint(baum));
    }

    @Test
    void level3FalscheAntwortKostetEinLeben() {
        // A-13: falsches Wort kostet ein Leben, ungueltige Eingabe nicht
        CrackLevel level = new CrackLevel(createTasks(5));
        level.checkAnswer("123");
        assertEquals(3, level.getLives());
        level.checkAnswer("FALSCH");
        assertEquals(2, level.getLives());
    }

    @Test
    void level3DreiMalFalschIstVerloren() {
        // Testfall T8
        CrackLevel level = new CrackLevel(createTasks(5));
        for (int i = 0; i < 3; i++) {
            level.checkAnswer("FALSCH");
            level.nextTask();
        }
        assertTrue(level.isLost());
        assertEquals(0, level.calculateStars());
        // Nach dem Verlieren wird nichts mehr gewertet
        assertNull(level.checkAnswer("HALLO"));
    }

    @Test
    void level3SterneNachUebrigenLeben() {
        // Testfall T9 / A-14: 3, 2 und 1 übrige Leben -> 3, 2, 1 Sterne
        for (int fehler = 0; fehler <= 2; fehler++) {
            CrackLevel level = new CrackLevel(createTasks(5));
            playLevel(level, 5 - fehler);
            assertEquals(3 - fehler, level.calculateStars());
        }
    }

    @Test
    void scheibeDrehenAendertDieVorschau() {
        // Testfall T7: MFZX, Einstellung 3, zweimal rechts -> HAUS
        List<Task> tasks = new ArrayList<>();
        tasks.add(new Task("HAUS", "MFZX", 5));
        CrackLevel level = new CrackLevel(tasks);
        level.rotateWheel(1);
        level.rotateWheel(1);
        String vorher = level.rotateWheel(1);
        assertEquals(3, level.getWheelSetting());
        assertFalse(vorher.equals("HAUS"));
        level.rotateWheel(1);
        assertEquals("HAUS", level.rotateWheel(1));
    }

    @Test
    void scheibeBleibtZwischen0Und25() {
        CrackLevel level = new CrackLevel(createTasks(5));
        level.rotateWheel(-1);
        assertEquals(25, level.getWheelSetting());
        level.rotateWheel(1);
        assertEquals(0, level.getWheelSetting());
    }

    @Test
    void tippGibtEsNurEinmalProAufgabe() {
        CrackLevel level = new CrackLevel(createTasks(5));
        assertEquals("H", level.useHint());
        assertNull(level.useHint());
        level.checkAnswer("HALLO");
        level.nextTask();
        assertEquals("H", level.useHint());
    }

    @Test
    void levelOhneAufgabenGehtNicht() {
        assertThrows(IllegalArgumentException.class, () -> new DecryptLevel(new ArrayList<>()));
    }
}
