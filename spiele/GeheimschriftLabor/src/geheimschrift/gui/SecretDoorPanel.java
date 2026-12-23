package geheimschrift.gui;

import geheimschrift.logic.GameEngine;
import geheimschrift.logic.WordList;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * Die Überraschung: Eine Geheimtür geht auf, Konfetti fällt und dahinter liegt
 * ein Agentenausweis mit einer verschlüsselten Botschaft.
 * Die Animation läuft mit einem javax.swing.Timer, damit die Oberfläche nicht blockiert.
 */
public class SecretDoorPanel extends JPanel {

    // Die Animation dauert etwa 4 Sekunden
    private static final int TIMER_DELAY = 40;
    private static final int ANIMATION_STEPS = 100;
    private static final int CONFETTI_COUNT = 120;

    private final GameWindow window;
    private final GameEngine engine;
    private final String secretText;
    private final DoorCanvas canvas = new DoorCanvas();
    private final CaesarWheel wheel = new CaesarWheel();
    private final JPanel controls;
    private final JPanel wheelArea;
    private final JLabel previewLabel;
    private final Random random = new Random();
    private final List<Confetti> confetti = new ArrayList<>();

    private Timer timer;
    private int step = 0;
    private boolean solved = false;

    public SecretDoorPanel(GameWindow window, GameEngine engine) {
        this.window = window;
        this.engine = engine;
        // Die Botschaft BRAVO ist mit 7 verschlüsselt, das ergibt IYHCV.
        this.secretText = engine.encrypt(WordList.SECRET_MESSAGE, WordList.SECRET_KEY);

        setLayout(new BorderLayout(10, 10));
        // Etwas dunkler als die Buttons, damit man die violetten Buttons noch sieht.
        setBackground(new Color(30, 22, 60));
        setBorder(Design.padding(10));
        add(canvas, BorderLayout.CENTER);

        // Rechts: kleine Scheibe zum Selbst-Entschlüsseln
        wheelArea = new JPanel(new BorderLayout(0, 5));
        wheelArea.setOpaque(false);
        wheel.setPreferredSize(new java.awt.Dimension(230, 230));
        wheelArea.add(wheel, BorderLayout.CENTER);
        JPanel arrows = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        arrows.setOpaque(false);
        JButton left = Design.createButton("◄", false);
        JButton right = Design.createButton("►", false);
        left.addActionListener(e -> rotate(-1));
        right.addActionListener(e -> rotate(1));
        arrows.add(left);
        arrows.add(right);
        previewLabel = new JLabel(" ", SwingConstants.CENTER);
        previewLabel.setFont(Design.SECRET_FONT.deriveFont(20f));
        previewLabel.setForeground(Design.WHITE);
        JPanel wheelBottom = new JPanel(new BorderLayout(0, 5));
        wheelBottom.setOpaque(false);
        wheelBottom.add(arrows, BorderLayout.NORTH);
        wheelBottom.add(previewLabel, BorderLayout.SOUTH);
        wheelArea.add(wheelBottom, BorderLayout.SOUTH);
        add(wheelArea, BorderLayout.EAST);

        // Unten: Buttons
        controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        controls.setOpaque(false);
        JButton solveButton = Design.createButton("Lösen", true);
        solveButton.addActionListener(e -> solve());
        JButton againButton = Design.createButton("Nochmal spielen", false);
        againButton.addActionListener(e -> window.showLevelSelection());
        JButton backButton = Design.createButton("Zurück zur Sammlung", false);
        backButton.addActionListener(e -> window.returnToCollection());
        controls.add(solveButton);
        controls.add(againButton);
        controls.add(backButton);
        add(controls, BorderLayout.SOUTH);
    }

    /** Startet die Animation von vorne. */
    public void start() {
        stop();
        step = 0;
        solved = false;
        wheel.setKey(0);
        updatePreview();
        controls.setVisible(false);
        wheelArea.setVisible(false);
        createConfetti();
        timer = new Timer(TIMER_DELAY, e -> animationStep());
        timer.start();
    }

    /** Hält den Timer an, z. B. wenn das Fenster geschlossen wird. */
    public void stop() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    private void animationStep() {
        step++;
        for (Confetti c : confetti) {
            c.y = c.y + c.speed;
            c.x = c.x + c.drift;
        }
        if (step >= ANIMATION_STEPS) {
            stop();
            // Erst nach der Animation werden die Buttons gezeigt, damit nichts doppelt passiert.
            confetti.clear();
            controls.setVisible(true);
            wheelArea.setVisible(true);
            revalidate();
        }
        canvas.repaint();
    }

