package catchthebug.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Point;
import java.awt.Toolkit;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

final class Design {
    static final Color DUNKELGRAU = new Color(65, 65, 65);
    static final Color STATUSLEISTE = new Color(45, 45, 45);
    static final Color HELLGRAU = new Color(240, 240, 240);
    static final Color BEIGE = new Color(245, 245, 220);
    static final Color GRUEN = new Color(40, 170, 70);
    static final Color ROT = new Color(200, 50, 50);
    static final Color TEXT = new Color(40, 40, 40);

    static final Font TITEL = new Font(Font.SANS_SERIF, Font.BOLD, 40);
    static final Font UEBERSCHRIFT = new Font(Font.SANS_SERIF, Font.BOLD, 26);
    static final Font NORMAL = new Font(Font.SANS_SERIF, Font.PLAIN, 18);
    static final Font KNOPF = new Font(Font.SANS_SERIF, Font.BOLD, 18);
    static final Font STATUS = new Font(Font.MONOSPACED, Font.BOLD, 22);

    private static final Map<String, ImageIcon> bilder = new HashMap<>();
    private static Cursor hammer;

    private Design() {
    }

    static ImageIcon bild(String name) {
        if (!bilder.containsKey(name)) {
            URL url = Design.class.getResource("/catchthebug/bilder/" + name);
            bilder.put(name, url == null ? new ImageIcon() : new ImageIcon(url));
        }
        return bilder.get(name);
    }

    static Cursor hammer() {
        if (hammer == null) {
            try {
                hammer = Toolkit.getDefaultToolkit().createCustomCursor(bild("hammer.png").getImage(), new Point(4, 4), "Hammer");
            } catch (Exception e) {
                hammer = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
            }
        }
        return hammer;
    }

    static JButton knopf(String text, Color farbe) {
        JButton knopf = new JButton(text);
        knopf.setFont(KNOPF);
        knopf.setBackground(farbe);
        knopf.setForeground(Color.WHITE);
        knopf.setFocusPainted(false);
        knopf.setOpaque(true);
        knopf.setContentAreaFilled(true);
        knopf.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        knopf.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return knopf;
    }

    static JLabel text(String text, Font font, Color farbe) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(font);
        label.setForeground(farbe);
        label.setAlignmentX(0.5f);
        return label;
    }
}
