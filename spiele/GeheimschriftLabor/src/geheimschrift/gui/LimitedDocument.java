package geheimschrift.gui;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;

/**
 * Ein Dokument für Textfelder, das nur eine bestimmte Anzahl Zeichen annimmt.
 * So kann das Kind keinen riesigen Text in das Eingabefeld kopieren.
 */
public class LimitedDocument extends PlainDocument {

    private final int maxLength;

    public LimitedDocument(int maxLength) {
        this.maxLength = maxLength;
    }

    @Override
    public void insertString(int offset, String text, AttributeSet attributes) throws BadLocationException {
        if (text == null) {
            return;
        }
        int free = maxLength - getLength();
        if (free <= 0) {
            return;
        }
        // Wenn zu viel eingefügt wird, wird der Rest einfach abgeschnitten.
        if (text.length() > free) {
            text = text.substring(0, free);
        }
        super.insertString(offset, text, attributes);
    }
}
