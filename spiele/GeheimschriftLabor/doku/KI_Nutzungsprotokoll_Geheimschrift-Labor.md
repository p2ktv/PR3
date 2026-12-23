# KI-Nutzungsprotokoll – Geheimschrift-Labor

## Überblick der Einsatzbereiche

| Einsatzbereich | Unterstützung durch KI |
|---|---|
| Projektplanung | Überblick über bisherige Abgaben und offene Aufgaben |
| Grafik und Ton | Entwürfe für Professor Eule und die Geheimschriftrolle sowie Soundeffekte |
| Unit-Tests | Testfälle zur Verschlüsselung und zu manipulierten Speicherdateien |
| Klassendiagramm | Beispiel für ein UML-Klassendiagramm auf Grundlage des fertigen Codes |
| Dokumentation | Entwürfe für die README und das KI-Nutzungsprotokoll |
| Projektprüfung | Abschließende Durchsicht des gesamten Projekts angefragt |

## Eintrag 1: Projektstand und Einstieg in die Umsetzung

| Angabe | Eintrag                                                                                                                                                                                                                                                                                                                                                             |
|---|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Datum | [16.12.2026]                                                                                                                                                                                                                                                                                                                                                        |
| Projektphase | Übergang von Phase 3 zu Phase 4                                                                                                                                                                                                                                                                                                                                     |
| Projektteil oder Datei | Projektordner und Abgaben der Phasen 1 bis 3                                                                                                                                                                                                                                                                                                                        |
| KI-Werkzeug und Modell | Claude Code (Anthropic), Claude Opus 5.5                                                                                                                                                                                                                                                                                                                            |
| Zweck der Nutzung | Die nächsten Schritte für die Umsetzung planen und geeignete Plugins auswählen.                                                                                                                                                                                                                                                                                     |
| Prompt oder Kurzfassung | Schau dir die Ordner der Phasen 1 bis 3 und meine bisherigen Abgaben an. Wie kann ich mit der Umsetzung beginnen? Welche Plugins wären dafür sinnvoll?                                                                                                                                                                                                              |
| Wesentliche KI-Ausgabe | Claude fasste die Aufgabenstellung, die Pflichtanforderungen und meine bisherigen Abgaben zusammen. Als offene Punkte nannte Claude die Implementierung, das Klassendiagramm, die Tests, das KI-Protokoll und die ausführbare JAR-Datei. Außerdem wies Claude darauf hin, dass das JDK 21 installiert war, sein Programmverzeichnis aber im Suchpfad `PATH` fehlte. |
| Übernommene Bestandteile | Die Ideen als Umsetzungsreihenfolge.                                                                                                                                                                                                                                                                                                                                |
| Eigene Änderungen | Nicht zu 100% den Plan gefolgt.                                                                                                                                                                                                                                                                                                                                     |
| Prüfungen und Tests | /                                                                                                                                                                                                                                                                                                                                                                   |

## Eintrag 2: Gestaltung der Spieloberfläche und Soundeffekte

| Angabe | Eintrag                                                                                                                                                                                                                                                           |
|---|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Datum | [19-20.12.2026]                                                                                                                                                                                                                                                   |
| Projektphase | Phase 4 – Implementierung                                                                                                                                                                                                                                         |
| Projektteil oder Datei | Spieloberfläche, `OwlPanel.java` und `SoundPlayer.java`                                                                                                                                                                                                           |
| KI-Werkzeug und Modell | Claude Code (Anthropic), Claude Opus 5.5                                                                                                                                                                                                                          |
| Zweck der Nutzung | Die Spieloberfläche gestalten und eigene Töne ohne externe Audiodateien erzeugen.                                                                                                                                                                                 |
| Prompt oder Kurzfassung | Hilf mir bei der Gestaltung der Spieloberfläche und der Erstellung der Soundeffekte. Ich habe bisher wenig Erfahrung mit Ton und visuellen Effekten. Die Töne sollen möglichst im Programm selbst entstehen, damit ich keine fremden Audiodateien einbinden muss. |
| Wesentliche KI-Ausgabe | Claude erstellte erste Entwürfe für Professor Eule und die Geheimschriftrolle und stellte sämtliche Soundeffekte für das Spiel bereit.                                                                                                                            |
| Umfang der KI-Unterstützung bei der Implementierung | Grundliegende Datein.                                                                                                                                                                                                                                             |
| Übernommene Bestandteile | Die Grundliegenden Datein und selbst minimale änderungen/versuche.                                                                                                                                                                                                |
| Eigene Änderungen | Überarbeitung und Kürzung einzelner Codekommentare. Kleinere Änderungsversuche an der Darstellung und den Soundeffekten, die nicht dauerhaft übernommen wurden.                                                                                                   |
| Prüfungen und Tests | Ingame die Sounds gestetet.                                                                                                                                                                                                                                       |

## Eintrag 3: Akzeptanzkriterien und Unit-Tests

