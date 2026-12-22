# darkIT

Spielesammlung von Team 2 (Programmierprojekt 3. Semester BIN, WS 2026/27).
Im Hauptmenü wählt man ein Spiel aus. Mit dem Beenden-Knopf des Spiels kommt man wieder zurück ins Menü.

## Ordner

```
src/main/java/darkit   Hauptmenü der Sammlung (DarkIT, Spielesammlung, Hauptmenue)
spiele/                ein Ordner pro Spiel, so wie im Repo des Spiels
dokumente/             alle Dokumente für die Abgabe (Gruppe und pro Spiel)
Bauen.java             baut alle Spiele zusammen in darkIT.jar
build.sh / build.bat   startet Bauen.java
spiel.sh / spiel.bat   startet darkIT.jar
```

## Bauen und Starten

Java 21 (JDK) wird benötigt.

```
./build.sh      (Windows: build.bat)
./spiel.sh      (Windows: spiel.bat)
```

`Bauen.java` sucht in jedem Ordner unter `spiele/` den Code (`src/main/java` oder `src`)
und die Ressourcen (`src/main/resources` oder `resources`). Alles kommt in eine JAR.
Die Tests der einzelnen Spiele laufen weiter in den Repos der Spiele.

## Ein Spiel einbauen

Am Code des Spiels muss nichts geändert werden, wenn es eine von diesen zwei Sachen anbietet:

1. ein `JPanel` mit Konstruktor `(Runnable zurueck)`, zum Beispiel `CatchTheBugPanel` oder `GatekeeperPanel`
2. ein eigenes `JFrame` mit Konstruktor `(Runnable zurueck)`, zum Beispiel `GameWindow` von Passwort Catcher

Das `Runnable` ruft das Spiel auf, wenn man im Spiel auf Beenden klickt.

Schritte:

1. Den Stand des Spiels nach `spiele/<Name>/` kopieren (ohne `.git`, `out`, `target`).
2. In `Spielesammlung.java` eine Zeile `menue.spielHinzufuegen(...)` ergänzen:

```java
menue.spielHinzufuegen("Name", "Kurze Beschreibung für Kinder",
        () -> zeigeSpiel("Name", new MeinPanel(this::zeigeMenue)));

menue.spielHinzufuegen("Name", "Kurze Beschreibung für Kinder",
        () -> zeigeFenster(new MeinFenster(this::zurueckAusFenster)));
```

3. Die Dokumente des Spiels nach `dokumente/<Name>/` legen.
4. `build.sh` ausführen und das Spiel mehrmals starten und beenden.

## Regeln, damit alles zusammenpasst

- Jedes Spiel hat ein eigenes Paket (z. B. `catchthebug`, `de.gatekeeper`, `catcher`).
- Bilder und Sounds dürfen nicht den gleichen Pfad haben wie bei einem anderen Spiel.
  Am besten liegen sie in einem Ordner mit dem Namen des Spiels.
  `Bauen.java` bricht ab und zeigt die Datei an, wenn zwei Spiele den gleichen Pfad benutzen.
- Kein `System.exit` beim Beenden des Spiels, sondern das `Runnable` aufrufen.
- Keine externen Bibliotheken, nur Java 21.

## Spiele

| Spiel | Von | Art |
|---|---|---|
| Catch the Bug | Paul Schaper | JPanel |
| Gatekeeper | Calvin Teuber | JPanel |
| Passwort Catcher | Valeria Virzi | eigenes Fenster |
