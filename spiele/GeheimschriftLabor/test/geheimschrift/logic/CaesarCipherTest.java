package geheimschrift.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests für die Caesar-Verschluesselung (NFR-02, A-10, A-16).
 */
class CaesarCipherTest {

    private final CaesarCipher cipher = new CaesarCipher();

    @Test
    void entschluesseltBeispielAusLevel1() {
        assertEquals("HALLO", cipher.decrypt("JCNNQ", 2));
    }

    @Test
    void verschluesseltUeberZHinaus() {
        // Testfall T5 / A-10: KATZE mit Schluessel 3 wird zu NDWCH
        assertEquals("NDWCH", cipher.encrypt("KATZE", 3));
    }

    @Test
    void zWirdBeiSchluessel3ZuC() {
        assertEquals("C", cipher.encrypt("Z", 3));
    }

    @Test
    void beispielAusLevel3() {
        assertEquals("HAUS", cipher.decrypt("MFZX", 5));
    }

    @Test
    void geheimbotschaftDerUeberraschung() {
        // A-16: IYHCV mit Schluessel 7 ergibt BRAVO
        assertEquals("IYHCV", cipher.encrypt("BRAVO", 7));
        assertEquals("BRAVO", cipher.decrypt("IYHCV", 7));
    }

    @Test
    void hinUndZurueckErgibtWiederDasWortFuerAlleSchluessel() {
        String word = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        for (int key = 1; key <= 25; key++) {
            String secret = cipher.encrypt(word, key);
            assertEquals(word, cipher.decrypt(secret, key), "Fehler bei Schluessel " + key);
        }
    }

    @Test
    void schluessel26IstWieSchluessel0() {
        assertEquals("HALLO", cipher.encrypt("HALLO", 26));
        assertEquals(1, cipher.normalizeKey(27));
        assertEquals(23, cipher.normalizeKey(-3));
    }

    @Test
    void andereZeichenBleibenUnveraendert() {
        assertEquals("A-1", cipher.encrypt("Z-1", 1));
    }

    @Test
    void nullErgibtLeerenText() {
        assertEquals("", cipher.encrypt(null, 3));
    }

    @Test
    void erkenntObUeberZHinausGeht() {
        assertTrue(cipher.passesZ("ZUG", 1));
        assertTrue(cipher.passesZ("KATZE", 3));
        assertFalse(cipher.passesZ("BALL", 2));
        assertFalse(cipher.passesZ(null, 2));
    }
}
