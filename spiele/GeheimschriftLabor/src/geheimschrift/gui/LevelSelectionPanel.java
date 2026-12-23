package geheimschrift.gui;

import geheimschrift.logic.GameEngine;
import geheimschrift.logic.Progress;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/**
 * Startbildschirm des Spiels: links Professor Eule, rechts die drei Level mit Sternen.
 * Unten gibt es den Ton-Button und "Zurück zur Sammlung".
 */
public class LevelSelectionPanel extends JPanel {

    private static final String[] LEVEL_NAMES = {
        "Level 1: Entschlüsseln",
        "Level 2: Verschlüsseln",
        "Level 3: Code knacken"
    };

    private final GameWindow window;
    private final GameEngine engine;
    private final JButton[] levelButtons = new JButton[Progress.LEVEL_COUNT];
    private final JButton soundButton;
    private final JLabel infoLabel;

    public LevelSelectionPanel(GameWindow window, GameEngine engine) {
        this.window = window;
        this.engine = engine;
        setLayout(new BorderLayout(10, 10));
        setBackground(Design.LIGHT_GREY);
        setBorder(Design.padding(20));

        JLabel title = Design.createTitle("Geheimschrift-Labor");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title, BorderLayout.NORTH);

        add(createOwlArea(), BorderLayout.WEST);
        add(createLevelArea(), BorderLayout.CENTER);

        // Unterer Bereich mit Ton und Zurück
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        bottom.setOpaque(false);
        soundButton = Design.createButton("Ton: an", false);
        soundButton.addActionListener(e -> toggleSound());
        JButton backButton = Design.createButton("Zurück zur Sammlung", false);
        backButton.addActionListener(e -> window.returnToCollection());
        JButton helpButton = Design.createButton("Wie geht die Scheibe?", false);
        helpButton.addActionListener(e -> window.showWheelExplanation());
        bottom.add(helpButton);
        bottom.add(soundButton);
        bottom.add(backButton);

        infoLabel = Design.createText(" ");
        infoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        infoLabel.setForeground(Design.RED);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.add(infoLabel, BorderLayout.NORTH);
        south.add(bottom, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        refresh();
    }

    /** Linke Seite mit der Eule und einer Sprechblase. */
    private JPanel createOwlArea() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.add(new OwlPanel(), BorderLayout.CENTER);

        JTextArea bubble = new JTextArea(geheimschrift.logic.WordList.WELCOME_TEXT);
        bubble.setFont(Design.TEXT_FONT);
        bubble.setForeground(Design.DARK_VIOLET);
        bubble.setLineWrap(true);
        bubble.setWrapStyleWord(true);
        bubble.setEditable(false);
        bubble.setFocusable(false);
        bubble.setColumns(14);
        bubble.setRows(4);
        bubble.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Design.DARK_VIOLET, 2), Design.padding(8)));
        panel.add(bubble, BorderLayout.SOUTH);
        return panel;
    }

    /** Rechte Seite mit den drei großen Level-Buttons. */
    private JPanel createLevelArea() {
        JPanel panel = new JPanel(new GridLayout(Progress.LEVEL_COUNT, 1, 0, 20));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        for (int i = 0; i < Progress.LEVEL_COUNT; i++) {
            final int levelNumber = i + 1;
            JButton button = Design.createButton(LEVEL_NAMES[i], true);
            button.setFont(Design.BUTTON_FONT.deriveFont(20f));
            button.addActionListener(e -> onLevelClicked(levelNumber));
            levelButtons[i] = button;
            panel.add(button);
        }
        return panel;
    }

    /**
     * Wird aufgerufen, wenn ein Level angeklickt wird.
     * Gesperrte Level starten nicht, stattdessen wird ein Hinweis gezeigt.
     */
    private void onLevelClicked(int levelNumber) {
        if (!engine.isLevelUnlocked(levelNumber)) {
            infoLabel.setText(geheimschrift.logic.WordList.LOCKED_HINT);
            return;
        }
        infoLabel.setText(" ");
        window.showLevel(levelNumber);
    }

    private void toggleSound() {
        boolean newValue = !engine.isSoundOn();
        engine.setSoundOn(newValue);
        window.getSoundPlayer().setMuted(!newValue);
        refresh();
    }

    /**
     * Aktualisiert Sterne, Schlösser und den Ton-Button.
     * Das wird jedes mal, wenn die Levelauswahl wieder angezeigt wird aufgerufen.
     */
    public void refresh() {
        for (int i = 0; i < Progress.LEVEL_COUNT; i++) {
            int levelNumber = i + 1;
            JButton button = levelButtons[i];
            String stars = Design.starText(engine.getStars(levelNumber));
            if (engine.isLevelUnlocked(levelNumber)) {
                button.setText("<html><center>" + LEVEL_NAMES[i] + "<br>" + stars + "</center></html>");
                button.setBackground(Design.ORANGE);
            } else {
                button.setText("<html><center>" + LEVEL_NAMES[i] + "<br>(gesperrt)</center></html>");
                button.setBackground(Design.GREY);
            }
        }
        if (engine.isSoundOn()) {
            soundButton.setText("Ton: an");
        } else {
            soundButton.setText("Ton: aus");
        }
        infoLabel.setText(" ");
    }
}
