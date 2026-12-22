# Catch the Bug

Lernspiel für die Spielesammlung darkIT (Programmierprojekt 3. Semester BIN, WS 2026/27).
Viren, Trojaner und Phishing-Links wegklicken, Firewall, Virenscanner und eigene Dateien in Ruhe lassen.

## Aufbau

```
src/main/java/catchthebug/logik   Spiellogik (ohne Swing)
src/main/java/catchthebug/gui     Oberfläche
src/main/resources/catchthebug    Bilder und Sounds
src/test/java/catchthebug/logik   JUnit-Tests
doku/                             Projektdokumentation (LaTeX und PDF)
```

## Bauen und Starten

Java 21 wird benötigt.

```
./build.sh
java -jar out/CatchTheBug.jar
```

## Einbau in darkIT

```java
CatchTheBugPanel panel = new CatchTheBugPanel(() -> zurueckZurSammlung());
```

Das `Runnable` wird aufgerufen, wenn man im Menü auf „Zurück zu darkIT“ klickt.
