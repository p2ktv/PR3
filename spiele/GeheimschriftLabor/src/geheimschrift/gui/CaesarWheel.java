package geheimschrift.gui;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * Außen steht das normale Alphabet, innen die Geheimschrift.
 * In der Mitte steht der Schlüssel (oder ein Fragezeichen, wenn er geheim ist).
 */
public class CaesarWheel extends JComponent {

    private int key = 0;
    private boolean keyVisible = true;

    public CaesarWheel() {
        setPreferredSize(new Dimension(300, 300));
        setMinimumSize(new Dimension(220, 220));
    }

    /** Stellt die Scheibe auf einen neuen Schlüssel und zeichnet sie neu. */
    public void setKey(int key) {
        //hält den Schlüssel immer zwischen 0 und 25.
        int k = key % 26;
        if (k < 0) {
            k = k + 26;
        }
        this.key = k;
        repaint();
    }

    public int getKey() {
        return key;
    }

    /** In Level 3 ist der echte Schlüssel geheim*/
    public void setKeyVisible(boolean visible) {
        this.keyVisible = visible;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int size = Math.min(getWidth(), getHeight()) - 10;
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;
        int outerRadius = size / 2;
        int middleRadius = (int) (outerRadius * 0.72);
        int innerRadius = (int) (outerRadius * 0.45);

        // Äußerer Ring (Klartext)
        g2.setColor(Design.WHITE);
        g2.fillOval(centerX - outerRadius, centerY - outerRadius, outerRadius * 2, outerRadius * 2);
        // Innerer Ring (Geheimschrift) in Hellviolett
        g2.setColor(new java.awt.Color(220, 214, 240));
        g2.fillOval(centerX - middleRadius, centerY - middleRadius, middleRadius * 2, middleRadius * 2);
        // Mitte
        g2.setColor(Design.DARK_VIOLET);
        g2.fillOval(centerX - innerRadius, centerY - innerRadius, innerRadius * 2, innerRadius * 2);

        g2.setStroke(new BasicStroke(2));
        g2.setColor(Design.DARK_VIOLET);
        g2.drawOval(centerX - outerRadius, centerY - outerRadius, outerRadius * 2, outerRadius * 2);
        g2.drawOval(centerX - middleRadius, centerY - middleRadius, middleRadius * 2, middleRadius * 2);

        // Buchstaben zeichnen. Buchstabe 0 (A) steht oben, dann geht es im Uhrzeigersinn weiter.
        int fontSize = Math.max(10, size / 20);
        g2.setFont(new java.awt.Font(Design.FONT_NAME, java.awt.Font.BOLD, fontSize));
        FontMetrics fm = g2.getFontMetrics();
        int outerTextRadius = (outerRadius + middleRadius) / 2;
        int innerTextRadius = (middleRadius + innerRadius) / 2;

        for (int i = 0; i < 26; i++) {
            double angle = Math.toRadians(i * (360.0 / 26) - 90);
            char plain = (char) ('A' + i);
            char secret = (char) ('A' + (i + key) % 26);

            // Trennlinie zwischen den Feldern
            double lineAngle = angle - Math.toRadians(360.0 / 52);
            int x1 = centerX + (int) (Math.cos(lineAngle) * innerRadius);
            int y1 = centerY + (int) (Math.sin(lineAngle) * innerRadius);
            int x2 = centerX + (int) (Math.cos(lineAngle) * outerRadius);
            int y2 = centerY + (int) (Math.sin(lineAngle) * outerRadius);
            g2.setColor(new java.awt.Color(200, 200, 215));
            g2.setStroke(new BasicStroke(1));
            g2.drawLine(x1, y1, x2, y2);

            g2.setColor(Design.DARK_VIOLET);
            drawCenteredChar(g2, fm, plain, centerX + Math.cos(angle) * outerTextRadius,
                    centerY + Math.sin(angle) * outerTextRadius);
            g2.setColor(Design.RED);
            drawCenteredChar(g2, fm, secret, centerX + Math.cos(angle) * innerTextRadius,
                    centerY + Math.sin(angle) * innerTextRadius);
        }

        // Schlüssel in der Mitte
        g2.setColor(Design.WHITE);
        g2.setFont(new java.awt.Font(Design.FONT_NAME, java.awt.Font.PLAIN, Math.max(9, size / 26)));
        drawCenteredText(g2, "Schlüssel", centerX, centerY - innerRadius / 3);
        g2.setFont(new java.awt.Font(Design.FONT_NAME, java.awt.Font.BOLD, Math.max(14, size / 9)));
        String keyText;
        if (keyVisible) {
            keyText = String.valueOf(key);
        } else {
            keyText = "? " + key;
        }
        drawCenteredText(g2, keyText, centerX, centerY + innerRadius / 3);

        // Kleiner Pfeil oben zeigt, wo man ablesen soll
        g2.setColor(Design.ORANGE);
        int[] xs = {centerX - 8, centerX + 8, centerX};
        int[] ys = {centerY - outerRadius - 4, centerY - outerRadius - 4, centerY - outerRadius + 8};
        g2.fillPolygon(xs, ys, 3);

        g2.dispose();
    }

    private void drawCenteredChar(Graphics2D g2, FontMetrics fm, char c, double x, double y) {
        String s = String.valueOf(c);
        int width = fm.stringWidth(s);
        g2.drawString(s, (int) (x - width / 2.0), (int) (y + fm.getAscent() / 2.0 - 2));
    }

    private void drawCenteredText(Graphics2D g2, String text, int x, int y) {
        FontMetrics fm = g2.getFontMetrics();
        int width = fm.stringWidth(text);
        g2.drawString(text, x - width / 2, y + fm.getAscent() / 2 - 2);
    }
}
