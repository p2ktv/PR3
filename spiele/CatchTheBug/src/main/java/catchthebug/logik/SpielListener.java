package catchthebug.logik;

public interface SpielListener {
    void spielstandGeaendert();

    void virusGetroffen(int slot);

    void fehlklick(NuetzlichesProgramm p);

    void crashGestartet(CrashEvent c);

    void crashBeendet(boolean behoben);

    void spielBeendet(int punkte, int bugs, int daten);
}
