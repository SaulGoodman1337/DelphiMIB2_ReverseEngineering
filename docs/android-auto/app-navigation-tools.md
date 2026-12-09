# AppConnect+: Navigation und Tools-Tab neu geordnet (App 1.0.51)

Stand 10.12.2026, 00:30 MEZ. Auftrag Daniel 09.12. 23:06: „Werkzeug(-Tab) neu sortieren, effizient aufbauen“.
Code: ACP `app/android/app/src/main/java/de/mib2mods/aafahrzeug/ui/` (`MainActivity.kt`, `ToolsTab.kt`,
`Components.kt`), Doku im ACP `app/android/README.md` Abschnitt „Navigation und Tools-Tab“.
Status (10.12. 00:45): auf main inkl. SdTab/LiveLogPage eingehängt (ACP e65630d, Prüfbau grün), nicht gebaut (Dev-Bau macht der App-Thread), am Handy ungetestet.

## 1. Bestandsaufnahme vor dem Umbau (App 1.0.50)

Untere Leiste: Start, Sound, Fahrzeug, Pakete, Cockpit, Tools (6). Zwei weitere Tabs waren unterwegs
(Radio-Tab, SD-Einstellungen), das wären 8 geworden. Material-3-`NavigationBar` ist für 3 bis 5 Ziele
ausgelegt; bei 6 waren die Beschriftungen schon auf `labelSmall` verkleinert worden.

Tools-Tab: eine `LazyColumn` mit 17 einklappbaren Karten in drei Gruppen.

| # | Karte | Befund | Entscheidung |
|---|---|---|---|
| 1 | Verbindung | Status, feste Dongle-Adresse, 3 Schalter, 4 lange Hinweise, GitHub-Token | bleibt (Gruppe Verbindung); Hinweise hinter „Wie funktioniert das?“; Token raus |
| 2 | Einstellungen (cfg-Editor) | roh, Datei für Datei | wird durch SD-Bereich des Threads „Einstellungs-Tab fürs SD-Image“ ersetzt, bis dahin Seite „SD-Einstellungen“ |
| 3 | Schalter (leere Dateien) | Freitext | wie 2 |
| 4 | Logs (ZIP) | gut | Seite „Logs & Protokoll“ zusammen mit 17 |
| 5 | Radio-Backup (fs0) | las beim Öffnen des Tabs den Zustand übers Radio, auch zugeklappt | eigene Seite, liest erst beim Öffnen |
| 6 | Dongle (aa-proxy) | gut | Gruppe Verbindung |
| 7 | Nachrichten und Playlist | 2-s-Statusschleife lief immer | eigene Seite, Schleife nur geöffnet |
| 8 | OBD-Adapter | gut | Gruppe Funktionen |
| 9–12 | Tempolimit: automatisch, Quellen, Kartencache, Experten | gehören zusammen | eine Seite „Tempolimit-Schild (VZE)“ mit den vier Bereichen |
| 13 | VZE-Modul (WeAct) | gut | Gruppe Funktionen |
| 14 | App-Update | **doppelt** zu Pakete > App-Update (dort vollständiger: Kanal, Changelog, Auto-Prüfung) | entfernt |
| 15 | Darstellung | gut | Gruppe App |
| 16 | AA-Flags (Root) + Schalter Navi-Vorschlagskarte | Schalter braucht kein Root (LSPosed), zeigt die Cockpit-Kompaktwerte | Schalter nach Cockpit unter die Kompaktansicht |
| 17 | Diagnose (App-Protokoll) | geht mit dem Log-Export mit | Seite „Logs & Protokoll“ |

## 2. Neue Struktur

**Leiste (5):** Start (0) · Auto (4) · Cockpit (2) · Pakete (1) · Tools (3). Feste Nummern im Intent-Extra
`tab` bleiben (Benachrichtigungen öffnen `tab=1`); `tab=5` (alter Tab Fahrzeug) öffnet Auto > Fahrzeug.

