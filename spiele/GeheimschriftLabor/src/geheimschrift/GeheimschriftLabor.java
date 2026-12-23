package geheimschrift;

import geheimschrift.gui.GameWindow;
import javax.swing.SwingUtilities;

/**
 * Einstiegspunkt für die darkIT-Spielesammlung.
 * Die Sammlung muss nur diese eine Methode aufrufen, um mein Spiel zu starten:
 *
 * <pre>
 *     GeheimschriftLabor.starten(() -&gt; sammlungsFenster.setVisible(true));
 * </pre>
 *
 * Jeder Aufruf erzeugt ein neues Fenster mit frischem Spielzustand.
 * Gespeicherte Sterne werden dabei aus der Datei geladen.
 */
public final class GeheimschriftLabor {

    public static final String NAME = "Geheimschrift-Labor";
    public static final String BESCHREIBUNG = "Lerne mit der Caesar-Scheibe, wie Geheimschrift funktioniert.";

    private GeheimschriftLabor() {
    }

    /**
     * Öffnet das Spiel in einem eigenen Fenster.
     *
     * @param beimBeenden wird ausgeführt, wenn das Kind zur Sammlung zurückkehrt
     */
    public static void starten(Runnable beimBeenden) {
        // Swing-Fenster müssen im Event-Dispatch-Thread erstellt werden.
        SwingUtilities.invokeLater(() -> {
            try {
                GameWindow window = new GameWindow(beimBeenden);
                window.setVisible(true);
            } catch (RuntimeException e) {
                // Falls doch etwas schiefgeht, soll wenigstens die Sammlung weiterlaufen.
                System.err.println("Geheimschrift-Labor konnte nicht gestartet werden: " + e);
                if (beimBeenden != null) {
                    beimBeenden.run();
                }
            }
        });
    }
}
