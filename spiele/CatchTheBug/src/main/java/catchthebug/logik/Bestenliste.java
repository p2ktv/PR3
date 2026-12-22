package catchthebug.logik;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Bestenliste {
    public static final int MAX_EINTRAEGE = 10;
    public static final int MAX_NAMENSLAENGE = 15;

    private final Path datei;
    private final List<BestenlistenEintrag> eintraege = new ArrayList<>();

    public Bestenliste() {
        this(Paths.get(System.getProperty("user.home"), ".darkit", "catchthebug_bestenliste.txt"));
    }

    public Bestenliste(Path datei) {
        this.datei = datei;
    }

    public void laden() {
        eintraege.clear();
        if (!Files.exists(datei)) {
            return;
        }
        try {
            for (String zeile : Files.readAllLines(datei, StandardCharsets.UTF_8)) {
                try {
                    eintraege.add(BestenlistenEintrag.ausZeile(zeile));
                } catch (RuntimeException e) {
                    System.err.println("Zeile in der Bestenliste übersprungen: " + zeile);
                }
            }
        } catch (IOException e) {
            System.err.println("Bestenliste konnte nicht geladen werden: " + e.getMessage());
        }
        sortieren();
    }

    public boolean istQualifiziert(int punkte) {
        if (punkte <= 0) {
            return false;
        }
        if (eintraege.size() < MAX_EINTRAEGE) {
            return true;
        }
        return punkte > eintraege.get(eintraege.size() - 1).getPunkte();
    }

    public boolean eintragen(String name, int punkte) {
        if (!istQualifiziert(punkte)) {
            return false;
        }
        eintraege.add(new BestenlistenEintrag(bereinigeName(name), punkte, LocalDate.now()));
        sortieren();
        return speichern();
    }

    public List<BestenlistenEintrag> getEintraege() {
        return Collections.unmodifiableList(eintraege);
    }

    public int getHighscore() {
        if (eintraege.isEmpty()) {
            return 0;
        }
        return eintraege.get(0).getPunkte();
    }

    private String bereinigeName(String name) {
        if (name == null || name.isBlank()) {
            return "Unbekannt";
        }
        String bereinigt = name.trim().replace(";", ",");
        if (bereinigt.length() > MAX_NAMENSLAENGE) {
            bereinigt = bereinigt.substring(0, MAX_NAMENSLAENGE);
        }
        return bereinigt;
    }

    private void sortieren() {
        eintraege.sort(Comparator.comparingInt(BestenlistenEintrag::getPunkte).reversed());
        while (eintraege.size() > MAX_EINTRAEGE) {
            eintraege.remove(eintraege.size() - 1);
        }
    }

    private boolean speichern() {
        List<String> zeilen = new ArrayList<>();
        for (BestenlistenEintrag eintrag : eintraege) {
            zeilen.add(eintrag.alsZeile());
        }
        try {
            if (datei.getParent() != null) {
                Files.createDirectories(datei.getParent());
            }
            Files.write(datei, zeilen, StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            System.err.println("Bestenliste konnte nicht gespeichert werden: " + e.getMessage());
            return false;
        }
    }
}