**Auto:** Umschalter oben (`SingleChoiceSegmentedButtonRow`) über Radio | Sound | Fahrzeug, alles VW-Bedienung
über die HMI-Erweiterung (aaradio, aasound, aasetup). Nur die sichtbare Seite ist komponiert und hält per
`LinkManager.acquire()` die Abfragen. Radio kommt vom Thread „Radio-Tab in der Handy-App bauen“
(`RadioTab()`, ein Eintrag in `MainActivity.autoPages`).

**Tools:** Kopfkarte `TabHero` wie Sound/Fahrzeug, darunter vier Gruppen-Karten mit Zeilen:

- Radio & SD-Karte: SD-Einstellungen, (Livelog vom SD-Thread), Radio-Backup (fs0)
- Verbindung: Verbindung zum Radio, Dongle (aa-proxy)
- Funktionen im Auto: Nachrichten & Playlist, Tempolimit-Schild (VZE), VZE-Modul (WeAct), OBD-Adapter (MX+)
- App & Diagnose: Logs & Protokoll, Darstellung, Android-Auto-Flags (Root)

Jede Zeile zeigt den Zustand aus dem Speicher (keine Radio-Abfrage). Tippen öffnet die Seite ganzseitig
(Zurück-Pfeil, `BackHandler`). Seiten mit einem Bereich öffnen aufgeklappt (`LocalSectionsOpen`).

**Pakete:** neu unten „GitHub-Zugang“ (Token, vorher unter Verbindung), da er für alle Releases gilt.

## 3. Abstimmung mit den parallelen Threads (09.12. ~23:10)

- „Einstellungs-Tab fürs SD-Image neu bauen“: baut `SdTab()` und `LiveLogPage()`, fasst `MainActivity.kt`
  und `ToolsTab.kt` nicht an. Der Werkzeuge-Thread hängt beides ein (Tools-Seiten bzw. eigener Tab, je nach
  Daniels Entscheidung) und löscht dann `CfgSection`/`SwitchSection`. Log-Export bleibt in Tools.
- „Radio-Tab in der Handy-App bauen“: liefert `RadioTab()`, trägt sich als erster Eintrag in `autoPages` ein.
- „Update-Kanal und fs0-Backup in der App“ (abgeschlossen): Pakete-Tab bleibt Ort für App-/SD-/Dongle-Updates.

## 4. Offene Entscheidung

Karte an Daniel (09.12. 23:1x): 5 Tabs mit SD-Einstellungen als Tools-Seiten (empfohlen) oder 6 Tabs mit
eigenem SD-Tab oder alles einzeln (8). Umgesetzt ist die Empfehlung; der eigene SD-Tab wäre eine Zeile in
`MainActivity.tabs` plus `when`-Zweig.

## 5. Prüfplan (Handy)

1. Unten 5 Einträge, Beschriftungen lesbar.
2. Auto: Umschalter Sound/Fahrzeug, Werte erscheinen wie vorher; Flash-Benachrichtigung öffnet Pakete.
3. Tools ohne AA: Radio-Zeilen blass mit „Radio nicht verbunden“, Verbindung/Logs/Darstellung gehen.
4. Tools mit AA: Backup-Seite öffnen → Zustand wird erst dann gelesen; Zurück-Geste führt zur Übersicht.
5. Pakete > GitHub-Zugang: Token speichern lädt Releases neu.
6. Cockpit: Schalter Navi-Vorschlagskarte unter der Kompaktansicht.

## 6. Nachtrag 10.12. 00:45: SD-Einstellungen und Livelog eingehängt

`SdTab()` und `LiveLogPage()` (SD-Thread, ACP 4a6dc23) laufen als Vollseiten über `ToolPage.full` (eigene
LazyColumn, keine Verschachtelung). Die alten Roh-Editoren `CfgSection`, `CfgRow`, `SwitchSection` sind
gelöscht (Rohansicht je cfg jetzt in SdTab > Experten). Seite „Logs & Protokoll“ hat einen Knopf zum Livelog
(`LocalToolNav`). Prüfbau app-apk auf `app/tools-neu` (e65630d) grün.
