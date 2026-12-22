package catchthebug.gui;

import catchthebug.logik.CatchTheBugSpiel;
import catchthebug.logik.CrashEvent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class CrashOverlay extends JPanel {
    private static final Color BLAU = new Color(30, 60, 160);

    private final CatchTheBugSpiel spiel;
    private final SoundPlayer sound;
    private final JButton btnReboot;
    private final JLabel lblFehlendeKlicks;
    private final JLabel lblZeit;
    private CrashEvent crash;

    public CrashOverlay(CatchTheBugSpiel spiel, SoundPlayer sound) {
        this.spiel = spiel;
        this.sound = sound;
        setLayout(new GridBagLayout());
        setBackground(BLAU);

        JLabel bild = new JLabel(Design.bild("crash.png"));
        bild.setAlignmentX(0.5f);
        JLabel titel = Design.text("SYSTEM-CRASH!", Design.TITEL, Color.WHITE);
        lblFehlendeKlicks = Design.text("Noch 5 Klicks!", Design.UEBERSCHRIFT, Color.WHITE);
        lblZeit = Design.text("3,0 Sekunden", Design.KNOPF, Color.WHITE);

        btnReboot = Design.knopf("REBOOT", Design.ROT);
        btnReboot.setFont(Design.TITEL);
        btnReboot.setPreferredSize(new Dimension(260, 90));
        btnReboot.setMaximumSize(new Dimension(260, 90));
        btnReboot.setAlignmentX(0.5f);
        btnReboot.addActionListener(e -> rebootGeklickt());

        JPanel inhalt = new JPanel();
        inhalt.setLayout(new BoxLayout(inhalt, BoxLayout.Y_AXIS));
        inhalt.setOpaque(false);
        inhalt.add(bild);
        inhalt.add(titel);
        inhalt.add(Box.createVerticalStrut(10));
        inhalt.add(lblFehlendeKlicks);
        inhalt.add(lblZeit);
        inhalt.add(Box.createVerticalStrut(20));
        inhalt.add(btnReboot);
        add(inhalt);
    }

    public void zeige(CrashEvent c) {
        crash = c;
        aktualisiere(c);
    }

    public void aktualisiere(CrashEvent c) {
        if (c == null) {
            return;
        }
        int fehlend = c.getFehlendeKlicks();
        lblFehlendeKlicks.setText(fehlend == 1 ? "Noch 1 Klick!" : "Noch " + fehlend + " Klicks!");
        lblZeit.setText(String.format("%.1f Sekunden", c.getRestzeit() / 1000.0));
        boolean flackern = (c.getRestzeit() / 150) % 2 == 0;
        setBackground(flackern ? BLAU : Color.BLACK);
    }

    public void verstecke() {
        crash = null;
        setBackground(BLAU);
    }

    private void rebootGeklickt() {
        if (crash == null) {
            return;
        }
        sound.spielen("reboot.wav");
        spiel.klickeReboot();
        aktualisiere(crash);
    }
}
