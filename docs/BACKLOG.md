# Backlog (zentral, Projekt MIB2)

Einziges Backlog im Repo. Andere Backlog-Dateien verweisen hierher.
Zusammengeführt am 11.12.2026 aus: docs/firmware-system, docs/fahrten-auswertung, docs/hardware, docs/android-auto, docs/kombi-vze-mfa, docs/projektstand (je BACKLOG.md). Zeilen sind dedupliziert (jede eindeutige Zeile einmal, Reihenfolge: neueste Quelle zuerst).

Owner-Zuordnung (Abschnitte unten):
- Firmware/Hardware/Android Auto/Fahrten/Projektstand allgemein: bestehende Themen-Owner, siehe Zeilen.
- VZE / Tempolimit im Kombi: geparkt (VZE). Owner-Thread existiert nicht mehr (kein RE-Zugriff).
- Übergabe SD/Radio/App: SD-Paket, Radio und App pflegen.

---

## Zusammengeführter Stand (alle Quellen)

# Backlog: alle Themen des Projekts

Stand 02.12.2026, 10:10 (MEZ). **Feste Regel (Daniel, 02.12.):** Alles wird im Repo dokumentiert,
damit nichts verloren geht. Jedes neue Thema, jeder Statuswechsel und jede Entscheidung kommt
hier in dieselbe Zeile. Einstieg für Varianten und Branches: [`OVERVIEW.md`](OVERVIEW.md).

Status: **läuft** · **wartet auf Test** (Daniel am Radio) · **zurückgestellt** (bis Datum) ·
**verworfen** · **erledigt**. Nummern mit # sind GitHub-Issues/PRs in diesem Repo.

## A. Android Auto: Stabilität und Leistung

