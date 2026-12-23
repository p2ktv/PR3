# Testprotokoll – Geheimschrift-Labor

Grundlage sind die Testfälle T1 bis T16 aus meiner Projektplanung und die
Akzeptanzkriterien A-01 bis A-18 aus der Use-Case-Doku.

**Stand:** 21.12.2026 · Java 21 (Microsoft OpenJDK 21.0.12) · Windows 11 · JUnit 5.11.4

## Automatische Tests (JUnit 5)

`build.bat` führt 55 Tests in 5 Testklassen aus. Ergebnis am 21.12.2026: **55 von 55 bestanden**.

## Testfälle aus der Planung

| ID | Funktion | Erwartetes Ergebnis                                              | Geprüft mit | Ergebnis |
|---|---|------------------------------------------------------------------|---|---|
| T1 | Erster Start | Fenster öffnet sich, alle Level 0 Sterne, Level 2/3 (A-01)       | JUnit | bestanden |
| T2 | Kaputte Datei | Kein Absturz, Standardwerte (A-03)                               | JUnit | bestanden |
| T3 | Gesperrtes Level | Hinweis, Level startet nicht (A-05)                              | JUnit | bestanden |
| T4 | Level 1 richtig | 10 Punkte, auch bei Kleinschreibung (A-08)                       | JUnit | bestanden |
| T5 | Alphabetende | NDWCH richtig, NDWCZ falsch mit Lösung (A-10)                    | JUnit | bestanden |
| T6 | Ungültige Eingabe | Hinweis, kein Leben weg, max. 12 Zeichen (A-09, A-11)            | JUnit | bestanden |
| T7 | Scheibe drehen | Vorschau ändert sich, bei 5 steht HAUS (A-12)                    | JUnit | bestanden |
| T8 | Leben verlieren | 3× falsch → „Leider verloren“, 0 Sterne (A-13)                   | JUnit | bestanden |
| T9 | Sterne berechnen | 5/4/3/2 → 3/2/1/0, Level 3 nach Leben (A-14)                     | JUnit | bestanden |
| T10 | Fortschritt speichern | Sterne nach Neustart noch da (A-18)                              | JUnit | bestanden |
| T11 | Geheimtür | Tür nur bei 3×3 Sternen, IYHCV → BRAVO (A-15, A-16)              | JUnit | bestanden |
| T12 | Ton | Töne bei richtig/falsch, Ton aus bleibt nach Neustart aus (A-06) | JUnit + von Hand | bestanden |
| T13 | Zurück zur Sammlung | Gespeichert, Sammlung sichtbar (A-17)                            | von Hand + Testprogramm | bestanden |
| T14 | Mehrfacher Start | Jede Runde frischer Zustand                                      | JUnit + von Hand | bestanden |
| T15 | Mehrfachklicks | Antwort zählt nur einmal                                         | JUnit | bestanden |
| T16 | JAR-Größe | < 100 MB und startet                                             | Build + Start | bestanden (JAR 53 KB, startet ohne Fehler) |
