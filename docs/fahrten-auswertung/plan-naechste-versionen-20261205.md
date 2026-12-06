# Plan zur Abnahme: nächstes SD-Paket und nächste App-Version (Stand 05.12.2026 abends)

Grundlage: Auswertung der Fahrt 05.12. (`docs/fahrt-20261205-auswertung.md`), Warteschlange
`/mnt/project-files/sd-overlay/WARTESCHLANGE.md`, gesammelte App-Commits im ACP-Branch `hqefem`.
**Nichts davon ist gebaut.** Gebaut wird erst nach Daniels Freigabe (Regeln 04.12. und 05.12.).

## 0. Ausgangslage

- Letztes gebautes Paket: **4514944e** (RC55-AA6Z Standard, RC54 Rückfall, Jar 8d7b71a1 mit aaradio v3.5,
  aakeys v4.1, HMI-Auto-Update). **Noch nie gefahren**: die Fahrt 05.12. lief mit 712b079f (RC53).
- Empfehlung: zuerst 4514944e einmal fahren (Tastatur breit, Video während der Fahrt, RADIO-Taste,
  automatisches HMI-Update 565946 → 566302 B). Die Punkte unten bauen darauf auf.
- Letzte App: 1.0.31 (dev). Gesammelt, nicht gebaut: 5208879 und ac19b4c.

## 1. SD-Paket (nächster gesamttest)