| Thema | Status | Verweis | Nächster Schritt |
|---|---|---|---|
| 60 fps, vsync 0, 3 Puffer, Prio 21 (RC17) | erledigt | #29, RC17 | Basis aller Varianten |
| Zero-Copy copy=4, Absturz bei Navigation (#26) | wartet auf Test | #26, RC19/RC24 | Fahrt 01.12. 12 min stabil; bleibt laut Daniel im Test-Image aktiv. Weitere Fahrten mit crash.log beobachten, dann #26 schließen |
| Touch-Latenz im VW-Menü bei AA im Hintergrund | läuft | #30, Thread „Touch-Latenz", hmilat-Fix 7a6911a | hmilat-Daten aus der nächsten Fahrt lesen (bisher keine Messwerte) |
| Touch-Latenz in Android Auto (Evaluierung 08.12.) | **H0 gemessen 09.12.**: Radio-Anteil ≈ 2–4 ms (G→P 1 ms, P→reportTouch 1 ms), Antwortbild median 75 ms nach Bewegung (Handy+Dongle). H1 wirkungslos (ABT antwortete 101–108 nicht) → aatouch-Fix in ACP main e395efd, SD-71 | docs/android-auto/touch-latenz-aa.md §7, docs/fahrten-auswertung/test-20261209-0809-auswertung.md §5 | H2–H4 lohnen nicht; **10.12. (SD-76): H1 weiter wirkungslos** (aatouch.log „no ABT answer for 102/105“), Fix nötig (Thread „Gesamte AA-Kette“); WLAN-Doze des Handys **widerlegt** (Ping median 6 ms, ruhig 8 ms), keepawake unnötig |
| AA-Absturz nach Sitzungsende durch AA-Radio (09.12. 08:01, RC61) | **behoben in RC62-AA7G** (ACP main e395efd, Emulator + Actions grün, sha 2911ec09…), RC62 Standard/RC61 Rückfall, kommt mit SD-71 **SD-71 gebaut 09.12.** (dev, zip 14618b52); SD-72 enthält RC62 ebenfalls. | docs/fahrten-auswertung/test-20261209-0809-auswertung.md §2 | Gerätetest |
| App-Paketliste falsch sortiert (SD-68 vor SD-70), Update-Prüfung hätte älteres Paket angeboten; MEDIA-Taste öffnet Launcher statt AA-Hauptbildschirm | **behoben** in App 1.0.46 (eigene Sortierung) und SD-72 (aakeys `x:1 = screen+aa:3+aa:4`), ungetestet | docs/fahrten-auswertung/test-20261209-0837-auswertung.md §2, §4 | Gerätetest: Paketliste neueste zuerst; MEDIA aus VW-Menü zeigt AA-Hauptbildschirm |
| Logs 10.12. 09:06 (SD-76/RC64, App 1.0.51, Dongle-2, Pixel Stock): Tasten SOUND/CAR/SETUP am Radio ok (KEY_SET 7 bestätigt), am Handy verspätet/verloren; aa=0 bei laufendem AA; 6× READ pro kleiner Datei; aaapp-cmd-Race; Tempolimit flackert im Stand; boot.sh „Kuenftige“; Dongle-Einstellungen 80 MHz → 44 s AA-Ausfall; mcpfast v3 ohne Spitzen; Doze widerlegt | ausgewertet; selbst behoben: boot.sh-Kommentar + GpsStale (ACP main a03ded5, nicht gebaut); Rest an zuständige Threads | docs/fahrten-auswertung/test-20261210-0906-auswertung.md | App 1.0.52 + SD-77 (+ Dongle-3/4) bauen, wenn Daniel es anordnet; Gerätetest Tasten nach Verbindungs-Fix |
| Offene Punkte Sound-Taste/CAR/SETUP (Thread „Sound-Menü in Android Auto integrieren“ übergeben 11.12.) | Owner: SD-Paket, Radio und App pflegen. (a) SOUND-Taste 13:86 öffnet die App-Seite Sound nicht zuverlässig: Ursache offen (altes HMI-Jar, App-Verbindung oder Dongle-2/Stock-Android); Logs fehlen (aakeys.log, hmi-ext.log, boot.log, handy/debug.log). (b) SETUP-Taste (KEY_SET 7) hat keine aakeys-Regel, öffnet daher weiter die VW-Systemeinstellungen; CAR-Taste (6) = AA-Fahrzeugeinstellungen (SD-76 `x:6 = setup`). Frage an Daniel: SETUP belegen ja/nein, und auf welche AA-Seite. (c) Schreibpfad aasound (snd set) am Radio noch ungetestet. | offen, wartet auf Logs von Daniel | docs/projektstand/BACKLOG.md (diese Zeile), sd-karte/mods/config/aakeys.cfg | Logs schicken; Entscheidung SETUP-Belegung; danach Fix sammeln für den nächsten Bau (nicht sofort bauen) |
| Logs 09.12. 08:09 (SD-68): mcpfast 6,7→3,5 ms bestätigt, vkeep inkl. Rückwärtsgang bestätigt, WLAN_AUTO bestätigt, mcp.sh-Status- und wlan.sh-Fix | ausgewertet, Fixes in ACP main e395efd (SD-71, noch nicht gebaut) | docs/fahrten-auswertung/test-20261209-0809-auswertung.md | SD-71 bauen, wenn Daniel es anordnet; erstes IDR-Bild 75–146 ms: Ursache gefunden, Fix mcpfast v3 auf ACP main (nicht gebaut, siehe android-auto/BACKLOG); offen: MCP-Logger gepuffert |
| CPU-Kern-Aufteilung (AA auf einem A15, HMI+Touch auf dem anderen, schaltbar) | läuft, für **heute Abend** zugesagt | #32, Thread „Touch-Latenz" | Bauen und als Schalter ins gesamttest |
| Absturz 19:04 (RC28 + 6.2 + afocus=2) | erledigt (Ursache afocus=2) | RC26 | afocus=2 nicht mehr verwenden |
| Codecs H.265/VP9/AV1 | wartet auf Test | #27, PR #68, `tools/vbench` | vbench.log im Stand (Motor aus) vom Radio holen; danach Codec-Probe |
| Audio-/Video-Sync | zurückgestellt (ohne Datum) | #33 | – |
| Audioqualität AA (Ansagen 48 kHz, Medien) | läuft | RC31 `guid48`, **Auftrag 01.12. offen** | Nach Fahrt 02.12. bewerten: Ansagen hörbar besser? Medien-Rate/Bitrate prüfen |
| Logs der übrigen Funktionen auswerten (gps, bt, media, nav, cmedia, radio, aa6, btpers, crash) | läuft, **Auftrag 01.12. liegengeblieben** | `/mnt/project-files/sd-write/logs-*` | Logs der Fahrt 02.12. vollständig auswerten und Befund je Log hier eintragen |

## B. Android Auto: Funktionen und Protokoll 6.x

| Protokoll 1.7 / 6.2 (Libs .v61/.v62, `AA_PROTO=62`) | erledigt | #37, PR #43 | – |
| 6.x-Module RC31–RC38 (Touch-Cancel, Insets/Theme, Material You, 48 kHz, Akku, ByeBye, Radio, Car-Media, 0x8011) | wartet auf Test | PR #70, Branch `xrcoa7`, Thread „Testkarte für morgen gegenprüfen" | Fahrt-Logs 02.12. (aatrace, aa6, radio, cmedia) auswerten |
| Volles AA-6.x-Feature-Set (Daniel 02.12. 09:59, ersetzt die Wunschliste von 07:11) | läuft | `docs-aa6/aa6-roadmap-vollausbau.md` (Branch `xrcoa7`), Thread „Testkarte für morgen gegenprüfen" | RC38 auf die Karte, Fahrt-Trace auswerten, dann RC39 |
| RC37 | gebaut | Branch `xrcoa7` | CAN_PLAY_NATIVE_MEDIA_DURING_VR (Wunsch 4) |
| RC38-AA6G | wartet auf Test | `/mnt/project-files/sd-write/20261202-0811` | GPS-Rate, Vorhalt, Navi-Taste |
| RC39: Stufe 1 komplett | geplant | Roadmap Stufe 1 | ui_hide (Uhr/Signal/Akku, Schalter), Ränder/Theme sichtbar (13), UpdateUiConfigRequest 0x8009, CallAvailabilityStatus (24), ServiceDiscoveryUpdate (26), Diagnose-Klartext (0x800B/0x8013/0x8015), **Kompass** aus GPS-Kurs, Audio-Geräte-Logger (/dev/snd) |
| RC40: Sensoren aus der HMI-Erweiterung | läuft (Radio-Seite fertig) | Jar-Seite: aacar `feed`, cfc83b0 auf `n7xiz0` | aacar schreibt jede Sekunde `/ramdisk/sdmods/aa_car` (pbrake, range_km, temp_c10, light, odo_km falls abonniert; rpm/steer_deg10/wheel_* nur bei ViewOption normal). fuel_pct und Türen liefert DSI auf dem Radio nicht. Offen: RC40-Blob im AndroidAuto, Test |
| Wunschliste 1/2/5/6/12 (Benachrichtigungen, Playlist, Systemton-Kanal, Piep, Koppelnavigation) | gebaut 09.12. (Dev, ungetestet): App 1.0.48 (inkl. F7 App-Auswahl) + HMI aanotif + aatouch beep; RC63-AA7H dr=1 + sysaudio=1 | `android-auto/wunschliste-umsetzung-20261209.md` | Test mit nächstem befohlenen Bau; Fragen F1–F7 |
| RC43+: Audio | geplant | Roadmap Stufe 4 | Systemtöne in den Ansage-Strom mischen (Weg A), Telefonie-Kanal über AA; kein neuer AudioManager (AP-Schutz) |
| aa-proxy-Übernahme | wartet auf Daniel | Roadmap Stufe 5 | Config-Export von Daniel, dann Proxy auf Durchreichen |
| Anzeigename „Golf" (16), Ping/Timeout für aa-proxy (17) | geplant | Wunschliste 07:11 | kleine Dienstlisten-Punkte, mit RC39 |
| Hart unmöglich: >800×480/Hochformat, H.265/VP9/AV1 in Hardware, Kombi als Display, Touchpad, Wireless AA direkt, AP-Dateien/AudioManager | verworfen | Roadmap Abschnitt 3 | – |
| Radio in AA (Senderliste, Senderwahl → VW-Tuner über aaradio) | wartet auf Test | RC34, HMI-Jar czywk7 d04fb35 | radio.log: öffnet das Handy den Kanal? Bisher keine Nachrichten vom Handy |
| USB/SD-Medien in AA | läuft | RC33 `cmedia=1` (nur Mitschnitt) | Nachrichten aus cmedia.log, dann Antworten bauen |
| Telefonie über AA-Protokoll (Telephony-Sink + AA-Mikrofon) | wartet auf Test | aa6-wishlist, Testoption Standard AUS | aatrace.log vom Testtelefonat 02.12. lesen |
| Navigation im Kombi (AA-Pfeile, Entfernung) | wartet auf Test | #5, PR #42, RC30, aanav | dir_cw=0 Standard (39b44b8). Kreisel ohne Winkel: Ausfahrt*90 (19dac6e). Test `leave=1`: nach Zielende 2 s Navi aus, damit das Kombi die Navi-Seite verlässt (06c53fd). Daniel: wohin springt das Kombi? |
| Titel/Interpret/Cover in der VW-Anzeige | erledigt (Titel/Album/Interpret in MFA) | #4, #9, PR #52 | Cover im Radio-Display offen |
| Phone Status | erledigt (Decoder/Trace) | #10, PR #41 | – |
| Media Browser | über App gelöst (Playlist, 09.12.) | #11 | siehe Wunschliste-Zeile |
| Benachrichtigungen | über App gelöst (09.12.) | #15 | siehe Wunschliste-Zeile |
| Dynamische DPI/Insets/Themes | läuft | #12, RC31 `ui=` | Wunsch 13 |
| Zusätzliche Displays / Cluster-Projektion | zurückgestellt | #13 | Kombi ist analog mit MFA, nur Text |
| Native LocalMedia | offen | #36 | über cmedia |
| Autostart / Cold-Boot-Autoconnect | wartet | #2 | intermittierend, keine neuen Daten |
| Private Apps (DHU-Kennung) | erledigt | PR #48 | – |
| AA-Tastaturgröße | verworfen (nur über dpi) | Branch `brde42` | – |
| Annäherungssensor | verworfen (nicht im Protokoll) | PR #62 | – |
| Wireless AA nativ | verworfen 30.11. | PR #51, PR #71 | aa-proxy bleibt |

## C. MFA, Fahrzeugwerte, HMI-Erweiterung

| VW-Soundmenü in Android Auto (Lautstärken, Dynaudio Klangcharakter/-fokus, Touchton, Navi-Ansagen bei Telefonat) | v1 gebaut 08.12. (aasound + App 1.0.43); v2 09.12.: SOUND-Taste öffnet AA-Seite (aakeys v4.2), neue AA-Seiten mit Bildern, Handy-Tab Sound -> App 1.0.45 + SD-70 (dev); nicht am Radio getestet | [docs/radio-hmi/vw-soundmenue.md](../radio-hmi/vw-soundmenue.md), ACP features/aa-hmi-ext/src/aasound, app car/SoundScreens.kt | **09.12. abends geprüft:** Schreibweg nie getestet, nicht defekt: Logs 08:09/08:37 enthalten nur `snd get`, nie einen Setzbefehl (App hat nichts gesendet); Strecke für get/set identisch. Test: SOUND-Taste kurz/lang, Tab Sound am Handy, Kachel „Sound“ in AA, Werte erscheinen? **Einen Regler bewegen**, wirkt es und zeigt das VW-Menü es? Danach optional mehr EQ-Bänder (DSISound setEqualizer, Verstärker prüfen) |
| VW-Fahrzeugmenü (CAR → Einstellungen) als eigene AA-App „Fahrzeug-Einstellungen“ (Daniel 09.12. 21:01) | gebaut 09.12. (Quellen): HMI-Komponente aasetup + aaapp v6 + GEM-Seite „AA Fahrzeug-Einstellungen“ + App 1.0.48 (dritter CarAppService), auf ACP main, nicht gebaut (kein SD-/APK-Bau ohne Daniels Anweisung, App-Prüfbau app-dev) | [docs/radio-hmi/vw-fahrzeugmenue.md](../radio-hmi/vw-fahrzeugmenue.md), research/hmi-car/, ACP features/aa-hmi-ext/src/aasetup, app car/SetupScreens.kt | Test nach nächstem Dev-Bau: erscheint „Fahrzeug-Einstellungen“ im AA-Launcher, welche Gruppen/Punkte zeigt sie, wirkt ein Schalter (z. B. Tagfahrlicht, Spiegel anklappen) und zeigt das VW-Menü es? Logzeilen `aasetup`/`aaapp cmd car`. Nachtrag 09.12. abends nach Daniels Antworten (alle 5 umgesetzt, auf main, für Sammelbau 23 Uhr): aasetup v2 mit Radio-SETUP (Anzeige), Uhrzeit/Datum, Einheiten, Öl-Reset, Werkseinstellungen; aakeys v4.3 CAR-Taste x:6 = setup (Code 6 aus VW-Konstanten, im aakeys.log bestätigen); Kachel „Fahrzeug“ in AppConnect+. Test: CAR kurz/lang, Uhrzeit +/−, Einheit umschalten, Sound-Regler bewegen Nachtrag 10.12. mittags: Tasten öffnen die App jetzt OHNE vorherigen Handstart (aakeys v4.5 tippt Launcher-Knopf + App-Symbol per postTouchEvent, Positionen gelernt; aaapp v9 `sess`; App 1.0.52 meldet Sitzungen, alle 3 Dienste zählen), [docs/android-auto/aa-app-autostart-tasten.md](../android-auto/aa-app-autostart-tasten.md); Test: App einmal von Hand öffnen (lernen), AA neu verbinden, CAR/SETUP/SOUND ohne Öffnen |
| Bessere Lösung für „Taste öffnet AA-App ohne Sitzung“ (Daniel 10.12. 12:05: „als Task anlegen, bessere Lösung suchen für später“) | zurückgestellt | [docs/android-auto/aa-app-autostart-tasten.md](../android-auto/aa-app-autostart-tasten.md), research/aa-autostart/gearhead-18.3/ | Jetzt: aakeys v4.5 öffnet den Launcher per HOME und tippt das gelernte App-Symbol (empfindlich gegen Umsortieren im Launcher). Später prüfen: (1) App-Key-Override `IConnectionController` Transaktion 9 bzw. Start-Transaktion 7 (Gearhead `sqt`), wer sie aufrufen darf (Signaturprüfung? per Shizuku/adb/Root erreichbar?); (2) Symbol im Launcher-Bild selbst finden statt Position lernen (AA-Video im Radio auswerten oder Launcher-Reihenfolge aus Gearhead-Einstellungen lesen); (3) Gearhead-Flags (Phenotype) für Tasten/Launcher-Ziele; (4) Car-App-Sitzung dauerhaft halten (Pre-Warm-Liste `jwz.K`, Kategorie mit Auto-Bindung); (5) neue AA-Versionen auf Tastencodes für Fremd-Apps prüfen |
| Radio-Tab in AppConnect+ (Daniel 10.12. 00:04: Favoriten bearbeiten, Senderliste, Sender ändern, Frequenz-Schieberegler; 00:07 Erfolgsanzeige mit Rücklesen) | gebaut 10.12. (Quellen): aaradio v4 (rad-Befehle tune/play/pause/fav/pset/pdel/pname/pmove, liest jede Aktion zurück, radio.txt) + aaapp v7 + App-Seite „Radio“ (ui/RadioTab.kt, RadioCtl, RadioModel, Rückmeldung über WriteCheck), Hosttests + JVM-Test grün; Umbenennen/Sortieren der VW-Speicherplätze geht über AmFmPresetApi (Befund s. Doku); Navigation: Seite im Umschalter „Auto“ (Thread Werkzeuge-Tab) | [docs/radio-hmi/vw-radio-favoriten.md](../radio-hmi/vw-radio-favoriten.md), research/hmi-radio/javap/, ACP features/aa-hmi-ext/src/aaradio/App.java, app ui/RadioTab.kt | Test nach nächstem Dev-Bau (SD mit neuem HMI-Jar + App 1.0.50): Sender per Liste/Schieberegler/−+ wechseln (grüne Bestätigung?), kein Sprung ins VW-Radiomenü?, Stern = Favorit gespeichert und im VW-Menü sichtbar?, Platz umbenennen und verschieben, nach Neustart noch so? Logzeilen `aaradio app:` / `aaapp cmd rad` |
| Fahrzeugwerte in der MFA (aacar, Ladedruck usw.) | erledigt | PR #53 | Werteliste im Kombi-Telefonmenü „Calls“ (flach, Temperaturen oben); Telefon-Startseite ÖL/DSG (`phone_dev`/`phone_net`). „Call failed“ beim Anwählen bleibt (stiller Abbruch vom Classifier blockiert, Diff in `/mnt/project-files/aacar/phone-list/`) |
| VZE-Responder auf WeAct CAN485 (Fehlermeldung weg, Platzhalter „kein Schild“, weicht der App aus, OTA per WLAN mit Rollback) | gebaut, wartet auf Board (kommt die Tage) | `docs/kombi-vze-mfa/vze-weact-responder.md`, ACP `firmware/vze-weact/`, Release `fw-vze-weact-*` | Board per USB einmal flashen (`*-komplett-0x0.bin`), Pins im Startlog prüfen, am Stand Testmodus Typ 02–08, Einbau Kl.15 + 120 Ω aus. Offen: Kombi-CAN-Pins (Stromlaufplan), Ruhestrom bei Kl.30. App-Teil „VZE-Modul (WeAct)“ liegt auf main, kommt mit der nächsten angeordneten APK |
| Tempolimit in der MFA per OSM und eigener Android-App | läuft | PR #64, #65, PR #56, Thread „Tempolimit per Handy-App in die MFA" | **Radio-Seite fertig** (`{limapp}` aus `limit.txt`). Offen: App ↔ Radio-Verbindung, Test auf der Fahrt |
| Kommunikation Android-App ↔ Radio (aaappd über WLAN/PAN) | läuft | PR #56, Thread „Tempolimit per Handy-App in die MFA" | Daniel 02.12.: eigener Thread kümmert sich darum, dass die App sicher mit dem Radio spricht |
| AA-Fahrzeug-App (CAR-Menü als AA-App, Logs, Einstellungen) | wartet auf Test | PR #56, APK 0.6 | GPS-Quelle (handy-gps.log vs. gps.log tx=1) aus Fahrt vergleichen |
| Automatische Update-Prüfung (App beim Start, SD-Image bei AA + Tunnel, mit Rückfrage) | wartet auf Test (app-v1.0.37, 06.12. 10:17) | ACP main 6a9478a + b7ae75d, Thread „Update-Prüfung beim App-Start und SD-Image", Doku `wiki/App.md` | In app-v1.0.37 gebaut (Pipeline grün, sha 9136a396). Erst SD-Bauten ab jetzt tragen `Release: <tag>` in VERSION.txt; Karten bis rc59 gelten als „Stand unbekannt“ und bekommen das neueste Image einmal angeboten. Test: App mit altem Stand öffnen, AA + Tunnel verbinden |
| Update-Kanal Stabil/Dev für App und SD-Pakete + ausführlicher Changelog aus den Release-Texten (Daniel 09.12.: „Dev-Update gehört zur Dev-App, bis ich sage, dass es stabil ist“; „Changelog kommt aus dem Release“) | gebaut 09.12.: app-v1.0.44 + sd-69 (dev); Sammelbau ~08:25 app-v1.0.45 (dev, APK sha f1cc996d: Navi-Vorschlagskarte LSPosed PR #4, Sound v2) + sd-70-20261209 (dev, ZIP sha e7f8f221: GStreamer-Probe GST_PROBE, SOUND-Taste aakeys v4.2), wartet auf Test; erster stabiler Stand nur auf Daniels Ansage | ACP `update/UpdateLogic.java` (Hosttest), `update/ChannelSwitch.kt`, Pakete-Seite, Workflows `app-apk.yml` (neu = dev-Vorabversion, stabiles Release wird nie überschrieben), `build-sd.yml` (Eingabe kanal dev/stabil, Standard dev), `release-kanal.yml` (Freigabe dev→stabil und zurück), `.github/scripts/release_notes.py`, `app/android/CHANGELOG.md`, Doku `app/android/README.md` 3.1a; RE `docs/android-auto/update-kanal-stabil-dev.md` | Freigabe nur auf Daniels Anweisung: `release-kanal` mit Tag + stabil. Test: Kanal Stabil wählen (App 1.0.44 dev → Rückwechsel-Hinweis auf 1.0.41), Kanal Dev → keine Meldung; SD: Kanal Stabil mit Dev-Karte → Angebot „Zurück auf stabiles SD-Paket“ (bisher sind alle SD-Releases dev/test, erst nach einer Freigabe sinnvoll). Offen: alte Release-Texte (bis SD-68/app-v1.0.41) haben keinen ausführlichen Changelog. **09.12. (Daniel 09:00):** SD-Freigabe auf stabil = eigener Stabil-Bau ohne Logging/Testdinge (neue Nummer); App 1.0.47 (ACP main 9440385, nicht gebaut): SD-Kanal zeigt nur eigene Pakete, Kartenwechsel dev↔stabil per `sdChannelSwitch`, Knöpfe Rückfall/Bestätigen + Probelauf-Texte entfernt (delphi.sh v3). Hinweis an Paket-Thread: Stabil-Bau sollte vom freigegebenen Tag statt main HEAD bauen |
| GStreamer-Probe auf dem Radio (gstprobe info + lat, Schalter GST_PROBE, 240 s nach Start, mods/log/gst.log) | **erledigt 10.12.**: läuft (1.16.3, queue 0,14–0,16 ms), kein HW-Decoder-Element → auf Daniels Wort aus SD-77 entfernt | ACP (bis SD-76) `sd-karte/mods/bin/gst/gst.sh`, build-sd-Schritt aus `features/gstreamer-qnx`, GEM „AA Diagnose“; `docs/android-auto/gstreamer-qnx-portierung-latenz.md` | keiner (Quelle features/gstreamer-qnx bleibt; Ergebnis gstreamer-qnx-portierung-latenz.md §7) |
| Handy-Akku in der MFA | erledigt (wartet auf Test) | aacar `{aabatt}` | – |
| Tasten-Umbelegung (Lenkrad) | erledigt (aakeys v3) | Branch `48uzlx` | – |
| Radio-Neustart aus der Shell | wartet auf Test | hmi-ext aareboot | reboot.log prüfen |
| DCAN direkt (Fahrzeugdaten vom Radio aus) | verworfen | `reverse-engineering/DCAN_LIVE_READ_2026-12-01.md` | VIP besitzt die DCANs; Fahrzeugwerte nur über DSI |
| Golf-7-AID-Kombi statt analog | Idee | – | braucht Codierung/Verkabelung, nur auf Wunsch |

## D. Bluetooth, WLAN, Netzwerk

| Bluetooth-Kopplungsverlust nach Absturz | läuft (ungelöst) | bt-pairing-persistence, BT_PERSIST | `/persistence/pers_db.sql.gz` wird nie geschrieben; prüfen, ob die Sicherung beim Start zurückgespielt wird |
| WLAN-Passwort geht verloren (#50) | offen | #50 | vermutlich gleiche Ursache wie Kopplungsverlust |
| WLAN ohne Zündung (#49) | blockiert | #49, Branch `9qwzu4` | Code-Schreiben in PhoneServer scheitert (EFAULT); Weg über Debug-Breakpoint wie pspatch v2 |
| PAN (Bluetooth-Netz) | zurückgestellt | Branch `77i7rb`, `pan_patch=0` | P2 auf P0879D wirkungslos; erst nach Lösung der Kopplung |
| BT-Telefonie in Breitband (WBS/mSBC) | wartet auf Test | PR #73 | btaudio.log nach Testtelefonat lesen |
| SBC-Bitpool | verworfen (nur per Modul-Flash) | PR #73 | – |
| Telefonie über aa-proxy `bt_sco` | zurückgestellt bis ca. 15.12. | PR #54 | Test mit aa-proxy-rs-Config |
| aa-proxy-Config-Export | ausstehend | aa-proxy-setup | Daniel exportiert die aa-proxy-Config, dann Ping/Timeout (Wunsch 17) abstimmen |
| BT/WLAN-Modul-Flash, 5 GHz | zurückgestellt (Bastelprojekt, ca. 16.12.) | PR #72, PR #71 | Daniel besorgt A1A-Modul (C-Firmware). C300 nie auf 01B flashen |
| USB-WLAN-Stick MT7921AU | verworfen | PR #67 | – |
| App ↔ Radio ohne MITM (WLAN direkt im Handy-Hotspot, Fund per Beacon/Scan) | **auf main, nicht gebaut** (07.12.), Owner: SD-Paket, Radio und App pflegen | `docs/android-auto/app-radio-ohne-mitm.md`, ACP `RadioFinder.java`, Hosttest `RadioFinderTest` | Mit der nächsten APK (Bau nur auf Daniels Anweisung): AA ohne MITM + Hotspot, debug.log „WLAN direkt aktiv … über Beacon“, Flash testen. aaappd-Beacon v2 (gerichteter Broadcast, r=) wartet auf den nächsten SD-Bau. Daniel 07.12. 11:53: Klartext-Patch #75 zusätzlich als Rückfall gebaut (Zeile darunter) |
| App ↔ Radio über den Dongle ohne MITM: aa-proxy-Patch `plain_link` + RC59-AA7D (#75, Rückfall hinter WLAN direkt) | **gebaut, wartet auf Test** (07.12.) | `docs/android-auto/aa-proxy-plain-link.md`; buildroot main `external/package/aa-proxy-rs/0001-plain_link-*.patch` (aa-proxy-rs gepinnt 35a266d); ACP `features/aa-rc/rc59-aa7d` (emu_rc59 37 grün), RadioFiles-Meldung pr=0 | Dongle-Image aaw1-cs317 gebaut (buildroot-Lauf 47806891341 grün, Artefakt aaw1-cs317-swu), nur auf Daniels Anweisung einspielen, `mitm=false`, `plain_link=true`; RC59 ins nächste SD-Paket (Paket-Thread, Bau auf Anweisung); Prüfplan Abschnitt 5; Upstream-PR an aa-proxy-rs durch Daniel |
| WLAN automatisch aushandeln: App-Hotspot (Local-Only) + Zugangsdaten über den Tunnel, Radio verbindet sich per DSIWLAN (aawlan) | **am Gerät bestätigt 09.12.** (Logs 08:09): Radio verbindet sich ~10 s nach AA-Start mit dem App-Hotspot, WLAN direkt aktiv nach ~40–55 s; wlan.sh prüft nach dem Verbinden jetzt alle 2 s statt 30 s (ACP main e395efd, SD-71). Davor: Test gebaut 07.12. | `docs/android-auto/wlan-aushandlung-tunnel.md`; ACP `link/WlanAuto.kt` (App 1.0.42 app-dev), `features/aa-hmi-ext/src/aawlan`, Schalter `WLAN_AUTO` (an), `aawlan.cfg` | Daniel: Test-SD **sd-65-20261207** (Kanal test) + App 1.0.42 (Release app-dev), Prüfplan Abschnitt 5. Offen zu beobachten: Hotspot-Start im Vordergrunddienst, AA-Abbruch bei STA+AP, Band (Log), Ergebnis requestConnectNetwork in wlanap.log |
| Fester Handy-Hotspot (dauerhafter Hotspot am Stock-Pixel): Radio bekommt SSID/Passwort einmal über den Tunnel und verbindet danach selbst | **gesammelt, nicht gebaut** (10.12.) | `docs/android-auto/wlan-aushandlung-tunnel.md` Abschnitt 6; ACP aba7a8a: `WlanAuto.fixed`, Prefs `hotspot_*`, Tools > Verbindung, `aawlan` v2 (Feld `p`), Hosttest 10/10 | Befund 10.12. (App 1.0.51, SD-76): „Radio nicht gefunden, Scan 10.189.152.0/24 0 Treffer“ = normaler Hotspot läuft, LOHS daneben unmöglich (ERROR_INCOMPATIBLE_MODE), Radio kennt den neuen Stock-Hotspot nicht → genau dieser Fix; Hinweis in der App ACP 03acafd. Logs angefragt (debug.log, wlanap/wlan/hmi-ext/aalink/boot.log). Bau auf Daniels Anweisung (App 1.0.52 + nächstes SD-Paket), dann Prüfplan Abschnitt 6 |
| WLAN direkt zum Radio (Befund 10.12.: normaler Hotspot läuft, Local-Only nicht möglich, Radio kennt Stock-Hotspot nicht) | **offen, Daten angefragt** (11.12.) | `docs/android-auto/wlan-aushandlung-tunnel.md`; ACP 03acafd (Hinweis im Status) | Owner: SD-Paket, Radio und App pflegen. Offen: Logs von Daniel (wlanap.log, wlan.log, hmi-ext.log, aalink.log, boot.log, debug.log „WLAN auto/fest“); Radio einmal manuell mit Pixel-Hotspot verbinden; Bau von App 1.0.52 + SD-Paket nur auf Daniels Anordnung |
| AppConnect+ Verbindung stabil ohne Refresh, Werte-Cache + Hintergrund-Abgleich, nicht vorhandene Optionen ausblenden, Tempolimit automatisch (Daniel 10.12. 08:54/09:02) | **gesammelt für App 1.0.52, nicht gebaut** (10.12.): Ursache „instabil“ = Dongle meldet `aa=0` bei stillem AA (plain_link LIVE_MS 3 s), App wertete das als „kein Tunnel“; Tempolimit startete nur mit der AA-App-Sitzung | `docs/android-auto/app-verbindung-wertesync.md`; ACP `link/HookStatus.kt`, `LimitAuto.kt`, `RetryPolicy.kt`, `LinkManager.kt`, `data/DataHub.kt`, JVM-Test `ConnSyncTest` | Test mit der nächsten befohlenen APK, Prüfplan Abschnitt 5. Vorschläge: Dongle-Statuszeile mit Feld für `session && ready`; aasetup/aasound `get` erst nach running/on mit OK beantworten |
| aa-proxy abspecken, Einstellungen in AppConnect+, Dongle-Latenz (Evaluierung 08.12.) | Evaluierung fertig, wartet auf Daniels Messungen M0–M2 | `docs/android-auto/aa-proxy-fork-evaluierung.md` | M0: `iw dev wlan0 info` + `station dump` unter AA (20 MHz bestätigen); M1: hostapd 80 MHz + SGI + DTIM 1 im Overlay; M2: `usb_gadget_write_transfer_bytes=16384`; je Fahrt `jitter=1`. Auf Anweisung: buildroot A1 (ohne WASM/OpenSSL) + A2 (wican/obd raus) + Patch 0003 Kanalbreite; App B1 (Dongle-Seite über Rückwärtsbrücke 9999) mit der nächsten befohlenen APK. H5 (IP_TOS EF) gestrichen |
| Dongle-Image als drittes Produkt (Release-Workflow, Kanäle dev/stabil, Anzeige/Flash in der App) | **Workflow fertig** (ACP main bd0b070: Submodul dongle/buildroot, build-dongle.yml, release-kanal.yml kennt dongle-*); **Release dongle-1-20261209 (dev) LIVE** (Run 48409858983, .swu 35,4 MB, sha256 ecfd8b8c…), wartet auf Einspielen + Test | `docs/android-auto/update-kanal-stabil-dev.md` Abschnitt Drittes Produkt | App-Thread: Dongle-Updates anzeigen + flashen (nächste App-Version nach 1.0.48); Entschlacken/App-Steuerung evaluiert Thread „Dongle-Image ausreizen und über App steuern“ |
| Dongle Update aus der App, A/B-Status und Rückfall (ab-boot Startwächter mit Watchdog, panic=5, bootlimit 3, /ab.json, App 1.0.52 zeigt Partitionen) | **gesammelt für Dongle-4/App 1.0.52, nicht gebaut** (buildroot cd45668, ACP 3a32eef); Flash-Weg gegen echtes swupdate 2025.05 getestet, ab-boot Hosttest 20/20 | `docs/android-auto/dongle-ab-update-rueckfall.md` | Gerätetest (Abschnitt 6); Mainline-Kernel braucht panic=5, rootwait=15, mmc0-Alias |
| Dongle abspecken + Dongle-Modus (Feature-Schalter media/overlay/companion-bt/web-ui/bt-audio, schlanke Einstellungs- und Update-Seite, dongle_mode repariert und cs317-Standard) | **Dongle-4 gebaut, im Auto: dongle_mode gut, Neukopplung hing (kein BlueZ-Agent ohne companion-bt) → Patch 0030, Dongle-5 dev gebaut 10.12. abends**; Upstream-PRs vorgemerkt, nicht geöffnet: **Namensprüfung dongle_mode als eigene minimale PR** (Daniel 10.12., Patch `docs/android-auto/upstream-pr/aa-proxy-rs-dongle_mode-own-alias.patch`), 0012–0014 Feature-Schalter, 0015-Rest (BLE/Schleife/Rückfall) | `docs/android-auto/dongle-abspecken-dongle-modus.md` | Dongle-5 flashen (Daniels Werte jetzt Image-Standard + Reset-Erkennung, cs317-defaults.toml), Pixel neu koppeln (AndroidAuto-Dongle-…); Dongle-6 gesammelt: MITM + Legacy-USB ausgebaut (Patch 0031), Kopplungs-Agent DisplayYesNo (0032), /data-Fix, WLAN nur 5 GHz (0033, five-ghz-only); Ursache des Config-Resets per Log-Download klären; Startzeit mit/ohne dongle_mode messen; 0030 gehört zur Upstream-PR Feature-Schalter |
| Dongle 80-MHz-Kanal: aa-proxy-rs-Patch 0002 `wifi_channel_width` + CS317-Template (DTIM 1, hostapd-start mit 20-MHz-Rückfall) | **Test 09.12. 08:37: 80 MHz kommt nicht hoch**, hostapd-start fiel auf 20 MHz (Kanal 36) zurück; Treiber setzt Land CN/38 mit eingebauter CLM von 2014. hostapd-start v2 (buildroot main 49e006e, nicht gebaut): Fehler ins Syslog + 40-MHz-Stufe. **gebaut 08.12.** (buildroot-Lauf 48037436747 grün, main f108d9d, Artefakt aaw1-cs317-swu, sha256 f4b38703…), wartet auf Einspielen + Test; **Upstream-PR an aa-proxy-rs vorgemerkt** (noch nicht geöffnet) | `docs/android-auto/aa-proxy-fork-evaluierung.md` Abschnitt 5; buildroot `external/package/aa-proxy-rs/0002-*.patch`, `external/board/aaw1-cs317/rootfs_overlay` | Daniel spielt das .swu ein (nur auf seine Anweisung), prüft `logread \| grep hostapd-start`, `iw dev wlan0 info` (80 MHz), Fahrt mit `jitter=1`. Bewährt → PR 0002 an aa-proxy/aa-proxy-rs + Template-PR an aa-proxy/buildroot |
| Dongle-Ländercode CN/38 → US/0 (bcmdhd `config.txt`, Ursache für den 20-MHz-Rückfall vom 09.12.) | **gebaut 09.12.** (buildroot-Lauf 48258670642 grün, main 953007b, Artefakt aaw1-cs317-swu, sha256 31a31f0f…, inkl. hostapd-start v2), wartet auf Einspielen; **zusammen mit dem 80-MHz-Patch als Upstream-PR vorgemerkt** (aa-proxy-rs 0002 + aa-proxy/buildroot CS317), nicht geöffnet | `docs/android-auto/aa-proxy-fork-evaluierung.md` Abschnitt 6 | Daniel spielt die .swu ein; `logread \| grep hostapd-start`: `Country code: US (US/0)` + `vht_oper_chwidth=1`; sonst Fehlerzeilen/Kanalflags auswerten |
| Dongle-Optimierungspaket: USB-Transfer 16 KiB (einmalig per S92aa-proxy-tune), aa-proxy nice -10, aa-proxy-rs ohne WASM/OpenSSL, wican/obd raus | **gebaut 09.12.** (buildroot-Lauf 48393565439 grün, Artefakt aaw1-cs317-swu, sha256 91b80648…, aa-proxy-rs 20,7 statt 32,3 MB, .swu 35,4 statt 43,4 MB; auf US/0 + 80 MHz), wartet auf Einspielen; zusammen mit US/80 MHz vorgemerkt; Gerätetest von US/80 MHz steht noch aus | `docs/android-auto/aa-proxy-fork-evaluierung.md` Abschnitt 7 | Daniel spielt ein: `logread \| grep -E "cs317-tune\|hostapd-start"`, AA startet? Fahrt mit `jitter=1`. Bei AA-Problemen `usb_gadget_write_transfer_bytes=0` in der Web-UI |
| Dongle-Latenzpaket (Ziel maximale Latenz, Evaluierung 09.12. abends): aa-proxy-rs 0003 Richtungen parallel, 0004 USB-Pipelining, 0005 `latency_stats`, 0006 `phone_keepawake_ms` (Handy-WLAN döst bei ruhigem Bild → Touch median 75/max 136 ms), `bcmdhd.dhd_idletime=0`, CPU-Tiefschlaf aus, Tune v2, `/etc/cs317-kanal` | **released dev** als dongle-2-20261209 (SHA-256 32c5894a), geflasht 10.12.; Keepawake/Quickack darin wirkungslos → Fix 0009 in **dongle-3-20261210** (dev, 0d111fa1, geliefert 10.12.). Doze per plat widerlegt (6/8 ms) → Dongle-4 gesammelt (buildroot main 2dc1819): Tune v3 keepawake 0, 0010 plain_link rd=, 0011 GET /sysinfo; App 1.0.52 gesammelt (Retry, serialisiert, Live-Schalter, Systemwerte, Dev automatisch) | `docs/android-auto/dongle-latenz-ausreizen.md` | Daniel: Dongle-3 flashen, logread nach der Fahrt (Kanalbreite hostapd-start, AA-Abbruch 08:39:46), phone_rtt-Gegenprobe; Upstream-PRs 0002–0010 nach Gerätebestätigung (0006 Keepawake optional) |
| SSH über WLAN (Dropbear) | erledigt am Hotspot | PR #45 | SSH über **Heim-WLAN** noch unbestätigt |

## E. Display, Bild, CarPlay

| Display-Auflösung / 720p | verworfen (Panel 800×480) | `display/`, display-panel | ABT DUV610-Firmware nebenbei suchen |
| Display-Helligkeit / Tag-Nacht | Analyse fertig | PR #63 | auf Wunsch HMI-Offset-Patch |
| Skin/DPI des VW-HMI | Analyse | Branch `se8gys` | – |
| CarPlay CP1 (60 fps usw.) | wartet auf Test | PR #55 | Fahrt mit iPhone |
| CarPlay #17–#23, #35 (Audit, Autostart, Metadaten, Kombi, Display, Wireless, Cover) | offen, nicht begonnen | #17–#23, #35 | nach AA-Wunschliste |

## F. System, Werkzeuge, Doku

| App-Navigation und Tools-Tab neu ordnen (Daniel 09.12. 23:06: „neu sortieren, effizient aufbauen“; Leiste 6→5: Start · Auto (Radio/Sound/Fahrzeug) · Cockpit · Pakete · Tools; Tools als Übersicht mit Seiten, App-Update doppelt entfernt, Token nach Pakete, Navi-Karte nach Cockpit) | **auf main, App 1.0.51, nicht gebaut**, ungetestet; Karte an Daniel: 5 Tabs (empfohlen) / eigener SD-Tab / 8 Tabs | `docs/android-auto/app-navigation-tools.md`, ACP `ui/ToolsTab.kt`, `ui/MainActivity.kt`, README „Navigation und Tools-Tab“ | erledigt: SdTab/LiveLogPage als Tools-Seiten, RadioTab in Auto (ACP e65630d, Prüfbau grün); Dev-Bau App 1.0.51 durch Koordinator; Prüfplan §5 |
| Builds auf eigene CI-Worker (self-hosted Runner, Caches für Dongle-Buildroot) | **erledigt 11.12.**: Dongle-Builds (ACP main 1847dd5): GitHub 64,7 min → Vollbau 37, ein Paket 9,9, unverändert 3,9 min; kleine Workflows (build-sd, build-blobs, gst-qnx, qnx-probe, app-apk) auf `[self-hosted, klein]` (ACP main 6559c95, Schalter Variable `CI_RUNNER_KLEIN`/`CI_RUNNER_DONGLE`), Docker-Image-Cache `/cache/images` (53 → 5 s); Blobs bytegleich, HMI-Jar nur javac-Reihenfolge | docs/werkzeuge-re/ci/self-hosted-runner.md §5, anforderungen-infrastruktur-20261210.md | Daniel: Rückfalltest nach Daniels Meldung (§6), Löschen der sechs ci/*-Test-Branches nach Backup-Bundle; Workflows lesen jetzt CI_RUNNER_KLEIN/CI_RUNNER_DONGLE mit Fallback ubuntu-latest (ACP main ac0e7c5) |
| AP-Schutz verstanden, nie berühren | erledigt | PR #47 | gilt für jeden Patch |
| SD-Overlay, gesamttest, GEM-Menü | läuft | PR #46, Branch `7yp1xk` | mit jeder neuen Variante aktualisieren |
| Log-Export gepackt: Radio packt mods/log selbst (logpack.sh, tar \| gzip der Firmware, kein eigenes Binary), App holt ein Archiv, packt in ZIP um, speichert nach Download/AppConnectPlus statt teilen; Logs > 1 MiB rotieren beim Start (jitter.log war 15 MB, aacar.log 2 MB über Tage); btdts/ und pers-* nur per Häkchen (Daniel 10.12.) | SD-77 getestet 11.12.: tar rc=2 („log/...: Cannot stat“), Rückfall Einzeldateien griff; Fix (eigene Dateiliste -T, rc 2 = Warnung) auf ACP main, gesammelt fürs nächste SD | [`log-export-logpack.md`](log-export-logpack.md), ACP `sd-karte/mods/bin/logpack/logpack.sh`, `TarGz.java`, `tools/RadioTools.kt` | Dev-Bau auf Daniels Anweisung, dann Export testen (logpack.log: Größe/Dauer, tar --exclude) |
| SD-Einstellungen in der App neu (Katalog aller Schalter/cfg-Werte mit Erklärung, Schreiben mit Rücklesen ✓/✗), Livelog von mods/log mit Modul-/HMI-Filter, SD-Karte aufgeräumt (aa.cfg 16,3 → 3,9 KB, ENABLE_AAAPP/aaapp.sh, rvcdyn Stufe 1, BT_WIDEBAND, doppelte HMI-cfgs) (Daniel 10.12.) | läuft: Code auf ACP main (App 1.0.51 + nächstes SD), ungetestet; sdu/huui/cmedia bleiben, cmedia nur Dev (Daniel 10.12.) | [`sd-einstellungen.md`](sd-einstellungen.md), ACP `data/SdModel.kt`, `ui/SdTab.kt`, `ui/LiveLog.kt` | Dev-Bau, dann Gerätetest: Laden/Schreiben über Tunnel und WLAN direkt, Livelog während AA |
| Paketversion eindeutig: Paketstand SD-<n> getrennt von AA-Variante RC<n>-.. (Daniel 07.12.: „RC58-AA7C angezeigt, obwohl rc63 lief“) | wartet auf Test: gebaut 07.12. 09:08 als Release `sd-64-20261207` (SD-64, ZIP sha 5d8fe2f8) + app-v1.0.40 | ACP `build-sd.yml`, `sd-karte/mods/boot.sh`, GEM `menu.sh` (Status), App `UpdateLogic.cardLabel`, Doku `wiki/Releases.md`, Thread „Paketversion eindeutig anzeigen“ | Nächster build-sd-Lauf (nur auf Daniels Anweisung) erzeugt `SD-64` (`sd-64-<datum>`). Danach prüfen: boot.log-Startzeile „Paketstand: SD-64“, GEM-Status, App-Karte. App-Anzeige kommt mit der nächsten gemeinsam gebauten APK |
| flash.log von delphi.sh v2 lückenhaft (nur „Probelauf erfolgreich“) | wartet auf Test: in SD-64 (`sd-64-20261207`) und app-v1.0.40 | ACP `sd-karte/delphi.sh`, `features/aa-flash/delphi.sh`, App `RadioFiles.flashLog`, `docs/firmware-system/flash-log-printf-20261207.md` | Ursache: Puffer mit `printf` geschrieben, `printf` fehlt auf dem Radio. Fix: echo über `/ramdisk/flash-pending.log`. Beim nächsten App-Flash flash.log prüfen (Einspielen, Probelauf Start N, Erfolg bzw. App-Bestätigung) |
| Full-Backup im GEM | wartet auf Test | PR #59 | GEM „Quellen, Größen anzeigen" zuerst |
| fs0-Backup aus AppConnect+ (Status „Dump vorhanden?“, Start/Neu/Prüfen, Download aufs Handy mit SHA-256) – Daniel 09.12.: „nur FS0, ausführbar über die App, runterladen, mit Check ob ein Dump liegt“ | App-Teil fertig auf ACP main 224e434 (App 1.0.47, nicht gebaut, Prüfbau grün); Radio-Seite backup.sh watch auf main 2f449ce (Paket-Thread) | ACP `ui/BackupSection.kt`, `tools/BackupTool.kt`, `BackupState.java` (Hosttest 12), `RadioFiles.readTo`, `FlashService.backupDownload`; README 3.1b | Mit dem nächsten Dev-Bau (App 1.0.47 + SD nach SD-72) testen: Werkzeuge > Radio-Backup (fs0) → Start → nach 1–2 min „Dump vorhanden“ → „Aufs Handy laden“, SHA-256-Meldung prüfen |
| VIP-Firmware, Debug-Eingang | Analyse fertig | PR #57, #58, #60, #61 | nie theft_enable/dbg_lock |
| Android Automotive | verworfen | PR #66 | – |
| Repo-Doku nachziehen, Übersicht | erledigt | PR #69, `OVERVIEW.md`, dieses Backlog | Branch-Kette nach Freigabe nach `main` mergen |
| Funktionsatlas, Bibliotheken | offen | #6, #7 | – |
| Release-Kandidaten reproduzierbar | offen | #24 | nach Merge der Branches |
| Steuergeräte-Firmware Golf 7 GTD sortiert und entschlüsselt (06.12.) | erledigt, Reste offen | Repo [Golf7GTD_Steuerger-te_Firmwarefiles](https://github.com/SaulGoodman1337/Golf7GTD_Steuerger-te_Firmwarefiles), Submodul `steuergeraete-firmware/` in AppConnect+ | Offen: Motor 04L906026BS (Methode AA = LZSS+AES) und Kombi 5G1920757A (Methoden 11/01) bleiben verschlüsselt; Nachsuche 07.12.: kein öffentliches Verfahren, alle 14 bekannten VW_Flash-AES-Schlüssel und EDC17-XOR (nur für A1) getestet; nächster Schritt nur über Bootloader-Auslesen der Geräte (Schlüssel im Bootloader); Firmware fehlt für 08, 15, 16, 20, 47, A9, C0 und Kombi-Stand 6420; Original-Datensatz Gateway V03935232TG fehlt |

## Offene Punkte mit Owner (Dongle-Latenz, Stand 11.12.)

| Punkt | Owner | Status / Frage an Daniel |
|---|---|---|
| **Dongle-Image (aa-proxy-rs, buildroot cs317, Boot, Latenz, A/B, Dongle-Releases): alleiniger Owner ist der Dongle-Thread (Reorganisation 11.12.).** Geschlossen: Threads „Dongle-Boot“, „Dongle-Image ausreizen“, „aa-proxy-Hacks“. Kernel bleibt beim Mainline-Thread, CI beim CI-Thread. Gesammelt für Dongle-6 (nicht gebaut, nur auf Daniels Wort): 0032 Kopplungs-Agent DisplayYesNo, /data-Fix (b7ec058, c844ff0), S38 Tune v7 5 GHz (15d5875), 0033 nur 5 GHz (71de24e), Mountpunkte (df4b915). ACP-Submodul df4b915. | Dongle-Image pflegen | Dongle-5 (dev) live; Pixel neu koppeln; Bau nur auf Daniels Wort |
| Dongle-3 (dongle-3-20261210, 0d111fa1) flashen, nach der Fahrt `logread` ziehen: Kanalbreite (`hostapd-start`), AA-Abbruch 08:39:46 (44 s) | Dongle-Image pflegen | Daniel: Flash + logread ausstehend |
| Gegenprobe Handy-Ping (Dongle-3 mit 25 ms) gegen Dongle-4 (keepawake 0): `phone_rtt` am Dongle | Dongle-Image pflegen | nach Fahrt auswerten |
| Dongle-4 bauen (0010 plain_link rd=, 0011 /sysinfo, Tune v3 keepawake 0) | Dongle-Image pflegen | Bau nur auf Daniels Auftrag |
| App 1.0.52 (Retry, serialisiert, Live-Schalter, Systemwerte, Dev automatisch; ACP main 53f4e30) bauen | App-Thread | Bau nur auf Daniels Auftrag |
| Upstream-PRs aa-proxy-rs 0002–0010 (0006 Keepawake optional) | Daniel | erst nach Gerätebestätigung |
| Patchnummern: 0012–0015 Feature-Schalter (Abspeck-Thread), 0016+ Dongle-Latenz, 0020–0022 Boot-Thread | Dongle-Image pflegen | Absprache steht |
| Latenz-Gesamtkette (Fable-Befund: Doze widerlegt, 75 ms im Handy) | Dongle-Image pflegen | Messung ausstehend |
| Offene Fragen an Daniel zu App ↔ Radio ohne MITM: nächsten APK-Bau anordnen; Pixel-Hotspot einrichten (festes Netz, „Kompatibilität erweitern“, Auto-Abschaltung aus) | offen, Freigabe Daniel | `docs/android-auto/app-radio-ohne-mitm.md` | Owner: SD-Paket, Radio und App pflegen |

## Offene Punkte: SD-Paket, Radio und App (Owner „SD-Paket, Radio und App pflegen“, Stand 11.12.)

Übergabe aus dem Thread „Paketversion eindeutig anzeigen“ (07.12.), der damit geschlossen wird.

| SD-64 (`sd-64-20261207`, RC58-AA7C + RC57) am Radio testen: Anzeige „Paketstand SD-64 · AA-Variante“ in boot.log, GEM und App; flash.log mit Einspielen, „Probelauf Start N“, Bestätigung | SD-Paket, Radio und App pflegen | Daniel: Test ausstehend |
| app-v1.0.40 (Kartenanzeige Paketstand/AA-Variante, flash.log-Zeilen bei Upload/Bestätigen/Rückfall) testen | SD-Paket, Radio und App pflegen | Daniel: Test ausstehend |
| Release-Dateiname `mib2-sd-sd-64-20261207.zip` (doppeltes sd-) bei SD-64 belassen; ab dem nächsten Bau `mib2-sd-<tag>.zip` (d27d801) | SD-Paket, Radio und App pflegen | erledigt im Code, kein Test nötig |
| Nächster SD-Bau (SD-65) nur auf Daniels Anweisung | SD-Paket, Radio und App pflegen | Daniel entscheidet über den Zeitpunkt |

## Offene Punkte Radio-Tab (Owner: SD-Paket, Radio und App pflegen; übergeben 11.12.2026)

| Punkt | Status | Owner | Nächster Schritt |
| Radio-Seite Auto > Radio (ACP main a9c0ff4, App 1.0.51) | gebaut im Quellcode, Prüfbau grün, nicht gebaut als Dev, nicht am Gerät getestet | App-Thread (Dev-Bau) | Dev-Bau auf Daniels Anweisung, dann Gerätetest |
| aaradio v4 + aaapp v7 (HMI-Jar) | auf main, nicht in Dev-SD | Paket-Thread | Mit nächster Dev-SD mitnehmen |
| Preset umbenennen/sortieren (AmFmPresetApi, Reflection auf setName) | nur aus Bytecode belegt | Radio-Thread | Gerätetest: Name bleibt nach Neustart, Reihenfolge im VW-Menü sichtbar |
| Sprung ins VW-Radiomenü beim Senderwechsel über die App | ungeprüft | Radio-Thread | Gerätetest mit Log hmi-ext.log |
| Startseite Auto: Radio ist erste Seite, SOUND-Taste öffnet Sound per Index | Index-Zuordnung für SOUND-Taste noch nicht angepasst | App-Thread | Index in MainActivity für Sound prüfen |
| Frage an Daniel: Radio als Standardseite von Auto (ja/nein) | offen | Coordinator (Auswahlkachel) | Entscheidung einholen |

## G. Geparkt (Reorganisation 11.12., ohne Owner, bis Daniel das Thema wieder aufgreift)

Quelle: Thread „Golf-7-Steuergerät-Firmware sortieren und entschlüsseln“ (06.–07.12.), Repo [Golf7GTD_Steuerger-te_Firmwarefiles](https://github.com/SaulGoodman1337/Golf7GTD_Steuerger-te_Firmwarefiles), Submodul `steuergeraete-firmware/` in AppConnect+.

| Motor 04L906026BS 7611: Flash-Blöcke Methode AA (LZSS + AES-128?) | geparkt | `entschluesselt/01_*/…/*_roh_verschluesselt.bin`, README „Nachsuche“ | Kein öffentliches Verfahren, alle 14 bekannten AES-Schlüssel getestet ohne Treffer. Nur über Auslesen des Bootloaders (Schlüssel dort) möglich. Offene Frage an Daniel: Ist ein Bench-/Bootmodus-Auslesen des Motorsteuergeräts machbar? |
| Kombi 5G1920757A: Blöcke Methoden 11/01 (Continental?) | geparkt | `entschluesselt/17_*/…`, README „Nachsuche“ | Wie Motor. Offen: Welches Tool hat Daniel im Kopf (er sagte „es gibt eins“)? Antwort abwarten |
| Kombi-Stand 6420 (im Auto) fehlt | geparkt | Firmware nur 6430 vorhanden | Nur bei Bedarf beschaffen |
| Firmware fehlt für 08, 15, 16, 20, 47, 5F (Discover Media 3Q0035864A), A9, C0 | geparkt | Scan 23.11.2026, README | Beschaffung nur auf Daniels Wunsch |
| Lenkhilfe 3Q0909144J: VCDS-Kennung „505“ ungeklärt | geparkt | README „Hinweise zur Zuordnung“ | Nicht in ODX-HW-Liste; ungeprüft |
| Gateway Originaldatensatz V03935232TG 0001 fehlt | geparkt | README „Datensätze“ | Beschaffen, falls gebraucht |
| Neuerer VCDS-Scan | offen (Frage an Daniel) | Scan 23.11.2026 ist der neueste gefundene | Daniel fragen, ob ein neuerer Scan existiert; Ordner `Fahrzeuge\Golf 7 GTD\VCDS` ist leer |

## Offene Punkte mit Owner: VZE-Schild im Kombi (Stand 11.12.)

| Weg-Entscheidung: Emulator (WeAct-Responder, Empfehlung) oder Original-VZE-Kamera nachrüsten (500–1500 €) | VZE-Schild im Kombi pflegen | offen, Frage an Daniel (Entscheidungskarte zurückgezogen, nicht beantwortet) · `docs/kombi-vze-mfa/mfa-vze-schild-wege-stufenplan.md` |
| Stufe 0: Auto-Scan Steuergerät 17 (Teilenummer, SW, lange Codierung, Anpassungskanäle) und 19 (Teilenummer, Verbauliste) | VZE-Schild im Kombi pflegen | offen, Daniel liefert Scan |
| Stufe 0: Foto PR-Nummern-Aufkleber (Serviceheft oder Reserveradmulde) und Scheibe hinter dem Innenspiegel (Kamerafenster/Halter?) | VZE-Schild im Kombi pflegen | offen, Daniel liefert Fotos |
| Diagnosewerkzeug: VCDS, OBDeleven, Carista oder keins? | VZE-Schild im Kombi pflegen | offen, Frage an Daniel |
| Selbsteinbau oder Werkstatt (Verkleidung ab, zwei Leitungen am Kombi-CAN, Abschlusswiderstand) | VZE-Schild im Kombi pflegen | offen, Frage an Daniel |
| Stufe 1: Kombi-Probe, VZE per Codierung einschalten (Codierung vorher sichern), Menüpunkt prüfen | VZE-Schild im Kombi pflegen | wartet auf Stufe 0 und Daniels Freigabe |
| Stufe 2: Mitschnitt einer gebrauchten VZE-Kamera am Labornetzteil (CANable, Nur-Hören): CAN-ID bzw. BAP-Kennung, Botschaftsaufbau, CRC/Zähler | VZE-Schild im Kombi pflegen | offen, Kamera noch nicht beschafft |
| Dekompilate DSI-TSD und VZEHandling (javap, Schildcode-Vokabular, 93 TSDSIGN-Codes) | VZE-Schild im Kombi pflegen | erledigt auf main (06.12.), `docs/kombi-vze-mfa/dekompilate-dsi-tsd/`. Offen: Kamera-Botschaft und Mapping-Tabelle (`getVzeMappingDescription`) nicht belegt, braucht Stufe 2 |
| Teilenummern Golf-7-Frontkamera Vor-Facelift (5Q0/3Q0, Index mit VZE) und Pins Extended-CAN am Gateway (Vor-Facelift nicht verifiziert) | VZE-Schild im Kombi pflegen | offen, nur Facelift-Angaben aus fededim-Anleitung belegt, Notiz fehlt im Repo |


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


| Zero-Copy copy=4, Absturz bei Navigation (#26) | wartet auf Langzeittest | #26, RC19/RC24 | 02.12. 47 min und 03.12. stabil. Nach zwei weiteren Fahrten mit Zielführung ohne crash.log-Eintrag #26 schließen |
| Touch-Latenz im VW-Menü bei AA im Hintergrund | läuft, **blockiert durch hmilat-Defekt** | #30 | hmilat schreibt nie ein Log (siehe Inventar). Erst hmilat reparieren, dann mit cpu=1 und cpu=0 vergleichen |
| Touch-Latenz in Android Auto (Finger → Handy → Bild) | **H0 gemessen 09.12.** (Logs 08:09, SD-68): Radio-Anteil G→P 1 ms (p90 3), P→reportTouch 1 ms (p90 2) = ≈ 2–4 ms gesamt; Antwortbild nach Bewegung bei ruhigem Strom median 75 ms (bis 136 ms) = Handy+Dongle. **H1 verworfen 10.12.**: SysServices reicht 101–108 weder beim Lesen (0x10e3ec) noch beim Schreiben (0x10bf64) an den ABT weiter (nur 109 und die Handschrift-Schlüssel 113/114/115/24/34), aatouch-Standard `abt=0` | [touch-latenz-aa.md](touch-latenz-aa.md) §7, [test-20261209-0809](../fahrten-auswertung/test-20261209-0809-auswertung.md) §5 | H1–H4 abgeschlossen (H1 nicht machbar, H2/H3/H4 max. 1–3 ms). Radio-Touchweg ist ausgereizt; Rest siehe Zeile „Latenz der gesamten AA-Kette“ |
| AA-Video beim Menüwechsel weiterlaufen lassen (Rückkehr VW-Menü → AA ohne Neuaufbau) | **am Gerät bestätigt 09.12.** (SD-68, RC61): 4 Wechsel ohne Neuaufbau (K hide/show, keine P stop/start), Rückkehr sofort statt 0,39 s, auch über den **Rückwärtsgang** (07:58:02–12). Nachfolger RC62-AA7G (Absturz-Fix Radio) in ACP main, kommt mit SD-71 | [aa-video-menuwechsel.md](aa-video-menuwechsel.md), [test-20261209-0809](../fahrten-auswertung/test-20261209-0809-auswertung.md) §4 | erledigt bis auf Langzeit (vkeep-Timeout 300 s nie erreicht) |
| AA-Radio: Absturz AndroidAuto nach Sitzungsende (VW-Senderwechsel → 0x801B an abgebauten Router) | **behoben, RC62-AA7G gebaut** 09.12. (Emulator emu_radio 597 + Regression, Actions-Prüfbau grün, sha 2911ec09…), ACP main e395efd, RC62 Standard/RC61 Rückfall in build-sd, kommt mit SD-71 **SD-71 gebaut 09.12.** (dev, zip 14618b52); SD-72 enthält RC62 ebenfalls. | [test-20261209-0809](../fahrten-auswertung/test-20261209-0809-auswertung.md) §2, ACP features/aa-rc/rc62-aa7g | Gerätetest: Sitzung beenden, dann VW-Sender wechseln → radio.log `D … session ended`, kein Neustart von AndroidAuto |
| CPU-Kern-Aufteilung (cpu=1) | erledigt (Mechanik am Radio bestätigt 03.12.) | #32, features/cpupin | Wirkung auf Touch messen, sobald hmilat geht |
| Ton-Lag durch synchrones Loggen | erledigt (logbuf am Radio bestätigt 03.12.) | docs/rc45-ton-lag-kerne-kartenwechsel.md | Offen nur noch: Shell-Logger entkoppeln; Daniel fragen, ob der Ton-Lag noch hörbar ist |
| AA ruckelt (Bilder kommen in Schüben an) | Ursache eingegrenzt: Weg über aa-proxy-Dongle. jitter.log: Handy nimmt gleichmäßig auf, Ankunft in Schüben; Kabel-Gegentest (Daniel 2026-12-03) deutlich flüssiger. Radio ausgeschlossen. RC50 pace= als schaltbare Hilfe, Standard aus | docs/test-20261203-2233-jitter-rc48.md, release/rc50-aa6u, tools/jitter_eval.py | Dongle: Hardware, MITM aus, 5 GHz (aa-proxy-Thread); jitter.log einer Kabelfahrt zum Vergleich; pace am Gerät testen |
| GStreamer auf QNX 6.5 + AA-Latenz minimieren | **abgeschlossen 10.12.**: läuft am Radio, kein HW-Decoder-Element, kein Latenzhebel; Probe ab SD-77 entfernt (§7). Nachtrag 10.12.: lock-freie GLib-Atomics (ldrex/strex) gebaut, nur Quelle, am Radio ungetestet (§8) | [gstreamer-qnx-portierung-latenz.md](gstreamer-qnx-portierung-latenz.md), ACP `features/gstreamer-qnx`, Workflow gst-qnx | zurückgestellt bis GStreamer für etwas anderes gebraucht wird. Latenzhebel laufen über latenz-gesamtkette.md (offen nur M4 Zeitlupe/Kabel, M5 Handy-Einstellungen, ohne Bau) |
| RC46-AA6Q für neue SD-Struktur | wartet auf Test | release/rc46-aa6q (26bd191) | radio.log „from=/…/mods/config/radio.txt“ und aa6.log cfg-Zeilen nach dem ersten Start prüfen |
| Kartenwechsel im Betrieb, leere Karte per App | geklärt | docs/rc45-ton-lag-kerne-kartenwechsel.md Abschnitt 4 | App schreibt delphi.sh selbst (Flash-Dienst 1.0.x), Gerätetest mit leerer Karte steht aus |
| Codecs H.265/VP9/AV1 | wartet auf Test | #27, PR #68 | vbench ist nicht mehr im gesamttest; nur auf Wunsch eigenes Testpaket |
| Audioqualität AA (guid48) | wartet auf Daniel | RC31 `guid48` | Daniel: sind Ansagen hörbar besser? |
| SIGABRT beim Wiederverbinden (02.12. 08:20:52) | beobachten | docs/fahrt-20261202-auswertung.md | Logger fängt SIGABRT seit RC42; bisher kein zweites Auftreten |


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
| Dongle abspecken + Dongle-Modus (Feature-Schalter media/overlay/companion-bt/web-ui/bt-audio, schlanke Einstellungs- und Update-Seite, dongle_mode repariert und cs317-Standard) | **gesammelt für Dongle-4, nicht gebaut** (buildroot 96e478b, ACP 1619b7e); Upstream-PRs vorgemerkt, nicht geöffnet: **Namensprüfung dongle_mode als eigene minimale PR** (Daniel 10.12., Patch `docs/android-auto/upstream-pr/aa-proxy-rs-dongle_mode-own-alias.patch`), 0012–0014 Feature-Schalter, 0015-Rest (BLE/Schleife/Rückfall) | `docs/android-auto/dongle-abspecken-dongle-modus.md` | Dongle-4 auf Daniels Bauauftrag; Pixel neu koppeln (AndroidAuto-Dongle-…), Startzeit mit/ohne dongle_mode messen; Notfall-Flash über :8080 prüfen |
| Bild-/Tonaussetzer mit Dongle-5 (11.12.): AP auf 2,4 GHz Kanal 6 statt 5 GHz, weil /data (ext4 ORPHAN_PRESENT vom Mainline-Kernel) unter 4.19 nicht einhängbar war und aa-proxy-rs das Band vor dem WLAN-Firmwarestart erkannte | **Ursache belegt** (Bildverspätung p99 34 ms mit Dongle-4 gegen 876 ms mit Dongle-5, Ping Median 5 gegen 20 ms, Spitzen 1,3 s); **Fixes gesammelt für Dongle-6, nicht gebaut**: userdata-fsfix (buildroot b7ec058), band/channel/wifi_version fest 5 GHz + Tune S38 v7 + bootdiag-Abschnitt (buildroot 15d5875) | [test-20261211-0803](../fahrten-auswertung/test-20261211-0803-auswertung.md) | Dongle-6 bauen (nur auf Daniels Wort), danach Fahrt: bootdiag „/data und WLAN-Band“ muss /data eingehängt und hw_mode=a/channel=36 zeigen; bis dahin Band in Weboberfläche/App auf 5 GHz stellen |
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
| Erledigt/verworfen ohne offene Schritte | – | – | Protokoll 1.7/6.2 (#37, #43), Phone Status (#41), private Apps (#48), Tastaturgröße (verworfen), Annäherungssensor (verworfen), Wireless AA nativ (verworfen, #51/#71), Hardgrenzen (>800×480, Kombi als Display, Touchpad, AP-Dateien) |

## C. MFA, Fahrzeugwerte, HMI-Erweiterung, App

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


| Bluetooth-Kopplungsverlust nach Absturz | läuft (ungelöst) | BT_PERSIST | btpers-Mechanik läuft (03.12.); prüfen, ob die Sicherung beim Start zurückgespielt wird |
| WLAN-Passwort geht verloren (#50) | offen | #50 | vermutlich gleiche Ursache |
| BT-Telefonie in Breitband (WBS/mSBC) | wartet auf Test | PR #73 | Erster echter Test mit neuer Karte (ohne pspatch), Testtelefonat, btaudio.log „WBS aktiv=1“ |
| WLAN ohne Zündung (#49) | neu gebaut 03.12., am Radio offen | #49 | wlanhold v2 im gesamttest (Schalter WLAN_NO_IGNITION an): Klemme S in PhoneServer-DATEN gehalten statt Code-Patch (der scheiterte mit „Server fault on msg pass“). Daniel 03.12.: muss jetzt gelöst werden |
| PAN | zurückgestellt | `pan_patch` entfernt | erst nach Lösung der Kopplung |
| Telefonie über aa-proxy `bt_sco` | zurückgestellt bis ca. 15.12. | PR #54 | – |
| BT/WLAN-Modul-Flash, 5 GHz | zurückgestellt (ca. 16.12.) | PR #72 | C300 nie auf 01B |
| SSH über WLAN (Dropbear) | erledigt am Hotspot | PR #45 (gemergt) | Heim-WLAN unbestätigt |
| SBC-Bitpool, USB-WLAN-Stick | verworfen | PR #73, #67 | – |


| Rückfahrkamera: dynamische Linien (Stufe 1) | wartet auf Test | ACP `b2dyn7`, Image b28416f | GEM-Seite „Rückfahrkamera Linien (Test)“: welche Variante sichtbar, Richtung, Maßband-Foto; danach Stufe 2 nativ |
| CarPlay CP1 | wartet auf Test | PR #55 | Fahrt mit iPhone (Daniel hat Pixel; nur bei Gelegenheit) |
| CarPlay #17–#23, #35 | offen, nicht begonnen | – | nach AA-Wunschliste |
| Display-Helligkeit / Tag-Nacht | Analyse fertig | PR #63 | auf Wunsch |
| Display-Auflösung / 720p | verworfen (Panel 800×480) | display-panel | – |


| AP-Schutz verstanden, nie berühren | erledigt | PR #47 (gemergt) | gilt für jeden Patch |
| SD-Overlay, gesamttest, GEM-Menü | läuft | PR #46 (gemergt), Branch `w0nksa` | Erster Start mit neuer Struktur ist der wichtigste offene Test |
| HMI_LAT-Messung liefert kein Log | **Fehler, Diagnose eingebaut** | mods/bin/hmilat, gesamttest 64d8289a | Ursache unbekannt. Nach dem nächsten Start mods/log/hmilat.err und die HMI_LAT-Marker in boot.log auswerten |
| Full-Backup im GEM | wartet auf Test | PR #59 | GEM „Quellen, Größen anzeigen“ zuerst |
| Neues Repo DelphiMIB2_AppConnectPlus | läuft | Thread „Projekt ins neue Repo umziehen“ | Private Begleit-Repo `privat/` existiert noch nicht, deshalb liegt dieses Backlog weiter hier. Baustand des gesamttest 64d8289a (inkl. der Stände nach d041b34) in ACP PR #2 (offen) |
| Release-Kandidaten reproduzierbar | offen | #24 | – |







| HMI_LAT (Touch-Latenz-Messung) | ja | **nein, defekt** | Schalter an, boot.log „Messung startet in 45s“, aber weder hmilat.log noch hmilat-live.txt auf der Karte (01.12., 02.12., 03.12.). Ab 64d8289a: Fehlerlog mods/log/hmilat.err, boot.log-Marker, frühes Lebenszeichen, ohne feste /sdcN-Suche; Ursache weiter unbekannt |

**Gebaut, aber nicht im Image (bewusst):** RES_TEST/restest und vbench (verschlankt 02.12.), wlanign
(blockiert, #49), aaappd v2 + PAN-Patch pspatch (entfernt 02.12./03.12.), mib2link-WASM-Hook für den Dongle





| RC41/RC42: Benachrichtigungen, Playlist, Piep | geplant | Roadmap Stufe 3, Wunschliste 1/2/6 | – |
| RC43+: Systemtöne, Telefonie-Kanal | geplant | Roadmap Stufe 4, Wunsch 5 | kein neuer AudioManager (AP-Schutz) |
| AAWireless CS317 Takt/DVFS | eingespielt 04.12. 21:24, 1512 MHz laeuft; S99cpufreq (performance dauerhaft) bereitgestellt | `analysis/aa-proxy-cs317/README.md` | jitter-Nachher-Fahrt vs. Vorher (p90 46 / p99 91 ms); nach jedem aa-proxy-Update DTB neu patchen; Upstream-PR: Fork-Branch fertig, Daniel oeffnet per Link; Undervolting: uv100 (800 mV) laeuft seit 04.12. 21:56, Stabtest + Fahrt + upgrade_available=0 ausstehend (UNDERVOLTING.md) ; **07.12.: uv100 fest im Image** (buildroot main 60f3262, Kernel-Patch 0003: 1512 MHz L4 = 800 mV, Governor performance als Kernel-Standard, S99cpufreq loggt pvtm-volt-sel; Lauf 47852096098 grün, Artefakt aaw1-cs317-swu, inkl. plain_link) |
| Dongle 80-MHz-Kanal: aa-proxy-rs-Patch 0002 `wifi_channel_width` + CS317-Template (DTIM 1, hostapd-start mit 20-MHz-Rückfall) | **gebaut 08.12.** (buildroot-Lauf 48037436747 grün, main f108d9d, Artefakt aaw1-cs317-swu, sha256 f4b38703…), wartet auf Einspielen + Test; **Upstream-PR an aa-proxy-rs vorgemerkt** (noch nicht geöffnet) | `docs/android-auto/aa-proxy-fork-evaluierung.md` Abschnitt 5; buildroot `external/package/aa-proxy-rs/0002-*.patch`, `external/board/aaw1-cs317/rootfs_overlay` | Daniel spielt das .swu ein (nur auf seine Anweisung), prüft `logread \| grep hostapd-start`, `iw dev wlan0 info` (80 MHz), Fahrt mit `jitter=1`. Bewährt → PR 0002 an aa-proxy/aa-proxy-rs + Template-PR an aa-proxy/buildroot |
| Media Browser / Benachrichtigungen / Native LocalMedia | offen | #11, #15, #36 | Teil der Wunschliste |




| WLAN ohne Zündung (#49) | blockiert | #49 | nicht im Image |

























| Routing im Radio-IOC (VIP): CAN-Weiterleitung, Raw-CAN, freie TX-IDs, Diagnose-Tunnel | Analyse fertig (04.12.): **kein** Frame-Routing, keine freien TX-IDs, kein Raw-CAN; nur Diagnose-Tunnel auf eigene Radio-Adressen + 38 feste Werte-Kanäle | `analysis/ioc-routing-pruefung.md`, `tools/vip/vip_xref.py` | Eigene CAN/BAP weiter nur über MX+ und Gateway J533. Offen: DCAN↔MIBCAN/ICAN-Zuordnung per Sniffer, HKP-Datei im Update-Paket |
| VIP direkt mit Kombi/Gateway (Whitelist aus) | Analyse fertig (04.12.): alle 4 Wege enden bei VIP-Firmware-Patch + Reflash; TX hat gar keinen Filter, RX-Acceptance ist die Whitelist; Patch loest AP-CRC NICHT aus (prueft AP-Dateien), aber Regel "VIP nie aendern" + hohes Risiko | `analysis/vip-kombi-gateway-direkt.md` | Entscheidung bei Daniel. Empfehlung: Kombi/Gateway weiter ueber MX+/J533 (extern, rueckbaubar). VIP-Weg nur auf ausdrueckliche Anweisung + Backup |
| VIP-Firmware-Weg vorbereiten | laeuft (Vorbereitung, KEIN Flashen; Daniel-Freigabe 04.12. 22:48) | `analysis/vip-firmware-weg-vorbereitung.md` | Kopf-CRC32 ueber 0x24.. neu berechenbar; Flash via VIPUpdate -p 1|2 (kein Debug-Eingang). RUECKWEG OHNE UART belegt (BOOT1 diss.): A/B-Fallback VIP1->VIP2 real, aber validate prueft nur Header (kein Laufzeit-Check -> buggy-aber-gueltig wird NICHT abgefangen); EMB laeuft auf A15 und schreibt VIP ohne laufenden VIP neu (UART-frei). UART3 als Recovery gestrichen (haengt am AP, half Daniel nicht). BLOCKER: Bus-ID OHNE Sniffer via dcan2read-Lauf auf SD; EMB-Emergency-Boot-Strap am 3Q0 + VIP-SD-Paket bestaetigen. Go/No-Go-Tor vor jedem Flash, separates ausdrueckliches Go noetig |
| VIP-Patch bauen (Build-Harness + BAP-FSG) | laeuft (KEIN Flashen) | `analysis/vip-bap-fsg-einsprung.md` | Build-Harness tools/vip/vip_build.py fertig+verifiziert (Kopf-CRC@0x20 Neuberechnung, Round-Trip byte-identisch VIP1/VIP2). Flash NUR via VIPUpdate (Paket signiert, metainfo unberuehrt). BAP-Com-Proxy-Tabelle @0x801b3860, TSD=Idx4; FSG/ASG-Rolle ist die Weiche (VIP-FSGSetup vs AP libTSD). OFFEN: FSGSetup-Trace TSD-LSG; Ziel bestaetigen. Tor: kein Image bis FSG-Einsprung belegt + Go. |
| VIP Raw-CAN Variante B (Daniel: "Raw CAN") | laeuft (KEIN Flashen) | `analysis/vip-raw-can-variante-b.md` | DCAN-Treiber lokalisiert: Low-Level-MO 0x80064b90 (IF1ARB/MCTL/DATA/DATB/CMD), PDU-Send 0x80065900, RX-Maske 0x80066000. TX=freies MO mit freier ID, RX=promisk. (Maske 0). Reichweite nur Radio-Segment (Gateway-begrenzt). OFFEN: HiSIP-Transportkanal [Bus,ID,DLC,Daten] bidirektional (STD_CAN_MSG nur dekodiert, FID 0x08 ohne Nutzlast); freies MO# enumerieren. Build via vip_build.py, nur 1 Partition. Tor: kein Image bis Pfad komplett + Go. |






















## G. Fahrt 05.12.2026 (Karte 712b079f, RC53) – Befunde und Abnahme

Auswertung: [`fahrt-20261205-auswertung.md`](fahrt-20261205-auswertung.md), Plan zur Abnahme:
[`plan-naechste-versionen-20261205.md`](plan-naechste-versionen-20261205.md), Logs `logs/fahrt-20261205/`.
Stand 05.12. 21:00 MEZ. Diese Zeilen ersetzen bei Widerspruch ältere Zeilen oben.

| Thema | Status | Beleg | Nächster Schritt |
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


Stand 02.12.2026, 19:45 (MEZ). **Feste Regel (Daniel, 02.12.):** Alles wird im Repo dokumentiert,



| CPU-Kern-Aufteilung (AA auf einem A15, HMI+Touch auf dem anderen, schaltbar) | gebaut in RC45-AA6P (cpu=1/2 in aa.cfg und Menü, AA-Seite im Binary, HMI-Seite mods/cpupin), am Gerät ungetestet | #32, Thread „Testkarte für morgen gegenprüfen", release/rc45-aa6p, features/cpupin | Ins gesamttest (boot.sh ruft cpupin.sh), dann mit HMI_LAT messen |
| Ton-Lag beim AA-Start und Navi-Start (Verdacht langsame SD-Karte) | Ursache begründet: Logger schrieben synchron aus den AA-Threads auf die Karte. RC45 logbuf=1 (RAM-Puffer + Schreib-Thread), Messung logio.log | docs/rc45-ton-lag-kerne-kartenwechsel.md, release/rc45-aa6p | Fahrt mit RC45, logio.log max_us auswerten; hmi-ext-Logger entkoppelt (0d4475c auf `n7xiz0`: aahmi-Schreib-Thread 2 s/8 KiB, aacar.log gesammelt 5 s/16 KiB, log_ms 10000). Offen: Shell-Logger |
| Kartenwechsel im Betrieb, leere Karte über die App bespielen | geklärt: Upload geht, Aktivierung nur wenn die App delphi.sh in die Kartenwurzel schreibt; FAT32 nötig | docs/rc45-ton-lag-kerne-kartenwechsel.md Abschnitt 4 | App-Änderung im Tempolimit-Thread, Gerätetest |


| RC41/RC42: neue Kanäle | geplant | Roadmap Stufe 3 | Benachrichtigungen in der MFA (13), Playlist in der MFA per Lenkrad (11), InputFeedback-Piep 0x8004 |
| aa-proxy-Übernahme | wartet auf Daniel | Roadmap Stufe 5, [`analysis/aa-proxy-export-befund.md`](analysis/aa-proxy-export-befund.md), Thread „aa-proxy-Hacks ins Radio übernehmen“ | Export 02.12. = nur Logs: Dongle läuft **schon im Passthrough** (MITM aus), alle Hacks kommen bereits vom Radio, kein RC43 nötig. App-Link ohne MITM per Klartext-Frame auf Kanal 0 möglich (Dongle-Patch, #75). Offen: `config.toml` + `sdr-ui-overrides.toml` von Daniel, dann Restabgleich (Tap-Restriction, übrige Optionen) |
| Media Browser | offen | #11 | Teil von Wunsch 2 |
| Benachrichtigungen | offen | #15 | Teil von Wunsch 1 |


| Kommunikation Android-App ↔ Radio (aaappd über WLAN/PAN) | läuft | PR #56, Thread „Tempolimit per Handy-App in die MFA" | Daniel 02.12.: eigener Thread kümmert sich darum, dass die App sicher mit dem Radio spricht. **Achtung:** RC42-Link braucht `mitm=true` am Dongle, Daniels Config hat MITM aus (Befund 02.12., `analysis/aa-proxy-export-befund.md`) |
| Tempolimit als VZE-Schild in der MFA | Bewertung und Dekompilate fertig, wartet auf Daniel (Stufe 0: Auto-Scan 17/19, PR-Nummern, Weg-Entscheidung) | mfa-vze-schild-wege-stufenplan.md, mfa-tempolimit-schild-befund.md, dekompilate-dsi-tsd/ (javap TSD und VZEHandling, Schildcode-Vokabular), Thread „Tempolimit als Schild im Kombi zeigen“ | Vom Radio und über die OBD-Buchse allein nicht machbar (Diagnose-CAN wird nicht zum Kombi geroutet). Empfohlen Weg K: ESP32-Kamera-Emulator am Kombi-Bus, Limit per BLE aus der App, ca. 150–300 €. Fallback Weg E: Original-VZE-Kamera nachrüsten (500–1500 €). Vor dem Bau: Kombi-Probe per Codierung (Stufe 1) und Mitschnitt einer VZE-Kamera (Stufe 2), weil VZE-Botschaft/BAP nicht öffentlich dokumentiert ist |


| aa-proxy-Config-Export | teilweise (Logs 02.12., keine config.toml) | [`analysis/aa-proxy-export-befund.md`](analysis/aa-proxy-export-befund.md) | Ping/Timeout ist im Radio (`ping_to=8000`, RC37). Daniel liefert `config.toml` nach |






---

## VZE / Tempolimit im Kombi (Owner: geparkt (VZE))

# Backlog: alle Themen des Projekts

Stand 02.12.2026, 19:45 (MEZ). **Feste Regel (Daniel, 02.12.):** Alles wird im Repo dokumentiert,
damit nichts verloren geht. Jedes neue Thema, jeder Statuswechsel und jede Entscheidung kommt
hier in dieselbe Zeile. Einstieg für Varianten und Branches: [`OVERVIEW.md`](OVERVIEW.md).

Status: **läuft** · **wartet auf Test** (Daniel am Radio) · **zurückgestellt** (bis Datum) ·
**verworfen** · **erledigt**. Nummern mit # sind GitHub-Issues/PRs in diesem Repo.

## A. Android Auto: Stabilität und Leistung

| Thema | Status | Verweis | Nächster Schritt |
|---|---|---|---|
| 60 fps, vsync 0, 3 Puffer, Prio 21 (RC17) | erledigt | #29, RC17 | Basis aller Varianten |
| Zero-Copy copy=4, Absturz bei Navigation (#26) | wartet auf Test | #26, RC19/RC24 | Fahrt 01.12. 12 min stabil; bleibt laut Daniel im Test-Image aktiv. Weitere Fahrten mit crash.log beobachten, dann #26 schließen |
| Touch-Latenz im VW-Menü bei AA im Hintergrund | läuft | #30, Thread „Touch-Latenz", hmilat-Fix 7a6911a | hmilat-Daten aus der nächsten Fahrt lesen (bisher keine Messwerte) |
| CPU-Kern-Aufteilung (AA auf einem A15, HMI+Touch auf dem anderen, schaltbar) | gebaut in RC45-AA6P (cpu=1/2 in aa.cfg und Menü, AA-Seite im Binary, HMI-Seite mods/cpupin), am Gerät ungetestet | #32, Thread „Testkarte für morgen gegenprüfen", release/rc45-aa6p, features/cpupin | Ins gesamttest (boot.sh ruft cpupin.sh), dann mit HMI_LAT messen |
| Ton-Lag beim AA-Start und Navi-Start (Verdacht langsame SD-Karte) | Ursache begründet: Logger schrieben synchron aus den AA-Threads auf die Karte. RC45 logbuf=1 (RAM-Puffer + Schreib-Thread), Messung logio.log | docs/rc45-ton-lag-kerne-kartenwechsel.md, release/rc45-aa6p | Fahrt mit RC45, logio.log max_us auswerten; hmi-ext-Logger entkoppelt (0d4475c auf `n7xiz0`: aahmi-Schreib-Thread 2 s/8 KiB, aacar.log gesammelt 5 s/16 KiB, log_ms 10000). Offen: Shell-Logger |
| Kartenwechsel im Betrieb, leere Karte über die App bespielen | geklärt: Upload geht, Aktivierung nur wenn die App delphi.sh in die Kartenwurzel schreibt; FAT32 nötig | docs/rc45-ton-lag-kerne-kartenwechsel.md Abschnitt 4 | App-Änderung im Tempolimit-Thread, Gerätetest |
| Absturz 19:04 (RC28 + 6.2 + afocus=2) | erledigt (Ursache afocus=2) | RC26 | afocus=2 nicht mehr verwenden |
| Codecs H.265/VP9/AV1 | wartet auf Test | #27, PR #68, `tools/vbench` | vbench.log im Stand (Motor aus) vom Radio holen; danach Codec-Probe |
| Audio-/Video-Sync | zurückgestellt (ohne Datum) | #33 | – |
| Audioqualität AA (Ansagen 48 kHz, Medien) | läuft | RC31 `guid48`, **Auftrag 01.12. offen** | Nach Fahrt 02.12. bewerten: Ansagen hörbar besser? Medien-Rate/Bitrate prüfen |
| Logs der übrigen Funktionen auswerten (gps, bt, media, nav, cmedia, radio, aa6, btpers, crash) | läuft, **Auftrag 01.12. liegengeblieben** | `/mnt/project-files/sd-write/logs-*` | Logs der Fahrt 02.12. vollständig auswerten und Befund je Log hier eintragen |

## B. Android Auto: Funktionen und Protokoll 6.x

| Thema | Status | Verweis | Nächster Schritt |
|---|---|---|---|
| Protokoll 1.7 / 6.2 (Libs .v61/.v62, `AA_PROTO=62`) | erledigt | #37, PR #43 | – |
| 6.x-Module RC31–RC38 (Touch-Cancel, Insets/Theme, Material You, 48 kHz, Akku, ByeBye, Radio, Car-Media, 0x8011) | wartet auf Test | PR #70, Branch `xrcoa7`, Thread „Testkarte für morgen gegenprüfen" | Fahrt-Logs 02.12. (aatrace, aa6, radio, cmedia) auswerten |
| Volles AA-6.x-Feature-Set (Daniel 02.12. 09:59, ersetzt die Wunschliste von 07:11) | läuft | `docs-aa6/aa6-roadmap-vollausbau.md` (Branch `xrcoa7`), Thread „Testkarte für morgen gegenprüfen" | RC38 auf die Karte, Fahrt-Trace auswerten, dann RC39 |
| RC37 | gebaut | Branch `xrcoa7` | CAN_PLAY_NATIVE_MEDIA_DURING_VR (Wunsch 4) |
| RC38-AA6G | wartet auf Test | `/mnt/project-files/sd-write/20261202-0811` | GPS-Rate, Vorhalt, Navi-Taste |
| RC39: Stufe 1 komplett | geplant | Roadmap Stufe 1 | ui_hide (Uhr/Signal/Akku, Schalter), Ränder/Theme sichtbar (13), UpdateUiConfigRequest 0x8009, CallAvailabilityStatus (24), ServiceDiscoveryUpdate (26), Diagnose-Klartext (0x800B/0x8013/0x8015), **Kompass** aus GPS-Kurs, Audio-Geräte-Logger (/dev/snd) |
| RC40: Sensoren aus der HMI-Erweiterung | läuft (Radio-Seite fertig) | Jar-Seite: aacar `feed`, cfc83b0 auf `n7xiz0` | aacar schreibt jede Sekunde `/ramdisk/sdmods/aa_car` (pbrake, range_km, temp_c10, light, odo_km falls abonniert; rpm/steer_deg10/wheel_* nur bei ViewOption normal). fuel_pct und Türen liefert DSI auf dem Radio nicht. Offen: RC40-Blob im AndroidAuto, Test |
| RC41/RC42: neue Kanäle | geplant | Roadmap Stufe 3 | Benachrichtigungen in der MFA (13), Playlist in der MFA per Lenkrad (11), InputFeedback-Piep 0x8004 |
| RC43+: Audio | geplant | Roadmap Stufe 4 | Systemtöne in den Ansage-Strom mischen (Weg A), Telefonie-Kanal über AA; kein neuer AudioManager (AP-Schutz) |
| aa-proxy-Übernahme | wartet auf Daniel | Roadmap Stufe 5, [`analysis/aa-proxy-export-befund.md`](analysis/aa-proxy-export-befund.md), Thread „aa-proxy-Hacks ins Radio übernehmen“ | Export 02.12. = nur Logs: Dongle läuft **schon im Passthrough** (MITM aus), alle Hacks kommen bereits vom Radio, kein RC43 nötig. App-Link ohne MITM per Klartext-Frame auf Kanal 0 möglich (Dongle-Patch, #75). Offen: `config.toml` + `sdr-ui-overrides.toml` von Daniel, dann Restabgleich (Tap-Restriction, übrige Optionen) |
| Anzeigename „Golf" (16), Ping/Timeout für aa-proxy (17) | geplant | Wunschliste 07:11 | kleine Dienstlisten-Punkte, mit RC39 |
| Hart unmöglich: >800×480/Hochformat, H.265/VP9/AV1 in Hardware, Kombi als Display, Touchpad, Wireless AA direkt, AP-Dateien/AudioManager | verworfen | Roadmap Abschnitt 3 | – |
| Radio in AA (Senderliste, Senderwahl → VW-Tuner über aaradio) | wartet auf Test | RC34, HMI-Jar czywk7 d04fb35 | radio.log: öffnet das Handy den Kanal? Bisher keine Nachrichten vom Handy |
| USB/SD-Medien in AA | läuft | RC33 `cmedia=1` (nur Mitschnitt) | Nachrichten aus cmedia.log, dann Antworten bauen |
| Telefonie über AA-Protokoll (Telephony-Sink + AA-Mikrofon) | wartet auf Test | aa6-wishlist, Testoption Standard AUS | aatrace.log vom Testtelefonat 02.12. lesen |
| Navigation im Kombi (AA-Pfeile, Entfernung) | wartet auf Test | #5, PR #42, RC30, aanav | dir_cw=0 Standard (39b44b8). Kreisel ohne Winkel: Ausfahrt*90 (19dac6e). Test `leave=1`: nach Zielende 2 s Navi aus, damit das Kombi die Navi-Seite verlässt (06c53fd). Daniel: wohin springt das Kombi? |
| Titel/Interpret/Cover in der VW-Anzeige | erledigt (Titel/Album/Interpret in MFA) | #4, #9, PR #52 | Cover im Radio-Display offen |
| Phone Status | erledigt (Decoder/Trace) | #10, PR #41 | – |
| Media Browser | offen | #11 | Teil von Wunsch 2 |
| Benachrichtigungen | offen | #15 | Teil von Wunsch 1 |
| Dynamische DPI/Insets/Themes | läuft | #12, RC31 `ui=` | Wunsch 13 |
| Zusätzliche Displays / Cluster-Projektion | zurückgestellt | #13 | Kombi ist analog mit MFA, nur Text |
| Native LocalMedia | offen | #36 | über cmedia |
| Autostart / Cold-Boot-Autoconnect | wartet | #2 | intermittierend, keine neuen Daten |
| Private Apps (DHU-Kennung) | erledigt | PR #48 | – |
| AA-Tastaturgröße | verworfen (nur über dpi) | Branch `brde42` | – |
| Annäherungssensor | verworfen (nicht im Protokoll) | PR #62 | – |
| Wireless AA nativ | verworfen 30.11. | PR #51, PR #71 | aa-proxy bleibt |

## C. MFA, Fahrzeugwerte, HMI-Erweiterung

| Thema | Status | Verweis | Nächster Schritt |
|---|---|---|---|
| Fahrzeugwerte in der MFA (aacar, Ladedruck usw.) | erledigt | PR #53 | Werteliste im Kombi-Telefonmenü „Calls“ (flach, Temperaturen oben); Telefon-Startseite ÖL/DSG (`phone_dev`/`phone_net`). „Call failed“ beim Anwählen bleibt (stiller Abbruch vom Classifier blockiert, Diff in `/mnt/project-files/aacar/phone-list/`) |
| Tempolimit in der MFA per OSM und eigener Android-App | läuft | PR #64, #65, PR #56, Thread „Tempolimit per Handy-App in die MFA" | **Radio-Seite fertig** (`{limapp}` aus `limit.txt`). Offen: App ↔ Radio-Verbindung, Test auf der Fahrt |
| Kommunikation Android-App ↔ Radio (aaappd über WLAN/PAN) | läuft | PR #56, Thread „Tempolimit per Handy-App in die MFA" | Daniel 02.12.: eigener Thread kümmert sich darum, dass die App sicher mit dem Radio spricht. **Achtung:** RC42-Link braucht `mitm=true` am Dongle, Daniels Config hat MITM aus (Befund 02.12., `analysis/aa-proxy-export-befund.md`) |
| AA-Fahrzeug-App (CAR-Menü als AA-App, Logs, Einstellungen) | wartet auf Test | PR #56, APK 0.6 | GPS-Quelle (handy-gps.log vs. gps.log tx=1) aus Fahrt vergleichen |
| Tempolimit als VZE-Schild in der MFA | Bewertung und Dekompilate fertig, wartet auf Daniel (Stufe 0: Auto-Scan 17/19, PR-Nummern, Weg-Entscheidung) | mfa-vze-schild-wege-stufenplan.md, mfa-tempolimit-schild-befund.md, dekompilate-dsi-tsd/ (javap TSD und VZEHandling, Schildcode-Vokabular), Thread „Tempolimit als Schild im Kombi zeigen“ | Vom Radio und über die OBD-Buchse allein nicht machbar (Diagnose-CAN wird nicht zum Kombi geroutet). Empfohlen Weg K: ESP32-Kamera-Emulator am Kombi-Bus, Limit per BLE aus der App, ca. 150–300 €. Fallback Weg E: Original-VZE-Kamera nachrüsten (500–1500 €). Vor dem Bau: Kombi-Probe per Codierung (Stufe 1) und Mitschnitt einer VZE-Kamera (Stufe 2), weil VZE-Botschaft/BAP nicht öffentlich dokumentiert ist |
| Handy-Akku in der MFA | erledigt (wartet auf Test) | aacar `{aabatt}` | – |
| Tasten-Umbelegung (Lenkrad) | erledigt (aakeys v3) | Branch `48uzlx` | – |
| Radio-Neustart aus der Shell | wartet auf Test | hmi-ext aareboot | reboot.log prüfen |
| DCAN direkt (Fahrzeugdaten vom Radio aus) | verworfen | `reverse-engineering/DCAN_LIVE_READ_2026-12-01.md` | VIP besitzt die DCANs; Fahrzeugwerte nur über DSI |
| Golf-7-AID-Kombi statt analog | Idee | – | braucht Codierung/Verkabelung, nur auf Wunsch |

## D. Bluetooth, WLAN, Netzwerk

| Thema | Status | Verweis | Nächster Schritt |
|---|---|---|---|
| Bluetooth-Kopplungsverlust nach Absturz | läuft (ungelöst) | bt-pairing-persistence, BT_PERSIST | `/persistence/pers_db.sql.gz` wird nie geschrieben; prüfen, ob die Sicherung beim Start zurückgespielt wird |
| WLAN-Passwort geht verloren (#50) | offen | #50 | vermutlich gleiche Ursache wie Kopplungsverlust |
| WLAN ohne Zündung (#49) | blockiert | #49, Branch `9qwzu4` | Code-Schreiben in PhoneServer scheitert (EFAULT); Weg über Debug-Breakpoint wie pspatch v2 |
| PAN (Bluetooth-Netz) | zurückgestellt | Branch `77i7rb`, `pan_patch=0` | P2 auf P0879D wirkungslos; erst nach Lösung der Kopplung |
| BT-Telefonie in Breitband (WBS/mSBC) | wartet auf Test | PR #73 | btaudio.log nach Testtelefonat lesen |
| SBC-Bitpool | verworfen (nur per Modul-Flash) | PR #73 | – |
| Telefonie über aa-proxy `bt_sco` | zurückgestellt bis ca. 15.12. | PR #54 | Test mit aa-proxy-rs-Config |
| aa-proxy-Config-Export | teilweise (Logs 02.12., keine config.toml) | [`analysis/aa-proxy-export-befund.md`](analysis/aa-proxy-export-befund.md) | Ping/Timeout ist im Radio (`ping_to=8000`, RC37). Daniel liefert `config.toml` nach |
| BT/WLAN-Modul-Flash, 5 GHz | zurückgestellt (Bastelprojekt, ca. 16.12.) | PR #72, PR #71 | Daniel besorgt A1A-Modul (C-Firmware). C300 nie auf 01B flashen |
| USB-WLAN-Stick MT7921AU | verworfen | PR #67 | – |
| SSH über WLAN (Dropbear) | erledigt am Hotspot | PR #45 | SSH über **Heim-WLAN** noch unbestätigt |

## E. Display, Bild, CarPlay

| Thema | Status | Verweis | Nächster Schritt |
|---|---|---|---|
| Display-Auflösung / 720p | verworfen (Panel 800×480) | `display/`, display-panel | ABT DUV610-Firmware nebenbei suchen |
| Display-Helligkeit / Tag-Nacht | Analyse fertig | PR #63 | auf Wunsch HMI-Offset-Patch |
| Skin/DPI des VW-HMI | Analyse | Branch `se8gys` | – |
| CarPlay CP1 (60 fps usw.) | wartet auf Test | PR #55 | Fahrt mit iPhone |
| CarPlay #17–#23, #35 (Audit, Autostart, Metadaten, Kombi, Display, Wireless, Cover) | offen, nicht begonnen | #17–#23, #35 | nach AA-Wunschliste |

## F. System, Werkzeuge, Doku

| Thema | Status | Verweis | Nächster Schritt |
|---|---|---|---|
| AP-Schutz verstanden, nie berühren | erledigt | PR #47 | gilt für jeden Patch |
| SD-Overlay, gesamttest, GEM-Menü | läuft | PR #46, Branch `7yp1xk` | mit jeder neuen Variante aktualisieren |
| Full-Backup im GEM | wartet auf Test | PR #59 | GEM „Quellen, Größen anzeigen" zuerst |
| VIP-Firmware, Debug-Eingang | Analyse fertig | PR #57, #58, #60, #61 | nie theft_enable/dbg_lock |
| Android Automotive | verworfen | PR #66 | – |
| Repo-Doku nachziehen, Übersicht | erledigt | PR #69, `OVERVIEW.md`, dieses Backlog | Branch-Kette nach Freigabe nach `main` mergen |
| Funktionsatlas, Bibliotheken | offen | #6, #7 | – |
| Release-Kandidaten reproduzierbar | offen | #24 | nach Merge der Branches |

## VZE / Tempolimit im Kombi (Owner: Thread „VZE-Responder auf WeAct-Board bauen“)

| Thema | Status | Verweis | Nächster Schritt |
|---|---|---|---|
| VZE automatisch: Tempolimit nach Kurzstopp startete nicht ohne „Jetzt starten“ | wartet auf Test | App 1.0.41 (app-v1.0.41), Wachhund in VzeAutoService.ensureLimit | Beim nächsten Stopp prüfen; Log „Tempolimit lief nicht … starte es neu“ |
| „Nur bei wachem Auto“ (CarGate, Radio-BT oder Android Auto) | wartet auf Test | CarGate.java, 1.0.39 | Im Auto testen: Wohnzimmer kein MX+-Verbindungsversuch, Fahrt mit Radio-BT startet |
| Flash über Dongle-Tunnel (Radio antwortet nicht auf Link-Frames) | läuft | RC59-AA7D (plain_link) | Test am Radio |
| HERE-Tempolimit Ende-zu-Ende | wartet auf Test | HereLimit, Cache-Treffer im Log 06.12. | Lookup im Auto belegen |
| Platzhalterschild für WeAct-Responder | wartet auf Hardware | vze-platzhalterschild-werte.md (lokal) | Board kommt; Test Typ 02..08 mit Wert 0 am Stand; Platzhalter = leere Schildliste |
| WiCAN Pro VZE | zurückgestellt | wican-pro-vze*.md | Durch WeAct-Responder ersetzt, falls Board funktioniert |
| A3 Radio im Handy-Hotspot finden / A4 Handy-Akku über Link | vorgeschlagen, nicht freigegeben | — | Daniel-Entscheidung |

---

## WiCAN Pro und WeAct VZE (Owner: geparkt (VZE))

1. WiCAN Pro VZE (Fork wican-fw, Zweig vze-pro, Release vze-20261204-2d0a3d1b): Offen sind OTA am Gerät, Ruhestrom, vze.log nach dem Abschließen (bleibt das Auto wach?) und Heartbeat-Wachhaltung. Test durch Daniel.
2. WeAct CAN485 VZE (Release fw-vze-weact-20261205-36e3d91c): Offen sind Ruhestrom im Leichtschlaf, RX-Wecken, Abgriffpin für den Kombi-CAN und BLE-Pairing ja/nein. Nie parallel zum WiCAN antworten.
3. App: Tempo per BLE an das Board senden (FFF2) fehlt. (Owner: SD-Paket, Radio und App pflegen)
4. Doku aus dem alten Branch claude/project-thread-lrvxu5 (Repo Mib2DelphiAppconnect60fpsmod, PR #89 geschlossen): übernommen nach docs/analysis/ (siehe Commit). Branch kann weg; nicht gelöscht.
5. Frage an Daniel: Gateway-Routing behalten oder WeAct am Kombi-CAN? Wo liegt die Ruhestrom-Grenze?
6. Upstream-Merge im Fork: Nachtlauf prüfen.

---

## Übergabe SD/Radio/App (Owner: SD-Paket, Radio und App pflegen)

Quelle: Übergabe-Datei 11.12.2026 (Tunnel, Hotspot, Sound, Radio-Tab, Dashboard, Navi-Ansagen, Update-Prüfung). Nichts wird ohne Daniels Auftrag gebaut.

- Tunnel App-Radio ohne MITM (Stand 07.12.): Offen: Test des nächsten APK (WLAN direkt per Beacon, Flash via WLAN, iperf). Beacon v2 (aaappd) für nächsten SD-Bau gesammelt.
- Hotspot / WLAN-Aushandlung: Offen: Fester-Handy-Hotspot-Modus (ACP aba7a8a, nicht gebaut). App 1.0.52 Changelog vorbereitet, VERSION noch 1.0.51. Test am Gerät mit Stock-Android-Hotspot.
- Sound-Menü in AA: Offen: Schreibpfad (snd set) nicht getestet. SOUND-Taste 13:86 am Gerät nicht gedrückt. MEDIA-Regel x:1 (SD-72) nicht getestet.
- Radio-Tab in der App: gemergt a9c0ff4, nicht am Gerät getestet. Offen: Gerätetest mit nächstem Paket.
- AA+ Dashboard modern: Branch app/dashboard-modern, in 1.0.52 gesammelt, kein APK gebaut. Offen: Build nur auf Daniels Auftrag, Gerätetest.
- Navi-Ansagen / Spotify-Pause: RC56-AA7A guidduck=1 nicht gerätegetestet. Prüfung nach Fahrt: G-Zeile mit sent=4 = behoben. Plan B guidmix.
- Paketversion anzeigen / Update-Prüfung (App): gesammelt auf main 6a9478a, nie gebaut oder kompiliert. Offen: Kotlin-Check-Build, dann Gerätetest.

## Nachträglich ergänzt auf main (11.12., aus Einzel-Backlogs übernommen)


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
| Lüftersteuerung des Radios (HKP) | **geparkt, kein Owner** (11.12.) | docs/hardware/luefter-thermik.md, tools/hkp/hkp_tables.py | Daniel will das Feature weiterhin. Lüfter wird vom HKP (78K0R) geregelt, Kurve und Override-Handler (Msg-ID 0x9E, Funktion 20) dekodiert. Offen: (1) Daniel prüft per VCDS, ob Steuergerät 5F unter Stellglieddiagnose einen Lüfter-Eintrag hat; (2) Freigabe für Lese-Diagnose mit OBDLink MX+ fehlt, bis dahin nichts an Steuergeräten; (3) Sender der Override-Nachricht und HiSIP-Zuordnung unbekannt, Funktion 6 nicht dekodiert; (4) Schwellwerte nur per Geräte-Lesezugriff (Konfigblock 6); (5) HKP-Flash nur mit ausdrücklichem OK. Therm-Logger läuft im gesamttest (Schalter THERM_LOG). Alter Branch claude/project-thread-t2qasq in Mib2DelphiAppconnect60fpsmod kann in GitHub gelöscht werden |
## Geparkt aus Thread "Alles nach main und bauen" (11.12.2026, ohne Owner)

| Thema | Stand | Offen / Frage an Daniel |
|---|---|---|
| Research-Übernahme aus dem Projektordner ins RE-Repo | Kandidatenliste erstellt, nichts kopiert (Daniel 06.12.: vollständig durchsuchen, Doku statt Binaries, Firmware-Binaries ausgenommen) | Neuer Owner nötig; Bericht übernommen/nicht übernommen steht aus |
| Workflow fw-vze-weact | rot, `firmware/vze-weact` fehlt im Repo | Quellen nachziehen oder Workflow deaktivieren |
| Gepatchte OEM-Libs ohne Quell-Kette | CarPlay CP60/libAirPlay.RX/libScreenStream.CP1 und libautoreceiver .v7/.v62 liegen als Build-Deps in `build-deps/radio-patched/` | Patch-Ketten dokumentieren/automatisieren (optional) |
| RC-Linien-PRs #91 #90 #81 #76 #74 #69 #68, #87, #92 (alt) und mib2patch #3–#7 | warten auf Daniels OK | Schließen/mergen entscheiden |
| Alte Branches löschen (Altrepo, ACP: build-sd-umbau, cu8e5t, hqefem, n7xiz0, w0nksa, sd-paket) | Proxy blockiert Löschen | Daniel löscht per GitHub-Oberfläche |
| `claude/`-Branch-Umbenennung | offen | Entscheidung Daniel |
| Branch 3xeqnv (Widget) | übersprungen, ersetzt durch myoaqe (AC+ Kompakt) | nur ablegen |
| PC-Reste | `mib2-firmware-split\` (inkl. fs0-Dumps) und `re-push\` auf Daniels PC | von Daniel löschbar |
| Screenshots App/AA | Platzhalter in `wiki/bilder/` im ACP-Repo | Daniel liefert Bilder |
| Radio-Flash über Tunnel | gelöst (06.12.) | nichts |

