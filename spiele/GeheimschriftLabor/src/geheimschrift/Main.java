package geheimschrift;

import geheimschrift.gui.Design;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Startet mein Spiel ohne die echte Spielesammlung.
 * Es startet das Spiel, wird solange versteckt und erscheint danach wieder.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::showTestCollection);
    }

    private static void showTestCollection() {
        JFrame frame = new JFrame("darkIT - Spielesammlung (Testfenster)");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(520, 240);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Design.LIGHT_GREY);
        panel.setBorder(Design.padding(20));
        JLabel title = Design.createTitle("darkIT");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(title, BorderLayout.NORTH);
        // Mit HTML bricht der Text um, falls das Fenster doch zu schmal ist.
        JLabel text = Design.createText("<html><div style='text-align:center'>"
                + GeheimschriftLabor.BESCHREIBUNG + "</div></html>");
        text.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(text, BorderLayout.CENTER);

        JButton start = Design.createButton(GeheimschriftLabor.NAME + " starten", true);
        start.addActionListener(e -> {
            // Die Sammlung verschwindet, solange das Spiel läuft, und kommt danach zurück.
            frame.setVisible(false);
            GeheimschriftLabor.starten(() -> {
                // Die Sammlung soll wirklich vorne erscheinen und nicht hinter anderen Fenstern.
                frame.setVisible(true);
                frame.setState(JFrame.NORMAL);
                frame.toFront();
                frame.requestFocus();
            });
        });
        JPanel bottom = new JPanel(new FlowLayout());
        bottom.setOpaque(false);
        bottom.add(start);
        panel.add(bottom, BorderLayout.SOUTH);

        frame.setContentPane(panel);
        frame.setVisible(true);
    }
}
