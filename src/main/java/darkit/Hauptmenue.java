package darkit;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class Hauptmenue extends JPanel {
    private static final Color HINTERGRUND = new Color(34, 36, 38);
    private static final Color KACHEL = new Color(45, 48, 51);
    private static final Color KACHEL_HOVER = new Color(56, 60, 64);
    private static final Color RAHMEN = new Color(69, 74, 79);
    private static final Color TRENNER = new Color(58, 62, 66);
    private static final Color GRUEN = new Color(56, 183, 100);
    private static final Color ROT = new Color(184, 50, 50);
    private static final Color ROT_HOVER = new Color(207, 60, 60);
    private static final Color TEXT = new Color(242, 242, 242);
    private static final Color TEXT_SEKUNDAER = new Color(200, 205, 210);
    private static final Color UNTERTITEL = new Color(184, 191, 198);

    private final JPanel kacheln = new JPanel(new GridLayout(0, 3, 16, 16));
    private Runnable beendenAktion;
    private Runnable fehlerAktion;

    public Hauptmenue() {
        setLayout(new BorderLayout(0, 18));
        setBackground(HINTERGRUND);
        setPreferredSize(new Dimension(1000, 680));
        setBorder(BorderFactory.createEmptyBorder(24, 34, 22, 34));

        JPanel kopf = new JPanel();
        kopf.setLayout(new BoxLayout(kopf, BoxLayout.Y_AXIS));
        kopf.setOpaque(false);
        kopf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TRENNER),
                BorderFactory.createEmptyBorder(0, 0, 14, 0)));

        JLabel titel = new JLabel("<html>dark<font color='#38B764'>IT</font></html>");
        titel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 44));
        titel.setForeground(TEXT);

        JLabel untertitel = new JLabel("Die Schattenseiten der Informationstechnologie");
        untertitel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
        untertitel.setForeground(UNTERTITEL);

        kopf.add(titel);
        kopf.add(Box.createVerticalStrut(4));
        kopf.add(untertitel);
        add(kopf, BorderLayout.NORTH);

        kacheln.setOpaque(false);
        add(kacheln, BorderLayout.CENTER);

        JButton beenden = new FlacherKnopf("Beenden", ROT, ROT_HOVER);
        beenden.addActionListener(e -> {
            if (beendenAktion != null) {
                beendenAktion.run();
            }
        });
        JPanel fuss = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        fuss.setOpaque(false);
        fuss.add(beenden);
        add(fuss, BorderLayout.SOUTH);
    }

    public void spielHinzufuegen(String name, String beschreibung, Runnable starten) {
        spielHinzufuegen(name, beschreibung, null, starten);
    }

    public void spielHinzufuegen(String name, String beschreibung, String bildPfad, Runnable starten) {
        SpielKachel kachel = new SpielKachel(name, beschreibung, ladeBild(bildPfad));
        kachel.addActionListener(e -> {
            kachel.hovered = false;
            kachel.repaint();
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

    private BufferedImage ladeBild(String pfad) {
        if (pfad == null) {
            return null;
        }
        URL url = Hauptmenue.class.getResource(pfad);
        if (url == null) {
            return null;
        }
        try {
            return ImageIO.read(url);
        } catch (IOException e) {
            return null;
        }
    }

    private static class SpielKachel extends JButton {
        private final String name;
        private final String beschreibung;
        private final BufferedImage bild;
        private boolean hovered;

        SpielKachel(String name, String beschreibung, BufferedImage bild) {
            this.name = name;
            this.beschreibung = beschreibung;
            this.bild = bild;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getAccessibleContext().setAccessibleName(name);
            getAccessibleContext().setAccessibleDescription(beschreibung);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            int w = getWidth();
            int h = getHeight();
            boolean aktiv = hovered || isFocusOwner();
            RoundRectangle2D.Float form = new RoundRectangle2D.Float(1f, 1f, w - 2f, h - 2f, 4f, 4f);

            g2.setColor(aktiv ? KACHEL_HOVER : KACHEL);
            g2.fill(form);

            int bildHoehe = 0;
            if (bild != null) {
                bildHoehe = Math.min(126, Math.round(h * 0.52f));
                g2.setClip(new RoundRectangle2D.Float(2f, 2f, w - 4f, bildHoehe + 2f, 2f, 2f));
                // Seitenverhältnis erhalten (cover, zentriert)
                double skala = Math.max((double) (w - 4) / bild.getWidth(), (double) bildHoehe / bild.getHeight());
                int zw = (int) Math.round(bild.getWidth() * skala);
                int zh = (int) Math.round(bild.getHeight() * skala);
                g2.drawImage(bild, 2 + ((w - 4) - zw) / 2, 2 + (bildHoehe - zh) / 2, zw, zh, null);
                g2.setClip(null);

                g2.setColor(TRENNER);
                g2.fillRect(2, bildHoehe + 2, w - 4, 1);
            }

            int pad = 14;
            int textBreite = w - pad * 2;
            int y = (bild != null ? bildHoehe + 3 : 2) + 14;

            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
            FontMetrics tfm = g2.getFontMetrics();
            g2.setColor(TEXT);
            g2.drawString(name, pad, y + tfm.getAscent());
            y += tfm.getHeight() + 5;

            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            FontMetrics bfm = g2.getFontMetrics();
            g2.setColor(TEXT_SEKUNDAER);
            for (String zeile : umbrechen(beschreibung, bfm, textBreite)) {
                g2.drawString(zeile, pad, y + bfm.getAscent());
                y += bfm.getHeight() + 2;
            }

            g2.setColor(aktiv ? GRUEN : RAHMEN);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(form);
            g2.dispose();
        }

        private static List<String> umbrechen(String text, FontMetrics fm, int maxBreite) {
            List<String> zeilen = new ArrayList<>();
            StringBuilder aktuell = new StringBuilder();
            for (String wort : text.split("\\s+")) {
                String kandidat = aktuell.isEmpty() ? wort : aktuell + " " + wort;
                if (fm.stringWidth(kandidat) <= maxBreite || aktuell.isEmpty()) {
                    aktuell.setLength(0);
                    aktuell.append(kandidat);
                } else {
                    zeilen.add(aktuell.toString());
                    aktuell.setLength(0);
                    aktuell.append(wort);
                }
            }
            if (!aktuell.isEmpty()) {
                zeilen.add(aktuell.toString());
            }
            return zeilen;
        }
    }

    private static class FlacherKnopf extends JButton {
        private final Color ruhe;
        private final Color hover;
        private boolean hovered;

        FlacherKnopf(String text, Color ruhe, Color hover) {
            super(text);
            this.ruhe = ruhe;
            this.hover = hover;
            setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
            setForeground(Color.WHITE);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(124, 38));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setColor(hovered ? hover : ruhe);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 4, 4));
            if (isFocusOwner()) {
                g2.setColor(TEXT);
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 4, 4));
            }
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(getForeground());
            g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
