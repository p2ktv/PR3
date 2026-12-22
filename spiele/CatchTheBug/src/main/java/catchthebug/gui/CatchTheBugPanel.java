package catchthebug.gui;

import catchthebug.logik.Bestenliste;
import catchthebug.logik.Schwierigkeit;
import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JPanel;

public class CatchTheBugPanel extends JPanel {
    private static final String MENUE = "menue";
    private static final String SPIEL = "spiel";
    private static final String GAME_OVER = "gameOver";
    private static final String LISTE = "liste";

    private final CardLayout karten = new CardLayout();
    private final Runnable zurueckZurSammlung;
    private final Bestenliste bestenliste = new Bestenliste();
    private final SoundPlayer sound = new SoundPlayer();
    private final HauptmenuePanel menue;
    private final SpielPanel spiel;
    private final GameOverPanel gameOver;
    private final BestenlistePanel liste;
    private Schwierigkeit letzteSchwierigkeit = Schwierigkeit.LEICHT;

    public CatchTheBugPanel(Runnable zurueck) {
        zurueckZurSammlung = zurueck;
        setLayout(karten);
        setPreferredSize(new Dimension(1000, 680));

        menue = new HauptmenuePanel(this);
        spiel = new SpielPanel(this, sound);
        gameOver = new GameOverPanel(this);
        liste = new BestenlistePanel(this);

        add(menue, MENUE);
        add(spiel, SPIEL);
        add(gameOver, GAME_OVER);
        add(liste, LISTE);

        bestenliste.laden();
        zeigeHauptmenue();
    }

    public void zeigeHauptmenue() {
        spiel.stoppe();
        menue.setHighscore(bestenliste.getHighscore());
        karten.show(this, MENUE);
    }

    public void zeigeSpiel(Schwierigkeit s) {
        letzteSchwierigkeit = s;
        karten.show(this, SPIEL);
        spiel.starte(s);
    }

    public void zeigeGameOver(int punkte, int bugs, int daten) {
        gameOver.zeige(punkte, bugs, daten, bestenliste.istQualifiziert(punkte));
        karten.show(this, GAME_OVER);
    }

    public void zeigeBestenliste() {
        liste.zeige(bestenliste.getEintraege());
        karten.show(this, LISTE);
    }

    public void ergebnisEintragen(String name, int punkte) {
        bestenliste.eintragen(name, punkte);
        zeigeBestenliste();
    }

    public void beenden() {
        spiel.stoppe();
        if (zurueckZurSammlung != null) {
            zurueckZurSammlung.run();
        }
    }

    public Schwierigkeit getLetzteSchwierigkeit() {
        return letzteSchwierigkeit;
    }
}
