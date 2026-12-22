package catchthebug.gui;

import catchthebug.logik.CatchTheBugSpiel;
import catchthebug.logik.CrashEvent;
import catchthebug.logik.NuetzlichesProgramm;
import catchthebug.logik.Schwierigkeit;
import catchthebug.logik.SpielElement;
import catchthebug.logik.SpielListener;
import catchthebug.logik.SpielZustand;
import catchthebug.logik.Spielfeld;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class SpielPanel extends JPanel implements SpielListener {
    private static final int TAKT = 50;
    private static final int TREFFER_ANZEIGE = 300;

    private final CatchTheBugPanel haupt;
    private final SoundPlayer sound;
    private final CatchTheBugSpiel spiel = new CatchTheBugSpiel();
    private final Timer timer;

    private final JButton[] slotButtons = new JButton[Spielfeld.ANZAHL_SLOTS];
    private final int[] trefferZeit = new int[Spielfeld.ANZAHL_SLOTS];
    private final JLabel lblPunkte;
    private final JLabel lblLeben;
    private final JLabel lblZeit;
    private final JLabel lblLevel;
    private final JButton btnPause;
    private final JButton btnTon;
    private final JButton btnBeenden;

    private final CardLayout mitte = new CardLayout();
    private final JPanel mittelteil = new JPanel(mitte);
    private final JLabel lblPausiert;
    private final CrashOverlay overlay;
    private CrashEvent crash;
    private int angezeigteLeben = -1;

    public SpielPanel(CatchTheBugPanel haupt, SoundPlayer sound) {
        this.haupt = haupt;
        this.sound = sound;
        spiel.setListener(this);
        timer = new Timer(TAKT, e -> taktAusfuehren());

        setLayout(new BorderLayout());
        setBackground(Design.DUNKELGRAU);

        lblPunkte = Design.text("Punkte: 0", Design.STATUS, Color.WHITE);
        lblZeit = Design.text("Zeit: 60", Design.STATUS, Color.WHITE);
        lblLeben = Design.text("", Design.STATUS, Color.WHITE);
        lblLevel = Design.text("", Design.KNOPF, Design.BEIGE);

        btnPause = Design.knopf("Pause", Design.DUNKELGRAU);
        btnPause.addActionListener(e -> pauseGeklickt());
        btnTon = Design.knopf("Ton: an", Design.DUNKELGRAU);
        btnTon.addActionListener(e -> tonGeklickt());
        btnBeenden = Design.knopf("Beenden", Design.ROT);
        btnBeenden.addActionListener(e -> beendenGeklickt());

        JPanel anzeigen = new JPanel(new FlowLayout(FlowLayout.LEFT, 25, 0));
        anzeigen.setOpaque(false);
        anzeigen.add(lblPunkte);
        anzeigen.add(lblLeben);
        anzeigen.add(lblZeit);

        JPanel knoepfe = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        knoepfe.setOpaque(false);
        knoepfe.add(btnPause);
        knoepfe.add(btnTon);
        knoepfe.add(btnBeenden);

        JPanel statusleiste = new JPanel(new BorderLayout(15, 0));
        statusleiste.setBackground(Design.STATUSLEISTE);
        statusleiste.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
        statusleiste.add(lblLevel, BorderLayout.WEST);
        JPanel anzeigenMittig = new JPanel(new GridBagLayout());
        anzeigenMittig.setOpaque(false);
        anzeigenMittig.add(anzeigen);
        statusleiste.add(anzeigenMittig, BorderLayout.CENTER);
        statusleiste.add(knoepfe, BorderLayout.EAST);
        add(statusleiste, BorderLayout.NORTH);

        JPanel raster = new JPanel(new GridLayout(3, 3, 15, 15));
        raster.setOpaque(false);
        for (int i = 0; i < slotButtons.length; i++) {
            int index = i;
            JButton slot = new JButton(Design.bild("loch.png"));
            slot.setPreferredSize(new Dimension(130, 130));
            slot.setContentAreaFilled(false);
            slot.setBorderPainted(false);
            slot.setFocusPainted(false);
            slot.setRolloverEnabled(false);
            slot.addActionListener(e -> slotGeklickt(index));
            slotButtons[i] = slot;
            raster.add(slot);
        }

        JPanel feld = new JPanel(new GridBagLayout());
        feld.setBackground(Design.DUNKELGRAU);
        feld.setCursor(Design.hammer());
        feld.add(raster);

        lblPausiert = Design.text("Pause", Design.TITEL, Color.WHITE);
        JPanel pause = new JPanel(new GridBagLayout());
        pause.setBackground(Design.DUNKELGRAU);
        pause.add(lblPausiert);

        overlay = new CrashOverlay(spiel, sound);

        mittelteil.add(feld, "feld");
        mittelteil.add(pause, "pause");
        mittelteil.add(overlay, "crash");
        add(mittelteil, BorderLayout.CENTER);
    }

    public void starte(Schwierigkeit s) {
        timer.stop();
        crash = null;
        overlay.verstecke();
        mitte.show(mittelteil, "feld");
        btnPause.setText("Pause");
        lblLevel.setText(s.toString());
        for (int i = 0; i < trefferZeit.length; i++) {
            trefferZeit[i] = 0;
        }
        spiel.starteSpiel(s);
        timer.start();
    }

    public void stoppe() {
        timer.stop();
    }

    private void taktAusfuehren() {
        for (int i = 0; i < trefferZeit.length; i++) {
            if (trefferZeit[i] > 0) {
                trefferZeit[i] -= TAKT;
            }
        }
        spiel.tick(TAKT);
    }

    private void slotGeklickt(int index) {
        spiel.klickeSlot(index);
    }

    private void pauseGeklickt() {
        if (spiel.getZustand() == SpielZustand.LAEUFT) {
            spiel.pausieren();
            btnPause.setText("Weiter");
            mitte.show(mittelteil, "pause");
        } else if (spiel.getZustand() == SpielZustand.PAUSIERT) {
            spiel.fortsetzen();
            btnPause.setText("Pause");
            mitte.show(mittelteil, "feld");
        }
    }

    private void tonGeklickt() {
        sound.setTonAn(!sound.istTonAn());
        btnTon.setText(sound.istTonAn() ? "Ton: an" : "Ton: aus");
    }

    private void beendenGeklickt() {
        stoppe();
        haupt.zeigeHauptmenue();
    }

    private void aktualisiereAnzeige() {
        lblPunkte.setText("Punkte: " + spiel.getPunkte());
        lblZeit.setText("Zeit: " + (spiel.getRestzeit() + 999) / 1000);
        lblZeit.setForeground(spiel.getRestzeit() <= 10000 ? new Color(255, 120, 120) : Color.WHITE);

        if (spiel.getLeben() != angezeigteLeben) {
            angezeigteLeben = spiel.getLeben();
            lblLeben.setIcon(new HerzIcon(angezeigteLeben, CatchTheBugSpiel.START_LEBEN));
        }

        Spielfeld feld = spiel.getSpielfeld();
        for (int i = 0; i < slotButtons.length; i++) {
            SpielElement element = feld.getElement(i);
            if (element != null) {
                slotButtons[i].setIcon(Design.bild(element.getBild()));
            } else if (trefferZeit[i] > 0) {
                slotButtons[i].setIcon(Design.bild("treffer.png"));
            } else {
                slotButtons[i].setIcon(Design.bild("loch.png"));
            }
        }

        if (crash != null) {
            overlay.aktualisiere(crash);
        }
    }

    @Override
    public void spielstandGeaendert() {
        aktualisiereAnzeige();
    }

    @Override
    public void virusGetroffen(int slot) {
        trefferZeit[slot] = TREFFER_ANZEIGE;
        sound.spielen("treffer.wav");
    }

    @Override
    public void fehlklick(NuetzlichesProgramm p) {
        sound.spielen("fehler.wav");
        SwingUtilities.invokeLater(() -> {
            aktualisiereAnzeige();
            new LernFeedbackDialog(SwingUtilities.getWindowAncestor(this), p).anzeigen();
            spiel.bestaetigeFeedback();
        });
    }

    @Override
    public void crashGestartet(CrashEvent c) {
        crash = c;
        overlay.zeige(c);
        mitte.show(mittelteil, "crash");
        sound.spielen("crash.wav");
    }

    @Override
    public void crashBeendet(boolean behoben) {
        crash = null;
        overlay.verstecke();
        mitte.show(mittelteil, "feld");
        sound.spielen(behoben ? "ende.wav" : "fehler.wav");
    }

    @Override
    public void spielBeendet(int punkte, int bugs, int daten) {
        stoppe();
        sound.spielen("ende.wav");
        haupt.zeigeGameOver(punkte, bugs, daten);
    }
}
