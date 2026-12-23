package geheimschrift.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests für die Eingabepruefung (Testfall T6, A-09, A-11).
 */
class InputValidatorTest {

    private final InputValidator validator = new InputValidator();

    @Test
    void normalesWortIstGueltig() {
        assertTrue(validator.isValid("HALLO"));
        assertNull(validator.getErrorMessage("HALLO"));
    }

    @Test
    void kleinschreibungIstErlaubt() {
        assertTrue(validator.isValid("hallo"));
        assertEquals("HALLO", validator.normalize("  hallo "));
    }

    @Test
    void leereEingabeIstUngueltig() {
        assertFalse(validator.isValid(""));
        assertFalse(validator.isValid("   "));
        assertFalse(validator.isValid(null));
    }

    @Test
    void zahlenSindUngueltig() {
        assertFalse(validator.isValid("H4LLO"));
        assertTrue(validator.getErrorMessage("H4LLO").contains("Zahlen"));
    }

    @Test
    void umlauteSindUngueltig() {
        assertFalse(validator.isValid("HÄLLO"));
        assertFalse(validator.isValid("straße"));
        assertTrue(validator.getErrorMessage("hällo").contains("Umlaute"));
    }

    @Test
    void sonderzeichenUndLeerzeichenSindUngueltig() {
        assertFalse(validator.isValid("HAL LO"));
        assertFalse(validator.isValid("HALLO!"));
        assertNotNull(validator.getErrorMessage("A-B"));
    }

    @Test
    void zwoelfZeichenSindErlaubtDreizehnNicht() {
        assertTrue(validator.isValid("ABCDEFGHIJKL"));
        assertFalse(validator.isValid("ABCDEFGHIJKLM"));
        assertFalse(validator.isValid("DASISTEINSEHRLANGERTEXTMITUEBERZWANZIGZEICHEN"));
    }
}
