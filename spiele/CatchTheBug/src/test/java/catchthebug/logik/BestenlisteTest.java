package catchthebug.logik;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BestenlisteTest {

    @TempDir
    Path ordner;

    @Test
    void ohneDateiIstListeLeer() {
        Bestenliste liste = new Bestenliste(ordner.resolve("gibtsnicht.txt"));
        liste.laden();
        assertTrue(liste.getEintraege().isEmpty());
        assertEquals(0, liste.getHighscore());
    }

    @Test
    void eintragenUndWiederLaden() {
        Path datei = ordner.resolve("liste.txt");
        Bestenliste liste = new Bestenliste(datei);
        liste.laden();
        liste.eintragen("Mia", 120);
        liste.eintragen("Ben", 300);

        Bestenliste neu = new Bestenliste(datei);
        neu.laden();

        assertEquals(2, neu.getEintraege().size());
        assertEquals("Ben", neu.getEintraege().get(0).getName());
        assertEquals(300, neu.getHighscore());
    }

    @Test
    void leererUndLangerName() {
        Bestenliste liste = new Bestenliste(ordner.resolve("liste.txt"));
        liste.eintragen("   ", 50);
        liste.eintragen("Maximilian-Alexander", 40);

        List<BestenlistenEintrag> eintraege = liste.getEintraege();
        assertEquals("Unbekannt", eintraege.get(0).getName());
        assertEquals("Maximilian-Alex", eintraege.get(1).getName());
    }

    @Test
    void nurZehnEintraege() {
        Bestenliste liste = new Bestenliste(ordner.resolve("liste.txt"));
        for (int i = 1; i <= 10; i++) {
            liste.eintragen("Kind" + i, i * 10);
        }
        assertFalse(liste.istQualifiziert(10));
        assertTrue(liste.istQualifiziert(11));
        assertFalse(liste.istQualifiziert(0));

        liste.eintragen("Neu", 55);

        assertEquals(Bestenliste.MAX_EINTRAEGE, liste.getEintraege().size());
        assertEquals(20, liste.getEintraege().get(9).getPunkte());
    }

    @Test
    void kaputteZeilenWerdenUebersprungen() throws IOException {
        Path datei = ordner.resolve("liste.txt");
        Files.writeString(datei, "Mia;100;2026-12-01\nquatsch\nBen;abc;2026-12-01\nLea;80;2026-12-02\n");

        Bestenliste liste = new Bestenliste(datei);
        liste.laden();

        assertEquals(2, liste.getEintraege().size());
    }

    @Test
    void semikolonImNamenMachtDateiNichtKaputt() {
        Path datei = ordner.resolve("liste.txt");
        Bestenliste liste = new Bestenliste(datei);
        liste.eintragen("A;B", 10);

        Bestenliste neu = new Bestenliste(datei);
        neu.laden();
        assertEquals("A,B", neu.getEintraege().get(0).getName());
    }
}
