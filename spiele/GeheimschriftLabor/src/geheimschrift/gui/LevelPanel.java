package geheimschrift.gui;

import geheimschrift.logic.CheckResult;
import geheimschrift.logic.CrackLevel;
import geheimschrift.logic.EncryptLevel;
import geheimschrift.logic.GameEngine;
import geheimschrift.logic.InputValidator;
import geheimschrift.logic.Level;
import geheimschrift.logic.Task;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Der Spielbildschirm für alle drei Level.
 * Links ist die Caesar-Scheibe, rechts das Wort, das Eingabefeld und die Rückmeldung.
 * Einige Teile (Pfeile, Vorschau, Leben, Tipp) werden nur in Level 3 angezeigt.
 */
public class LevelPanel extends JPanel {

    private final GameWindow window;
    private final GameEngine engine;

    private final JLabel titleLabel;
    private final JLabel taskLabel;
    private final JLabel pointsLabel;
    private final JLabel livesLabel;
    private final JTextArea instructionArea;
    private final CaesarWheel wheel;
    private final JPanel rotatePanel;
    private final JLabel keyLabel;
    private final JLabel wordCaption;
    private final JLabel wordLabel;
    private final JLabel previewLabel;
    private final JTextField inputField;
    private final JButton checkButton;
    private final JButton nextButton;
    private final JButton hintButton;
    private final JLabel zHintLabel;
    private final JTextArea feedbackArea;

