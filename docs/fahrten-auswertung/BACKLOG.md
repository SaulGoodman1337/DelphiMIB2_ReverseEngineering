# Backlog: alle Themen des Projekts

Stand 03.12.2026, 20:00 (MEZ), aufgeräumt im Thread „Funktionen im Image prüfen und Backlog aufräumen“.
**Feste Regel (Daniel, 02.12.):** Alles wird im Repo dokumentiert, damit nichts verloren geht. Jedes neue
Thema, jeder Statuswechsel und jede Entscheidung kommt hier in dieselbe Zeile. Einstieg für Varianten und
Branches: [`OVERVIEW.md`](OVERVIEW.md).

Status: **läuft** · **wartet auf Test** (Daniel am Radio) · **zurückgestellt** (bis Datum) · **verworfen** ·
**erledigt**. Nummern mit # sind GitHub-Issues/PRs in diesem Repo (alt), „ACP #n“ im Repo
DelphiMIB2_AppConnectPlus (neu, Ziel für allen Code seit 02.12.).

## 0. Funktionsinventar gegen das aktuelle gesamttest (Stand 03.12. 20:00)

Referenz-Image: `mib2-sd-image-gesamttest.zip`, sha256 `64d8289a…` (19:53 MEZ; Inventar ursprünglich gegen `c5831dbd`/`b28416f`, der neue Stand ändert nur HMI_LAT-Diagnose und Kartenpfad), Baustand in ACP PR #2 (`release/sd-karte-neu`, `releases/sd-gesamttest-rc46-20261203b`),
neue Kartenstruktur (mods/bin, mods/config, mods/config/schalter, mods/log). Aktuelle App:
`AppConnectPlus-1.0.3.apk` (ACP #1, seit 03.12. in `main` von DelphiMIB2_AppConnectPlus).

**Belegbasis „am Radio getestet“:** letzte Logs von der Karte sind der Export der Fahrt vom 03.12. morgens
(Upload 08:08 MEZ, ein Start, rund 13 min). Auf der Karte lief damals noch die **alte** Kartenstruktur mit
RC45-AA6P (boot.log „laufende Variante: RC45-AA6P“, aaapp-WLAN-Brücke v2, PAN-Hook aktiv). Davor:
Fahrt 02.12. (RC37, 47 min), Test 02.12. 19:25 (RC44/RC45), Gerätebestätigungen 30.11./01.12. Alles, was
nach diesem Export gebaut wurde, ist am Radio **noch nie gelaufen**.

| Funktion | Im Image | Am Radio getestet | Beleg / Begründung |
|---|---|---|---|
| Neue Kartenstruktur (bin/config/log), delphi.sh, boot.sh img15 | ja | **nein** | Erste Karte mit neuer Struktur ist d041b34 (03.12. 00:05); der Export 03.12. zeigt noch die alte Struktur |
| AA-Starter v9 / CarPlay-Starter v2 (erkennen beide Strukturen) | ja | **nein** | 03.12. lief Starter mit alter Struktur („schon installiert“) |
| RC46-AA6Q (Standard, liest mods/config) | ja | **nein** | 03.12. lief RC45; RC46 nur im Emulator |
| RC45-AA6P (Rückfall) | ja | ja | 03.12. 13 min ohne Absturz (crash.log nur Kopfzeilen) |
| 60 fps, vsync 0, 3 Puffer, prio 21, rxprio 22 | ja | ja | seit RC17 bestätigt; crash.log 03.12. „rxprio … new=22 rc=0“ |
| Zero-Copy copy=4 | ja | ja (wartet auf Langzeit) | Fahrt 02.12. 47 min stabil, 03.12. stabil; #26 erst nach weiteren Fahrten schließen |
| Log-Puffer logbuf=1 (gegen Ton-Lag) | ja | ja | logio.log 03.12.: max_us 3000–4000, drop=0 (vorher bis 875 ms je Schreibvorgang) |
| Kern-Aufteilung cpu=1 (AA-Seite + cpupin HMI-Seite) | ja | ja | crash.log „cpu tid=16 mask=2 rc=0“, cpupin.log „j9, DisplayManagement mask=1 ok=28/2 err=0, rc=0“. Wirkung auf Touch-Latenz nicht gemessen (hmilat fehlt) |
| Protokoll 6.2 (AA_PROTO=62, lib v62) | ja | ja | seit 01.12. bestätigt |
| 6.x-Module: touch-Cancel, ui/Theme, Material You, guid48, bye, huui=2 | ja | ja (teilweise) | aa6.log 03.12.: cfg geladen, 0x8011 reply „survived 5039 ms -> kept“, Touch-Ereignisse. Hörbarer Effekt von guid48 nicht bewertet; Handy schickte keinen Akkustand |
| RC39: compass, call_avail, sdu, ui_upd | ja | ja (gesendet) | aa6.log 03.12. „P sent CallAvailabilityStatus/ServiceDiscoveryUpdate/UpdateUiConfigRequest“, Antwort 0x800a vom Handy. Sichtbarer Effekt am Handy nicht bestätigt |
| RC38: gps_rate=5, gps_lead=800 | ja | ja | Test 02.12. 19:25: 5 Positionen/s, lead greift; 800 ms seitdem Standard, nicht eigens nachgemessen |
| nav_back=1 | ja | **nein** (Funktion) | aa6.log 03.12. „K no nav key … no active guidance“: Code läuft, Fall mit aktiver Zielführung noch nie aufgetreten |
| RC41 car=1 (Fahrzeugwerte ans Handy) | ja | ja (gesendet) | carsens.log 03.12. „C pbrake= range_km=350 temp_c10=85 light=1“; ob Maps sie nutzt, ist offen |
| RC42/43 link=1 + Binär-Tunnel für die App | ja | ja | aalink.log 03.12.: B-Anfragen der App, limit.txt geschrieben (rc=33) |
| radio=2 (Senderliste ans Handy) | ja | ja, ohne Nutzen | radio.log: Kanal 12 offen, Senderliste gesendet, Handy antwortet nie |
| cmedia=1 (Medien vom Auto) | ja | ja, ohne Nutzen | cmedia.log: Kanal 13 offen, keine Nachricht vom Handy |
| trace=1, profile, navtrace, phonetrace, gps, bt, media Logger | ja | ja | alle Logs 03.12. vorhanden |
| RC22/RC42 Absturz-Logger inkl. SIGABRT, DUMPER | ja | ja (Logger scharf) | crash.log „armed=1“, boot.log DUMPER auf Karte; SIGABRT-Fall seit 02.12. nicht wieder aufgetreten |
| HMI-Jar ee726f61 (aacar, aanav, aakeys, aaapp, aamedia, aareboot) | ja | **nein** (dieser Stand) | 03.12. lief Jar 764a2f14-Vorgänger mit alter Struktur. Neu und ungetestet: neue Pfade, predict/rb_guess/rb_text, Öl „<50“ |
| aacar Werte in der MFA, Telefonliste, Tempolimit {limit}/{limapp} | ja | ja | aacar.log 03.12., Fotos Daniel; Öl state 2 bei ≤ 50 °C gefunden |
| aanav Kombi-Pfeile, dir_cw=0, resend 3 s | ja | ja | Fahrt 03.12. ausgewertet (Nachlauf, Kreisverkehr) |
| aanav predict=1, rb_guess=0, rb_text=1 | ja | **nein** | Fix aus der Fahrt 03.12., erst danach gebaut |
| aanav leave=1 (Kombi verlässt Navi-Seite) | ja | **nein** | keine Rückmeldung von Daniel |
| aakeys Tastenumbelegung | ja | ja | bestätigt 30.11. 19:38; aakeys.log 03.12. läuft |
| aamedia Titel/Interpret/Album in der MFA | ja | ja | bestätigt 30.11. 18:54 |
| aareboot / AUTO_REBOOT nach HMI-Installation | ja | ja | reboot.log 02.12. 13:01–13:02 „Neustart erfolgt“ |
| aaapp-Komponente (values.txt/cmd.txt für die App) | ja | ja | App 1.0.1 zeigt Fahrzeugwerte (Fotos 03.12.) |
| WLAN-Direkt (aaappd v3, Port 7315, Schalter WLAN_DIREKT) | ja | **nein** | erst 03.12. 16:25 ins Image; Daniel stellt den Dongle auf 2,4 GHz (Entscheidung 18:14) |
| AppConnect+ App (Tunnel, Dashboard, Flash-Dienst) | APK separat | ja (1.0.1) | Dashboard-Fotos 03.12.; 1.0.2 (Kompaktansicht, Wischen, OSM-Ausweichserver) und 1.0.3 (Hotspot) ungetestet |
| rvcdyn Stufe 1 (Rückfahrlinien-Test im GEM) | ja | **nein** | erst 03.12. 16:35 ins Image |
| GEM-Menü AA-Mods (alle Seiten) | ja | teilweise | Menü läuft (menu.log 02.12.); neue Seiten WLAN, Rückfahrkamera, predict/rb_guess ungetestet |
| CarPlay CP1 (60 fps, Starter) | ja | **nein** (Funktion) | Starter lädt CP1 (boot.log 03.12.), aber nie mit iPhone gefahren |
| BT_WIDEBAND (WBS/mSBC) | ja | **nein** | btaudio.log 03.12.: Hook nicht gestartet, weil der PAN-Hook (pspatch) am PhoneServer hing. In der neuen Struktur gibt es pspatch nicht mehr, erster echter Test steht aus |
| BT_PERSIST (PersShell -f) | ja | ja (Mechanik) | btpers.log 03.12. Schnappschüsse; Kopplungsverlust selbst ungelöst |
| HMI_LAT (Touch-Latenz-Messung) | ja | **nein, defekt** | Schalter an, boot.log „Messung startet in 45s“, aber weder hmilat.log noch hmilat-live.txt auf der Karte (01.12., 02.12., 03.12.). Ab 64d8289a: Fehlerlog mods/log/hmilat.err, boot.log-Marker, frühes Lebenszeichen, ohne feste /sdcN-Suche; Ursache weiter unbekannt |
| DIAG, WATCH, sysinfo | ja | ja | b1-*, watch.log, sysinfo.log 03.12. |
| SSH (Dropbear) über WLAN | ja | ja (Hotspot) | ssh.log 03.12. Dropbear läuft; Heim-WLAN unbestätigt |
| Full-Backup im GEM (mods/bin/backup) | ja | **nein** | keine backup-Logs auf der Karte |
| dcan2read (nur lesend) | ja | ja | dcan.log 01.12.; Weg DCAN direkt verworfen, Werkzeug bleibt |
| chipid | ja | ja | chipid.log |
| HIDE_STATUS, DUMPER, ENABLE_SSH, ENABLE_AAAPP | ja | ja | boot.log 03.12. |

**Gebaut, aber nicht im Image (bewusst):** RES_TEST/restest und vbench (verschlankt 02.12.), wlanign
(blockiert, #49), aaappd v2 + PAN-Patch pspatch (entfernt 02.12./03.12.), mib2link-WASM-Hook für den Dongle
(braucht MITM, #75), RC8–RC44 (nur aktuelle + vorherige RC). **Gebaut und nirgends eingebaut:**
aacar-Diff „stiller Abbruch“ für „Call failed“ (`/mnt/project-files/aacar/phone-list/`, blockiert durch den
Classifier). Kein fehlender Baustein für das Overlay.

**Merges am 03.12.:** Am Radio getestete Stände nach `main` gebracht: alt #40 (RC7-Pipeline/Codec),
#41 (PhoneStatus), #42 (Kombi-Navigation), #43 (Protokoll 1.7), #45 (SSH), #46 (SD-Overlay, gesamttest-Kette),
#47 (AP-Schutz), #48 (private Apps), #52 (Titel im Kombi, aacar), #70 (AA 6.x RC33–RC38, über den
Backlog-PR, weil GitHub einen Scheinkonflikt meldete); neu ACP #1 (AppConnect+ 1.0.3). Hinweis: #46 und #52
sind Sammel-Branches, sie enthalten auch ungetestete Teile (btaudio #73, CP1 #55, Full-Backup #59),
deren Status unten unverändert „wartet auf Test“ bleibt. Nicht gemergt, weil ungetestet: ACP-Branches
`n7xiz0` (Jar predict/Öl), `b2dyn7` (rvcdyn). Reine Analyse-PRs bleiben offen als Befund.

## A. Android Auto: Stabilität und Leistung

| Thema | Status | Verweis | Nächster Schritt |
|---|---|---|---|
| Zero-Copy copy=4, Absturz bei Navigation (#26) | wartet auf Langzeittest | #26, RC19/RC24 | 02.12. 47 min und 03.12. stabil. Nach zwei weiteren Fahrten mit Zielführung ohne crash.log-Eintrag #26 schließen |
| Touch-Latenz im VW-Menü bei AA im Hintergrund | läuft, **blockiert durch hmilat-Defekt** | #30 | hmilat schreibt nie ein Log (siehe Inventar). Erst hmilat reparieren, dann mit cpu=1 und cpu=0 vergleichen |
| CPU-Kern-Aufteilung (cpu=1) | erledigt (Mechanik am Radio bestätigt 03.12.) | #32, features/cpupin | Wirkung auf Touch messen, sobald hmilat geht |
| Ton-Lag durch synchrones Loggen | erledigt (logbuf am Radio bestätigt 03.12.) | docs/rc45-ton-lag-kerne-kartenwechsel.md | Offen nur noch: Shell-Logger entkoppeln; Daniel fragen, ob der Ton-Lag noch hörbar ist |
| RC46-AA6Q für neue SD-Struktur | wartet auf Test | release/rc46-aa6q (26bd191) | radio.log „from=/…/mods/config/radio.txt“ und aa6.log cfg-Zeilen nach dem ersten Start prüfen |
| Kartenwechsel im Betrieb, leere Karte per App | geklärt | docs/rc45-ton-lag-kerne-kartenwechsel.md Abschnitt 4 | App schreibt delphi.sh selbst (Flash-Dienst 1.0.x), Gerätetest mit leerer Karte steht aus |
| Codecs H.265/VP9/AV1 | wartet auf Test | #27, PR #68 | vbench ist nicht mehr im gesamttest; nur auf Wunsch eigenes Testpaket |
| Audio-/Video-Sync | zurückgestellt (ohne Datum) | #33 | – |
| Audioqualität AA (guid48) | wartet auf Daniel | RC31 `guid48` | Daniel: sind Ansagen hörbar besser? |
| SIGABRT beim Wiederverbinden (02.12. 08:20:52) | beobachten | docs/fahrt-20261202-auswertung.md | Logger fängt SIGABRT seit RC42; bisher kein zweites Auftreten |

## B. Android Auto: Funktionen und Protokoll 6.x

| Thema | Status | Verweis | Nächster Schritt |
|---|---|---|---|
| 6.x-Module RC31–RC39 | erledigt (Mechanik am Radio, 03.12.) | PR #70 (gemergt), aa6.log 03.12. | Sichtbare Effekte (Kompass, Insets) bei Gelegenheit am Handy prüfen |
| Volles AA-6.x-Feature-Set | läuft | `docs/aa6-roadmap-vollausbau.md` | nächste Stufe RC47 auf Basis RC46 |
| nav_back (Navi-Taste nach VW-Menü) | wartet auf Test | RC38 | Fall „VW-Menü während Zielführung, zurück zu AA“ fahren, aa6.log „K nav key sent“ |
| RC41 Fahrzeugwerte ans Handy | erledigt (gesendet), Nutzen offen | carsens.log 03.12. | – |
| RC41/RC42: Benachrichtigungen, Playlist, Piep | geplant | Roadmap Stufe 3, Wunschliste 1/2/6 | – |
| RC43+: Systemtöne, Telefonie-Kanal | geplant | Roadmap Stufe 4, Wunsch 5 | kein neuer AudioManager (AP-Schutz) |
| aa-proxy-Übernahme | wartet auf Daniel | `analysis/aa-proxy-export-befund.md` | `config.toml` + `sdr-ui-overrides.toml` von Daniel |
| Radio in AA (radio=2) | ruht | RC34 | Handy öffnet Kanal 12, sendet nichts; erst wieder bei Handy-Update |
| USB/SD-Medien in AA (cmedia) | ruht | RC33 | wie Radio |
| Telefonie über AA-Protokoll | wartet auf Test | aa6-wishlist | Testoption Standard aus |
| Navigation im Kombi | erledigt (Pfeile, dir_cw=0) | #5, PR #42 (gemergt) | Nachlauf/Kreisverkehr siehe C |
| Titel/Interpret/Album in der MFA | erledigt | #4, #9, PR #52 (gemergt) | Cover im Kombi unmöglich (analoges Kombi) |
| Media Browser / Benachrichtigungen / Native LocalMedia | offen | #11, #15, #36 | Teil der Wunschliste |
| Dynamische DPI/Insets/Themes | erledigt (ui=1, ui_upd) | #12 | – |
| Autostart / Cold-Boot-Autoconnect | wartet | #2 | intermittierend, keine neuen Daten |
| Erledigt/verworfen ohne offene Schritte | – | – | Protokoll 1.7/6.2 (#37, #43), Phone Status (#41), private Apps (#48), Tastaturgröße (verworfen), Annäherungssensor (verworfen), Wireless AA nativ (verworfen, #51/#71), Hardgrenzen (>800×480, Kombi als Display, Touchpad, AP-Dateien) |

## C. MFA, Fahrzeugwerte, HMI-Erweiterung, App

| Thema | Status | Verweis | Nächster Schritt |
|---|---|---|---|
| HMI-Jar ee726f61 mit neuer Struktur | wartet auf Test | ACP `n7xiz0` 978931f | Nach dem ersten Start mit neuer Karte hmi-ext.log prüfen (cfg aus mods/config gelesen?) |
| MFA-Navi Nachlauf + Kreisverkehr (Fahrt 03.12.) | wartet auf Test | aanav e5773fc, predict/rb_guess/rb_text | Fahrt mit Zielführung, Symbol 29 im Kombi prüfen |
| aanav leave=1 | wartet auf Daniel | 06c53fd | Wohin springt das Kombi nach Zielende? |
| MFA-Navi-Seite ohne Navi | entschieden 03.12.: bleibt beim Kompass | doku/mfa-navi-seite-moeglichkeiten.md | – |
| Fahrzeugwerte in der MFA (aacar) | erledigt | PR #53 | „Call failed“ beim Anwählen bleibt (Classifier) |
| Öl „<50“ bei kaltem Motor | wartet auf Test | Jar ee726f61 | Kaltstart, MFA und App prüfen |
| Tempolimit per App in die MFA | erledigt (Tunnel), Anzeige wartet auf Test | aalink.log 03.12. limit.txt geschrieben | Fahrt mit OSM-Limit, MFA „Limit“ prüfen |
| AppConnect+ 1.0.x | 1.0.1 am Radio getestet, 1.0.2/1.0.3 wartet auf Test | ACP #1 (gemergt 03.12.) | Kompaktansicht, Wischen, Hotspot/WLAN-Direkt testen |
| WLAN-Direkt zur App (aaappd v3) | wartet auf Test | ACP app/radio/aaappd, Image da636b6+ | Dongle auf 2,4 GHz (Entscheidung Daniel 18:14), wlan.log + Startseite der App prüfen; auf AA-Ruckler und BT-Aussetzer achten |
| Tempolimit als VZE-Schild im Kombi | läuft im Thread „Original-Tempolimitschild in der MFA erzwingen“ | docs/analysis/mfa-vze-*.md | über OBD/UDS (MX+), siehe dortiger Stufenplan |
| Handy-Akku in der MFA | wartet auf Test | aacar `{aabatt}` | Handy schickte bisher keinen Akkustand (aa6.log) |
| Tasten-Umbelegung (aakeys v3) | erledigt | Branch `48uzlx` | – |
| Radio-Neustart aus der Shell (aareboot) | erledigt (02.12. 13:02) | reboot.log | – |
| DCAN direkt | verworfen | `reverse-engineering/DCAN_LIVE_READ_2026-12-01.md` | – |
| Golf-7-AID-Kombi | Idee | – | nur auf Wunsch |

## D. Bluetooth, WLAN, Netzwerk

| Thema | Status | Verweis | Nächster Schritt |
|---|---|---|---|
| Bluetooth-Kopplungsverlust nach Absturz | läuft (ungelöst) | BT_PERSIST | btpers-Mechanik läuft (03.12.); prüfen, ob die Sicherung beim Start zurückgespielt wird |
| WLAN-Passwort geht verloren (#50) | offen | #50 | vermutlich gleiche Ursache |
| BT-Telefonie in Breitband (WBS/mSBC) | wartet auf Test | PR #73 | Erster echter Test mit neuer Karte (ohne pspatch), Testtelefonat, btaudio.log „WBS aktiv=1“ |
| WLAN ohne Zündung (#49) | blockiert | #49 | nicht im Image |
| PAN | zurückgestellt | `pan_patch` entfernt | erst nach Lösung der Kopplung |
| Telefonie über aa-proxy `bt_sco` | zurückgestellt bis ca. 15.12. | PR #54 | – |
| BT/WLAN-Modul-Flash, 5 GHz | zurückgestellt (ca. 16.12.) | PR #72 | C300 nie auf 01B |
| SSH über WLAN (Dropbear) | erledigt am Hotspot | PR #45 (gemergt) | Heim-WLAN unbestätigt |
| SBC-Bitpool, USB-WLAN-Stick | verworfen | PR #73, #67 | – |

## E. Display, Bild, CarPlay

| Thema | Status | Verweis | Nächster Schritt |
|---|---|---|---|
| Rückfahrkamera: dynamische Linien (Stufe 1) | wartet auf Test | ACP `b2dyn7`, Image b28416f | GEM-Seite „Rückfahrkamera Linien (Test)“: welche Variante sichtbar, Richtung, Maßband-Foto; danach Stufe 2 nativ |
| CarPlay CP1 | wartet auf Test | PR #55 | Fahrt mit iPhone (Daniel hat Pixel; nur bei Gelegenheit) |
| CarPlay #17–#23, #35 | offen, nicht begonnen | – | nach AA-Wunschliste |
| Display-Helligkeit / Tag-Nacht | Analyse fertig | PR #63 | auf Wunsch |
| Skin/DPI des VW-HMI | Analyse | Branch `se8gys` | – |
| Display-Auflösung / 720p | verworfen (Panel 800×480) | display-panel | – |

## F. System, Werkzeuge, Doku

| Thema | Status | Verweis | Nächster Schritt |
|---|---|---|---|
| AP-Schutz verstanden, nie berühren | erledigt | PR #47 (gemergt) | gilt für jeden Patch |
| SD-Overlay, gesamttest, GEM-Menü | läuft | PR #46 (gemergt), Branch `w0nksa` | Erster Start mit neuer Struktur ist der wichtigste offene Test |
| HMI_LAT-Messung liefert kein Log | **Fehler, Diagnose eingebaut** | mods/bin/hmilat, gesamttest 64d8289a | Ursache unbekannt. Nach dem nächsten Start mods/log/hmilat.err und die HMI_LAT-Marker in boot.log auswerten |
| Full-Backup im GEM | wartet auf Test | PR #59 | GEM „Quellen, Größen anzeigen“ zuerst |
| Neues Repo DelphiMIB2_AppConnectPlus | läuft | Thread „Projekt ins neue Repo umziehen“ | Private Begleit-Repo `privat/` existiert noch nicht, deshalb liegt dieses Backlog weiter hier. Baustand des gesamttest 64d8289a (inkl. der Stände nach d041b34) in ACP PR #2 (offen) |
| VIP-Firmware, Debug-Eingang | Analyse fertig | PR #57, #58, #60, #61 | nie theft_enable/dbg_lock |
| Funktionsatlas, Bibliotheken | offen | #6, #7 | – |
| Release-Kandidaten reproduzierbar | offen | #24 | – |
| Android Automotive | verworfen | PR #66 | – |

## G. Fahrt 05.12.2026 (Karte 712b079f, RC53) – Befunde und Abnahme

Auswertung: [`fahrt-20261205-auswertung.md`](fahrt-20261205-auswertung.md), Plan zur Abnahme:
[`plan-naechste-versionen-20261205.md`](plan-naechste-versionen-20261205.md), Logs `logs/fahrt-20261205/`.
Stand 05.12. 21:00 MEZ. Diese Zeilen ersetzen bei Widerspruch ältere Zeilen oben.

| Thema | Status | Beleg | Nächster Schritt |
|---|---|---|---|
| Stottern | **erledigt** (gemessen) | Verzögerung > 50 ms: 9,1 % (04.12. früh) → 0,22 % | – |
| HMI-Jar-Installation / Größenprüfung | erledigt | boot.log b1–b4 | Update per Größenabweichung mit 4514944e prüfen |
| aakeys v4.1 (MEDIA, RADIO) | erledigt | aakeys.log b2 Regel 1/3 | RADIO=radio+aa:65539 mit 4514944e testen |
| aaradio v3.4 | läuft, Neu-Tunen bei jeder AA-Sitzung | 15× `tune 104.7` | aaradio v3.6 fertig (Jar 7211c8fb, Warteschlange) |
| App-Link / Flash über Tunnel | **gelöst** (Daniel 06.12.2026: Flash über den Tunnel erfolgreich getestet) | früher: 2114× „unexpected message on channel 0" | Ursache war der Wrapper nur in Sitzung 1; behoben mit RC57-AA7B (0c27386, sha 20993ee6), im Release enthalten |
| btaudio (Breitband) / PAN-Patch | **nie aktiv** (pspatch blockiert); PAN lief nie (pan0 nie UP) | btaudio.log alle Starts | Daniel 05.12. 21:07: PAN-Patch raus (S4), an Paket-Warteschlange |
| Rückfahrlinien Richtung (sign=-1) | **erledigt** (Daniel 05.12. 21:07: „stimmen") | rvcdyn-native.log | Feinheiten später (zurückgestellt) |
| App-Flash über Tunnel | **gelöst** (Daniel 06.12.2026: erfolgreich getestet, 05.12. Stand-Test hatte noch den alten Wrapper) | 2114× unexpected ch0 ab 17:05 (alt) | RC57-AA7B behebt es, bestätigt |
| HERE-Tempolimit mit OSM-Rückfall | freigegeben (A1), **gesammelt, nicht gebaut** | ACP 5208879/ac19b4c/16eadc8, Doku 5c54583, HereGateTest grün | wartet auf Bauanweisung App 1.0.32 |
| App A3 (Radio im Hotspot finden) | **gesammelt, nicht gebaut** (Daniel 07.12.: Alternative ohne aa-proxy-Patch) | `docs/android-auto/app-radio-ohne-mitm.md` | Test mit nächster APK |
| App A4 (Handy-Akku über Link) | nicht angefangen, nicht freigegeben | Plan 05.12. | Freigabe Daniel |
| VZE App → MX+ → Kombi | **funktioniert** | trafficSignOne 7/11/15/21 = 30/50/70/100 | – |
| Handy-Akku in der MFA | kein Wert, Handy sendet nichts | aa6.log ohne B-Zeilen | App A4 |
| Podcast pausiert bei Ansagen | Handy-Seite, kein Radiofehler | media.log ohne `A vw=` | Einstellung Podcast-App |
| Telefon ohne Ton (Fahrt 05.12. abends, RC57) | **behoben (vorläufig bestätigt)**: mit btaudio v2 (kein Hook) 2 Mailbox-Anrufe mit stabiler mSBC-Verbindung, Ton da; guidduck sent=4 vor Anruf 2 ohne Folgen -> Ursache wahrscheinlich btaudio-Hook | logs/fahrt-20261205-nacht/BEFUND.md | Bestätigung mit echtem Gespräch; RC58 als Absicherung im nächsten Paket |
| HMI_LAT | Fehler, kein Ergebnis | hmilat.log | S5 erledigt auf sd-paket |
| Uhr 2015 nach langer Standzeit | erklärt | hmi-ext.log Kombi-Zeit vs. boot.log | Plan S6, Entscheidung Daniel |
| AA-Neuverbindungen | beobachten | 5 von 6 im Stand-Test, 1 in Fahrt | aa-proxy-Log bei nächstem Abbruch in Fahrt |
| Nächstes SD-Paket (S1–S7) / App 1.0.32 (A1–A4) | **alle freigegebenen Bausteine fertig** (S1–S5, S7 in Warteschlange; A1/A2 gesammelt), S6 offen | Plan 05.12. | Bau nur auf Daniels Anweisung |

## Geparkt: Thread „Fahrt-Logs 05.12.“ (11.12.2026, ohne Owner bis Daniel das Thema aufgreift)
| Thema | Stand | Offen / Frage an Daniel |
|---|---|---|
| Telefon-Ton (RC58 guidduck nur unsol=1, btaudio v2 ohne Hook) | im Image (SD-64), 2 Mailbox-Anrufe OK | Bestätigung mit echtem Gespräch (Mailbox ist keine gute Referenz); `mods/log/btdts/` bei Fehler mitschicken |
| S6 Uhrabgleich (Systemuhr nach langer Standzeit 2015) | nie beantwortet, nicht gebaut | Daniel: gewünscht? (aacar schreibt Kombi-Zeit nach /ramdisk, watch.sh stellt `date` wenn Jahr < 2020) |
| A3/A4 der App-Planung (1.0.32+) | nicht begonnen, nicht freigegeben | Daniel: Umfang und Freigabe |
| Podcast pausiert bei Navi-Ansagen | handyseitig bewiesen (media.log ohne `A vw=`) | nur Handy: Maps „nur Warnungen“ oder Podcast-App mit Ducking; im Radio nichts machbar |
| HMI_LAT, Rückfahrlinien-Feinschliff, Kamera-/rvcdyn-Kalibrierfoto | HMI_LAT ohne Ergebnis, Linien Richtung bestätigt | „Feinheiten später“ (Daniel 05.12.) |
| Test aalink/RC57 Controller-Wrapper | rewraps in aalink.log sichtbar, Sitzung 2+ ungeprüft | nächste Fahrt mit zwei AA-Sitzungen: `R ctl rewrap`, `S session`, kein „unexpected message on channel 0“ |
| Quellen/Bau | RC57/58 + btaudio v2 in ACP main (`features/aa-rc/build.sh`, bitgleich), LLVM 18 nötig | CI-Lauf mit Tag liegt beim Paket-Thread |
