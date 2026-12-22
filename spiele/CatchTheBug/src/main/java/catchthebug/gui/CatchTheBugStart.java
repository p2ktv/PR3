package catchthebug.gui;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

public class CatchTheBugStart {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame fenster = new JFrame("darkIT - Catch the Bug");
            fenster.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            CatchTheBugPanel panel = new CatchTheBugPanel(fenster::dispose);
            fenster.setContentPane(panel);
            fenster.pack();
            fenster.setLocationRelativeTo(null);
            fenster.setVisible(true);
        });
    }
}