| Angabe | Eintrag                                                                                                                              |
|---|--------------------------------------------------------------------------------------------------------------------------------------|
| Datum | [20-21-12-2026                                                                                                                       |
| Projektphase | Phase 4 – Tests                                                                                                                      |
| Projektteil oder Datei | `test/geheimschrift/logic/`                                                                                                          |
| KI-Werkzeug und Modell | Claude Code (Anthropic), Claude Opus 5.5                                                                                             |
| Zweck der Nutzung | Die Akzeptanzkriterien mit automatisierten Tests überprüfen.                                                                         |
| Prompt oder Kurzfassung | Teste die Akzeptanzkriterien mit Unit-Tests.                                                                                         |
| Wesentliche KI-Ausgabe | Claude erstellte unter anderem Tests für die Verschlüsselung und für das Verhalten des Spiels bei einer manipulierten Speicherdatei. |
| Übernommene Bestandteile | Die Ergebnisse der Teste für von der KI.                                                                                             |
| Eigene Änderungen | Überarbeitung einzelner Kommentare und Korrektur der Schreibweise von Umlauten innerhalb der Testklassen.                                                                                        |
| Prüfungen und Tests | Alle 55 Unit-Tests wurden erfolgreich ausgeführt. Bei der Eingabeprüfung wurde zuvor ein Fehler im Umgang mit dem Buchstaben „ß“ festgestellt und behoben.                                                                        |

## Eintrag 4: UML-Klassendiagramm

| Angabe | Eintrag                                                                                                                                                             |
|---|---------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Datum | [21.12.2026]                                                                                                                                                        |
| Projektphase | Phase 4 – Abgleich mit dem Entwurf aus Phase 2                                                                                                                      |
| Projektteil oder Datei | `doku/Klassendiagramm.png`                                                                                                                                          |
| KI-Werkzeug und Modell | Claude Code (Anthropic), Claude Opus 5.5                                                                                                                            |
| Zweck der Nutzung | Die Klassen und ihre Beziehungen anhand des fertigen Quellcodes darstellen.                                                                                         |
| Prompt oder Kurzfassung | Hilf mir, ein UML-Klassendiagramm zu erstellen, das zum fertigen Quellcode passt.                                                                                   |
| Wesentliche KI-Ausgabe | Claude schrieb ein kleines Java-Programm, das ein beispielhaftes UML-Klassendiagramm als Bild erzeugte. Das Zeichenprogramm selbst ist kein Bestandteil der Abgabe. |
| Übernommene Bestandteile | Teile der des Ki-ausgegebenen Diagramms mit den meinens eigenen ersetzt.                                                                                            |
| Eigene Änderungen | Keine nachträglichen Änderungen an der erzeugten Bilddatei.                                                                                                         |
| Prüfungen und Tests | Abgleich des Klassendiagramms mit dem vorhandenen Quellcode und dem Sequenzdiagramm aus Phase 2 hinsichtlich der Klassen, Methoden und Beziehungen.                 |

## Eintrag 5: README und KI-Nutzungsprotokoll

| Angabe | Eintrag                                                                                                              |
|---|----------------------------------------------------------------------------------------------------------------------|
| Datum | [23.12.2026]                                                                                                         |
| Projektphase | Phase 4 – Dokumentation                                                                                              |
| Projektteil oder Datei | `README.md` und `doku/KI_Nutzungsprotokoll.md`                                                                       |
| KI-Werkzeug und Modell | Claude Code (Anthropic), Claude Opus 5.5                                                                             |
| Zweck der Nutzung | Die Spielanleitung und die Dokumentation der KI-Nutzung strukturieren.                                               |
| Prompt oder Kurzfassung | Hilf mir beim Erstellen der README und des KI-Nutzungsprotokolls.                                                    |
| Wesentliche KI-Ausgabe | Claude erstellte einen Entwurf für die README mit der Spielanleitung und einen Entwurf für das KI-Nutzungsprotokoll. |
| Übernommene Bestandteile | Beide ergebnisse übernommen                                                                                          |
| Eigene Änderungen | Text angepasst und eigene meinung/Text implementiert.                                                                |
| Prüfungen und Tests | Abgleich der Spielanleitung mit den tatsächlichen Spielfunktionen und Überprüfung der Dokumentation auf Vollständigkeit und Verständlichkeit.                                                        |

## Eintrag 6: Abschließende Projektprüfung

| Angabe | Eintrag                                                                                                                                                           |
|---|-------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Datum | [22-23.12.2026]                                                                                                                                                   |
| Projektphase | Phase 4 – Abschlussprüfung                                                                                                                                        |
| Projektteil oder Datei | Gesamtes Geheimschrift-Labor                                                                                                                                      |
| KI-Werkzeug und Modell | Claude Code (Anthropic), Claude Opus 5.5, ChatGPT (OpenAI)                                                                                                        |
| Zweck der Nutzung | Verbesserungsmöglichkeiten vor der Abgabe erkennen und die Gründe dafür verstehen.                                                                                |
| Prompt oder Kurzfassung | Schau dir das gesamte Projekt noch einmal an. Wo könnte ich etwas verbessern und warum?                                                                           |
| Wesentliche KI-Ausgabe | Unvollständige Dokumentation, Rechtschreibfehler und überflüssige Build-Dateien. Überprüfung der Pflichtanforderungen und Durchführung der automatisierten Tests. |
| Übernommene Bestandteile | Die verbesserung der Rechtschreibfehler und die Empfehlung der Buikd-Dateien.                                                                                     |
| Eigene Änderungen | Entfernung des Build-Ordners und veralteter ZIP-Dateien sowie Überarbeitung und Ergänzung der Dokumentation.                                                                                                                     |
| Prüfungen und Tests | Erneute Überprüfung der Projektstruktur und Abgleich mit den Pflichtanforderungen.                                                                                                    |

---

*Die Prompts sind sinngemäß wiedergegeben. Bei der sprachlichen Überarbeitung und Formatierung dieses Protokolls hat mich ChatGPT unterstützt.*
