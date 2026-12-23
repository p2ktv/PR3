package geheimschrift.gui;

import geheimschrift.logic.CrackLevel;
import geheimschrift.logic.GameEngine;
import geheimschrift.logic.GameListener;
import geheimschrift.logic.Level;
import geheimschrift.logic.SoundType;
import geheimschrift.logic.Task;
import geheimschrift.logic.WordList;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/**
 * Das Hauptfenster des Geheimschrift-Labors.
 * Es wechselt mit einem CardLayout zwischen Levelauswahl, Level und Geheimtür.
 * Gleichzeitig ist es der GameListener.
 */
public class GameWindow extends JFrame implements GameListener {

    private static final String CARD_SELECTION = "auswahl";
    private static final String CARD_LEVEL = "level";
    private static final String CARD_DOOR = "tür";

    private final GameEngine engine;
    private final Runnable onExit;
    private final SoundPlayer soundPlayer = new SoundPlayer();
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final LevelSelectionPanel selectionPanel;
    private final LevelPanel levelPanel;
    private final SecretDoorPanel doorPanel;

    private boolean explanationShown = false;
    private boolean closed = false;

    /**
     * Erstellt ein Fenster mit einem neuen Spielzustand.
     *
     * @param onExit wird aufgerufen, wenn ein Kind zur Sammlung zurückgeht (darf null sein)
     */
    public GameWindow(Runnable onExit) {
        this(new GameEngine(), onExit);
    }

    /** Konstruktor, die Engine selbst mitgeben. */
    public GameWindow(GameEngine engine, Runnable onExit) {
        super("darkIT - Geheimschrift-Labor");
        this.engine = engine;
        this.onExit = onExit;
        engine.setListener(this);
        soundPlayer.setMuted(!engine.isSoundOn());

        selectionPanel = new LevelSelectionPanel(this, engine);
        levelPanel = new LevelPanel(this, engine);
        doorPanel = new SecretDoorPanel(this, engine);
        content.add(selectionPanel, CARD_SELECTION);
        content.add(levelPanel, CARD_LEVEL);
        content.add(doorPanel, CARD_DOOR);
        setContentPane(content);

        // Das X soll das gleiche machen wie "Zurück zur Sammlung" (mit Speichern).
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                returnToCollection();
            }
        });

        setSize(Design.WINDOW_WIDTH, Design.WINDOW_HEIGHT);
        setMinimumSize(new Dimension(760, 560));
        setLocationRelativeTo(null);
        showLevelSelection();
    }

    /** Zeigt die Levelauswahl mit aktuellen Sternen. */
    public void showLevelSelection() {
        doorPanel.stop();
        engine.backToSelection();
        selectionPanel.refresh();
        cards.show(content, CARD_SELECTION);
    }

    /** Startet ein Level und zeigt den Spielbildschirm. */
    public void showLevel(int levelNumber) {
        if (levelNumber == 1 && engine.isFirstStart() && !explanationShown) {
            showWheelExplanation();
        }
        // Erst lade ich den Bildschirm vor, dann starte ich das Level.
        // Die erste Aufgabe kommt dann über onTaskChanged.
        cards.show(content, CARD_LEVEL);
        if (!engine.startLevel(levelNumber)) {
            showLevelSelection();
        }
    }

    /** Das kleine Erklärfenster zur Caesar-Scheibe. */
    public void showWheelExplanation() {
        explanationShown = true;
        JOptionPane.showMessageDialog(this, WordList.WHEEL_EXPLANATION,
                "Professor Eule erklärt", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Speichert und schliesst das Fenster. Danach ist die Sammlung wieder dran.
     * Wenn das Speichern nicht klappt, zeige sich ein Hinweis
     */
    public void returnToCollection() {
        if (closed) {
            return;
        }
        closed = true;
        doorPanel.stop();
        try {
            engine.saveProgress();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Dein Fortschritt konnte leider nicht gespeichert werden.",
                    "Hinweis", JOptionPane.WARNING_MESSAGE);
        }
        // Andersherum gibt Windows den Fokus manchmal an ein anderes Programm weiter
        // und die Sammlung bleibt unsichtbar im Hintergrund.
        if (onExit != null) {
            onExit.run();
        }
        dispose();
    }

    public SoundPlayer getSoundPlayer() {
        return soundPlayer;
    }

    // ---------- Methoden aus dem GameListener ----------

    @Override
    public void onTaskChanged(Task task, int taskNumber) {
        Level level = engine.getCurrentLevel();
        if (level == null) {
            return;
        }
        if (taskNumber == 1) {
            levelPanel.prepareLevel(level);
        }
        levelPanel.showTask(task, taskNumber);
    }

    @Override
    public void onLivesChanged(int lives) {
        levelPanel.showLives(lives);
    }

    @Override
    public void onLevelFinished(int levelNumber, int stars) {
        String text = "Level " + levelNumber + " geschafft!\n\nDu hast " + stars + " von 3 Sternen: "
                + Design.starText(stars);
        if (stars == 0) {
            text = text + "\n\nVersuch es gleich nochmal, du schaffst das!";
        } else if (levelNumber < 3 && engine.isLevelUnlocked(levelNumber + 1)) {
            text = text + "\n\nDas nächste Level ist jetzt frei.";
        }
        if (engine.getCurrentLevel() instanceof CrackLevel) {
            text = text + "\n\n" + WordList.LEARN_HINT_LEVEL3;
        }
        JOptionPane.showMessageDialog(this, text, "Level beendet", JOptionPane.INFORMATION_MESSAGE);
        showLevelSelection();
    }

    @Override
    public void onLevelLost() {
        levelPanel.disableInput();
        JOptionPane.showMessageDialog(this,
                "Leider verloren! Alle Leben sind weg. Du bekommst diesmal 0 Sterne.\n"
                + "Probier Level 3 einfach nochmal.",
                "Leider verloren", JOptionPane.INFORMATION_MESSAGE);
        showLevelSelection();
    }

    @Override
    public void onSurpriseUnlocked() {
        cards.show(content, CARD_DOOR);
        doorPanel.start();
    }

    @Override
    public void onSoundRequested(SoundType sound) {
        soundPlayer.play(sound);
    }
}
