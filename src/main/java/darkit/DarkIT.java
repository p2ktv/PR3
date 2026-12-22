package darkit;

import javax.swing.SwingUtilities;

public class DarkIT {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Spielesammlung().setVisible(true));
    }
}
