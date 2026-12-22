package catchthebug.logik;

import java.util.Random;

public class CatchTheBugSpiel {
    public static final int SPIELZEIT = 60000;
    public static final int START_LEBEN = 3;
    public static final int CRASH_BONUS = 50;

    private final Spielfeld spielfeld;
    private final Random zufall;
    private SpielListener listener;
    private CrashEvent crash;

    private SpielZustand zustand = SpielZustand.BEREIT;
    private Schwierigkeit schwierigkeit;
    private int punkte;
    private int leben;
    private int restzeit;
    private int zeitBisSpawn;
    private int crashZeitpunkt;
    private int gefangeneBugs;
    private int verschonteDaten;

    public CatchTheBugSpiel() {
        this(new Random());
    }

    public CatchTheBugSpiel(Random zufall) {
        this.zufall = zufall;
        this.spielfeld = new Spielfeld(zufall);
    }

    public void starteSpiel(Schwierigkeit s) {
        schwierigkeit = s;
        spielfeld.leeren();
        crash = null;
        punkte = 0;
        leben = START_LEBEN;
        restzeit = SPIELZEIT;
        zeitBisSpawn = 500;
        gefangeneBugs = 0;
        verschonteDaten = 0;
        if (s.istCrashMoeglich()) {
            crashZeitpunkt = 15000 + zufall.nextInt(30000);
        } else {
            crashZeitpunkt = -1;
        }
        zustand = SpielZustand.LAEUFT;
        meldeSpielstand();
    }

    public void tick(int ms) {
        if (zustand == SpielZustand.CRASH) {
            crash.altern(ms);
            if (crash.istAbgelaufen()) {
                beendeCrash(false);
            } else {
                meldeSpielstand();
            }
            return;
        }
        if (zustand != SpielZustand.LAEUFT) {
            return;
        }

        restzeit -= ms;
        if (restzeit <= 0) {
            restzeit = 0;
            beendeSpiel();
            return;
        }

        for (SpielElement element : spielfeld.altern(ms)) {
            if (!element.istSchaedlich()) {
                verschonteDaten++;
            }
        }

        zeitBisSpawn -= ms;
        if (zeitBisSpawn <= 0) {
            spielfeld.spawneElement(schwierigkeit);
            zeitBisSpawn = schwierigkeit.getSpawnIntervall();
        }

        if (crashZeitpunkt > 0 && restzeit <= crashZeitpunkt) {
            crashZeitpunkt = -1;
            starteCrash();
            return;
        }
        meldeSpielstand();
    }

    public void klickeSlot(int index) {
        if (zustand != SpielZustand.LAEUFT) {
            return;
        }
        SpielElement element = spielfeld.getElement(index);
        if (element == null) {
            return;
        }
        spielfeld.entferne(index);

        if (element.istSchaedlich()) {
            punkte += ((Schaedling) element).getPunkte();
            gefangeneBugs++;
            if (listener != null) {
                listener.virusGetroffen(index);
            }
        } else {
            leben--;
            zustand = SpielZustand.LERNFEEDBACK;
            if (listener != null) {
                listener.fehlklick((NuetzlichesProgramm) element);
            }
        }
        meldeSpielstand();
    }

    public void bestaetigeFeedback() {
        if (zustand != SpielZustand.LERNFEEDBACK) {
            return;
        }
        if (leben <= 0) {
            beendeSpiel();
        } else {
            zustand = SpielZustand.LAEUFT;
            meldeSpielstand();
        }
    }

    public void klickeReboot() {
        if (zustand != SpielZustand.CRASH) {
            return;
        }
        crash.registriereKlick();
        if (crash.istBehoben()) {
            beendeCrash(true);
        } else {
            meldeSpielstand();
        }
    }

    public void pausieren() {
        if (zustand == SpielZustand.LAEUFT) {
            zustand = SpielZustand.PAUSIERT;
            meldeSpielstand();
        }
    }

    public void fortsetzen() {
        if (zustand == SpielZustand.PAUSIERT) {
            zustand = SpielZustand.LAEUFT;
            meldeSpielstand();
        }
    }

    public void setListener(SpielListener l) {
        listener = l;
    }

    public int getPunkte() {
        return punkte;
    }

    public int getLeben() {
        return leben;
    }

    public int getRestzeit() {
        return restzeit;
    }

    public SpielZustand getZustand() {
        return zustand;
    }

    public Spielfeld getSpielfeld() {
        return spielfeld;
    }

    public CrashEvent getCrash() {
        return crash;
    }

    public int getGefangeneBugs() {
        return gefangeneBugs;
    }

    public int getVerschonteDaten() {
        return verschonteDaten;
    }

    void setCrashZeitpunkt(int crashZeitpunkt) {
        this.crashZeitpunkt = crashZeitpunkt;
    }

    private void starteCrash() {
        zustand = SpielZustand.CRASH;
        spielfeld.leeren();
        crash = new CrashEvent();
        if (listener != null) {
            listener.crashGestartet(crash);
        }
    }

    private void beendeCrash(boolean behoben) {
        if (behoben) {
            punkte += CRASH_BONUS;
        } else {
            leben--;
        }
        crash = null;
        if (listener != null) {
            listener.crashBeendet(behoben);
        }
        if (leben <= 0) {
            beendeSpiel();
        } else {
            zustand = SpielZustand.LAEUFT;
            meldeSpielstand();
        }
    }

    private void beendeSpiel() {
        zustand = SpielZustand.BEENDET;
        spielfeld.leeren();
        if (listener != null) {
            listener.spielBeendet(punkte, gefangeneBugs, verschonteDaten);
        }
    }

    private void meldeSpielstand() {
        if (listener != null) {
            listener.spielstandGeaendert();
        }
    }
}
