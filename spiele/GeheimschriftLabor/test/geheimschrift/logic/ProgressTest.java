package geheimschrift.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests für Progress und ProgressStorage (Testfaelle T1, T2, T10, T12).
 */
class ProgressTest {

    @TempDir
    File tempFolder;

    @Test
    void neuerFortschrittHatNullSterne() {
        Progress progress = new Progress();
        for (int level = 1; level <= 3; level++) {
            assertEquals(0, progress.getStars(level));
        }
        assertTrue(progress.isSoundOn());
        assertTrue(progress.isEmpty());
    }

    @Test
    void freischaltungAbEinemStern() {
        Progress progress = new Progress();
        assertTrue(progress.isLevelUnlocked(1));
        assertFalse(progress.isLevelUnlocked(2));
        assertFalse(progress.isLevelUnlocked(3));
        progress.updateStars(1, 1);
        assertTrue(progress.isLevelUnlocked(2));
        assertFalse(progress.isLevelUnlocked(3));
    }

    @Test
    void besterWertZaehlt() {
        Progress progress = new Progress();
        progress.updateStars(1, 2);
        assertFalse(progress.updateStars(1, 1));
        assertEquals(2, progress.getStars(1));
        assertTrue(progress.updateStars(1, 3));
        assertEquals(3, progress.getStars(1));
    }

    @Test
    void sterneWerdenAuf0Bis3Begrenzt() {
        Progress progress = new Progress();
        progress.setStars(1, 99);
        progress.setStars(2, -5);
        assertEquals(3, progress.getStars(1));
        assertEquals(0, progress.getStars(2));
    }

    @Test
    void ueberraschungNurBeiDreiSternenUeberall() {
        Progress progress = new Progress();
        progress.updateStars(1, 3);
        progress.updateStars(2, 3);
        progress.updateStars(3, 2);
        assertFalse(progress.allLevelsPerfect());
        progress.updateStars(3, 3);
        assertTrue(progress.allLevelsPerfect());
    }

    @Test
    void falscheLevelnummerWirftFehler() {
        Progress progress = new Progress();
        assertThrows(IllegalArgumentException.class, () -> progress.getStars(0));
        assertThrows(IllegalArgumentException.class, () -> progress.getStars(4));
    }

    @Test
    void ohneDateiGibtEsStandardwerte() {
        // Testfall T1: erster Start ohne Speicherdatei
        ProgressStorage storage = new ProgressStorage(new File(tempFolder, "gibtsnicht.properties"));
        Progress progress = storage.load();
        assertEquals(0, progress.getStars(1));
        assertFalse(progress.isLevelUnlocked(2));
    }

    @Test
    void kaputteDateiFuehrtNichtZumAbsturz() throws IOException {
        // Testfall T2 / A-03
        File file = new File(tempFolder, "kaputt.properties");
        try (Writer writer = new FileWriter(file)) {
            writer.write("level1.stars=ganzviele\nlevel2.stars=\\u12\nsound=vielleicht\n%%%%");
        }
        ProgressStorage storage = new ProgressStorage(file);
        Progress progress = storage.load();
        assertEquals(0, progress.getStars(1));
        assertEquals(0, progress.getStars(2));
    }

    @Test
    void manipulierteDateiWirdBegrenzt() throws IOException {
        // Jemand traegt 1000 Sterne von Hand ein -> es bleiben 3
        File file = new File(tempFolder, "manipuliert.properties");
        try (Writer writer = new FileWriter(file)) {
            writer.write("level1.stars=1000\nlevel2.stars=-4\n");
        }
        Progress progress = new ProgressStorage(file).load();
        assertEquals(3, progress.getStars(1));
        assertEquals(0, progress.getStars(2));
    }

    @Test
    void speichernUndWiederLaden() throws IOException {
        // Testfall T10 und T12: Sterne und Tonstatus bleiben erhalten
        File file = new File(new File(tempFolder, "unterordner"), "fortschritt.properties");
        ProgressStorage storage = new ProgressStorage(file);
        Progress progress = new Progress();
        progress.updateStars(1, 2);
        progress.setSoundOn(false);
        storage.save(progress);

        Progress loaded = storage.load();
        assertEquals(2, loaded.getStars(1));
        assertEquals(0, loaded.getStars(2));
        assertFalse(loaded.isSoundOn());
        assertTrue(loaded.isLevelUnlocked(2));
    }

    @Test
    void ordnerStattDateiWirdAlsFehlerGemeldet() {
        // Wenn an der Stelle der Datei ein Ordner liegt, kann nicht gespeichert werden.
        File folder = new File(tempFolder, "ordner");
        assertTrue(folder.mkdir());
        ProgressStorage storage = new ProgressStorage(folder);
        assertThrows(IOException.class, () -> storage.save(new Progress()));
        // Laden klappt trotzdem und gibt Standardwerte
        assertEquals(0, storage.load().getStars(1));
    }
}
