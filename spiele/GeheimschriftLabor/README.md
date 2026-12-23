# Geheimschrift-Labor

Mein Einzelspiel für die darkIT-Spielesammlung (Programmierprojekt WS 2026/27, Gruppe 2).
Kinder von 6 bis 14 Jahren helfen Professor Eule, geheime Nachrichten mit der
Caesar-Scheibe zu lesen, zu schreiben und zu knacken. Dabei lernen sie, warum eine
einfache Geheimschrift nicht sicher ist.

## Starten

- **Windows:** `spiel.bat` doppelklicken
- **Direkt:** `java -jar GeheimschriftLabor.jar`

Benötigt wird Java 21 oder neuer. Beim Start erscheint ein kleines Testfenster, das die
Spielesammlung ersetzt. Über den Button startet das Spiel. Nach „Zurück zur Sammlung“
erscheint das Testfenster wieder, so kann man das Spiel beliebig oft neu starten.

## Spielanleitung

1. **Levelauswahl:** Links steht Professor Eule, rechts die drei Level mit ihren Sternen.
   Level 2 und 3 werden frei, sobald das Level davor mindestens einen Stern hat.
   Mit „Wie geht die Scheibe?“ kommt die Erklärung, mit „Ton“ schaltet man den Ton an oder aus.
2. **Level 1 – Entschlüsseln:** Das geheime Wort und der Schlüssel (1 bis 3) werden angezeigt.
   Innen auf der Scheibe steht die Geheimschrift, außen das normale Alphabet.
   Suche jeden roten Buchstaben innen und lies außen ab. Beispiel: JCNNQ mit Schlüssel 2 = HALLO.
3. **Level 2 – Verschlüsseln:** Jetzt umgekehrt. Suche jeden Buchstaben außen und lies innen ab.
   Achtung: Nach Z kommt wieder A. Beispiel: KATZE mit Schlüssel 3 = NDWCH.
4. **Level 3 – Code knacken:** Der Schlüssel ist geheim. Mit den Pfeilen dreht man die Scheibe,
   die graue Vorschau zeigt sofort das Ergebnis. Steht dort ein echtes Wort, tippt man es ein.
   Man hat 3 Leben. Der Tipp-Button verrät einmal pro Aufgabe den ersten Buchstaben.
5. **Punkte und Sterne:** Jede richtige Antwort gibt 10 Punkte. In Level 1 und 2 gibt es für
   5/4/3 richtige Antworten 3/2/1 Sterne. In Level 3 entsprechen die Sterne den übrigen Leben.
   Gespeichert wird immer das beste Ergebnis.
6. **Überraschung:** Wer in allen drei Leveln 3 Sterne hat, öffnet die Geheimtür.
   Dahinter liegt ein Agentenausweis mit einer Geheimbotschaft, die man mit der Scheibe
   oder per „Lösen“ entschlüsseln kann.

Ungültige Eingaben (leer, Zahlen, Umlaute, Leerzeichen) führen nur zu einem Hinweis und
kosten weder Punkte noch Leben. Groß- und Kleinschreibung ist egal.

## Einbindung in die Spielesammlung

Die Sammlung muss nur eine Methode aufrufen:

```java
GeheimschriftLabor.starten(() -> sammlungsFenster.setVisible(true));
```

Das Spiel öffnet ein eigenes Fenster (800 × 600, JFrame). Beim Klick auf
„Zurück zur Sammlung“ oder auf das X wird der Fortschritt gespeichert, das Fenster
geschlossen und das übergebene `Runnable` ausgeführt. Jeder Aufruf beginnt mit
frischem Spielzustand. Farben und Schriften stehen zentral in `gui/Design.java`
und können an das Look-and-Feel der Gruppe angepasst werden.

Der Fortschritt liegt in `~/.darkit/geheimschrift-labor.properties`.
Gespeichert werden nur die Sterne pro Level und ob der Ton an ist.

## Aufbau

| Ordner / Datei | Inhalt |
|---|---|
| `src/geheimschrift/logic` | Logikschicht: CaesarCipher, InputValidator, Level (+3 Unterklassen), GameEngine, Progress, ProgressStorage, WordList |
| `src/geheimschrift/gui` | Präsentationsschicht: GameWindow, LevelSelectionPanel, LevelPanel, CaesarWheel, SecretDoorPanel, SoundPlayer |
| `src/geheimschrift` | `GeheimschriftLabor` (Schnittstelle zur Sammlung) und `Main` (Testfenster) |
| `test/geheimschrift/logic` | 55 JUnit-5-Tests für die Logik |
| `doku/` | Klassendiagramm, Testprotokoll, KI-Nutzungsprotokoll |
| `lib/` | JUnit 5 (nur für die Tests, nicht im JAR) |

Die Logik kennt keine Swing-Klassen. Sie meldet Änderungen über das Interface
`GameListener`, das `GameWindow` implementiert.

## Bauen und Testen

- **Windows:** `build.bat` (kompiliert, führt alle Tests aus und baut das JAR)

Wenn `JAVA_HOME` nicht gesetzt ist, nimmt `build.bat` das JDK unter
`%USERPROFILE%\.jdks\ms-21.0.12`. In IntelliJ kann man `src` als Quellordner,
`test` als Testordner und `lib/junit-platform-console-standalone-1.11.4.jar` als Bibliothek eintragen.

## Medien

Alle Grafiken (Eule, Scheibe, Tür, Konfetti) habe ich selbst mit Java2D gezeichnet.
Alle Töne wurden selbst als Sinus-Töne in `SoundPlayer` erzeugt. Es werden keine fremden
Bild- oder Tondateien verwendet, deshalb gibt es auch keine Lizenzfragen.
