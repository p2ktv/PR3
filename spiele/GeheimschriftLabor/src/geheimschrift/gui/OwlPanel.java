package geheimschrift.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * Zeichnet Professor Eule.  Eule selbst mit einfachen Formengezeichnet,
 */
public class OwlPanel extends JComponent {

    private static final Color BODY = new Color(140, 100, 60);
    private static final Color BELLY = new Color(225, 200, 160);

    public OwlPanel() {
        setPreferredSize(new Dimension(180, 220));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // rechnet alles relativ zur Größe, damit die Eule mitwächst.
        int w = getWidth();
        int h = getHeight();
        int size = Math.min(w, (int) (h * 0.8));
        int x = (w - size) / 2;
        int y = (h - size) / 2 + size / 10;

        // Ohren
        g2.setColor(BODY);
        g2.fillPolygon(new int[] {x + size / 5, x + size / 3, x + size / 8},
                new int[] {y + size / 5, y + size / 10, y - size / 12}, 3);
        g2.fillPolygon(new int[] {x + size * 4 / 5, x + size * 2 / 3, x + size * 7 / 8},
                new int[] {y + size / 5, y + size / 10, y - size / 12}, 3);

        // Körper
        g2.fillOval(x + size / 10, y, size * 8 / 10, size);
        // Bauch
        g2.setColor(BELLY);
        g2.fillOval(x + size / 4, y + size * 2 / 5, size / 2, size * 11 / 20);

        // Augen
        int eyeSize = size / 4;
        g2.setColor(Color.WHITE);
        g2.fillOval(x + size / 4 - eyeSize / 4, y + size / 6, eyeSize, eyeSize);
        g2.fillOval(x + size / 2 + eyeSize / 4, y + size / 6, eyeSize, eyeSize);
        g2.setColor(Color.BLACK);
        int pupil = eyeSize / 2;
        g2.fillOval(x + size / 4 - eyeSize / 4 + pupil / 2, y + size / 6 + pupil / 2, pupil, pupil);
        g2.fillOval(x + size / 2 + eyeSize / 4 + pupil / 2, y + size / 6 + pupil / 2, pupil, pupil);

        // Eine Brille, damit man den Professor erkennt
        g2.setColor(Design.DARK_VIOLET);
        g2.setStroke(new BasicStroke(3));
        g2.drawOval(x + size / 4 - eyeSize / 4 - 3, y + size / 6 - 3, eyeSize + 6, eyeSize + 6);
        g2.drawOval(x + size / 2 + eyeSize / 4 - 3, y + size / 6 - 3, eyeSize + 6, eyeSize + 6);
        g2.drawLine(x + size / 4 + eyeSize * 3 / 4 + 3, y + size / 6 + eyeSize / 2,
                x + size / 2 + eyeSize / 4 - 3, y + size / 6 + eyeSize / 2);

        // Schnabel
        g2.setColor(Design.ORANGE);
        g2.fillPolygon(new int[] {x + size / 2 - size / 16, x + size / 2 + size / 16, x + size / 2},
                new int[] {y + size * 2 / 5, y + size * 2 / 5, y + size / 2}, 3);

        // Doktorhut
        g2.setColor(Color.BLACK);
        g2.fillRect(x + size / 4, y - size / 10, size / 2, size / 14);
        g2.fillRect(x + size / 3, y - size / 10, size / 3, size / 8);
        g2.setColor(Design.ORANGE);
        g2.drawLine(x + size * 3 / 4, y - size / 14, x + size * 3 / 4 + 6, y + size / 12);

        g2.dispose();
    }
}
