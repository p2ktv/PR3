package darkit;

import Logic.GameLogic;
import UI.UI;
import catcher.gui.GameWindow;
import catchthebug.gui.CatchTheBugPanel;
import chat_guard.gui.ChatGuardWindow;
import de.gatekeeper.app.GatekeeperPanel;
import geheimschrift.GeheimschriftLabor;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class Spielesammlung extends JFrame {
    private final Hauptmenue menue = new Hauptmenue();

    public Spielesammlung() {
        super("darkIT");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        menue.spielHinzufuegen("Catch the Bug",
                "Klicke Viren und Trojaner weg. Aber lass deine eigenen Dateien in Ruhe!",
                "bilder/catchthebug.png",
                () -> zeigeSpiel("Catch the Bug", new CatchTheBugPanel(this::zeigeMenue)));
        menue.spielHinzufuegen("Chat-Guard",
                "Sicher chatten, Mobbing stoppen und Phishing abwehren.",
                "bilder/chatguard.png",
                () -> zeigeFenster(new ChatGuardWindow(this::zurueckAusFenster)));
        menue.spielHinzufuegen("Cyber Slicer",
                "Zerschneide Schadsoftware mit der Maus, aber verschone die Schutzprogramme!",
                "bilder/cyberslicer.png",
                () -> zeigeSpiel("Cyber Slicer", new UI(new GameLogic(), this::zeigeMenue)));
        menue.spielHinzufuegen("Gatekeeper",
                "Kontrolliere die Tickets am Stadion und lass keine gefälschten Tickets durch.",
                "bilder/gatekeeper.png",
                () -> zeigeSpiel("Gatekeeper", new GatekeeperPanel(this::zeigeMenue)));
        menue.spielHinzufuegen("Geheimschrift-Labor",
                "Lerne mit der Caesar-Scheibe, wie Geheimschrift funktioniert.",
                "bilder/geheimschrift.png",
                () -> {
                    setVisible(false);
                    GeheimschriftLabor.starten(this::zurueckAusFenster);
                });
        menue.spielHinzufuegen("Passwort Catcher",
                "Fange die sicheren Passwörter und weiche den schwachen aus.",
                "bilder/passwortcatcher.png",
                () -> zeigeFenster(new GameWindow(this::zurueckAusFenster)));
        menue.setBeendenAktion(() -> System.exit(0));
        menue.setFehlerAktion(this::startFehler);

        setContentPane(menue);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    public void zeigeMenue() {
        setTitle("darkIT");
        setContentPane(menue);
        revalidate();
        repaint();
    }

    private void zeigeSpiel(String name, JPanel spiel) {
        setTitle("darkIT - " + name);
        setContentPane(spiel);
        revalidate();
        repaint();
        spiel.requestFocusInWindow();
    }

    private void zeigeFenster(JFrame spiel) {
        setVisible(false);
        spiel.setVisible(true);
    }

    private void zurueckAusFenster() {
        zeigeMenue();
        setVisible(true);
        toFront();
    }

    private void startFehler() {
        zeigeMenue();
        setVisible(true);
        JOptionPane.showMessageDialog(this, "Das Spiel konnte leider nicht gestartet werden.",
                "darkIT", JOptionPane.ERROR_MESSAGE);
    }
}
