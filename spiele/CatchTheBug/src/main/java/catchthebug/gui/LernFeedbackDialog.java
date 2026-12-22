package catchthebug.gui;

import catchthebug.logik.NuetzlichesProgramm;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

public class LernFeedbackDialog extends JDialog {
    private final JLabel lblTitel;
    private final JLabel lblErklaerung;
    private final JButton btnWeiter;

    public LernFeedbackDialog(Window besitzer, NuetzlichesProgramm p) {
        super(besitzer, "Hoppla!", Dialog.ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        lblTitel = Design.text("Oh nein, das war " + artikel(p) + "!", Design.UEBERSCHRIFT, Design.ROT);
        lblTitel.setIcon(Design.bild(p.getBild()));
        lblTitel.setHorizontalTextPosition(SwingConstants.CENTER);
        lblTitel.setVerticalTextPosition(SwingConstants.BOTTOM);

        lblErklaerung = new JLabel("<html><body style='width:340px; text-align:center'>"
                + p.getErklaerung() + "<br><br><b>Du verlierst ein Leben.</b></body></html>",
                SwingConstants.CENTER);
        lblErklaerung.setFont(Design.NORMAL);
        lblErklaerung.setForeground(Design.TEXT);
        lblErklaerung.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        btnWeiter = Design.knopf("Weiter", Design.GRUEN);
        btnWeiter.addActionListener(e -> dispose());

        JPanel unten = new JPanel(new FlowLayout());
        unten.setBackground(Design.BEIGE);
        unten.add(btnWeiter);

        JPanel inhalt = new JPanel(new BorderLayout());
        inhalt.setBackground(Design.BEIGE);
        inhalt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Design.GRUEN, 4),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)));
        inhalt.add(lblTitel, BorderLayout.NORTH);
        inhalt.add(lblErklaerung, BorderLayout.CENTER);
        inhalt.add(unten, BorderLayout.SOUTH);

        setContentPane(inhalt);
        getRootPane().setDefaultButton(btnWeiter);
        pack();
        setResizable(false);
        setLocationRelativeTo(besitzer);
    }

    public void anzeigen() {
        setVisible(true);
    }

    private String artikel(NuetzlichesProgramm p) {
        switch (p.getName()) {
            case "Firewall":
                return "die Firewall";
            case "Virenscanner":
                return "der Virenscanner";
            default:
                return "deine Datei";
        }
    }
}