    private void createConfetti() {
        confetti.clear();
        Color[] colors = {Design.ORANGE, Design.GREEN, Design.RED, Color.YELLOW, Color.CYAN, Color.PINK};
        for (int i = 0; i < CONFETTI_COUNT; i++) {
            Confetti c = new Confetti();
            c.x = random.nextInt(800);
            c.y = -random.nextInt(400);
            c.speed = 3 + random.nextInt(5);
            c.drift = random.nextInt(3) - 1;
            c.color = colors[random.nextInt(colors.length)];
            confetti.add(c);
        }
    }

    private void rotate(int direction) {
        wheel.setKey(wheel.getKey() + direction);
        window.getSoundPlayer().play(geheimschrift.logic.SoundType.ROTATE);
        updatePreview();
    }

    private void updatePreview() {
        String preview = engine.decrypt(secretText, wheel.getKey());
        previewLabel.setText("Vorschau: " + preview);
        if (preview.equals(WordList.SECRET_MESSAGE)) {
            solved = true;
            canvas.repaint();
        }
    }

    private void solve() {
        wheel.setKey(WordList.SECRET_KEY);
        updatePreview();
    }

    /** Ein einzelnes Konfetti-Stück. Braucht nur werte deshalb keine Methoden. */
    private static class Confetti {
        int x;
        int y;
        int speed;
        int drift;
        Color color;
    }

    /** Zeichenfläche für Tür, Konfetti und Agentenausweis. */
    private class DoorCanvas extends JComponent {

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            // Hintergrund: der Raum hinter der Tür
            g2.setColor(new Color(30, 22, 60));
            g2.fillRect(0, 0, w, h);

            drawCard(g2, w, h);
            drawDoors(g2, w, h);

            for (Confetti c : confetti) {
                if (c.y > 0 && c.y < h) {
                    g2.setColor(c.color);
                    g2.fillRect(c.x % Math.max(w, 1), c.y, 6, 10);
                }
            }
            g2.dispose();
        }

        /** Die zwei Türflügel gleiten in der ersten Hälfte der Animation zur Seite. */
        private void drawDoors(Graphics2D g2, int w, int h) {
            double open = Math.min(1.0, step / (ANIMATION_STEPS * 0.5));
            int doorWidth = w / 2;
            int shift = (int) (doorWidth * open);
            Color wood = new Color(120, 80, 40);
            g2.setColor(wood);
            g2.fillRect(-shift, 0, doorWidth, h);
            g2.fillRect(w / 2 + shift, 0, doorWidth, h);
            g2.setColor(wood.darker());
            g2.setStroke(new BasicStroke(4));
            g2.drawRect(-shift + 20, 20, doorWidth - 40, h - 40);
            g2.drawRect(w / 2 + shift + 20, 20, doorWidth - 40, h - 40);
            // Türknäufe
            g2.setColor(Design.ORANGE);
            g2.fillOval(-shift + doorWidth - 35, h / 2, 14, 14);
            g2.fillOval(w / 2 + shift + 20, h / 2, 14, 14);
        }

        /** Der Agentenausweis mit der Geheimbotschaft. */
        private void drawCard(Graphics2D g2, int w, int h) {
            int cardW = Math.min(420, w - 40);
            int cardH = Math.min(260, h - 40);
            int x = (w - cardW) / 2;
            int y = (h - cardH) / 2;
            g2.setColor(Design.LIGHT_GREY);
            g2.fillRoundRect(x, y, cardW, cardH, 25, 25);
            g2.setColor(Design.ORANGE);
            g2.setStroke(new BasicStroke(5));
            g2.drawRoundRect(x, y, cardW, cardH, 25, 25);

            g2.setColor(Design.DARK_VIOLET);
            g2.setFont(new Font(Design.FONT_NAME, Font.BOLD, 24));
            drawCentered(g2, "AGENTENAUSWEIS", x + cardW / 2, y + 40);
            g2.setFont(new Font(Design.FONT_NAME, Font.PLAIN, 15));
            drawCentered(g2, "Du hast alle Level mit 3 Sternen geschafft!", x + cardW / 2, y + 75);
            drawCentered(g2, "Geheime Botschaft (Schlüssel " + WordList.SECRET_KEY + "):", x + cardW / 2, y + 110);
            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 34));
            g2.setColor(Design.RED);
            drawCentered(g2, Design.spaced(secretText), x + cardW / 2, y + 155);

            g2.setFont(new Font(Design.FONT_NAME, Font.BOLD, 26));
            if (solved) {
                g2.setColor(Design.GREEN);
                drawCentered(g2, Design.spaced(WordList.SECRET_MESSAGE) + "!", x + cardW / 2, y + 210);
            } else {
                g2.setColor(Design.GREY);
                drawCentered(g2, "? ? ? ? ?", x + cardW / 2, y + 210);
            }
        }

        private void drawCentered(Graphics2D g2, String text, int centerX, int baseY) {
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, centerX - fm.stringWidth(text) / 2, baseY);
        }
    }
}
