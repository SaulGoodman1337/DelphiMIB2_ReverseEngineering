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
| Touch-Latenz in Android Auto (Evaluierung 08.12.) | **H0 gemessen 09.12.**: Radio-Anteil ≈ 2–4 ms (G→P 1 ms, P→reportTouch 1 ms), Antwortbild median 75 ms nach Bewegung (Handy+Dongle). H1 wirkungslos (ABT antwortete 101–108 nicht) → aatouch-Fix in ACP main e395efd, SD-71 | docs/android-auto/touch-latenz-aa.md §7, docs/fahrten-auswertung/test-20261209-0809-auswertung.md §5 | H2–H4 lohnen nicht; H1 mit SD-71 erneut messen; Hebel Handy/Dongle (H5, 80 MHz) |
| AA-Absturz nach Sitzungsende durch AA-Radio (09.12. 08:01, RC61) | **behoben in RC62-AA7G** (ACP main e395efd, Emulator + Actions grün, sha 2911ec09…), RC62 Standard/RC61 Rückfall, kommt mit SD-71 **SD-71 gebaut 09.12.** (dev, zip 14618b52); SD-72 enthält RC62 ebenfalls. | docs/fahrten-auswertung/test-20261209-0809-auswertung.md §2 | Gerätetest |
| App-Paketliste falsch sortiert (SD-68 vor SD-70), Update-Prüfung hätte älteres Paket angeboten; MEDIA-Taste öffnet Launcher statt AA-Hauptbildschirm | **behoben** in App 1.0.46 (eigene Sortierung) und SD-72 (aakeys `x:1 = screen+aa:3+aa:4`), ungetestet | docs/fahrten-auswertung/test-20261209-0837-auswertung.md §2, §4 | Gerätetest: Paketliste neueste zuerst; MEDIA aus VW-Menü zeigt AA-Hauptbildschirm |
| Logs 09.12. 08:09 (SD-68): mcpfast 6,7→3,5 ms bestätigt, vkeep inkl. Rückwärtsgang bestätigt, WLAN_AUTO bestätigt, mcp.sh-Status- und wlan.sh-Fix | ausgewertet, Fixes in ACP main e395efd (SD-71, noch nicht gebaut) | docs/fahrten-auswertung/test-20261209-0809-auswertung.md | SD-71 bauen, wenn Daniel es anordnet; erstes IDR-Bild 75–146 ms: Ursache gefunden, Fix mcpfast v3 auf ACP main (nicht gebaut, siehe android-auto/BACKLOG); offen: MCP-Logger gepuffert |
| CPU-Kern-Aufteilung (AA auf einem A15, HMI+Touch auf dem anderen, schaltbar) | läuft, für **heute Abend** zugesagt | #32, Thread „Touch-Latenz" | Bauen und als Schalter ins gesamttest |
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

