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
| HMI_LAT (Touch-Latenz-Messung) | ja | **nein, defekt** | Schalter an, boot.log „Messung startet in 45s“, aber weder hmilat.log noch hmilat-live.txt auf der Karte (01.12., 02.12., 03.12.). Ab 64d8289a: Fehlerlog mods/log/hmilat.err, boot.log-Marker, frühes Lebenszeichen, ohne feste /sdcN-Suche; Ursache weiter unbekannt. 08.12.: Ursache sichtbar in fahrt-20261204-0753/hmilat-live.txt: pidin-Schnappschuss je Prozess ~16 s, Messung startet nie. Wird nicht repariert, Ersatz H0 in touch-latenz-aa.md |
| DIAG, WATCH, sysinfo | ja | ja | b1-*, watch.log, sysinfo.log 03.12. |
| SSH (Dropbear) über WLAN | ja | ja (Hotspot) | ssh.log 03.12. Dropbear läuft; Heim-WLAN unbestätigt |
| Full-Backup im GEM (mods/bin/backup) | ja | **nein** | keine backup-Logs auf der Karte |
| dcan2read (nur lesend) | ja | ja | dcan.log 01.12.; Weg DCAN direkt verworfen, Werkzeug bleibt |
| chipid | ja | ja | chipid.log |
| HIDE_STATUS, DUMPER, ENABLE_SSH, ENABLE_AAAPP | ja | ja | boot.log 03.12. |