| Nr | Baustein | Herkunft | Status | Warum |
|---|---|---|---|---|
| S1 | **RC56-AA7A** guidduck=1 als Standard, RC55 Rückfall, RC54 raus | Warteschlange 05.12. 17:45, `/mnt/project-files/rc56-aa7a/` | fertig, nur Emulator | Musik pausiert bei Navi-Ansagen nach VW-Fokusverlust. Hinweis aus der Fahrt: Podcast-Pausen kommen vom Handy, die behebt RC56 nicht |
| S2 | **GEM-Diagnose App-Link** (menu-linkdiag.patch) | Warteschlange 05.12. 17:25 | fertig | Status „AA-Hooks / Hook-Fehler / App-Link" ohne Kartenleser |
| S3 | **RC57-AA7B** = RC56 + Control-Kanal-Wrapper pro Sitzung | **fertig 05.12., Warteschlange** `/mnt/project-files/rc57-aa7b/`, Commit 0c27386 | gebaut (Binary sha256 20993ee6…, 563636 B), Emulator emu_rc57 18 Prüfungen, nicht am Radio | Ursache gefunden statt nur Diagnose: Der Controller (GalReceiver+0xd20) wird pro AA-Sitzung neu gebaut, der Wrapper saß nur in Sitzung 1. Ab Sitzung 2 gingen Link 0x4d32/0x4d34, Akku Typ 23 und unbekannte Typen an die Lib (= „unexpected message on channel 0“, brx=0). RC57 wickelt bei jedem GalReceiver::start neu (aa6.log `R ctl rewrap`), aalink.log `S session` pro Sitzung. Die vorhandenen U-Zeilen für unbekannte Typen laufen damit wieder in jeder Sitzung. Standard, RC56 Rückfall |
| S4 | **PAN-Patch (pspatch) komplett raus** | **freigegeben (Daniel 05.12. 21:07: „schmeiss den erstmal raus")** | **erledigt auf sd-paket** (pan=0, pspatch entfernt) | Breitband-Telefonie war nie aktiv, weil der PAN-Hook zuerst am PhoneServer hängt. PAN selbst lief nie: `pan0` hat in allen Logs weder UP noch eine Adresse (boot.log, NET.TXT), BT-PAN ist laut PR #84 zu langsam für AA. Danach startet btaudio seinen Hook (BT_WIDEBAND bleibt an) |
| S5 | **HMI_LAT standardmäßig aus** | neu (Auswertung 3.7) | **erledigt auf sd-paket** (Paket-Thread) | liefert seit drei Paketen kein Ergebnis, kostet beim Start 2 min Schnappschüsse. Im GEM weiter einschaltbar |
| S6 | Uhrabgleich (optional) | neu (Auswertung 3.8) | Entscheidung Daniel | Systemuhr nach langer Standzeit auf 2015; nur Log-Zeitstempel betroffen. Umsetzung: aacar schreibt Kombi-Datum/-Zeit nach /ramdisk, watch.sh stellt `date` einmal, wenn Jahr < 2020. Keine AP-Datei berührt |
| S7 | **HMI-Jar** (HMI-Thread): aaradio v3.6 + Log-Diät | neu (Auswertung 3.3, 4) | **fertig, Warteschlange**: Jar `TestInterface-H29.319.115-aaradio36.jar` sha256 7211c8fb…, 566579 B (HMI-Thread 81a1a2f / ACP 0966ff1) | v3.6: Play bei schon laufendem Tuner auf derselben Frequenz ignorieren (kein Neu-Tunen bei jeder AA-Sitzung). aaapp: richtige Beschriftung der DSI-Meldungen, nur Änderungen loggen (hmi-ext.log 305 KB, aacar.log 1 MB pro 80 min). Versionszeilen der Komponenten aktualisieren |

Bleibt unverändert: alle Logger an, Neues im GEM schaltbar, AP-geschützte Dateien unberührt
(S3 ist eine AndroidAuto-Variante unter mods/bin/aa, S4/S5/S6 nur Overlay-Skripte und Schalter, S7 nur
das HMI-Erweiterungs-Jar in /extbin/apps/hmi über den bestehenden Installer).

Reihenfolge bei Freigabe: S3 und S7 müssen erst entwickelt werden (je ein Thread), S1/S2/S4/S5 sind sofort
baubar. Vorschlag: ein Bau, wenn S3 und S7 fertig sind; wenn Daniel schneller testen will, Zwischenbau mit
S1, S2, S4, S5.

## 2. App AppConnect+ (nächste Version 1.0.32)

| Nr | Änderung | Herkunft | Status |
|---|---|---|---|
| A1 | **HERE als Hauptquelle für das Tempolimit, automatischer Rückfall auf OSM** ohne Schlüssel und bei jedem HERE-Fehler; Schlüssel nur im Handy (Werkzeuge > VZE > 4.) | ACP 5208879 + ac19b4c, **freigegeben (Daniel 05.12. 21:07)** | Rückfall ist im gesammelten Code schon so gebaut (LimitService: HERE nur wenn `HereLimit.enabled()` und ein Wert kommt, Fehler werden gefangen und liefern null → OSM). Ergänzung **gesammelt in ACP 16eadc8** (Branch hqefem, [skip ci], nicht gebaut): bei 401/403/429 setzt HERE 10 min aus, HereGateTest grün; Doku altes Repo 5c54583 |
| A2 | **Großer Cache mit Ablauf**: HERE-Kacheln (Map Attributes v8), OSM-Kacheln, je 200 MB, 30 Tage gültig, fehlende Bereiche werden automatisch erkannt und nachgeladen (eigene Kachel, Nachbarn 800 m, 0,6/1,5/3 km voraus, ab 80 km/h 5 km), „Umgebung vorladen" 15 km nur im WLAN, Cache-Status | ACP ac19b4c | gesammelt. Voraussetzung: Map Attributes API in Daniels HERE-Konto freigeschaltet |
| A3 | **Radio im Handy-Hotspot automatisch finden** (WLAN-Direkt ohne MITM): App prüft im Hotspot-Netz Port 7315 (aaappd 3), merkt sich die Adresse, nutzt diesen Weg vor dem Dongle-Tunnel für Werte, Flash und Logs | neu (Auswertung: Radio hatte 17:22 die Adresse 10.33.143.221) | nicht angefangen (noch nicht freigegeben) |
| A4 | **Handy-Akku über den App-Link** schicken (Datei aa_battery), weil das Handy ihn über AA nie meldet | neu (Auswertung: „Handy --") | nicht angefangen (noch nicht freigegeben) |
| A5 | VZE-Kette | Fahrt 05.12. | **keine Änderung nötig**: Schilder 30/50/70/100 kamen im Kombi an |

Bau wie vereinbart: Fixes mit `[skip ci]` sammeln, auf Daniels Anweisung ein VERSION-Commit → CI baut 1.0.32.

## 3. Ohne Bau (Daniel am Dongle/Handy)

- Nach der nächsten Fahrt mit Abbrüchen in Fahrt das aa-proxy-Log exportieren. Falls sie sich häufen: Unterspannung von 800 mV zurück auf 900 mV.
- Podcast-App: Einstellung „bei Navigation leiser statt pausieren" suchen.
- iperf-Messung: Radio ist im Hotspot erreichbar (Adresse steht ab dem Verbinden in nettest.log).

## 4. Abnahme

Bitte pro Zeile freigeben oder streichen.

Stand 05.12. 21:07 (Daniel): S4 freigegeben (PAN raus), A1 freigegeben (HERE mit OSM-Rückfall). Flash-Test lief
im Stand 16:55–17:22, passt zu den Kanal-0-Meldungen (Auswertung 3.4). Rückfahrlinien: Richtung stimmt,
Feinheiten später. **Offen:** S6 Uhrabgleich und die übrigen Zeilen. Nichts gebaut.
