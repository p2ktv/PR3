package catchthebug.gui;

import catchthebug.logik.Schwierigkeit;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class HauptmenuePanel extends JPanel {
    private final CatchTheBugPanel haupt;
    private final JComboBox<Schwierigkeit> cbSchwierigkeit;
    private final JButton btnSpielen;
    private final JButton btnRegeln;
    private final JButton btnBestenliste;
    private final JButton btnZurueck;
    private final JLabel lblHighscore;

    public HauptmenuePanel(CatchTheBugPanel haupt) {
        this.haupt = haupt;
        setLayout(new GridBagLayout());
        setBackground(Design.HELLGRAU);

        JLabel logo = new JLabel(Design.bild("logo.png"));
        logo.setAlignmentX(0.5f);
        JLabel titel = Design.text("Catch the Bug", Design.TITEL, Design.TEXT);
        JLabel untertitel = Design.text("Fang die Viren, aber lass die Guten in Ruhe!", Design.NORMAL, Design.TEXT);

        lblHighscore = Design.text("Highscore: 0", Design.UEBERSCHRIFT, Design.ROT);

        JLabel lblLevel = Design.text("Level:", Design.KNOPF, Design.TEXT);
        cbSchwierigkeit = new JComboBox<>(Schwierigkeit.values());
        cbSchwierigkeit.setFont(Design.KNOPF);
        cbSchwierigkeit.setPreferredSize(new Dimension(150, 40));

        JPanel levelZeile = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        levelZeile.setOpaque(false);
        levelZeile.add(lblLevel);
        levelZeile.add(cbSchwierigkeit);

        btnSpielen = Design.knopf("Spielen", Design.GRUEN);
        btnSpielen.setFont(Design.UEBERSCHRIFT);
        btnSpielen.setAlignmentX(0.5f);
        btnSpielen.addActionListener(e -> spielenGeklickt());

        btnRegeln = Design.knopf("Regeln", Design.DUNKELGRAU);
        btnRegeln.addActionListener(e -> regelnGeklickt());

        btnBestenliste = Design.knopf("Bestenliste", Design.DUNKELGRAU);
        btnBestenliste.addActionListener(e -> haupt.zeigeBestenliste());

        btnZurueck = Design.knopf("Zurück zu darkIT", Design.ROT);
        btnZurueck.addActionListener(e -> haupt.beenden());

        JPanel knoepfe = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        knoepfe.setOpaque(false);
        knoepfe.add(btnRegeln);
        knoepfe.add(btnBestenliste);
        knoepfe.add(btnZurueck);

        JPanel inhalt = new JPanel();
        inhalt.setLayout(new BoxLayout(inhalt, BoxLayout.Y_AXIS));
        inhalt.setOpaque(false);
        inhalt.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        inhalt.add(logo);
        inhalt.add(titel);
        inhalt.add(Box.createVerticalStrut(5));
        inhalt.add(untertitel);
        inhalt.add(Box.createVerticalStrut(25));
        inhalt.add(lblHighscore);
        inhalt.add(Box.createVerticalStrut(25));
        inhalt.add(levelZeile);
        inhalt.add(Box.createVerticalStrut(20));
        inhalt.add(btnSpielen);
        inhalt.add(Box.createVerticalStrut(30));
        inhalt.add(knoepfe);
        add(inhalt);
    }

    public void setHighscore(int punkte) {
        lblHighscore.setText("Highscore: " + punkte);
    }

    private void spielenGeklickt() {
        haupt.zeigeSpiel((Schwierigkeit) cbSchwierigkeit.getSelectedItem());
    }

    private void regelnGeklickt() {
        new RegelnDialog(SwingUtilities.getWindowAncestor(this)).setVisible(true);
    }
}