| Thema | Status | Verweis | Nächster Schritt |
|---|---|---|---|
| VW-Soundmenü in Android Auto (Lautstärken, Dynaudio Klangcharakter/-fokus, Touchton, Navi-Ansagen bei Telefonat) | v1 gebaut 08.12. (aasound + App 1.0.43); v2 09.12.: SOUND-Taste öffnet AA-Seite (aakeys v4.2), neue AA-Seiten mit Bildern, Handy-Tab Sound -> App 1.0.45 + SD-70 (dev); nicht am Radio getestet | [docs/radio-hmi/vw-soundmenue.md](../radio-hmi/vw-soundmenue.md), ACP features/aa-hmi-ext/src/aasound, app car/SoundScreens.kt | **09.12. abends geprüft:** Schreibweg nie getestet, nicht defekt: Logs 08:09/08:37 enthalten nur `snd get`, nie einen Setzbefehl (App hat nichts gesendet); Strecke für get/set identisch. Test: SOUND-Taste kurz/lang, Tab Sound am Handy, Kachel „Sound“ in AA, Werte erscheinen? **Einen Regler bewegen**, wirkt es und zeigt das VW-Menü es? Danach optional mehr EQ-Bänder (DSISound setEqualizer, Verstärker prüfen) |
| VW-Fahrzeugmenü (CAR → Einstellungen) als eigene AA-App „Fahrzeug-Einstellungen“ (Daniel 09.12. 21:01) | gebaut 09.12. (Quellen): HMI-Komponente aasetup + aaapp v6 + GEM-Seite „AA Fahrzeug-Einstellungen“ + App 1.0.48 (dritter CarAppService), auf ACP main, nicht gebaut (kein SD-/APK-Bau ohne Daniels Anweisung, App-Prüfbau app-dev) | [docs/radio-hmi/vw-fahrzeugmenue.md](../radio-hmi/vw-fahrzeugmenue.md), research/hmi-car/, ACP features/aa-hmi-ext/src/aasetup, app car/SetupScreens.kt | Test nach nächstem Dev-Bau: erscheint „Fahrzeug-Einstellungen“ im AA-Launcher, welche Gruppen/Punkte zeigt sie, wirkt ein Schalter (z. B. Tagfahrlicht, Spiegel anklappen) und zeigt das VW-Menü es? Logzeilen `aasetup`/`aaapp cmd car`. Nachtrag 09.12. abends nach Daniels Antworten (alle 5 umgesetzt, auf main, für Sammelbau 23 Uhr): aasetup v2 mit Radio-SETUP (Anzeige), Uhrzeit/Datum, Einheiten, Öl-Reset, Werkseinstellungen; aakeys v4.3 CAR-Taste x:6 = setup (Code 6 aus VW-Konstanten, im aakeys.log bestätigen); Kachel „Fahrzeug“ in AppConnect+. Test: CAR kurz/lang, Uhrzeit +/−, Einheit umschalten, Sound-Regler bewegen |
| Fahrzeugwerte in der MFA (aacar, Ladedruck usw.) | erledigt | PR #53 | Werteliste im Kombi-Telefonmenü „Calls“ (flach, Temperaturen oben); Telefon-Startseite ÖL/DSG (`phone_dev`/`phone_net`). „Call failed“ beim Anwählen bleibt (stiller Abbruch vom Classifier blockiert, Diff in `/mnt/project-files/aacar/phone-list/`) |
| VZE-Responder auf WeAct CAN485 (Fehlermeldung weg, Platzhalter „kein Schild“, weicht der App aus, OTA per WLAN mit Rollback) | gebaut, wartet auf Board (kommt die Tage) | `docs/kombi-vze-mfa/vze-weact-responder.md`, ACP `firmware/vze-weact/`, Release `fw-vze-weact-*` | Board per USB einmal flashen (`*-komplett-0x0.bin`), Pins im Startlog prüfen, am Stand Testmodus Typ 02–08, Einbau Kl.15 + 120 Ω aus. Offen: Kombi-CAN-Pins (Stromlaufplan), Ruhestrom bei Kl.30. App-Teil „VZE-Modul (WeAct)“ liegt auf main, kommt mit der nächsten angeordneten APK |
| Tempolimit in der MFA per OSM und eigener Android-App | läuft | PR #64, #65, PR #56, Thread „Tempolimit per Handy-App in die MFA" | **Radio-Seite fertig** (`{limapp}` aus `limit.txt`). Offen: App ↔ Radio-Verbindung, Test auf der Fahrt |
| Kommunikation Android-App ↔ Radio (aaappd über WLAN/PAN) | läuft | PR #56, Thread „Tempolimit per Handy-App in die MFA" | Daniel 02.12.: eigener Thread kümmert sich darum, dass die App sicher mit dem Radio spricht |
| AA-Fahrzeug-App (CAR-Menü als AA-App, Logs, Einstellungen) | wartet auf Test | PR #56, APK 0.6 | GPS-Quelle (handy-gps.log vs. gps.log tx=1) aus Fahrt vergleichen |
| Automatische Update-Prüfung (App beim Start, SD-Image bei AA + Tunnel, mit Rückfrage) | wartet auf Test (app-v1.0.37, 06.12. 10:17) | ACP main 6a9478a + b7ae75d, Thread „Update-Prüfung beim App-Start und SD-Image", Doku `wiki/App.md` | In app-v1.0.37 gebaut (Pipeline grün, sha 9136a396). Erst SD-Bauten ab jetzt tragen `Release: <tag>` in VERSION.txt; Karten bis rc59 gelten als „Stand unbekannt“ und bekommen das neueste Image einmal angeboten. Test: App mit altem Stand öffnen, AA + Tunnel verbinden |
| Update-Kanal Stabil/Dev für App und SD-Pakete + ausführlicher Changelog aus den Release-Texten (Daniel 09.12.: „Dev-Update gehört zur Dev-App, bis ich sage, dass es stabil ist“; „Changelog kommt aus dem Release“) | gebaut 09.12.: app-v1.0.44 + sd-69 (dev); Sammelbau ~08:25 app-v1.0.45 (dev, APK sha f1cc996d: Navi-Vorschlagskarte LSPosed PR #4, Sound v2) + sd-70-20261209 (dev, ZIP sha e7f8f221: GStreamer-Probe GST_PROBE, SOUND-Taste aakeys v4.2), wartet auf Test; erster stabiler Stand nur auf Daniels Ansage | ACP `update/UpdateLogic.java` (Hosttest), `update/ChannelSwitch.kt`, Pakete-Seite, Workflows `app-apk.yml` (neu = dev-Vorabversion, stabiles Release wird nie überschrieben), `build-sd.yml` (Eingabe kanal dev/stabil, Standard dev), `release-kanal.yml` (Freigabe dev→stabil und zurück), `.github/scripts/release_notes.py`, `app/android/CHANGELOG.md`, Doku `app/android/README.md` 3.1a; RE `docs/android-auto/update-kanal-stabil-dev.md` | Freigabe nur auf Daniels Anweisung: `release-kanal` mit Tag + stabil. Test: Kanal Stabil wählen (App 1.0.44 dev → Rückwechsel-Hinweis auf 1.0.41), Kanal Dev → keine Meldung; SD: Kanal Stabil mit Dev-Karte → Angebot „Zurück auf stabiles SD-Paket“ (bisher sind alle SD-Releases dev/test, erst nach einer Freigabe sinnvoll). Offen: alte Release-Texte (bis SD-68/app-v1.0.41) haben keinen ausführlichen Changelog. **09.12. (Daniel 09:00):** SD-Freigabe auf stabil = eigener Stabil-Bau ohne Logging/Testdinge (neue Nummer); App 1.0.47 (ACP main 9440385, nicht gebaut): SD-Kanal zeigt nur eigene Pakete, Kartenwechsel dev↔stabil per `sdChannelSwitch`, Knöpfe Rückfall/Bestätigen + Probelauf-Texte entfernt (delphi.sh v3). Hinweis an Paket-Thread: Stabil-Bau sollte vom freigegebenen Tag statt main HEAD bauen |
| GStreamer-Probe auf dem Radio (gstprobe info + lat, Schalter GST_PROBE, 240 s nach Start, mods/log/gst.log) | gebaut in SD-70 (dev), wartet auf Test | ACP `sd-karte/mods/bin/gst/gst.sh`, build-sd-Schritt aus `features/gstreamer-qnx`, GEM „AA Diagnose“; `docs/android-auto/gstreamer-qnx-portierung-latenz.md` | gst.log von Daniel holen: läuft gstprobe (rc=0)? Latenz min/avg/max; danach entscheiden, ob eine eigene AA-Pipeline lohnt |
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
| aa-proxy-Config-Export | ausstehend | aa-proxy-setup | Daniel exportiert die aa-proxy-Config, dann Ping/Timeout (Wunsch 17) abstimmen |
| BT/WLAN-Modul-Flash, 5 GHz | zurückgestellt (Bastelprojekt, ca. 16.12.) | PR #72, PR #71 | Daniel besorgt A1A-Modul (C-Firmware). C300 nie auf 01B flashen |
| USB-WLAN-Stick MT7921AU | verworfen | PR #67 | – |
| App ↔ Radio ohne MITM (WLAN direkt im Handy-Hotspot, Fund per Beacon/Scan) | **gesammelt, nicht gebaut** (07.12.) | `docs/android-auto/app-radio-ohne-mitm.md`, ACP `RadioFinder.java`, Hosttest `RadioFinderTest` | Mit der nächsten APK (Bau nur auf Daniels Anweisung): AA ohne MITM + Hotspot, debug.log „WLAN direkt aktiv … über Beacon“, Flash testen. aaappd-Beacon v2 (gerichteter Broadcast, r=) wartet auf den nächsten SD-Bau. Daniel 07.12. 11:53: Klartext-Patch #75 zusätzlich als Rückfall gebaut (Zeile darunter) |
| App ↔ Radio über den Dongle ohne MITM: aa-proxy-Patch `plain_link` + RC59-AA7D (#75, Rückfall hinter WLAN direkt) | **gebaut, wartet auf Test** (07.12.) | `docs/android-auto/aa-proxy-plain-link.md`; buildroot main `external/package/aa-proxy-rs/0001-plain_link-*.patch` (aa-proxy-rs gepinnt 35a266d); ACP `features/aa-rc/rc59-aa7d` (emu_rc59 37 grün), RadioFiles-Meldung pr=0 | Dongle-Image aaw1-cs317 gebaut (buildroot-Lauf 47806891341 grün, Artefakt aaw1-cs317-swu), nur auf Daniels Anweisung einspielen, `mitm=false`, `plain_link=true`; RC59 ins nächste SD-Paket (Paket-Thread, Bau auf Anweisung); Prüfplan Abschnitt 5; Upstream-PR an aa-proxy-rs durch Daniel |
| WLAN automatisch aushandeln: App-Hotspot (Local-Only) + Zugangsdaten über den Tunnel, Radio verbindet sich per DSIWLAN (aawlan) | **am Gerät bestätigt 09.12.** (Logs 08:09): Radio verbindet sich ~10 s nach AA-Start mit dem App-Hotspot, WLAN direkt aktiv nach ~40–55 s; wlan.sh prüft nach dem Verbinden jetzt alle 2 s statt 30 s (ACP main e395efd, SD-71). Davor: Test gebaut 07.12. | `docs/android-auto/wlan-aushandlung-tunnel.md`; ACP `link/WlanAuto.kt` (App 1.0.42 app-dev), `features/aa-hmi-ext/src/aawlan`, Schalter `WLAN_AUTO` (an), `aawlan.cfg` | Daniel: Test-SD **sd-65-20261207** (Kanal test) + App 1.0.42 (Release app-dev), Prüfplan Abschnitt 5. Offen zu beobachten: Hotspot-Start im Vordergrunddienst, AA-Abbruch bei STA+AP, Band (Log), Ergebnis requestConnectNetwork in wlanap.log |
| aa-proxy abspecken, Einstellungen in AppConnect+, Dongle-Latenz (Evaluierung 08.12.) | Evaluierung fertig, wartet auf Daniels Messungen M0–M2 | `docs/android-auto/aa-proxy-fork-evaluierung.md` | M0: `iw dev wlan0 info` + `station dump` unter AA (20 MHz bestätigen); M1: hostapd 80 MHz + SGI + DTIM 1 im Overlay; M2: `usb_gadget_write_transfer_bytes=16384`; je Fahrt `jitter=1`. Auf Anweisung: buildroot A1 (ohne WASM/OpenSSL) + A2 (wican/obd raus) + Patch 0003 Kanalbreite; App B1 (Dongle-Seite über Rückwärtsbrücke 9999) mit der nächsten befohlenen APK. H5 (IP_TOS EF) gestrichen |
| Dongle-Image als drittes Produkt (Release-Workflow, Kanäle dev/stabil, Anzeige/Flash in der App) | **Workflow fertig** (ACP main bd0b070: Submodul dongle/buildroot, build-dongle.yml, release-kanal.yml kennt dongle-*); Dongle-1 dev läuft (Run 48409858983) | `docs/android-auto/update-kanal-stabil-dev.md` Abschnitt Drittes Produkt | App-Thread: Dongle-Updates anzeigen + flashen (nächste App-Version nach 1.0.48); Entschlacken/App-Steuerung evaluiert Thread „Dongle-Image ausreizen und über App steuern“ |
| Dongle 80-MHz-Kanal: aa-proxy-rs-Patch 0002 `wifi_channel_width` + CS317-Template (DTIM 1, hostapd-start mit 20-MHz-Rückfall) | **Test 09.12. 08:37: 80 MHz kommt nicht hoch**, hostapd-start fiel auf 20 MHz (Kanal 36) zurück; Treiber setzt Land CN/38 mit eingebauter CLM von 2014. hostapd-start v2 (buildroot main 49e006e, nicht gebaut): Fehler ins Syslog + 40-MHz-Stufe. **gebaut 08.12.** (buildroot-Lauf 48037436747 grün, main f108d9d, Artefakt aaw1-cs317-swu, sha256 f4b38703…), wartet auf Einspielen + Test; **Upstream-PR an aa-proxy-rs vorgemerkt** (noch nicht geöffnet) | `docs/android-auto/aa-proxy-fork-evaluierung.md` Abschnitt 5; buildroot `external/package/aa-proxy-rs/0002-*.patch`, `external/board/aaw1-cs317/rootfs_overlay` | Daniel spielt das .swu ein (nur auf seine Anweisung), prüft `logread \| grep hostapd-start`, `iw dev wlan0 info` (80 MHz), Fahrt mit `jitter=1`. Bewährt → PR 0002 an aa-proxy/aa-proxy-rs + Template-PR an aa-proxy/buildroot |
| Dongle-Ländercode CN/38 → US/0 (bcmdhd `config.txt`, Ursache für den 20-MHz-Rückfall vom 09.12.) | **gebaut 09.12.** (buildroot-Lauf 48258670642 grün, main 953007b, Artefakt aaw1-cs317-swu, sha256 31a31f0f…, inkl. hostapd-start v2), wartet auf Einspielen; **zusammen mit dem 80-MHz-Patch als Upstream-PR vorgemerkt** (aa-proxy-rs 0002 + aa-proxy/buildroot CS317), nicht geöffnet | `docs/android-auto/aa-proxy-fork-evaluierung.md` Abschnitt 6 | Daniel spielt die .swu ein; `logread \| grep hostapd-start`: `Country code: US (US/0)` + `vht_oper_chwidth=1`; sonst Fehlerzeilen/Kanalflags auswerten |
| Dongle-Optimierungspaket: USB-Transfer 16 KiB (einmalig per S92aa-proxy-tune), aa-proxy nice -10, aa-proxy-rs ohne WASM/OpenSSL, wican/obd raus | **gebaut 09.12.** (buildroot-Lauf 48393565439 grün, Artefakt aaw1-cs317-swu, sha256 91b80648…, aa-proxy-rs 20,7 statt 32,3 MB, .swu 35,4 statt 43,4 MB; auf US/0 + 80 MHz), wartet auf Einspielen; zusammen mit US/80 MHz vorgemerkt; Gerätetest von US/80 MHz steht noch aus | `docs/android-auto/aa-proxy-fork-evaluierung.md` Abschnitt 7 | Daniel spielt ein: `logread \| grep -E "cs317-tune\|hostapd-start"`, AA startet? Fahrt mit `jitter=1`. Bei AA-Problemen `usb_gadget_write_transfer_bytes=0` in der Web-UI |
| Dongle-Latenzpaket (Ziel maximale Latenz, Evaluierung 09.12. abends): aa-proxy-rs 0003 Richtungen parallel, 0004 USB-Pipelining, 0005 `latency_stats`, 0006 `phone_keepawake_ms` (Handy-WLAN döst bei ruhigem Bild → Touch median 75/max 136 ms), `bcmdhd.dhd_idletime=0`, CPU-Tiefschlaf aus, Tune v2, `/etc/cs317-kanal` | **gebaut** (buildroot-Branch `dongle-latenz`, Lauf 48414917325 inkl. 0007 Quickack/TCP-Info, S95wlanstats), ungetestet | `docs/android-auto/dongle-latenz-ausreizen.md` | nach grünem Lauf Merge buildroot main + Release-Thread (Submodul, dongle-Release dev, Stabil-Bau schreibt `stabil` in `/etc/cs317-kanal`); Daniel: Messplan §9 (phone_rtt, assembly, Touch ruhig); falls Handy trotz Ping döst: L8 beacon_int 50; danach App-Dongle-Seite (§7) mit der nächsten APK; Upstream-PRs 0002–0006 nach Gerätebestätigung |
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
