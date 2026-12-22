package catchthebug.gui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class GameOverPanel extends JPanel {
    private final CatchTheBugPanel haupt;
    private final JLabel lblPunkte;
    private final JLabel lblBugs;
    private final JLabel lblDaten;
    private final JLabel lblHinweis;
    private final JTextField txtName;
    private final JButton btnEintragen;
    private final JButton btnNochmal;
    private final JButton btnMenue;
    private final JPanel eintragZeile;
    private int punkte;

    public GameOverPanel(CatchTheBugPanel haupt) {
        this.haupt = haupt;
        setLayout(new GridBagLayout());
        setBackground(Design.HELLGRAU);

        JLabel titel = Design.text("Spiel vorbei!", Design.TITEL, Design.TEXT);
        lblPunkte = Design.text("0 Punkte", Design.TITEL, Design.ROT);
        lblBugs = Design.text("", Design.NORMAL, Design.TEXT);
        lblDaten = Design.text("", Design.NORMAL, Design.TEXT);
        lblHinweis = Design.text("", Design.KNOPF, Design.TEXT);

        txtName = new JTextField(15);
        txtName.setFont(Design.NORMAL);
        txtName.setPreferredSize(new Dimension(220, 42));
        txtName.addActionListener(e -> eintragenGeklickt());

        btnEintragen = Design.knopf("Eintragen", Design.GRUEN);
        btnEintragen.addActionListener(e -> eintragenGeklickt());

        eintragZeile = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        eintragZeile.setOpaque(false);
        eintragZeile.add(Design.text("Dein Name:", Design.KNOPF, Design.TEXT));
        eintragZeile.add(txtName);
        eintragZeile.add(btnEintragen);

        btnNochmal = Design.knopf("Nochmal", Design.GRUEN);
        btnNochmal.addActionListener(e -> nochmalGeklickt());
        btnMenue = Design.knopf("Hauptmenü", Design.DUNKELGRAU);
        btnMenue.addActionListener(e -> menueGeklickt());

        JPanel knoepfe = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        knoepfe.setOpaque(false);
        knoepfe.add(btnNochmal);
        knoepfe.add(btnMenue);

        JPanel inhalt = new JPanel();
        inhalt.setLayout(new BoxLayout(inhalt, BoxLayout.Y_AXIS));
        inhalt.setOpaque(false);
        inhalt.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        inhalt.add(titel);
        inhalt.add(Box.createVerticalStrut(15));
        inhalt.add(lblPunkte);
        inhalt.add(Box.createVerticalStrut(15));
        inhalt.add(lblBugs);
        inhalt.add(lblDaten);
        inhalt.add(Box.createVerticalStrut(30));
        inhalt.add(lblHinweis);
        inhalt.add(Box.createVerticalStrut(10));
        inhalt.add(eintragZeile);
        inhalt.add(Box.createVerticalStrut(30));
        inhalt.add(knoepfe);
        add(inhalt);
    }

    public void zeige(int punkte, int bugs, int daten, boolean qualifiziert) {
        this.punkte = punkte;
        lblPunkte.setText(punkte + " Punkte");
        lblBugs.setText("Gefangene Bugs: " + bugs);
        lblDaten.setText("Verschonte gute Programme: " + daten);
        txtName.setText("");
        eintragZeile.setVisible(qualifiziert);
        if (qualifiziert) {
            lblHinweis.setText("Super! Du kommst in die Bestenliste!");
            lblHinweis.setForeground(Design.GRUEN);
            txtName.requestFocusInWindow();
        } else {
            lblHinweis.setText("Für die Bestenliste hat es diesmal nicht gereicht. Versuch es nochmal!");
            lblHinweis.setForeground(Design.TEXT);
        }
    }

    private void eintragenGeklickt() {
        haupt.ergebnisEintragen(txtName.getText(), punkte);
    }

    private void nochmalGeklickt() {
        haupt.zeigeSpiel(haupt.getLetzteSchwierigkeit());
    }

    private void menueGeklickt() {
        haupt.zeigeHauptmenue();
    }
}