**Gebaut, aber nicht im Image (bewusst):** RES_TEST/restest und vbench (verschlankt 02.12.), wlanign v1
(Code-Patch blockiert, #49; ersetzt durch wlanhold v2 im Image), aaappd v2 + PAN-Patch pspatch (entfernt 02.12./03.12.), mib2link-WASM-Hook für den Dongle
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
| Touch-Latenz in Android Auto (Finger → Handy → Bild) | **H0 gemessen 09.12.** (Logs 08:09, SD-68): Radio-Anteil G→P 1 ms (p90 3), P→reportTouch 1 ms (p90 2) = ≈ 2–4 ms gesamt; Antwortbild nach Bewegung bei ruhigem Strom median 75 ms (bis 136 ms) = Handy+Dongle. **H1 verworfen 10.12.**: SysServices reicht 101–108 weder beim Lesen (0x10e3ec) noch beim Schreiben (0x10bf64) an den ABT weiter (nur 109 und die Handschrift-Schlüssel 113/114/115/24/34), aatouch-Standard `abt=0` | [touch-latenz-aa.md](touch-latenz-aa.md) §7, [test-20261209-0809](../fahrten-auswertung/test-20261209-0809-auswertung.md) §5 | H1–H4 abgeschlossen (H1 nicht machbar, H2/H3/H4 max. 1–3 ms). Radio-Touchweg ist ausgereizt; Rest siehe Zeile „Latenz der gesamten AA-Kette“ |
| AA-Video beim Menüwechsel weiterlaufen lassen (Rückkehr VW-Menü → AA ohne Neuaufbau) | **am Gerät bestätigt 09.12.** (SD-68, RC61): 4 Wechsel ohne Neuaufbau (K hide/show, keine P stop/start), Rückkehr sofort statt 0,39 s, auch über den **Rückwärtsgang** (07:58:02–12). Nachfolger RC62-AA7G (Absturz-Fix Radio) in ACP main, kommt mit SD-71 | [aa-video-menuwechsel.md](aa-video-menuwechsel.md), [test-20261209-0809](../fahrten-auswertung/test-20261209-0809-auswertung.md) §4 | erledigt bis auf Langzeit (vkeep-Timeout 300 s nie erreicht) |
| AA-Radio: Absturz AndroidAuto nach Sitzungsende (VW-Senderwechsel → 0x801B an abgebauten Router) | **behoben, RC62-AA7G gebaut** 09.12. (Emulator emu_radio 597 + Regression, Actions-Prüfbau grün, sha 2911ec09…), ACP main e395efd, RC62 Standard/RC61 Rückfall in build-sd, kommt mit SD-71 **SD-71 gebaut 09.12.** (dev, zip 14618b52); SD-72 enthält RC62 ebenfalls. | [test-20261209-0809](../fahrten-auswertung/test-20261209-0809-auswertung.md) §2, ACP features/aa-rc/rc62-aa7g | Gerätetest: Sitzung beenden, dann VW-Sender wechseln → radio.log `D … session ended`, kein Neustart von AndroidAuto |
| App-Paketliste falsch sortiert (SD-68 vor SD-70), Update-Prüfung hätte älteres Paket angeboten; MEDIA-Taste öffnet Launcher statt AA-Hauptbildschirm | **behoben** in App 1.0.46 (eigene Sortierung) und SD-72 (aakeys `x:1 = screen+aa:3+aa:4`), ungetestet | docs/fahrten-auswertung/test-20261209-0837-auswertung.md §2, §4 | Gerätetest: Paketliste neueste zuerst; MEDIA aus VW-Menü zeigt AA-Hauptbildschirm |
| CPU-Kern-Aufteilung (cpu=1) | erledigt (Mechanik am Radio bestätigt 03.12.) | #32, features/cpupin | Wirkung auf Touch messen, sobald hmilat geht |
| Ton-Lag durch synchrones Loggen | erledigt (logbuf am Radio bestätigt 03.12.) | docs/rc45-ton-lag-kerne-kartenwechsel.md | Offen nur noch: Shell-Logger entkoppeln; Daniel fragen, ob der Ton-Lag noch hörbar ist |
| AA ruckelt (Bilder kommen in Schüben an) | Ursache eingegrenzt: Weg über aa-proxy-Dongle. jitter.log: Handy nimmt gleichmäßig auf, Ankunft in Schüben; Kabel-Gegentest (Daniel 2026-12-03) deutlich flüssiger. Radio ausgeschlossen. RC50 pace= als schaltbare Hilfe, Standard aus | docs/test-20261203-2233-jitter-rc48.md, release/rc50-aa6u, tools/jitter_eval.py | Dongle: Hardware, MITM aus, 5 GHz (aa-proxy-Thread); jitter.log einer Kabelfahrt zum Vergleich; pace am Gerät testen |
| GStreamer auf QNX 6.5 + AA-Latenz minimieren | **abgeschlossen 10.12.**: läuft am Radio, kein HW-Decoder-Element, kein Latenzhebel; Probe ab SD-77 entfernt (§7). Nachtrag 10.12.: lock-freie GLib-Atomics (ldrex/strex) gebaut, nur Quelle, am Radio ungetestet (§8) | [gstreamer-qnx-portierung-latenz.md](gstreamer-qnx-portierung-latenz.md), ACP `features/gstreamer-qnx`, Workflow gst-qnx | zurückgestellt bis GStreamer für etwas anderes gebraucht wird. Latenzhebel laufen über latenz-gesamtkette.md (offen nur M4 Zeitlupe/Kabel, M5 Handy-Einstellungen, ohne Bau) |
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
| Wunsch 1/2: Benachrichtigungen + Playlist in der MFA | **gebaut 09.12., Dev, ungetestet** (nicht über AA-Protokoll, sondern App 1.0.48 NotificationListener/MediaSession → HMI-Komponente aanotif: Popup Audio-Seite, Listen „Nachrichten“/„Playlist“ im Telefonmenü, Titelwahl per OK) | [wunschliste-umsetzung-20261209.md](wunschliste-umsetzung-20261209.md), Fragen `fragen-wunschliste-20261209.md` | Mit nächstem befohlenen SD-Bau + APK testen: hmi-ext.log `notif #`/`queue #`, Popup, Telefonmenü, Titelwahl; F1/F2/F7 |
| Wunsch 6: Piep | **gebaut 09.12., Dev, ungetestet**: aatouch `beep=1` spielt VW-Tastenklick (createBeep 4) bei jedem Aufsetzen in AA; Handy sendet kein InputFeedback | [wunschliste-umsetzung-20261209.md](wunschliste-umsetzung-20261209.md) | Fahrt: hörbar? aatouch.log `beeps=`; F6 |
| Wunsch 7/8: Tastatur bei Feststellbremse, Tank/Reichweite | erledigt (RC41 car=1 + RC54 vim=2); Tankfüllstand liefert das Kombi nicht (tankLevel1 state 0) | [wunschliste-umsetzung-20261209.md](wunschliste-umsetzung-20261209.md) | F3 (vim=4 nur auf Wunsch) |
| Wunsch 5: Systemtöne als eigener Kanal | **gebaut 09.12. abends, Dev, ungetestet**: RC63-AA7H `sysaudio=1`, dritter AudioSink SYSTEM_AUDIO, Ton im Blob in AA-Musik/Ansage gemischt (ohne laufendes AA-Audio still) | [wunschliste-umsetzung-20261209.md](wunschliste-umsetzung-20261209.md), ACP `features/aa-rc/rc63-aa7h/README-DE.md` | Fahrt: sysaudio.log `O setup/start`, `S mixm=`; Lautstärke |
| Wunsch 12: Koppelnavigation | **gebaut 09.12. abends als Test-RC, Dev, ungetestet**: RC63-AA7H `dr=1` (Lenkradwinkel + Fahrzeugtempo ×4 Räder, Sensortyp 14) | [wunschliste-umsetzung-20261209.md](wunschliste-umsetzung-20261209.md), ACP `features/aa-rc/rc63-aa7h/README-DE.md` | Fahrt: gps.log `P type=14`, carsens.log `D`, Vorzeichen (sonst dr=2), Tunnel |
| aa-proxy-Übernahme | wartet auf Daniel | `analysis/aa-proxy-export-befund.md` | `config.toml` + `sdr-ui-overrides.toml` von Daniel |
| aa-proxy abspecken, Einstellungen in AppConnect+, Dongle-Latenz (Evaluierung 08.12.) | Evaluierung fertig, wartet auf Daniels Messungen M0–M2 | `docs/android-auto/aa-proxy-fork-evaluierung.md` | M0: `iw dev wlan0 info` + `station dump` unter AA (20 MHz bestätigen); M1: hostapd 80 MHz + SGI + DTIM 1 im Overlay; M2: `usb_gadget_write_transfer_bytes=16384`; je Fahrt `jitter=1`. Auf Anweisung: buildroot A1 (ohne WASM/OpenSSL) + A2 (wican/obd raus) + Patch 0003 Kanalbreite; App B1 (Dongle-Seite über Rückwärtsbrücke 9999) mit der nächsten befohlenen APK. H5 (IP_TOS EF) gestrichen |
| Dongle-Image als drittes Produkt (Release-Workflow, Kanäle dev/stabil, Anzeige/Flash in der App) | **Workflow fertig** (ACP main bd0b070: Submodul dongle/buildroot, build-dongle.yml, release-kanal.yml kennt dongle-*); **Release dongle-1-20261209 (dev) LIVE** (Run 48409858983, .swu 35,4 MB, sha256 ecfd8b8c…), wartet auf Einspielen + Test | `docs/android-auto/update-kanal-stabil-dev.md` Abschnitt Drittes Produkt | App-Thread: Dongle-Updates anzeigen + flashen (nächste App-Version nach 1.0.48); Entschlacken/App-Steuerung evaluiert Thread „Dongle-Image ausreizen und über App steuern“ |
| Dongle Update aus der App, A/B-Status und Rückfall (ab-boot Startwächter mit Watchdog, panic=5, bootlimit 3, /ab.json, App 1.0.52 zeigt Partitionen) | **gesammelt für Dongle-4/App 1.0.52, nicht gebaut** (buildroot cd45668, ACP 3a32eef); Flash-Weg gegen echtes swupdate 2025.05 getestet, ab-boot Hosttest 20/20 | `docs/android-auto/dongle-ab-update-rueckfall.md` | Gerätetest (Abschnitt 6); Mainline-Kernel braucht panic=5, rootwait=15, mmc0-Alias |
| Dongle abspecken + Dongle-Modus (Feature-Schalter media/overlay/companion-bt/web-ui/bt-audio, schlanke Einstellungs- und Update-Seite, dongle_mode repariert und cs317-Standard) | **gesammelt für Dongle-4, nicht gebaut** (buildroot 96e478b, ACP 1619b7e); Upstream-PRs vorgemerkt, nicht geöffnet: **Namensprüfung dongle_mode als eigene minimale PR** (Daniel 10.12., Patch `docs/android-auto/upstream-pr/aa-proxy-rs-dongle_mode-own-alias.patch`), 0012–0014 Feature-Schalter, 0015-Rest (BLE/Schleife/Rückfall) | `docs/android-auto/dongle-abspecken-dongle-modus.md` | Dongle-4 auf Daniels Bauauftrag; Pixel neu koppeln (AndroidAuto-Dongle-…), Startzeit mit/ohne dongle_mode messen; Notfall-Flash über :8080 prüfen |
| Dongle 80-MHz-Kanal: aa-proxy-rs-Patch 0002 `wifi_channel_width` + CS317-Template (DTIM 1, hostapd-start mit 20-MHz-Rückfall) | **Test 09.12. 08:37: 80 MHz kommt nicht hoch**, hostapd-start fiel auf 20 MHz (Kanal 36) zurück; Treiber setzt Land CN/38 mit eingebauter CLM von 2014. hostapd-start v2 (buildroot main 49e006e, nicht gebaut): Fehler ins Syslog + 40-MHz-Stufe. **gebaut 08.12.** (buildroot-Lauf 48037436747 grün, main f108d9d, Artefakt aaw1-cs317-swu, sha256 f4b38703…), wartet auf Einspielen + Test; **Upstream-PR an aa-proxy-rs vorgemerkt** (noch nicht geöffnet) | `docs/android-auto/aa-proxy-fork-evaluierung.md` Abschnitt 5; buildroot `external/package/aa-proxy-rs/0002-*.patch`, `external/board/aaw1-cs317/rootfs_overlay` | Daniel spielt das .swu ein (nur auf seine Anweisung), prüft `logread \| grep hostapd-start`, `iw dev wlan0 info` (80 MHz), Fahrt mit `jitter=1`. Bewährt → PR 0002 an aa-proxy/aa-proxy-rs + Template-PR an aa-proxy/buildroot |
| Dongle-Ländercode CN/38 → US/0 (bcmdhd `config.txt`, Ursache für den 20-MHz-Rückfall vom 09.12.) | **gebaut 09.12.** (buildroot-Lauf 48258670642 grün, main 953007b, Artefakt aaw1-cs317-swu, sha256 31a31f0f…, inkl. hostapd-start v2), wartet auf Einspielen; **zusammen mit dem 80-MHz-Patch als Upstream-PR vorgemerkt** (aa-proxy-rs 0002 + aa-proxy/buildroot CS317), nicht geöffnet | `docs/android-auto/aa-proxy-fork-evaluierung.md` Abschnitt 6 | Daniel spielt die .swu ein; `logread \| grep hostapd-start`: `Country code: US (US/0)` + `vht_oper_chwidth=1`; sonst Fehlerzeilen/Kanalflags auswerten |
| Bild-/Tonaussetzer mit Dongle-5 (11.12.): AP auf 2,4 GHz Kanal 6 statt 5 GHz, weil /data (ext4 ORPHAN_PRESENT vom Mainline-Kernel) unter 4.19 nicht einhängbar war und aa-proxy-rs das Band vor dem WLAN-Firmwarestart erkannte | **Ursache belegt** (Bildverspätung p99 34 ms mit Dongle-4 gegen 876 ms mit Dongle-5, Ping Median 5 gegen 20 ms, Spitzen 1,3 s); **Fixes gesammelt für Dongle-6, nicht gebaut**: userdata-fsfix (buildroot b7ec058), band/channel/wifi_version fest 5 GHz + Tune S38 v7 + bootdiag-Abschnitt (buildroot 15d5875) | [test-20261211-0803](../fahrten-auswertung/test-20261211-0803-auswertung.md) | Dongle-6 bauen (nur auf Daniels Wort), danach Fahrt: bootdiag „/data und WLAN-Band“ muss /data eingehängt und hw_mode=a/channel=36 zeigen; bis dahin Band in Weboberfläche/App auf 5 GHz stellen |
| Dongle-Optimierungspaket: USB-Transfer 16 KiB (einmalig per S92aa-proxy-tune), aa-proxy nice -10, aa-proxy-rs ohne WASM/OpenSSL, wican/obd raus | **gebaut 09.12.** (buildroot-Lauf 48393565439 grün, Artefakt aaw1-cs317-swu, sha256 91b80648…, aa-proxy-rs 20,7 statt 32,3 MB, .swu 35,4 statt 43,4 MB; auf US/0 + 80 MHz), wartet auf Einspielen; zusammen mit US/80 MHz vorgemerkt; Gerätetest von US/80 MHz steht noch aus | `docs/android-auto/aa-proxy-fork-evaluierung.md` Abschnitt 7 | Daniel spielt ein: `logread \| grep -E "cs317-tune\|hostapd-start"`, AA startet? Fahrt mit `jitter=1`. Bei AA-Problemen `usb_gadget_write_transfer_bytes=0` in der Web-UI |
| Dongle-Boot und AA-Verbindung beschleunigen, Kernel-Bewertung (10.12.) | **Stufe 1 umgesetzt, für Dongle-4 gesammelt, nicht gebaut** (buildroot main 8d60bf3): hostapd-start v3 (100 ms, Fail-fast, Breiten-Cache) im Hintergrund + Gate in aa-proxy-rs 0022, aa-proxy S45/dnsmasq S41/cpuidle S12, quiet, Kernel ohne Kamera/DRM/MPP/Ton/SFC, S44 Tune v4 (BT-Connect 6 s/2 s statt 20 s/15 s), keine eMMC-Schreibzugriffe pro Boot (0021), S11wlanprio (dhd-Threads SCHED_FIFO), Boot-Diagnose nur RAM/dev (0020 `GET /bootdiag`, App 1.0.52 holt sie pro AA-Sitzung, Export `dongle/`). Kernel: 🟢 BSP 4.19 behalten, 🟡 Mainline 6.18 LTS nur als Versuchszweig mit UART, 🔴 BSP 5.10/6.1 (gibt es für RV1109 nicht), RT bringt hier kaum etwas | [dongle-boot-kernel.md](dongle-boot-kernel.md) | Nach Dongle-4-Bau und Einspielen: Bootbericht aus dem App-Export auswerten, dann Stufe 2 (§4: change_usb_order testen, S10 entkoppeln, initcall_debug); Kernel-Versuchszweig nur auf Daniels Entscheidung |
| Dongle-Modus als Standard + Bluetooth-Schnellverbindung (11.12.) | **gebaut in buildroot main abf3329, ungeflasht**: S44 Tune v5 (einmalig, Marker `/data/.cs317-tune-v5`) setzt `dongle_mode = true`, entfernt `btalias` nur ohne Präfix `AndroidAuto-`; eigene `/etc/bluetooth/main.conf` mit `FastConnectable = true`. Handy muss einmal neu gekoppelt werden | `external/board/aaw1-cs317/rootfs_overlay/etc/init.d/S44aa-proxy-tune`, `.../etc/bluetooth/main.conf` | Owner: Dongle-Image pflegen. Mit dem nächsten Dongle-Bau testen (Handy neu koppeln, AA-Start messen). ACP-Submodul-Bump zusammen mit dem Abspeck-Thread |
| Dongle-Boot Stufe 2 (nach Dongle-4-Bootbericht) (11.12.) | **offen, wartet auf Dongle-4-Bau und App-Export** mit `dongle/bootdiag-*.txt` | [dongle-boot-kernel.md](dongle-boot-kernel.md) §4 | Owner: Dongle-Image pflegen. Auswertung des Berichts, danach `change_usb_order=true` testen, S10 brcm_patchram entkoppeln, `initcall_debug` einmalig im Dev-Bau |
| Mainline-Kernel 7.3.8 für CS317 (10.12.) | **ML-1 auf dem Gerät: Kernel startet, aa-proxy-rs kommt nicht über die BT-Einrichtung hinaus, A/B-Rückfall auf Dongle-4 hat gegriffen, Ursache unbekannt (pstore durch Stromausfall leer). ML-2 = Debug-Image mit Boot-Log auf /data/ml-debug, Import unter 4.19 in den Log-Download (buildroot 8e034cd, Release dongle-ml-2-20261211, Run 48668745777).** Vorher: Prüfbauten grün (PREEMPT und PREEMPT_RT), buildroot main cdb0423. Rückfall belegt per U-Boot-Sandbox (8/8) und Ablaufsimulation 4.19↔Mainline (23/23), Watchdog schon in boot.scr im Probestart; App 1.0.52 Liste „Test-Kernel“ (dongle-ml-*). Daniel 10.12.: Produktion bleibt BSP 4.19, Mainline parallel („solange man mit reflash zurück kommt“). buildroot Branch `kernel-mainline`, Board `aaw1-cs317-mainline`: Linux 7.3.8 + OpenWrt 170/171/174 + eigene Patches CLK_32K_IOE, brcmfmac `idletime`, hci_bcm `bcm_bdaddr`, Board-DTS (OPP 1512 MHz @ 800 mV, max 950 mV, SDIO 200 MHz SDR104, ccode-map US/0), schlanke Config (PREEMPT, RT-Variante), brcmfmac/hci_uart als Module, Cypress-FW+CLM. Rückfall ohne UART: rootwait=15, panic=5, ab-boot Zusatzprüfung (AP/UDC/hci0) + Fehler-Hook nach pstore, S02pstore holt Logs nach Rückfall (auch unter 4.19). Workflow ACP `build-dongle-mainline.yml` (Prüfbau ohne Release; Release `dongle-ml-<n>` nur auf Daniels Wort) | [dongle-kernel-mainline.md](dongle-kernel-mainline.md) §10, buildroot `external/board/aaw1-cs317-mainline/README.md` | ML-2 geflasht (11.12.), bootete nicht, Rückfall ok; offen: ML-2-Logs (Zeile darunter), Bootfehler analysieren, ML-3; danach (SDIO-Takt, AP-Breite, Spannung per regulator_summary); P7 brcmfmac-DPC als RT-Worker; PREEMPT vs. RT per latency_stats |
| **AUFGABE Daniel: ML-2-Logs per SSH sichern (ro-Mount), danach Analyse ML-2-Bootfehler** (11.12.) | **ERLEDIGT/ersetzt (11.12. 10:00): ML-2 lief auf Slot 1 (Daniel 09:12), hat aber nie ab-boot/S00 ausgeführt, deshalb kein ml-debug. Zwei Fehler gefunden: (1) CONFIG_COMPAT_32BIT_TIME fehlte (ML-1 und ML-2, buildroot 79ad957, §10.5g); (2) Rootfs von ML-2 ohne /proc, /sys, /mnt, /opt, /media, dev/pts, dev/shm (Bau auf dem eigenen Runner verliert leere Verzeichnisse, §10.5h): BusyBox-init/rcS bricht ab, kein S-Skript läuft. Fix buildroot df4b915 (Overlay-Mountpunkte + Image-Check in post-image.sh), beides in QEMU belegt, ML-3 gesammelt, nicht gebaut.** Von Daniel nichts mehr nötig. 4.19 hängt /data (mmcblk0p3) nicht rw ein (ORPHAN_PRESENT, Fix userdata-fsfix b7ec058/c844ff0 für Dongle-6/ML-3) | [dongle-kernel-mainline.md](dongle-kernel-mainline.md) §10.5e–h | Thread Mainline-Kernel: ML-3 nur auf Daniels Wort bauen; Infra-Thread: warum verliert /cache-output leere Verzeichnisse? |
| Decoder-Latenz im Radio (IVA-HD/MCP) | **erledigt, am Gerät bestätigt 10.12.**: mcpfast v3 (seit SD-74, IECR vor der Abfrage + Runden) – dec Mittel ≈ 3,44 ms statt 6,7 ms, Sitzungs-Maxima 7/9/30 ms statt 75/148 ms (SD-76, Logs 10.12. 09:06) | [decoder-latenz-iva-hd.md](decoder-latenz-iva-hd.md) §11/§12, `docs/fahrten-auswertung/test-20261210-0906-auswertung.md` §3.2 | – (optional: IVA-HD-Takt lesen M2; MCP_LOG bringt wegen Blockpufferung nichts) |
| Latenz der gesamten AA-Kette (Handy, WLAN, Dongle, USB, Radio) | **M1 gemessen 10.12.** (SD-76/RC64, Dongle-2): Ping Radio↔Handy k=2 Median 6 ms (p99 16), k=1 bei ruhigem Bild 8 ms → Handy-WLAN-Stromsparen **widerlegt**, Transport hin+zurück ≈ 6 ms; Rest der Antwortzeit (Tipp-Ende → erstes Bewegungsbild Median 189 ms) entsteht im Handy. Offen nur noch M4/M5 | [latenz-gesamtkette.md](latenz-gesamtkette.md), `docs/werkzeuge-re/latenz/kette_eval.py`, ACP `features/aa-rc/rc64-aa7i` | Gemessen (Logs 09.12.): Verspätung der Bilder Median 13 / p90 23 / p99 39 ms, Bildgröße fast ohne Einfluss, 40 % der Bilder im 30er-Takt aus der Quelle (nicht Transport, nicht Kreditfenster), Radio-Seite ausgereizt (USB-Empfang ohne Wartepunkt). „75 ms bei ruhigem Bild“ ist wegen der 100-ms-Wiederholbilder keine belastbare Antwortzeit; Handy-WLAN-Stromsparen unbelegt. Offen: M1–M3 (plat k=1/k=2 mit altem Dongle, neuem Dongle-Image, keepawake), M4 Zeitlupen-Kamera Ende zu Ende und Kabel-Gegenprobe, M5 Handy-Einstellungen P1–P4 (WLAN-Scandrosselung, Display an/aus, Wärme, Maps gegen andere App). Verworfen: credits 8, Ack vor Decode, USB ohne Pipe. Dongle-Hebel D1–D5 beim Thread „Dongle-Image ausreizen“ (Quickack zur Aufnahme empfohlen). |
| OSM-Tempolimit stabiler (Kachel-Cache, Server-Rotation, Backoff) | App-Punkt gesammelt (05.12.) | `analysis/aa-proxy-export-befund.md` App-Punkt 2 | nächste angeordnete App-Version |
| App→Dongle-Link: App erreicht /ws nie (Dongle-Netz gehört Gearhead) | App-Punkt gesammelt (05.12.) | `analysis/aa-proxy-export-befund.md` Nachtrag 16:48 | Nächste angeordnete App-Version: Listener 9998 (reverse bridge), Konflikt Companion-App |
| Video während der Fahrt (vim=) im Radio statt Dongle `video_in_motion` | gebaut, in Warteschlange (05.12.) | `release/rc54-aa6y`, RC54-AA6Y, Thread „aa-proxy-Hacks ins Radio übernehmen“ | Emulator OK. Mit dem nächsten befohlenen Bau aufs Image (vim=2 Standard, GEM „AA 6.x GPS und Karte“). Daniel: am Dongle video_in_motion aus, dann in Fahrt testen; reicht vim=2 nicht, vim=3 |
| Radio in AA (radio=2) | ruht | RC34 | Handy öffnet Kanal 12, sendet nichts; erst wieder bei Handy-Update |
| USB/SD-Medien in AA (cmedia) | ruht | RC33 | wie Radio |
| Telefonie über AA-Protokoll | wartet auf Test | aa6-wishlist | Testoption Standard aus |
| Navigation im Kombi | erledigt (Pfeile, dir_cw=0) | #5, PR #42 (gemergt) | Nachlauf/Kreisverkehr siehe C |
| Titel/Interpret/Album in der MFA | erledigt | #4, #9, PR #52 (gemergt) | Cover im Kombi unmöglich (analoges Kombi) |
| Media Browser / Benachrichtigungen / Native LocalMedia | Benachrichtigungen + Playlist über App/aanotif gebaut (09.12.), AA-Protokolldienste nicht genutzt (Handy bedient sie nicht); LocalMedia offen | #11, #15, #36, [wunschliste-umsetzung-20261209.md](wunschliste-umsetzung-20261209.md) | – |
| Dynamische DPI/Insets/Themes | erledigt (ui=1, ui_upd) | #12 | – |
| Autostart / Cold-Boot-Autoconnect | wartet | #2 | intermittierend, keine neuen Daten |
| Erledigt/verworfen ohne offene Schritte | – | – | Protokoll 1.7/6.2 (#37, #43), Phone Status (#41), private Apps (#48), Tastaturgröße (verworfen), Annäherungssensor (verworfen), Wireless AA nativ (verworfen, #51/#71), Hardgrenzen (>800×480, Kombi als Display, Touchpad, AP-Dateien) |

## C. MFA, Fahrzeugwerte, HMI-Erweiterung, App

| Thema | Status | Verweis | Nächster Schritt |
|---|---|---|---|
| VW-Soundmenü in Android Auto (Lautstärken, Dynaudio Klangcharakter/-fokus, Touchton, Navi-Ansagen bei Telefonat) | v1 gebaut 08.12. (aasound + App 1.0.43); v2 09.12.: SOUND-Taste öffnet AA-Seite (aakeys v4.2), neue AA-Seiten mit Bildern, Handy-Tab Sound -> App 1.0.45 + SD-70 (dev); nicht am Radio getestet | [docs/radio-hmi/vw-soundmenue.md](../radio-hmi/vw-soundmenue.md), ACP features/aa-hmi-ext/src/aasound, app car/SoundScreens.kt | Test: SOUND-Taste kurz/lang, Tab Sound am Handy, Kachel „Sound“ in AA, Werte erscheinen? Ändern wirkt und VW-Menü zeigt es? Danach optional mehr EQ-Bänder (DSISound setEqualizer, Verstärker prüfen) |
| AA-Dashboard „AC+ Dashboard“ modern (Kopfzeile mit Zusatzwerten, Karten mit Icon/Spitze/Trend, gleitende Seitenwechsel, mitzählende Werte, Diagnose-Seite mit Link/Tunnel/Dongle-Latenz/SD/RC/OBD/App) | gebaut 10.12. (App 1.0.52 gesammelt, Prüfbau app-dev grün, auf ACP main 0737ac8, Vorschaubilder per Robolectric), wartet auf APK-Bau und Test im Auto | [aa-dashboard-modern.md](aa-dashboard-modern.md), ACP `app/dashboard-modern`, Workflow `dash-preview.yml` | Im Auto prüfen: Lesbarkeit der Kopf-Chips und Infozeile bei dpi 120, Gleiten flüssig (60 B/s), Diagnose-Seite Latenzwerte (nur Dev-Dongle mit latency_stats); Schalter in Cockpit | Owner: „SD-Paket, Radio und App pflegen“.
| Offene Freigabe: App 1.0.52 (gesammelt, Prüfbau grün) bauen | wartet auf Daniels Bau-Anweisung | ACP main 79c0336 | Owner: „SD-Paket, Radio und App pflegen“. Nur auf Anweisung bauen |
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
| WLAN ohne Zündung (#49) | neu gebaut 03.12., am Radio offen | #49 | wlanhold v2 im gesamttest (Schalter WLAN_NO_IGNITION an): Klemme S in PhoneServer-DATEN gehalten statt Code-Patch (der scheiterte mit „Server fault on msg pass“). Daniel 03.12.: muss jetzt gelöst werden |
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
