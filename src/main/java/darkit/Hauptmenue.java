package darkit;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class Hauptmenue extends JPanel {
    static final Color HINTERGRUND = new Color(45, 45, 45);
    static final Color KACHEL = new Color(70, 70, 70);
    static final Color GRUEN = new Color(40, 170, 70);
    static final Color ROT = new Color(200, 50, 50);
    static final Color HELLGRAU = new Color(200, 200, 200);

    private final JPanel kacheln = new JPanel(new GridLayout(0, 3, 20, 20));
    private Runnable beendenAktion;
    private Runnable fehlerAktion;

    public Hauptmenue() {
        setLayout(new BorderLayout());
        setBackground(HINTERGRUND);
        setPreferredSize(new Dimension(1000, 680));
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JPanel kopf = new JPanel();
        kopf.setLayout(new BoxLayout(kopf, BoxLayout.Y_AXIS));
        kopf.setOpaque(false);
        kopf.add(text("darkIT", new Font(Font.SANS_SERIF, Font.BOLD, 56), Color.WHITE));
        kopf.add(text("Die Schattenseiten der Informationstechnologie", new Font(Font.SANS_SERIF, Font.PLAIN, 20), HELLGRAU));
        kopf.add(text(" ", new Font(Font.SANS_SERIF, Font.PLAIN, 14), HELLGRAU));
        kopf.add(text("Wähle ein Spiel aus:", new Font(Font.SANS_SERIF, Font.BOLD, 22), GRUEN));
        add(kopf, BorderLayout.NORTH);

        kacheln.setOpaque(false);
        JPanel mitte = new JPanel(new GridBagLayout());
        mitte.setOpaque(false);
        mitte.add(kacheln);
        add(mitte, BorderLayout.CENTER);

        JButton beenden = new JButton("Beenden");
        beenden.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        beenden.setBackground(ROT);
        beenden.setForeground(Color.WHITE);
        beenden.setFocusPainted(false);
        beenden.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        beenden.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        beenden.addActionListener(e -> {
            if (beendenAktion != null) {
                beendenAktion.run();
            }
        });
        JPanel fuss = new JPanel();
        fuss.setOpaque(false);
        fuss.add(beenden);
        add(fuss, BorderLayout.SOUTH);
    }

    public void spielHinzufuegen(String name, String beschreibung, Runnable starten) {
        JButton kachel = new JButton("<html><div style='text-align:center; width:210px'>"
                + "<span style='font-size:18px'><b>" + name + "</b></span><br><br>"
                + beschreibung + "</div></html>");
        kachel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        kachel.setBackground(KACHEL);
        kachel.setForeground(Color.WHITE);
        kachel.setFocusPainted(false);
        kachel.setPreferredSize(new Dimension(290, 170));
        kachel.setBorder(BorderFactory.createLineBorder(GRUEN, 3));
        kachel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        kachel.addActionListener(e -> {
            try {
                starten.run();
            } catch (RuntimeException fehler) {
                fehler.printStackTrace();
                if (fehlerAktion != null) {
                    fehlerAktion.run();
                }
            }
        });
        kacheln.add(kachel);
    }

    public void setBeendenAktion(Runnable aktion) {
        beendenAktion = aktion;
    }

    public void setFehlerAktion(Runnable aktion) {
        fehlerAktion = aktion;
    }

    private JLabel text(String inhalt, Font font, Color farbe) {
        JLabel label = new JLabel(inhalt, SwingConstants.CENTER);
        label.setFont(font);
        label.setForeground(farbe);
        label.setAlignmentX(0.5f);
        return label;
    }
}
