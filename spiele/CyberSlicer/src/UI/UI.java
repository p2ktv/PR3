package UI;

import App.SpielesammlungCallback;
import Logic.Difficulty;
import Logic.GameLogic;
import Logic.GameState;
import Logic.Icon;
import Logic.Malware;
import Logic.SafetyMeasures;
import Logic.TutorialManager;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;

public class UI extends JPanel implements ActionListener{
    private static final Color CYBER_BLUE = new Color(44, 62, 80);
    private static final Color PANEL_DARK = new Color(30, 43, 56, 235);
    private static final Color NEON_GREEN = new Color(39, 174, 96);
    private static final Color WARN_RED = new Color(192, 57, 43);
    private static final Color SECONDARY_GRAY = new Color(127, 140, 141);
    private static final Color TEXT_WHITE = new Color(255, 255, 255);

    // Style-Guide Typographie
    private static final Font FONT_H1 = new Font(Font.MONOSPACED, Font.BOLD, 32);
    private static final Font FONT_H2 = new Font(Font.MONOSPACED, Font.BOLD, 22);
    private static final Font FONT_HUD = new Font(Font.MONOSPACED, Font.BOLD, 24);
    private static final Font FONT_TUTORIAL = new Font(Font.SANS_SERIF, Font.PLAIN, 18);
    private static final Font FONT_BADGE = new Font(Font.SANS_SERIF, Font.BOLD, 13);

    private final GameLogic logic;
    private final TutorialManager tutorialManager;
    private final Input input;
    private final SpielesammlungCallback spielesammlungCallback;

    private final Image backgroundImage;
    private final Image menuBackgroundImage;

    private Difficulty selectedDifficulty = Difficulty.EASY;
    private GameState lastRenderedState = null;

    // Interaktive Swing-Buttons (je nach Zustand ein-/ausgeblendet)
    private final JButton btnDiffEasy;
    private final JButton btnDiffMedium;
    private final JButton btnDiffHard;
    private final JButton btnStartGame;
    private final JButton btnSettingsMenu;
    private final JButton btnExitToCollection;

    private final JButton btnPauseHud;
    private final JButton btnTutContinue;

    private final JButton btnResume;
    private final JButton btnPauseSettings;
    private final JButton btnPauseQuit;

    private final JButton btnPlayAgain;
    private final JButton btnGameOverMainMenu;
    private final JButton btnGameOverCollection;

