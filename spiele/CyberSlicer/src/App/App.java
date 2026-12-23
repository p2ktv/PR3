package App;

import Logic.GameLogic;
import UI.UI;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class App {
    public static void main (String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Cyber Slicer - darkIT");
            GameLogic logic = new GameLogic();

            UI gamePanel = new UI(logic, () -> {
                JOptionPane.showMessageDialog(
                    frame, 
                    "Rücksprung zur Spielesammlung", 
                    "Spielesammlung Schnitstelle", 
                    JOptionPane.INFORMATION_MESSAGE
                );
                frame.dispose();
            });
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e){
                    logic.stopGameLoop();
                    logic.getAudio().stopBackgroundMusic();
                }
            });
            frame.setContentPane(gamePanel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
    
}
