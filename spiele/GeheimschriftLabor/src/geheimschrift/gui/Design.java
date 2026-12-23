package geheimschrift.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;

/**
 * Alle Farben, Schriften und Größen an einer Stelle.
 * Die Farben kommen aus meinem GUI-Prototyp.
 */
public final class Design {

    public static final Color DARK_VIOLET = new Color(60, 45, 110);
    public static final Color ORANGE = new Color(242, 153, 0);
    public static final Color GREEN = new Color(46, 160, 67);
    public static final Color RED = new Color(192, 57, 43);
    public static final Color LIGHT_GREY = new Color(238, 238, 244);
    public static final Color GREY = new Color(150, 150, 160);
    public static final Color WHITE = Color.WHITE;

    public static final String FONT_NAME = Font.SANS_SERIF;
    public static final Font TITLE_FONT = new Font(FONT_NAME, Font.BOLD, 28);
    public static final Font SECRET_FONT = new Font(Font.MONOSPACED, Font.BOLD, 24);
    public static final Font TEXT_FONT = new Font(FONT_NAME, Font.PLAIN, 14);
    public static final Font BUTTON_FONT = new Font(FONT_NAME, Font.BOLD, 16);
    public static final Font SMALL_FONT = new Font(FONT_NAME, Font.PLAIN, 12);

    public static final int WINDOW_WIDTH = 800;
    public static final int WINDOW_HEIGHT = 600;
    public static final int BUTTON_HEIGHT = 40;

    // Von dieser Klasse soll niemand ein Objekt anlegen
    private Design() {
    }

    /** Ein großer Button. Wichtige Buttons sind orange, die anderen violett. */
    public static JButton createButton(String text, boolean important) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setFocusPainted(false);
        button.setForeground(WHITE);
        if (important) {
            button.setBackground(ORANGE);
        } else {
            button.setBackground(DARK_VIOLET);
        }
        // Ohne diese beiden Zeilen zeigt Windows die Farbe manchmal nicht an.
        button.setOpaque(true);
        button.setBorderPainted(false);
        Dimension size = button.getPreferredSize();
        button.setPreferredSize(new Dimension(Math.max(size.width + 20, 120), BUTTON_HEIGHT));
        return button;
    }

    /** Eine Überschrift in Dunkelviolett. */
    public static JLabel createTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(DARK_VIOLET);
        return label;
    }

    /** Ein normaler Text. */
    public static JLabel createText(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TEXT_FONT);
        label.setForeground(DARK_VIOLET);
        return label;
    }

    /** Macht aus "HALLO" die Anzeige "H A L L O", damit Kinder die Buchstaben besser sehen. */
    public static String spaced(String word) {
        if (word == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < word.length(); i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(word.charAt(i));
        }
        return sb.toString();
    }

    /** Sterne als Text, z. B. 2 von 3 -> "★★☆". */
    public static String starText(int stars) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            if (i < stars) {
                sb.append('★');
            } else {
                sb.append('☆');
            }
        }
        return sb.toString();
    }

    /** Ein Rand mit etwas Abstand innen. */
    public static javax.swing.border.Border padding(int size) {
        return BorderFactory.createEmptyBorder(size, size, size, size);
    }
}
