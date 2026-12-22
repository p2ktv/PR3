package catchthebug.gui;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class RegelnDialog extends JDialog {
    private final JLabel lblRegeln;
    private final JButton btnSchliessen;

    public RegelnDialog(Window besitzer) {
        super(besitzer, "Spielregeln", Dialog.ModalityType.APPLICATION_MODAL);

        lblRegeln = new JLabel("<html><body style='width:380px'>"
                + "<h2>So wird gespielt</h2>"
                + "<p>Aus den neun Löchern tauchen Viren, Trojaner und Phishing-Links auf. "
                + "Klick sie schnell weg, bevor sie wieder verschwinden!</p><br>"
                + "<p><b style='color:#C83232'>Schädlinge</b> = Punkte<br>"
                + "Virus 10, Trojaner 15, Phishing-Link 20</p><br>"
                + "<p><b style='color:#28AA46'>Aber Achtung:</b> Firewall, Virenscanner und deine eigenen Dateien "
                + "sind die Guten. Wenn du sie triffst, verlierst du ein Leben.</p><br>"
                + "<p>Du hast <b>3 Leben</b> und <b>60 Sekunden</b>.</p><br>"
                + "<p>Im Level <b>Schwer</b> kann der Computer abstürzen. "
                + "Klick dann ganz schnell 5-mal auf <b>Reboot</b>, um 50 Bonuspunkte zu bekommen!</p>"
                + "</body></html>");
        lblRegeln.setFont(Design.NORMAL);
        lblRegeln.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        btnSchliessen = Design.knopf("Alles klar!", Design.GRUEN);
        btnSchliessen.addActionListener(e -> dispose());

        JPanel unten = new JPanel(new FlowLayout());
        unten.setBackground(Design.HELLGRAU);
        unten.add(btnSchliessen);

        JPanel inhalt = new JPanel(new BorderLayout());
        inhalt.setBackground(Design.HELLGRAU);
        inhalt.setBorder(BorderFactory.createEmptyBorder(10, 10, 15, 10));
        inhalt.add(lblRegeln, BorderLayout.CENTER);
        inhalt.add(unten, BorderLayout.SOUTH);

        setContentPane(inhalt);
        pack();
        setResizable(false);
        setLocationRelativeTo(besitzer);
    }
}