    public LevelPanel(GameWindow window, GameEngine engine) {
        this.window = window;
        this.engine = engine;
        setLayout(new BorderLayout(10, 10));
        setBackground(Design.LIGHT_GREY);
        setBorder(Design.padding(15));

        // ----- oberer Bereich: Titel, Aufgabe x von 5, Punkte, Leben -----
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        titleLabel = Design.createTitle("Level");
        top.add(titleLabel, BorderLayout.WEST);
        JPanel status = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        status.setOpaque(false);
        taskLabel = Design.createText("Aufgabe 1 von 5");
        pointsLabel = Design.createText("Punkte: 0");
        livesLabel = Design.createText("");
        livesLabel.setForeground(Design.RED);
        livesLabel.setFont(Design.BUTTON_FONT.deriveFont(20f));
        status.add(taskLabel);
        status.add(pointsLabel);
        status.add(livesLabel);
        top.add(status, BorderLayout.EAST);

        instructionArea = createTextArea();
        JPanel north = new JPanel(new BorderLayout(0, 5));
        north.setOpaque(false);
        north.add(top, BorderLayout.NORTH);
        north.add(instructionArea, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        // ----- linker Bereich: Scheibe und Pfeile -----
        JPanel left = new JPanel(new BorderLayout(0, 5));
        left.setOpaque(false);
        wheel = new CaesarWheel();
        left.add(wheel, BorderLayout.CENTER);
        rotatePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        rotatePanel.setOpaque(false);
        JButton leftButton = Design.createButton("◄", false);
        JButton rightButton = Design.createButton("►", false);
        leftButton.setToolTipText("Scheibe nach links drehen");
        rightButton.setToolTipText("Scheibe nach rechts drehen");
        leftButton.addActionListener(e -> onRotateClicked(-1));
        rightButton.addActionListener(e -> onRotateClicked(1));
        rotatePanel.add(leftButton);
        rotatePanel.add(Design.createText("Scheibe drehen"));
        rotatePanel.add(rightButton);
        left.add(rotatePanel, BorderLayout.SOUTH);
        add(left, BorderLayout.WEST);

        // ----- rechter Bereich: Wort, Eingabe, Buttons, Rückmeldung -----
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(4, 10, 4, 10);

        keyLabel = Design.createText("Schlüssel: 2");
        keyLabel.setFont(Design.BUTTON_FONT);
        c.gridy = 0;
        right.add(keyLabel, c);

        wordCaption = Design.createText("Geheimes Wort:");
        c.gridy = 1;
        right.add(wordCaption, c);

        wordLabel = new JLabel("", SwingConstants.CENTER);
        wordLabel.setFont(Design.SECRET_FONT);
        wordLabel.setForeground(Design.DARK_VIOLET);
        wordLabel.setOpaque(true);
        wordLabel.setBackground(Design.WHITE);
        wordLabel.setBorder(BorderFactory.createLineBorder(Design.DARK_VIOLET, 2));
        c.gridy = 2;
        c.ipady = 12;
        right.add(wordLabel, c);
        c.ipady = 0;

        previewLabel = new JLabel(" ", SwingConstants.CENTER);
        previewLabel.setFont(Design.SECRET_FONT.deriveFont(Font.PLAIN, 20f));
        previewLabel.setForeground(Design.GREY);
        c.gridy = 3;
        right.add(previewLabel, c);

        zHintLabel = Design.createText(" ");
        zHintLabel.setForeground(Design.ORANGE.darker());
        c.gridy = 4;
        right.add(zHintLabel, c);

        c.gridy = 5;
        right.add(Design.createText("Deine Antwort:"), c);

        inputField = new JTextField();
        inputField.setDocument(new LimitedDocument(InputValidator.MAX_LENGTH));
        inputField.setFont(Design.SECRET_FONT);
        inputField.setHorizontalAlignment(JTextField.CENTER);
        // Mit Enter kann man auch prüfen
        inputField.addActionListener(e -> onCheckClicked());
        c.gridy = 6;
        c.ipady = 8;
        right.add(inputField, c);
        c.ipady = 0;

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        checkButton = Design.createButton("Prüfen", true);
        checkButton.addActionListener(e -> onCheckClicked());
        nextButton = Design.createButton("Weiter", false);
        nextButton.addActionListener(e -> onNextClicked());
        hintButton = Design.createButton("Tipp", false);
        hintButton.addActionListener(e -> onHintClicked());
        buttons.add(checkButton);
        buttons.add(nextButton);
        buttons.add(hintButton);
        c.gridy = 7;
        right.add(buttons, c);

        feedbackArea = createTextArea();
        feedbackArea.setRows(3);
        feedbackArea.setOpaque(true);
        feedbackArea.setBorder(Design.padding(8));
        c.gridy = 8;
        right.add(feedbackArea, c);

        add(right, BorderLayout.CENTER);

        // ----- unterer Bereich: Menü -----
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setOpaque(false);
        JButton menuButton = Design.createButton("Menü", false);
        menuButton.addActionListener(e -> window.showLevelSelection());
        bottom.add(menuButton);
        add(bottom, BorderLayout.SOUTH);
    }

    private JTextArea createTextArea() {
        JTextArea area = new JTextArea();
        area.setFont(Design.TEXT_FONT);
        area.setForeground(Design.DARK_VIOLET);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        return area;
    }

    /**
     * Bereitet den Bildschirm für ein neu gestartetes Level vor.
     * Wird von GameWindow aufgerufen, bevor die erste Aufgabe kommt.
     */
    public void prepareLevel(Level level) {
        titleLabel.setText(level.getTitle());
        instructionArea.setText(level.getInstruction());
        boolean crack = level instanceof CrackLevel;
        rotatePanel.setVisible(crack);
        previewLabel.setVisible(crack);
        hintButton.setVisible(crack);
        livesLabel.setVisible(crack);
        wheel.setKeyVisible(level.isKeyVisible());
        if (level.getNumber() == 2) {
            wordCaption.setText("Dieses Wort sollst du verschlüsseln:");
        } else {
            wordCaption.setText("Geheimes Wort:");
        }
        pointsLabel.setText("Punkte: 0");
    }

    /** Zeigt eine neue Aufgabe an (wird über den GameListener aufgerufen). */
    public void showTask(Task task, int taskNumber) {
        Level level = engine.getCurrentLevel();
        if (level == null) {
            return;
        }
        taskLabel.setText("Aufgabe " + taskNumber + " von " + level.getTaskCount());
        if (level.getNumber() == 2) {
            wordLabel.setText(Design.spaced(task.getPlainWord()));
        } else {
            wordLabel.setText(Design.spaced(task.getCipherWord()));
        }

        if (level.isKeyVisible()) {
            keyLabel.setText("Schlüssel: " + task.getKey());
            wheel.setKey(task.getKey());
        } else {
            keyLabel.setText("Schlüssel: geheim!");
            wheel.setKey(((CrackLevel) level).getWheelSetting());
            showPreview(((CrackLevel) level).getPreview());
        }

        // Tipp für Level 2, wenn ein Buchstabe über Z hinaus geht
        if (level instanceof EncryptLevel && ((EncryptLevel) level).needsZHint(task)) {
            zHintLabel.setText("Tipp: Nach Z kommt wieder A!");
        } else {
            zHintLabel.setText(" ");
        }

        inputField.setText("");
        inputField.setEnabled(true);
        checkButton.setEnabled(true);
        nextButton.setEnabled(false);
        hintButton.setEnabled(true);
        feedbackArea.setText("");
        feedbackArea.setBackground(Design.LIGHT_GREY);
        inputField.requestFocusInWindow();
    }

    private void onCheckClicked() {
        CheckResult result = engine.checkAnswer(inputField.getText());
        if (result == null) {
            // Aufgabe wurde schon gewertet (z. B. Doppelklick)
            return;
        }
        showFeedback(result);
    }

    /** Zeigt die Rückmeldung farbig und als Text an, damit Farbe nicht die einzige Info ist. */
    public void showFeedback(CheckResult result) {
        feedbackArea.setText(result.getMessage());
        if (!result.isValid()) {
            feedbackArea.setBackground(new Color(255, 240, 200));
            inputField.requestFocusInWindow();
            return;
        }
        if (result.isCorrect()) {
            feedbackArea.setBackground(new Color(210, 240, 215));
        } else {
            feedbackArea.setBackground(new Color(245, 215, 210));
        }
        Level level = engine.getCurrentLevel();
        if (level != null) {
            pointsLabel.setText("Punkte: " + level.getPoints());
        }
        inputField.setEnabled(false);
        checkButton.setEnabled(false);
        hintButton.setEnabled(false);
        nextButton.setEnabled(true);
        nextButton.requestFocusInWindow();
    }

    private void onNextClicked() {
        nextButton.setEnabled(false);
        engine.nextTask();
    }

    private void onRotateClicked(int direction) {
        String preview = engine.rotateWheel(direction);
        Level level = engine.getCurrentLevel();
        if (level instanceof CrackLevel) {
            wheel.setKey(((CrackLevel) level).getWheelSetting());
            showPreview(preview);
        }
    }

    private void showPreview(String preview) {
        previewLabel.setText("Vorschau: " + Design.spaced(preview));
    }

    private void onHintClicked() {
        String letter = engine.useHint();
        if (letter == null) {
            feedbackArea.setText("Den Tipp gibt es nur einmal pro Aufgabe.");
        } else {
            feedbackArea.setText("Tipp: Das Wort fängt mit " + letter + " an.");
        }
        feedbackArea.setBackground(new Color(255, 240, 200));
        hintButton.setEnabled(false);
    }

    /** Zeigt die Leben als Herzen an. */
    public void showLives(int lives) {
        StringBuilder hearts = new StringBuilder();
        for (int i = 0; i < CrackLevel.START_LIVES; i++) {
            if (i < lives) {
                hearts.append('♥');
            } else {
                hearts.append('♡');
            }
        }
        livesLabel.setText("Leben: " + hearts);
    }

    /** Sperrt alle Eingaben, z. B. wenn das Level verloren ist. */
    public void disableInput() {
        inputField.setEnabled(false);
        checkButton.setEnabled(false);
        nextButton.setEnabled(false);
        hintButton.setEnabled(false);
    }
}
