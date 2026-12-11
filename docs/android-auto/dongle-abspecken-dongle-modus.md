# Dongle-Image abspecken, schlanke Oberflächen und Dongle-Modus (10.12.2026)

Auftrag Daniel 10.12. 10:32/10:34: Medien, Overlay, Companion-BT und Web-UI per Feature-Schalter
abschaltbar machen (Upstream-PR vormerken) und für unser Image ausbauen, eigenes schlankes Web-Interface,
schlankes Flash-Interface, sonstige ungenutzte Funktionen raus; Dongle-Modus prüfen. 11:02: Dongle-Modus
einbauen, Standard machen, optimieren, 100-ms-Anstoßen bewerten.

Stand: aa-proxy-rs-Patches 0012–0015 auf buildroot main (dd7bc48, 0022-Rebase 96e478b), ACP 1619b7e
(Submodul + dongle/CHANGELOG, Dongle-4 gesammelt, NICHT gebaut, nicht am Gerät getestet).

## 1. Feature-Schalter (Patches 0012–0014, Upstream-PR-Kandidat, nicht eingereicht)

| Feature | Module | Crates |
|---|---|---|
| `media` | media_tap, mpegts, album_art_inject, map_album_art(_h264), display, inject_displays, sdr_ui_preview | rust_h264, png |
| `overlay` | overlay, overlay_vars, overlay_data_api, v4l2_m2m, cvi_codec (`cvi` ⇒ `overlay`) | rusty_h264, rust_h264, fontdue |
| `companion-bt` | companion_bt, companion_http | – |
| `web-ui` | static/*.html/css/js/webp (≈450 KB, include_str!) | – |
| `bt-audio` | bt_sco, bt_sco_echo, bt_sco_media_bridge, hfp_guard | – |

Alle fünf stehen in `default`, ein normales `cargo build` ändert sich nicht.

**Technik:** Ist ein Feature aus, ersetzt `#[path = "stub/<modul>.rs"]` das Modul durch einen Stub mit
gleicher API ohne Funktion. Kein Kanal wird registriert, nichts injiziert, Web-Endpunkte antworten „not
built in“, `bt_sco::spawn` scheitert sauber. Begründung: mitm.rs (5,4 k Zeilen) und web.rs bleiben fast
unverändert. cfg-Gates quer durch diese Dateien würden jeden Upstream-Merge in Konflikte treiben;
Stubs ändern nur lib.rs, Cargo.toml und src/stub/.

Weitere Codeänderungen:
- bluetooth.rs überspringt das Companion-Setup samt pairable/discoverable.
- web.rs: Ohne `web-ui` liefert `/` die Datei `/usr/share/aa-proxy-rs/www/index.html`. Alle API-Routen bleiben.
- Zwei Media-Tap-Tests sind an `media` gebunden.

Tests:
- cargo check: ohne Features, jedes Feature einzeln, media+overlay, Standard.
- cargo test --lib: 138 (Standard) bzw. 47 (ohne Features) grün.

**Buildroot:**
- `aa-proxy-rs.mk`: Die anderen Boards nennen `AA_PROXY_RS_FULL_FEATURES = media,overlay,companion-bt,web-ui,bt-audio` explizit.
- cs317 baut weiter mit `--no-default-features`, also ohne alle fünf.

## 2. Was im cs317-Image bleibt / fliegt

**Bleibt:**
- Passthrough mit plain_link, Bluetooth-Handshake, hostapd.
- Die komplette HTTP-API. Die App nutzt /config, /config-data, /config-entry, /version, /latency-stats, /sysinfo, /bootdiag, /download, /restart, /reboot und /ws über die Rückwärtsbrücke 9999.
- swupdate mit POST /upload auf :8080 (App-Flash) und der A/B-Rückfall.
- dropbear als Rettungsweg.
- MTP-Vorlauf (`legacy`): ungeprüft, ob der MIB2 ihn braucht.

**Fliegt:**
- Upstream-Web-UI.
- swupdate-Standardwebsite (`BR2_PACKAGE_SWUPDATE_INSTALL_WEBSITE=n`).
- Medien, Overlay, Companion-BT, BT-Audio/HFP-Guard.
- Vorher schon entfernt: WASM, OpenSSL, WiCAN, OBD.
- Init-Dienste und Kernel entschlackt der Boot-Thread (`dongle-boot-kernel.md`).

## 3. Schlanke Oberflächen (cs317-Overlay)

- `/usr/share/aa-proxy-rs/www/index.html` (5,6 KB, ohne Abhängigkeiten):
  - Version/Image und Zustand (/sysinfo, alle 5 s).
  - Die wichtigsten Einstellungen oben (mitm, plain_link, WLAN, USB, Latenz, legacy, …).
  - Alle Einstellungen mit Filter, erzeugt aus dem Schema /config-data; Speichern je Feld über POST /config-entry.
  - Knöpfe für AA neu verbinden, Neustart, Log und Firmware-Update.
- `/var/www/swupdate/index.html` (2,4 KB): Upload als multipart an POST /upload (Feld `file`, Dateiname
  Pflicht, swupdate 2025.05 `mongoose_interface.c`). Fortschritt über WebSocket /ws mit den Nachrichten
  status/step/message/info. Danach startet der Dongle über swupdate.cfg `postupdatecmd` neu.

**Abwägung Flash:** Den mongoose-Webserver von swupdate ganz zu entfernen und den Upload in aa-proxy-rs
nachzubauen, wurde verworfen. Dann hinge die Flashbarkeit an einem laufenden aa-proxy-rs; ein Image mit
abstürzendem Proxy bootet sauber, der bootcount wird zurückgesetzt, und der Dongle wäre nur noch per SSH zu
retten. Der swupdate-Server ist unabhängig vom Proxy und kostet nur ein paar hundert KB.

## 4. Dongle-Modus (`dongle_mode`)

**Original aawgd (WirelessAndroidAutoDongle, Commit c06df24/PR 72):**
- Alias `AndroidAuto-Dongle-<suffix>`.
- BLE-Advertisement mit AA-Wireless-UUID `4de17a00-52cb-11e6-bdf4-0800200c9a66`.
- Kein HSP-Stub; laut Autor bessere Anrufaudio-Führung, weil Android Dongles nativ kennt.
- `ConnectProfile("")` an alle Geräte alle 20 s, bis das Handy RFCOMM (Kanal 8) öffnet.
- Bluetooth bleibt an.
- v0.4.0 machte den Modus zum Standard, v0.4.1 nahm das „wegen Zuverlässigkeitsproblemen“ zurück.

**aa-proxy-rs vor 0015:**
- Der Alias musste per Hand gesetzt werden; es gab kein BLE.
- Nur ein einziger `connect()`.
- Commit ce57609 (04/2026) sollte laut Text den eigenen Alias prüfen, prüft aber den Namen des Handys. Folge: ein Handy wie „Pixel 8 Pro“ wird übersprungen, und es kommt nie ein Anstoß.

**Android-Seite:**
- Das Handy öffnet das AA-Wireless-RFCOMM zum Server-Profil des Dongles, sobald Bluetooth steht und es das Gerät als Auto/Dongle einstuft.
- Laut open-android-auto `wireless-bluetooth-setup.md` braucht ein Head-Unit dafür HFP.
- Die Erkennung über den Namen ist inzwischen im Gearhead-Code bestätigt (jadx auf `base.apk`, siehe §6): Phenotype-Flag `dongle_device_name_matches`, Standard „Intercooler,AndroidAuto-“, geprüft mit `name.contains(...)`.

**Patch 0015 (Standard upstream aus, cs317 über S44 Tune v5 an):**
- Prüft den eigenen Alias. Mit leerem btalias ist der Standardname `AndroidAuto-Dongle-<Seriennummer>`.
- BLE-Advertisement mit AA-UUID und Alias.
- Anstoß-Schleife: `connect()` an die bekannten Handys, bereits verbundene werden übersprungen.
- `dongle_mode_retry_ms` (Standard 100) ist die Pause zwischen den Pages.
- `dongle_mode_fallback_secs` (Standard 10): Ohne RFCOMM wird für die Sitzung der HSP-Stub registriert und der normale Weg genommen.
- Dazu cs317 `main.conf` mit `FastConnectable=true` (Boot-Thread, abf3329).

**Bewertung „alle 100 ms“:**
- Ein BR/EDR-`connect()` ist ein Page-Vorgang, und der Controller paged immer nur ein Gerät zur selben Zeit.
- Ein Page endet von selbst: mit Verbindung, mit Ablehnung oder nach dem Page-Timeout (BlueZ-Standard 0x2000 Slots = 5,12 s).
- 10 Versuche pro Sekunde sind deshalb nicht möglich. „100 ms“ heißt: nach jedem Page-Ende 100 ms Pause, dann der nächste.
- Gegenüber 20 s (aawgd) bzw. 1–2 s (Normalmodus mit Tune v4) spart das die komplette Pause.
- Ein Handy im Page-Scan (Android-Standardintervall 1,28 s) antwortet im Mittel nach ≈0,64 s.

Grenze: Während der Dongle paged, kann er selbst nicht page-scannen. Der Verbindungsversuch des Handys
trifft nur die Pausen. Daher keine 0-ms-Schleife, und FastConnectable verkürzt das Page-Scan-Intervall
des Dongles auf 160 ms. Auf 5 GHz konkurriert das Paging nicht mit dem WLAN-AP.

**Messplan:**
1. Pixel neu koppeln: alten Eintrag „aa-proxy-…“ löschen, „AndroidAuto-Dongle-…“ koppeln.
2. Zündung an bis AA-Bild, mehrmals messen, mit /bootdiag-Phasen und Log-Zeilen `(dongle_mode)`.
3. Vergleich `dongle_mode=false`.
4. Gegenprobe `dongle_mode_retry_ms` 100 gegen 500.

Zurück: `dongle_mode = false` in der Einstellungsseite oder der App.

## 5. Upstream-PR (vorgemerkt, nicht geöffnet)

Drei getrennte PRs an aa-proxy/aa-proxy-rs, jede für sich anwendbar:

1. **Namensprüfung im dongle_mode (Daniel 10.12. 11:18: „PR merken“).** Minimal, nur die Fehlerkorrektur für ce57609,
   ohne BLE, Schleife oder Rückfall. Patch direkt auf upstream 35a266d:
   `docs/android-auto/upstream-pr/aa-proxy-rs-dongle_mode-own-alias.patch` (lokaler Branch `upstream-dongle-alias`).
   - Inhalt: In beiden dongle_mode-Zweigen (Session-Start und Phone-Trigger in `src/bluetooth.rs`) wird nicht mehr
     `device.name().starts_with("AndroidAuto-")` des gekoppelten Handys geprüft, sondern einmal der eigene
     Adapter-Alias (`adapter.alias()`). Fehlt dort das Präfix, gibt es eine Warnung. `device.connect()` geht danach an
     alle gekoppelten Geräte, egal wie sie heißen. Neu: Konstante `DONGLE_MODE_ALIAS_PREFIX`, Funktion
     `dongle_mode_alias_ok()`, Unit-Test `dongle_mode_checks_own_alias_prefix`.
   - Geprüft: `cargo fmt --check` sauber, `cargo check` ohne neue Warnungen (5 vorher, 5 nachher), Test grün.
   - Begründung für upstream: Handys heißen „Pixel 8 Pro“ usw. Das Präfix gehört dem Dongle, daran erkennt Android
     ihn. Mit der alten Prüfung wurde der Anstoß bei normalen Handys nie gesendet.
2. **0012–0014: Feature-Schalter** als eine PR.
3. **0015-Rest: BLE-Anzeige, 100-ms-Schleife, HSP-Rückfall, Standard-Alias.** Baut auf PR 1 auf (unser 0015 enthält
   die Namenskorrektur bereits, für upstream wird er nach PR 1 auf den Rest reduziert).

Alle erst nach Gerätetest öffnen und nur auf Daniels Wort. Für unser Image ändert sich nichts: die Serie 0012–0015
bleibt wie sie ist.

## 6. Dongle-4 im Auto (10.12. abends): Kopplung hängt, Ursache Kopplungs-Agent (Patch 0030)

**Befund Daniel 10.12. 19:31–19:37 (Dongle-4, App 1.0.52):**
- dongle_mode funktioniert („hervorragend“), aber ein neu zu koppelndes Pixel bleibt bei „Wird gekoppelt…“ für
  „AndroidAuto-Dongle-72f495“ stehen.
- Die App meldete „aa=0“ (eigener Fehler, in App 1.0.53 behoben: `RadioFiles.push` entscheidet jetzt über `rd=1`).

**Name geprüft – der Name war richtig.** Gearhead (Android Auto, `base.apk`, jadx):
- `WirelessProjectionInGearhead__dongle_device_name_matches`, Standard `"Intercooler,AndroidAuto-"`, wird an `,`
  getrennt, jeder Eintrag mit `name.contains(eintrag)` gegen den BT-Namen geprüft (ConnectivityEventHandlerImpl).
  „AndroidAuto-Dongle-72f495“ enthält „AndroidAuto-“ und gilt damit als Dongle.
- `third_party_dongle_name_regexps`, Standard Base64 `Cg1BQVdpcmVsZXNzLS4q` = Protobuf-String `AAWireless-.*`
  (Klasse aejw). Nur Telemetrie-Einstufung `WIRELESS_THIRD_PARTY_DONGLE`, nicht nötig für die Verbindung.
- Folge: Kein festes Namensschema über das Präfix hinaus; Groß-/Kleinschreibung von „AndroidAuto-“ muss stimmen.

**Echte Ursache:**
- In upstream aa-proxy-rs registriert nur `companion_bt::register_companion_pairing_agent` (aufgerufen aus
  `start_companion_bt`) den Standard-Kopplungs-Agenten bei BlueZ (`RequestDefaultAgent`).
- Patch 0012 schaltet für cs317 das Feature `companion-bt` ab, dadurch gab es **keinen Agenten** mehr.
- BlueZ kann dann eine eingehende Kopplung mit Secure Simple Pairing (Numeric Comparison) nicht bestätigen; das
  Handy wartet, bis es aufgibt. Schon gekoppelte Handys sind nicht betroffen, deshalb fiel das erst nach dem
  Neukoppeln für den neuen Alias auf.

**Patch 0030 (buildroot ba097f1, `external/package/aa-proxy-rs/0030-…`):**
- Neue Datei `src/pairing_agent.rs`, `register_phone_pairing_agent(session)`: `request_default = true`;
  RequestConfirmation und RequestAuthorization vertrauen dem Gerät (`set_trusted(true)`) und bestätigen; PIN `0000`,
  Passkey 0 für Altgeräte; AuthorizeService erlaubt.
- `start_companion_bt`: Ist `enable_companion_bt` aus oder das Feature nicht gebaut, wird statt des Companion-Agenten
  dieser Agent registriert (Handle bleibt im Feld `companion_pairing_agent`, damit er nicht sofort abgemeldet wird).
- Sicherheit: Der Agent nimmt jede Kopplung an, solange der Dongle koppelbar ist. Das entspricht dem
  Companion-Agenten upstream (auch der bestätigt ohne Rückfrage); der Dongle hat keine Anzeige für einen Vergleichscode.
- Geprüft: Serie 0001–0030 auf 35a266d anwendbar, `cargo check --no-default-features` ok, Lib-Tests 48 grün.
  Nicht auf dem Gerät getestet.
- Gebaut als **Dongle-5 (dev)** auf Daniels Auftrag 10.12. 19:44 (Lauf 48632162903).

**Notbehelf ohne neues Image** (SSH `root@10.0.0.1`):
`bluetoothctl` → `agent on`, `default-agent`, dann am Handy koppeln.

**Rückweg Dongle-3 mit Dongle-4-Einstellungen:** Tune v5 hat `dongle_mode = true` in `/etc/aa-proxy-rs/config.toml`
geschrieben (liegt auf /data, gilt für beide Slots). Dongle-3 hat noch die fehlerhafte Namensprüfung (ce57609) und
stößt das Handy nie an → Radio meldet „Unable to connect“. Abhilfe: `dongle_mode = false` setzen, alte Kopplung auf
Dongle und Handy löschen, neu koppeln. Nach dem Wechsel auf Dongle-5 bleibt `dongle_mode` dann aus, bis es in der
Einstellungsseite/App wieder eingeschaltet wird (Tune-v5-Marker ist schon gesetzt).

**Lehre:** Beim Abschalten eines Moduls per Feature prüfen, welche Nebenwirkungen es für andere Pfade hatte
(hier: einziger Registrierer des BlueZ-Agenten). Für die Upstream-PR 2 (Feature-Schalter) gehört 0030 dazu.


## 7. Config auf upstream-Defaults zurückgesetzt, Daniels Werte als Standard, MITM/Legacy raus (10.12. abends)

**Befund (Daniel 21:01–21:08, Dongle-3 nach Dongle-4/ML-1):** Radio „Unable to connect. Please check whether the mobile
device supports Android Auto.“, App ohne Tunnel. Die `config.toml` auf /data stand auf den upstream-Defaults:
`legacy = true`, `plain_link = false`, `dongle_mode = false`. Daniel hat in der Weboberfläche `legacy` aus- und
`usb_gadget_require_accessory_start` sowie `plain_link` eingeschaltet, danach lief AA und der Tunnel.

**Warum nichts zurückkam:** S44aa-proxy-tune setzt jede Version (v1–v5) genau einmal, Marker in /data. Die Marker waren
gesetzt, die Config aber neu angelegt. Die Image-eigene `config.toml` (Lower-Dir des /etc-Overlays) war immer die
upstream-Vorlage aus `generate_config` mit `legacy = true` (upstream-Commit 0964803 „enable legacy by default“).
Wann und wodurch die Datei auf /data neu entstand (Dongle-4, ML-1 oder Dongle-3), ist nicht belegt; dafür fehlt ein
Log-Download nach dem Vorfall.
**Nachtrag 11.12. (Test-Kernel-Thread, buildroot b7ec058):** Wahrscheinliche Ursache: ML-1 (Kernel 7.3.8) hat auf userdata
das ext4-Merkmal ORPHAN_PRESENT (orphan_file, ro_compat 0x10000) stehen lassen; 4.19 hängt /data dann nicht ein. `overlay_init` legt die Overlays trotzdem an, mit Upper-Dir auf dem Root-Dateisystem: Die Config ist die Image-Vorlage, Kopplung und Einstellungen fehlen. Fix userdata-fsfix (e2fsck/tune2fs vor dem Mount), für Dongle-6 gesammelt. Ein config.toml-Export von Daniel existiert nicht (Export 02.12. waren nur Logs).

**Technik legacy:** `legacy = true` schaltet vor das Accessory-Gadget eine MTP-Vorstufe (`run_mtp_stage`,
VID 18d1/PID 4ee1). Der MIB2 kommt damit nicht klar. `usb_gadget_require_accessory_start` wird im Code nur
innerhalb dieser Vorstufe ausgewertet; mit `legacy = false` ist der Schalter wirkungslos, bleibt aber wie von Daniel
gesetzt.

**Regel (Daniel 10.12.):** Seine Config-Werte sind der Standard, nie die upstream-Defaults.

**Umsetzung (buildroot a9ef36f, Dongle-5):**
- `board/aaw1-cs317/rootfs_overlay/usr/share/aa-proxy-rs/cs317-defaults.toml` = eine Quelle: `legacy = false`,
  `usb_gadget_require_accessory_start = true`, `mitm = false`, `plain_link = true`, `dongle_mode = true`,
  Latenzwerte (16384, Pipelining, Quick-ACK, Keepawake 0, BT 6/2 s).
- `aa-proxy-rs.mk` (nur cs317, Post-Install-Hook) schreibt sie in die `config.toml` des Images.
- S44 Tune v6 schreibt sie einmal in die bestehende Config **und bei jedem Start erneut**, wenn die Config wieder nach
  upstream aussieht (`legacy` nicht false und `plain_link` nicht true). Eigene Änderungen bleiben sonst erhalten.
  Hosttest (busybox sh): Reset erkannt, Nutzer-Einstellung `legacy = true` + `plain_link = true` bleibt, zweiter
  Start ohne Schreibzugriff.

**MITM und Legacy-USB komplett ausgebaut (Daniel 21:09, Patch 0031, buildroot cb98f26, für Dongle-6):**
- Cargo-Features `mitm` (rustls, `src/ssl*.rs`, MITM-Hälfte von `proxy()`, TLS-Methoden von `Packet`) und
  `legacy-usb` (`src/mtp/`, `run_mtp_stage`), beide upstream-Standard an; `openssl-backend` und `wasm-scripting`
  ziehen `mitm` nach. cs317 baut mit `--no-default-features`, also ohne beides. Andere Boards nennen sie in
  `AA_PROXY_RS_FULL_FEATURES`.
- Ohne die Features: `proxy()` immer Passthrough (plain_link unverändert, Test `passthrough_plain_link_end_to_end` grün),
  der Abschnitt „MITM“ (mitm, tls_backend und Unterabschnitte) und der Schlüssel `legacy` fehlen im Schema
  (`/config-data`, Einstellungsseite, generierte Vorlage). `AppConfig::load` setzt `mitm`/`legacy` auf false.
- `save()` schreibt `mitm = false` / `legacy = false` weiter in die Datei: Ein Rückfall auf ein älteres Image im
  anderen A/B-Slot hat den Code noch und muss den funktionierenden Wert lesen. Deshalb bleiben die beiden Schlüssel
  auch in `cs317-defaults.toml`.
- Geprüft: Serie 0001–0031 auf 35a266d anwendbar; `cargo check` ohne Features, mit `mitm`, mit `legacy-usb`, mit
  `openssl-backend` und mit allen Standard-Features grün; Lib-Tests ohne Features 49/49 (neu:
  `schema_and_config_drop_unbuilt_modes`). Nicht auf dem Gerät getestet.
- Hinweis zum Diff: Die MITM-Hälfte von `proxy()` steht jetzt in einem `#[cfg(feature = "mitm")]`-Block, rustfmt
  hat sie dadurch neu eingerückt (große, aber rein formale Änderung in `src/mitm.rs`).

## 8. Kopplungsdialog ohne „Koppeln“ (Dongle-5, 11.12. 07:52, Patch 0032)

**Befund:** Pixel „Mit AndroidAuto-Dongle-72f495 koppeln?“, Code 687598, „Gib den Kopplungscode ein und tippe dann auf
die Eingabetaste“, nur „Abbrechen“. Das ist Passkey Entry mit Eingabe am Dongle. Ein zweiter Versuch kurz danach klappte.

**Ursache:** bluer (0.17, `Agent::capability()`) leitet die IO-Capability aus den gesetzten Funktionen ab:
Tastatur = `request_passkey`/`request_pin_code`, Ja/Nein = `request_confirmation`/`request_authorization`/
`authorize_service`. Der Agent aus 0030 hatte beide Arten, also „KeyboardDisplay“. Damit darf die Gegenseite eine
Passkey-Eingabe am Dongle verlangen. Der Dongle beantwortete `RequestPasskey` mit 000000, das kann nie passen.
Dass der zweite Versuch ging, passt dazu, dass je nach Seite, die die Kopplung anstößt (Dongle-Anstoß im dongle_mode
oder Handy aus der Geräteliste), ein anderes Verfahren gewählt wird. Belegt ist das nicht (kein btmon-Mitschnitt).

**Fix 0032 (buildroot 964eadb):** keine Tastatur-Funktionen mehr → „DisplayYesNo“. Beide Seiten DisplayYesNo ergibt immer
Numeric Comparison: Handy zeigt Code und „Koppeln“, der Dongle bestätigt in `RequestConfirmation` selbst und setzt
das Gerät auf vertraut. Alte Geräte mit Legacy-PIN (vor BT 2.1) koppeln damit nicht mehr; ohne Belang für Android.
Serie 0001–0032 auf 35a266d gebaut, Lib-Tests 49/49. Nicht auf dem Gerät getestet. Für Dongle-6 gesammelt.

## 9. 2,4 GHz komplett aus, nur 5 GHz (Daniel 11.12. 10:31, Patch 0033)

**Anlass:** Die Laggs auf der Fahrt kamen von der Bluetooth/WLAN-Koexistenz auf 2,4 GHz (Dongle-5 lief wegen nicht
eingehängtem /data auf Kanal 6). `bluetoothctl power off` am Dongle ließ sie sofort verschwinden (Daniel 10:31).
Daniel: 2,4 GHz im Dongle-WLAN komplett abschalten, immer 5 GHz erzwingen, Option auch aus Web-UI/App entfernen.

**Umsetzung (buildroot 71de24e, Dongle-6, nicht gebaut):**
- Cargo-Feature `five-ghz-only` (upstream aus, cs317 an; Patch 0033). `AppConfig::normalize_wifi()` wird beim Laden
  und bei jedem Config-Update über die Web-API angewandt: `band = "5"`, `channel` nur 36..=165 (sonst 36),
  `wifi_version` 1 und 3 (nur 2,4 GHz) werden 5. Keine Erkennung, kein Rückfall. Das Schema (`/config-data`,
  Einstellungsseite) bietet `band` nicht mehr an; `channel` bleibt (nur 5-GHz-Kanäle wirken). Die App hat das
  Band nie als Schalter (`DongleApi.EDITABLE` ohne band).
- `hostapd-start` v4: Scheitern 80/40/20 MHz, wird die Folge bis zu 10 Mal im Abstand von 3 s wiederholt
  (`HOSTAPD_RETRIES`/`HOSTAPD_RETRY_SLEEP`), erst danach `/run/ap-failed`. Es wird nie auf 2,4 GHz gewechselt;
  aa-proxy-rs hält die WifiStartRequest wie bisher bis zu 15 s zurück und schickt sie dann trotzdem.
- Geprüft: Serie 0001–0033 auf 35a266d baut mit `five-ghz-only`; Lib-Tests mit und ohne Feature 50/50;
  `tests/hostapd-retry-test.sh` 6/6 (sofort, nach 3 und 5 Fehlstarts, nie, immer `hw_mode=a`);
  tune-v7-, ab-boot- und userdata-fsfix-Test grün. Nicht auf dem Gerät getestet.
- Bekannte Grenze: Kommt 5 GHz dauerhaft nicht hoch (z. B. WLAN-Firmware), gibt es nach 10 Versuchen (≈ 40 s) kein
  Dongle-WLAN. Gewollt, damit der Dongle nicht still auf 2,4 GHz mit Bluetooth-Störungen läuft.