    public UI(GameLogic logic, SpielesammlungCallback callback){
        this.logic = logic;
        this.tutorialManager = logic.getTutorialManager();
        this.spielesammlungCallback = callback;
        this.input = new Input(logic);
        this.backgroundImage = loadImage("/images/background_1.jpeg");
        this.menuBackgroundImage = loadImage("/images/menu_bg_1.jpeg");

        setLayout(null);
        setPreferredSize(new Dimension(900, 650));
        setBackground(CYBER_BLUE);
        setFocusable(true);

        addMouseListener(input);
        addMouseMotionListener(input);
        addKeyListener(input);

        // Startmenü Buttons
        btnDiffEasy = createStyledButton("LEICHT", SECONDARY_GRAY);
        btnDiffMedium = createStyledButton("MITTEL", SECONDARY_GRAY);
        btnDiffHard = createStyledButton("SCHWER", SECONDARY_GRAY);
        Font diffFont = new Font(Font.MONOSPACED, Font.BOLD, 18);
        for (JButton btn : new JButton[]{btnDiffEasy, btnDiffMedium, btnDiffHard}) {
            btn.setFont(diffFont);
            btn.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        }

        btnStartGame = createStyledButton(">>>START<<<", NEON_GREEN);
        btnSettingsMenu = createStyledButton("EINSTELLUNGEN", SECONDARY_GRAY);
        btnExitToCollection = createStyledButton("SPIELESAMMLUNG", SECONDARY_GRAY);

        // HUD & TUT Button
        btnPauseHud = createStyledButton("PAUSE", SECONDARY_GRAY);
        btnPauseHud.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
        btnTutContinue = createStyledButton("WEITER", NEON_GREEN);

        // Pausemenü Buttons
        btnResume = createStyledButton("FORTSETZEN", NEON_GREEN);
        btnPauseSettings = createStyledButton("EINSTELLUNGEN", SECONDARY_GRAY);
        btnPauseQuit = createStyledButton("SPIEL BEENDEN", WARN_RED);

        // GameOver Buttons
        btnPlayAgain = createStyledButton("NOCHMAL SPIELEN", NEON_GREEN);
        btnGameOverMainMenu = createStyledButton("HAUPTMENÜ", SECONDARY_GRAY);
        btnGameOverCollection = createStyledButton("SPIELESAMMLUNG", SECONDARY_GRAY);

        JButton[] allButtons = {
            btnDiffEasy, btnDiffMedium, btnDiffHard, btnStartGame, btnSettingsMenu, btnExitToCollection,
            btnPauseHud, btnTutContinue, btnResume, btnPauseSettings, btnPauseQuit,
            btnPlayAgain, btnGameOverMainMenu, btnGameOverCollection
        };

        for (JButton btn : allButtons){
            btn.addActionListener(this);
            add(btn);
        }

        logic.setOnStateChangedCallback(() -> SwingUtilities.invokeLater(this::refreshUiState));

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e){
                logic.setPlayfieldSize(getWidth(), getHeight());
                layoutComponents();
            }
        });

        updateDifficultyHighlight();
        refreshUiState();
    }

    private Image loadImage(String resourcePath) {
        try (InputStream is = UI.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                System.err.println("Hintergrundbild nicht gefunden: " + resourcePath);
                return null;
            }
            Image img = ImageIO.read(is);
            if (img == null) {
                System.err.println("Bildformat nicht unterstützt: " + resourcePath);
            }
            return img;
        } catch (IOException e) {
            System.err.println("Konnte Hintergrundbild nicht laden: " + resourcePath);
            return null;
        }
    }

    private Rectangle getMenuImageBounds() {
        int panelW = Math.max(getWidth(), 900);
        int panelH = Math.max(getHeight(), 650);
        if (menuBackgroundImage == null) {
            return new Rectangle(0, 0, panelW, panelH);
        }
        int imgW = menuBackgroundImage.getWidth(null);
        int imgH = menuBackgroundImage.getHeight(null);
        if (imgW <= 0 || imgH <= 0) {
            return new Rectangle(0, 0, panelW, panelH);
        }
        double scale = Math.max((double) panelW / imgW, (double) panelH / imgH);
        int drawW = (int) Math.round(imgW * scale);
        int drawH = (int) Math.round(imgH * scale);
        int x = (panelW - drawW) / 2;
        int y = (panelH - drawH) / 2;
        return new Rectangle(x, y, drawW, drawH);
    }

    private void drawBackground(Graphics2D g2) {
        int panelW = getWidth();
        int panelH = getHeight();
        int imgW = backgroundImage.getWidth(null);
        int imgH = backgroundImage.getHeight(null);

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        if (imgW > 0 && imgH > 0) {
            // Seitenverhältnis beibehalten und Fenster komplett füllen ("cover"-Effekt)
            double scale = Math.max((double) panelW / imgW, (double) panelH / imgH);
            int drawW = (int) Math.ceil(imgW * scale);
            int drawH = (int) Math.ceil(imgH * scale);
            int x = (panelW - drawW) / 2;
            int y = (panelH - drawH) / 2;
            g2.drawImage(backgroundImage, x, y, drawW, drawH, null);
        } else {
            g2.drawImage(backgroundImage, 0, 0, panelW, panelH, null);
        }

        // Leicht abdunkeln, damit Icons, weiße Schrift & Slice-Linie gut lesbar bleiben
        g2.setColor(new Color(0, 0, 0, 80));
        g2.fillRect(0, 0, panelW, panelH);
    }

    private JButton createStyledButton(String text, Color baseColor) {
        JButton button = new JButton(text){
            @Override
            protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(FONT_H2);
        button.setForeground(TEXT_WHITE);
        button.setBackground(baseColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e){
                button.setBackground(button.getBackground().brighter());
            }

            @Override
            public void mouseExited(MouseEvent e){
                if (button == btnDiffEasy || button == btnDiffMedium || button == btnDiffHard){
                    updateDifficultyHighlight();
                } else {
                    button.setBackground(baseColor);
                }
            }
        });
        return button;
    }

    private void updateDifficultyHighlight() {
        btnDiffEasy.setBackground(selectedDifficulty == Difficulty.EASY ? NEON_GREEN : SECONDARY_GRAY);
        btnDiffMedium.setBackground(selectedDifficulty == Difficulty.MEDIUM ? NEON_GREEN : SECONDARY_GRAY);
        btnDiffHard.setBackground(selectedDifficulty == Difficulty.HARD ? NEON_GREEN : SECONDARY_GRAY);
    }

    private void refreshUiState() {
        GameState current = logic.getState();
        if (current != lastRenderedState || current == GameState.TUT_PAUSED) {
            lastRenderedState = current;
            updateButtonVisability(current);
            layoutComponents();
            revalidate();
        }
        repaint();
        java.awt.Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.repaint();
        }
    }

    private void updateButtonVisability(GameState state){
        boolean isMenu = (state == GameState.MENU);
        boolean isPlaying = (state == GameState.PLAYING);
        boolean isTutPaused = (state == GameState.TUT_PAUSED);
        boolean isPaused = (state == GameState.PAUSED);
        boolean isGameOver = (state == GameState.GAMEOVER);

        btnDiffEasy.setVisible(isMenu);
        btnDiffMedium.setVisible(isMenu);
        btnDiffHard.setVisible(isMenu);
        btnStartGame.setVisible(isMenu);
        btnSettingsMenu.setVisible(isMenu);
        btnExitToCollection.setVisible(isMenu);

        btnPauseHud.setVisible(isPlaying);

        Icon tutIcon = tutorialManager.getCurrentTutorialIcon();
        btnTutContinue.setVisible(isTutPaused && (tutIcon instanceof SafetyMeasures));

        btnResume.setVisible(isPaused);
        btnPauseSettings.setVisible(isPaused);
        btnPauseQuit.setVisible(isPaused);

        btnPlayAgain.setVisible(isGameOver);
        btnGameOverMainMenu.setVisible(isGameOver);
        btnGameOverCollection.setVisible(isGameOver);
    }

    private void layoutComponents() {
        int w = Math.max(getWidth(), 900);
        int h = Math.max(getHeight(), 650);
        int centerX = w / 2;

        // Hauptmenü
        if (menuBackgroundImage != null) {
            Rectangle r = getMenuImageBounds();
            int imgCenterX = r.x + (r.width / 2);

            // Obere 3 Schwierigkeits-Buttons (freie Fläche zwischen oben & unten)
            int diffW = (int) Math.round(r.width * 0.16);
            int diffH = (int) Math.round(r.height * 0.08);
            int gap = (int) Math.round(r.width * 0.015);
            int totalDiffW = (3 * diffW) + (2 * gap);
            int startDiffX = imgCenterX - (totalDiffW / 2);
            int diffY = r.y + (int) Math.round(r.height * 0.48);

            btnDiffEasy.setBounds(startDiffX, diffY, diffW, diffH);
            btnDiffMedium.setBounds(startDiffX + diffW + gap, diffY, diffW, diffH);
            btnDiffHard.setBounds(startDiffX + 2 * (diffW + gap), diffY, diffW, diffH);

            // Untere 3 Hauptbuttons (schmaler, lässt Platz zu Antivirus & Firewall)
            int mainBtnW = (int) Math.round(r.width * 0.38);
            int mainBtnH = (int) Math.round(r.height * 0.08);
            int mainBtnX = imgCenterX - (mainBtnW / 2);

            btnStartGame.setBounds(mainBtnX, r.y + (int) Math.round(r.height * 0.585), mainBtnW, mainBtnH);
            btnSettingsMenu.setBounds(mainBtnX, r.y + (int) Math.round(r.height * 0.685), mainBtnW, mainBtnH);
            btnExitToCollection.setBounds(mainBtnX, r.y + (int) Math.round(r.height * 0.785), mainBtnW, mainBtnH);
        } else {
            int diffW = 135;
            int gap = 12;
            int totalDiffW = (3 * diffW) + (2 * gap);
            int startDiffX = centerX - (totalDiffW / 2);
            btnDiffEasy.setBounds(startDiffX, 230, diffW, 50);
            btnDiffMedium.setBounds(startDiffX + diffW + gap, 230, diffW, 50);
            btnDiffHard.setBounds(startDiffX + 2 * (diffW + gap), 230, diffW, 50);

            int mainBtnW = 340;
            btnStartGame.setBounds(centerX - (mainBtnW / 2), 305, mainBtnW, 56);
            btnSettingsMenu.setBounds(centerX - (mainBtnW / 2), 380, mainBtnW, 52);
            btnExitToCollection.setBounds(centerX - (mainBtnW / 2), 450, mainBtnW, 52);
        }

        // HUD oben links
        btnPauseHud.setBounds(20, 16, 110, 42);

        // Tutorial "Weiter"-Button unterhalb der Erklärungsbox
        btnTutContinue.setBounds(centerX - 110, h - 125, 220, 52);

        // Pausemenü
        btnResume.setBounds(centerX - 150, 260, 300, 52);
        btnPauseSettings.setBounds(centerX - 150, 330, 300, 52);
        btnPauseQuit.setBounds(centerX - 150, 400, 300, 52);

        // Game Over
        btnPlayAgain.setBounds(centerX - 160, 330, 320, 54);
        btnGameOverMainMenu.setBounds(centerX - 160, 400, 320, 52);
        btnGameOverCollection.setBounds(centerX - 160, 470, 320, 52);
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        GameState state = logic.getState();
        if (state == GameState.MENU) {
            drawMainMenu(g2);
        } else {
            if (backgroundImage != null) {
                drawBackground(g2);
            }
            drawGameplay(g2);
            if (state == GameState.TUT_PAUSED) {
                drawTutorialOverlay(g2);
            } else if (state == GameState.PAUSED) {
                drawPauseOverlay(g2);
            } else if (state == GameState.GAMEOVER) {
                drawGameOverOverlay(g2);
            }
        }

        g2.dispose();
    }

    private void drawMainMenu(Graphics2D g2){
        if (menuBackgroundImage != null) {
            // Füllfarbe passend zu den Bildrändern bei breiteren/höheren Fenstern
            g2.setColor(new Color(98, 102, 153));
            g2.fillRect(0, 0, getWidth(), getHeight());

            Rectangle r = getMenuImageBounds();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(menuBackgroundImage, r.x, r.y, r.width, r.height, null);

            int hsX = r.x + (r.width / 2);
            int hsY = r.y + (int) Math.round(r.height * 0.435);
            g2.setFont(FONT_HUD);
            g2.setColor(new Color(0, 0, 0, 120));
            drawCenteredString(g2, "HIGHSCORE: " + logic.getHighscore(), hsX + 2, hsY + 2);
            g2.setColor(TEXT_WHITE);
            drawCenteredString(g2, "HIGHSCORE: " + logic.getHighscore(), hsX, hsY);
        } else {
            int centerX = getWidth() / 2;
            g2.setFont(FONT_H1);
            g2.setColor(TEXT_WHITE);
            drawCenteredString(g2, "CYBER SLICER", centerX, 120);

            g2.setFont(FONT_TUTORIAL);
            g2.setColor(new Color(189, 195, 199));
            drawCenteredString(g2, "Zerschneide Schadsoftware – verschone Schutzmaßnahmen!", centerX, 165);
            drawCenteredString(g2, "HIGHSCORE: " + logic.getHighscore(), centerX, 205);
        }
    }

    private void drawGameplay(Graphics2D g2){
        for (Icon icon : logic.getActiveObjects()){
            icon.draw(g2);
            g2.setFont(FONT_BADGE);
            g2.setColor(TEXT_WHITE);
            int labelCenterX = (int) icon.getXPos() + (icon.getSize() / 2);
            int labelY = (int) icon.getYPos() + (icon.getSize() + 16);
            drawCenteredString(g2, icon.getTitle(), labelCenterX, labelY);
        }
        List<Line2D> trails = input.getActiveTrails();
        if (!trails.isEmpty()){
            g2.setColor(new Color(231, 76, 60, 220));
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (Line2D segment : trails){
                g2.draw(segment);
            }
        }

        if (logic.isErrorFlashActive()) {
            g2.setColor(new Color(192, 57, 43, 120));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        g2.setFont(FONT_HUD);
        g2.setColor(TEXT_WHITE);
        drawCenteredString(g2, "SCORE: " + logic.getScore(), getWidth() / 2, 44);

        if (logic.getLastCombo() > 0 && logic.getState() == GameState.PLAYING){
            g2.setFont(FONT_BADGE);
            g2.setColor(NEON_GREEN);
            drawCenteredString(g2, "COMBO BONUS: " + logic.getLastCombo(), getWidth() / 2, 76);
        }

        drawHeartsHud(g2);
    }

    private void drawHeartsHud(Graphics2D g2){
        int lives = logic.getLives();
        int startX = getWidth() - 140;
        int y = 22;

        for (int i = 0; i < 3; i++) {
            int x = startX + (i * 30);
            g2.setColor(i < lives ? WARN_RED : new Color(90, 105, 120));
            drawHeartShape(g2, x, y, 26);
        }
    }

    private void drawHeartShape(Graphics2D g2, int x, int y, int size){
        int half = size / 2;
        g2.fillOval(x, y, half + 2, half + 2);
        g2.fillOval(x + half - 2, y, half + 2, half + 2);
        int[] xs = {x, x + size, x + half};
        int[] ys = {y + (half / 2) + 2, y + (half / 2) + 2, y + size};
        g2.fillPolygon(xs, ys, 3);
    }

    private void drawTutorialOverlay(Graphics2D g2){
        g2.setColor(new Color(0, 0, 0, 140));
        g2.fillRect(0, 0, getWidth(), getHeight());

        Icon tutIcon = tutorialManager.getCurrentTutorialIcon();
        if (tutIcon != null){
            int padding = 8;
            int ringSize = tutIcon.getSize() + (padding * 2);
            g2.setColor(TEXT_WHITE);
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval((int) tutIcon.getXPos() - padding, (int) tutIcon.getYPos() - padding, ringSize, ringSize);
            tutIcon.draw(g2);
        }
        int boxW = Math.min(680, getWidth() - 80);
        int boxH = 225;
        int boxX = (getWidth() - boxW) / 2;
        int boxY = getHeight() - 365;

        g2.setColor(PANEL_DARK);
        g2.fillRoundRect(boxX, boxY, boxW, boxH, 20, 20);
        g2.setColor(tutIcon instanceof Malware ? WARN_RED : NEON_GREEN);
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(boxX, boxY, boxW, boxH, 20, 20);

        g2.setFont(FONT_H2);
        g2.setColor(TEXT_WHITE);
        String header = (tutIcon != null) ? "TUTORIAL: " + tutIcon.getTitle().toUpperCase() : "TUTORIAL";
        drawCenteredString(g2, header, getWidth() / 2, boxY + 40);

        g2.setFont(FONT_TUTORIAL);
        String explanation = (tutIcon != null) ? tutIcon.getExplanation() : "";
        drawWrappedText(g2, explanation, boxX + 30, boxY + 78, boxW - 60, 26);

        if (tutIcon instanceof Malware) {
            g2.setFont(FONT_BADGE);
            g2.setColor(NEON_GREEN);
            drawCenteredString(g2, "Ziehe die Maus bei gedrückter linker Taste über das Icon!", getWidth() / 2, boxY + boxH - 18);
        }
    }

    private void drawPauseOverlay(Graphics2D g2){
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRect(0, 0, getWidth(), getHeight());

        int boxW = 420;
        int boxH = 320;
        int boxX = (getWidth() - boxW) / 2;
        int boxY = 175;

        g2.setColor(PANEL_DARK);
        g2.fillRoundRect(boxX, boxY, boxW, boxH, 20, 20);

        g2.setFont(FONT_H1);
        g2.setColor(TEXT_WHITE);
        drawCenteredString(g2, "MENÜ", getWidth() / 2, boxY + 55);
    }

    private void drawGameOverOverlay(Graphics2D g2){
        g2.setColor(new Color(0, 0, 0, 185));
        g2.fillRect(0, 0, getWidth(), getHeight());

        int centerX = getWidth() / 2;

        g2.setFont(FONT_H1);
        g2.setColor(WARN_RED);
        drawCenteredString(g2, "GAME OVER", centerX, 150);

        g2.setFont(FONT_H2);
        g2.setColor(TEXT_WHITE);
        drawCenteredString(g2, "PUNKTESTAND: " + logic.getScore(), centerX, 210);
        drawCenteredString(g2, "HIGHSCORE: " + logic.getHighscore(), centerX, 250);

        if (logic.getHighscoreManager().isNewHighscore()) {
            g2.setColor(NEON_GREEN);
            drawCenteredString(g2, "NEUER HIGHSCORE!", centerX, 290);
        }
    }

    private void drawCenteredString(Graphics2D g2, String text, int centerX, int y){
        FontMetrics fm = g2.getFontMetrics();
        int x = centerX - (fm.stringWidth(text) / 2);
        g2.drawString(text, x, y);
    }

    private void drawWrappedText(Graphics2D g2, String text, int x, int y, int maxWidth, int lineHeight) {
        FontMetrics fm = g2.getFontMetrics();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int currentY = y;

        for (String word : words) {
            String testLine = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(testLine) > maxWidth) {
                g2.drawString(line.toString(), x, currentY);
                line = new StringBuilder(word);
                currentY += lineHeight;
            } else {
                line = new StringBuilder(testLine);
            }
        }
        if (line.length() > 0) {
            g2.drawString(line.toString(), x, currentY);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e){
        Object src = e.getSource();

        if (src == btnDiffEasy) {
            selectedDifficulty = Difficulty.EASY;
            updateDifficultyHighlight();
        } else if (src == btnDiffMedium) {
            selectedDifficulty = Difficulty.MEDIUM;
            updateDifficultyHighlight();
        } else if (src == btnDiffHard) {
            selectedDifficulty = Difficulty.HARD;
            updateDifficultyHighlight();
        } else if (src == btnStartGame || src == btnPlayAgain) {
            logic.setPlayfieldSize(getWidth(), getHeight());
            logic.startGame(selectedDifficulty);
            requestFocusInWindow();
        } else if (src == btnSettingsMenu || src == btnPauseSettings) {
            showSettingDialog();
        } else if (src == btnPauseHud) {
            logic.pauseGame();
        } else if (src == btnResume) {
            logic.resumeGame();
            requestFocusInWindow();
        } else if (src == btnTutContinue) {
            tutorialManager.nextStep(logic);
            requestFocusInWindow();
        } else if (src == btnPauseQuit || src == btnGameOverMainMenu) {
            logic.returnToMenu();
        } else if (src == btnExitToCollection || src == btnGameOverCollection) {
            logic.stopGameLoop();
            logic.getAudio().stopBackgroundMusic();
            if (spielesammlungCallback != null) {
                spielesammlungCallback.backToMenu();
            }
        }
    }

    public void showSettingDialog() {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Einstellungen", JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout(12, 12));

        JPanel content = new JPanel(new GridLayout(3, 1, 8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        content.setBackground(CYBER_BLUE);

        int currentPercent = Math.round(logic.getSettings().getVolume() * 100);
        JLabel volumeLabel = new JLabel("Lautstärke: " + currentPercent + " %");
        volumeLabel.setForeground(TEXT_WHITE);
        volumeLabel.setFont(FONT_TUTORIAL);

        JSlider volumeSlider = new JSlider(0, 100, currentPercent);
        volumeSlider.setBackground(CYBER_BLUE);
        volumeSlider.addChangeListener(ev -> {
            float vol = volumeSlider.getValue() / 100.0f;
            logic.getSettings().setVolume(vol);
            logic.getAudio().setVolume(vol);
            volumeLabel.setText("Lautstärke: " + volumeSlider.getValue() + " %");
        });

        JCheckBox skipTutBox = new JCheckBox("Tutorial überspringen", logic.getSettings().isTutorialSkipped());
        skipTutBox.setBackground(CYBER_BLUE);
        skipTutBox.setForeground(TEXT_WHITE);
        skipTutBox.setFont(FONT_TUTORIAL);
        skipTutBox.addActionListener(ev -> logic.getSettings().setTutorialSkipped(skipTutBox.isSelected()));

        content.add(volumeLabel);
        content.add(volumeSlider);
        content.add(skipTutBox);

        JButton closeBtn = new JButton("Schließen");
        closeBtn.addActionListener(ev -> dialog.dispose());

        dialog.add(content, BorderLayout.CENTER);
        dialog.add(closeBtn, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    public void showMessage(String message){
        JOptionPane.showMessageDialog(this, message, "Cyber Slicer", JOptionPane.INFORMATION_MESSAGE);
    }
}