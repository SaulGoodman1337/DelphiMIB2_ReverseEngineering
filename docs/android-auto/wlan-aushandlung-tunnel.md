# WLAN-Aushandlung über den Tunnel: App-Hotspot → Radio verbindet sich selbst (07.12.2026)

Frage Daniel 07.12.2026: „Wir könnten doch den Hotspot einschalten und dann die WLAN-Daten über den Tunnel
durchreichen und das Radio dazu animieren, gegen den Hotspot zu verbinden. Wo ist der Haken? … Bau mal einen Test.“
Vorgaben: Passwortverlust im Radio egal (jedes Mal zufällig), Band des Hotspots nicht vorab problematisieren,
aber im Test protokollieren.

## 1. Ablauf

1. **App** (AppConnect+ ≥ 1.0.42, `link/WlanAuto.kt`): bei AA-Verbindung, solange WLAN direkt nicht steht,
   `WifiManager.startLocalOnlyHotspot()`. Android erzeugt SSID (z. B. `AndroidShare_1234`) und Passwort zufällig,
   ohne Root/Shizuku und ohne Tethering-Recht.
2. **Tunnel** (vorhanden): App → Dongle (WebSocket) → Hook `mib2link` (MITM) oder Patch `plain_link` → Kanal 0,
   Typ 0x4D32 → `link.c` im AndroidAuto-RC. Text: `wlanap=<id> <enc> <ssid hex> <passwort hex>`.
   `link.c` (seit RC43, unverändert bis RC59) schreibt unbekannte Schlüssel nach
   `/ramdisk/sdmods/aalink/<key>.txt` → **kein neues RC nötig**. Hex, weil `link.c` nur druckbares ASCII und
   200 Bytes durchlässt; Local-Only-SSID + Passwort brauchen rund 70 Zeichen.
3. **Radio** (HMI-Komponente `aawlan`, neu im HMI-Jar): liest den Auftrag, ruft
   `DSIWLAN.requestConnectNetwork(ssid, "", passwort, 7)` und meldet den Stand in
   `/ramdisk/sdmods/aaapp/wlanap.txt` (App liest `ram/aaapp/wlanap.txt` über den Tunnel).
4. **Danach** wie bisher: `wlan.sh` (WLAN_DIREKT) startet aaappd 3 und öffnet die Firewall (jetzt sofort per
   `wlan.kick`), `RadioFinder` findet das Radio per Beacon 7314 oder Scan 7315, die App schaltet auf „WLAN direkt“.

## 2. Der eigentliche Knackpunkt: Wie bringt man das Radio von außen in ein WLAN? (Beleg)

Der WLAN-Client gehört dem **PhoneServer** (`/extbin/apps/bin/PhoneServer`, P0879D, 3 996 696 Bytes, aus
`EXTBIN_APPS.bin`). Er bietet nach außen die DSI-Schnittstelle **`org.dsi.ifc.networking.DSIWLAN`**
(Version 2.11.14, `DSIWLANImpl.cpp`). Strings im PhoneServer: `requestConnectNetwork`,
`wlan_connect. MAC: %s, SSID: %s, Passwd: %s, Encryp: %d`, `PS_WLAN_ST_CMD_CONNECT`, `addTrustedNw`,
`WlanTrustedNws size > TRUSTED_NW_SIZE_MAX(%d). Deleting the first`, `Auto connect mode. Check in trusted NW`.

Java-Seite (MIBHMI.jar, `javap`):

```
interface DSIWLAN:
  void setRole(int)                         // ROLES_ROLE_AP=1, CLIENT=2, ADHOC=3, AP_CLIENT_COMBINED=4
  void requestNetworkSearch(int,int)
  void requestConnectNetwork(String ssid, String bssid, String passwort, int cryptoModel)
  void requestDisconnectNetwork(String,String)
  void requestDeleteTrustedNetwork(String ssid, String bssid)
  CRYPTOMODELS: 1 PLAINTEXT, 2 WEP64, 3 WEP128, 4 TKIP, 5 AES_CCMP, 6 WPA2_TKIP, 7 WPA2_AES_CCMP, 8 WPA_TKIP_CCMP, 9 WPA2_TKIP_CCMP, 10 WAPI
  RESULT: 0 OK, 1 nicht unterstützt, 2 Parameter, 3 zu früh, 4 falsches Passwort, 5 abgebrochen, 6 allgemein, 7 Passwort nötig, 8 Timeout, 9 Sicherheit
interface DSIWLANListener:
  updateRole(int,int), updateConnectedNetwork(String,String,int,int), responseConnectNetwork(String,String,int),
  updateTrustedNetworks(String[],String[],int[],int), updateDiscoveredNetwork(DiscoveredNetwork,int), ...
```

`de.vw.mib.asl.internal.connectivity.StateWLANMain` (VW-WLAN-Menü) ruft über
`connectWLAN(String,String,String,int)` → `HsmTargetWLAN.dsiWLANService.requestConnectNetwork(...)`:

- Netz aus der Liste: `(DiscoveredNetwork.getNetworkName(), getBssidAddress(), schlüssel, getEncryptionType())`
- **Netz manuell eingeben (verstecktes Netz):** `(hotspotToConnectNetworkName, "", hotspotToConnectNetworkKey,
  hotspotToConnectSecurityLevel)`, Vorgabe Sicherheitsstufe **7** (`bipush 7` → `CM_WPA2_AES_CCMP`).
  Genau diesen Aufruf nutzt `aawlan`: leere BSSID, PhoneServer sucht die SSID selbst.
- Rolle: `setRoleClient()` = `setRole(2)`, `setRoleAP()` = `setRole(1)`.
- `HsmTargetWLAN.getDefaultTargetId()` = **7800**; der Dienst kommt aus
  `DSIProxy.getService(target, DSIWLAN.class)`.

`aawlan` holt sich denselben Dienst über `DSIProxyFactory.getDSIProxyAPI().getDSIProxy().getService(Target 7800,
DSIWLAN.class)` (Rückfall: öffentliches Feld `HsmTargetWLAN.dsiWLANService`) – wie `aaapp.rdkSet()` es für
`DSICarComfort` schon am Radio erfolgreich tut. Die Antworten gehen an die OEM-Zustandsmaschine; das VW-Menü
zeigt das Netz danach als verbunden. Ein passiver Interceptor auf `DSIWLANListener` (wie `aaapp.Tap`) liest
Rolle, Antwort und Verbindung mit und schreibt jede Meldung roh in `wlanap.log`.

Verworfene Wege: eigener wpa_supplicant/`ifconfig` am Stack `/dev/d_ugzzf` (PhoneServer steuert den UniFi-Treiber
selbst und überschreibt fremde Einstellungen, außerdem kein wpa-Werkzeug in der Firmware); RAM-Patch am
PhoneServer (Text-Schreiben per `/proc/pid/as` scheitert, siehe wlanign); Persistenz-DB direkt (nur beim Start
gelesen, Risiko).

## 3. Wo ist der Haken? (ehrliche Liste, im Test zu prüfen)

| Punkt | Bewertung | Wie der Test es zeigt |
|---|---|---|
| Local-Only-Hotspot darf nur eine **Vordergrund-App** starten (AOSP prüft beim Start die Wichtigkeit des Aufrufers; Vordergrunddienst zählt) | Bei AA-Verbindung läuft `LimitService` als Vordergrunddienst, das sollte reichen | debug.log „Hotspot-Start fehlgeschlagen: … ERROR_INCOMPATIBLE_MODE“ |
| STA + AP gleichzeitig (Handy bleibt am Dongle-WLAN für AA) | Pixel 8 Pro kann das (05.12. Tethering-Hotspot neben Dongle-WLAN, Radio bekam 10.33.143.221) | AA darf beim Hotspot-Start nicht abbrechen |
| Band des Local-Only-Hotspots | laut Daniel unwahrscheinlich ein Problem; Radio kann nur 2,4 GHz | debug.log „Band laut Konfiguration …“ und `SoftApConfiguration …`; Radio: `responseConnectNetwork` Ergebnis 6/8 |
| WPA3: Android nimmt für Local-Only teils WPA3-SAE-Übergang | Übergang lässt WPA2-Clients zu, nur reines WPA3 (Typ 3) scheitert | debug.log „Sicherheit …“ |
| Rolle des Radio-WLANs | Steht das Radio auf Hotspot, stellt `aawlan` auf Client um (`role=1`) | wlanap.log „Rolle … -> setRole(2)“ |
| Liste bekannter Netze läuft voll | `aawlan` löscht das vorige App-Hotspot-Netz (`wlanap.last`) | wlanap.log „lösche altes Hotspot-Netz“ |
| Passwort im Klartext in `aalink.log` | `link.c` protokolliert jede Nachricht (Hex, Einmal-Passwort, laut Daniel egal); `wlanap.log` zeigt nur die Länge | – |
| Hotspot endet, wenn die App beendet wird | Reservierung hängt am App-Prozess; App startet ihn beim nächsten Tick neu (neue id, neues Netz) | debug.log „Hotspot vom System beendet“ |
| WLAN des Radios nur mit Zündung | PhoneServer-Gate Klemme S (wlan-no-ignition) | – |

## 4. Gebaute Teile (Repo DelphiMIB2_AppConnectPlus, Branch `app/wlan-auto`, gemergt nach main)

- `features/aa-hmi-ext/src/aawlan/Component.java`, `Tap.java` (neue Komponente, in `aahmi.Activator` eingetragen),
  Hosttest `features/aa-hmi-ext/test/aawlan` (Auftragsformat, 8 Prüfungen). J9-tauglich (keine String-`+`,
  `downgrade.py` ohne Fehler).
- `sd-karte/mods/config/schalter/WLAN_AUTO` (Standard an), `sd-karte/mods/config/aawlan.cfg` (`role=1`),
  GEM `AA Schalter → AA Bluetooth / WLAN → WLAN automatisch mit App-Hotspot verbinden`, `boot.sh`-Kopf,
  `CHANGELOG.txt`.
- `sd-karte/mods/bin/wlan/wlan.sh`: Schleife reagiert auf `/ramdisk/sdmods/aaapp/wlan.kick` (2-s-Raster statt 30 s).
- App: `link/WlanAuto.kt`, Aufruf aus `LinkManager` alle 5 s, Stop bei AA-Trennung, `Prefs.wlanAuto` (Standard an),
  Schalter + Status in Werkzeuge > Verbindung, Manifest `CHANGE_WIFI_STATE`, `NEARBY_WIFI_DEVICES`
  (Laufzeitabfrage ab Android 13), VERSION 1.0.42 (Prüfbau app-dev).

Berührte Radio-Pfade: nur `/ramdisk/sdmods/{aalink,aaapp}`, `<Karte>/mods/log/wlanap.{log,last}` und DSI-Aufrufe.
Keine Datei der AP-Schutzliste (`/etc/rc`, `procman_core.cfg`, `InstallationManager`, `APUpdate`, `SWaP`,
`SystemManager`, `Online*Services.esd`, `runHMI.sh`, `AudioManager`, `ConsoleManager`) betroffen.

## 4a. Gebaut (07.12.2026, GitHub Actions)

- App: Release `app-dev`, `AppConnectPlus-1.0.42.apk` (1 611 078 Bytes, Lauf 47852867983 grün), kein app-v-Release.
- SD: Release `sd-65-20261207` (Kanal test, AA RC58-AA7C), ZIP-SHA-256 `3d21041cc406b469e176252e638ae2334e88774671d352b16971a13ceceb9570`,
  HMI-Jar 576 004 Bytes mit `aawlan/*` (boot.sh aktualisiert die HMI-Erweiterung selbst, weil die Größe abweicht).
  Erster Lauf brach ab (`package.py` ließ das neue Paket `aawlan` nicht zu), Fix ACP 51fb01a.

## 5. Prüfplan für Daniel

1. Test-SD-Paket (build-sd, Kanal test) flashen, Radio neu starten (HMI-Erweiterung aktualisiert sich selbst,
   danach ggf. ein zweiter Neustart). GEM: „WLAN automatisch mit App-Hotspot verbinden: AN“, „WLAN-Direktverbindung: AN“.
2. App 1.0.42 (app-dev) installieren, Berechtigung „Geräte in der Nähe“ erlauben. Tethering-Hotspot am Pixel **aus**
   lassen (sonst ERROR_INCOMPATIBLE_MODE).
3. AA über den Dongle mit Tunnel verbinden (MITM-Hook wie bisher oder plain_link + RC59). Erwartung debug.log:
   `WLAN auto: Hotspot an, SSID 'AndroidShare_…'`, `Band laut Konfiguration …`, `Zugangsdaten an Radio gesendet`,
   `Radio meldet Auftrag …: verbunden`, dann `WLAN direkt aktiv: 192.168.x.y:7315 über Beacon`.
4. Radio-Karte: `mods/log/wlanap.log` (alle DSIWLAN-Meldungen roh, Ergebnis von requestConnectNetwork),
   `mods/log/wlan.log` („aawlan: neues WLAN verbunden“, Adresse), `aalink.log` (Zeile `wlanap=`).
5. Beobachten: bricht AA beim Hotspot-Start ab? Welches Band? Dauer bis „WLAN direkt aktiv“. Danach Flash über WLAN.

## 6. Fester Handy-Hotspot (10.12.2026, gesammelt, nicht gebaut)

Anlass Daniel 10.12.: Pixel 8 Pro läuft jetzt mit Stock-Android, dort bleibt der normale Hotspot dauerhaft an.
Dann ist der Local-Only-Hotspot unnötig (und kollidiert sogar: ist der Tethering-Hotspot an, scheitert LOHS mit
ERROR_INCOMPATIBLE_MODE).

- **Grenze Android:** Normale Apps können die Zugangsdaten des Tethering-Hotspots nicht lesen
  (`WifiManager.getSoftApConfiguration()` braucht die Systemrechte NETWORK_SETTINGS/OVERRIDE_WIFI_CONFIG) und ihn
  nicht einschalten. Darum trägt Daniel Name und Passwort **einmal** in der App ein (Tools > Verbindung,
  Schalter „Fester Handy-Hotspot statt App-Hotspot“, `Prefs.hotspotFixed/hotspotSsid/hotspotPsk`).
- **App (`WlanAuto.fixed`, 1.0.52):** kein LOHS; solange WLAN direkt fehlt und der Tunnel läuft, alle 20 s
  `wlanap=f<crc32 base36><sitzung> 7 <ssid hex> <pw hex> p` (höchstens 30× je AA-Sitzung, neue id je Sitzung, damit
  das Radio es nach einem Fehlschlag in der nächsten Sitzung erneut versucht). debug.log „WLAN fest: …“ inkl. der
  Hotspot-Schnittstellen am Handy (ap*/swlan*/wlan*/rndis*).
- **Radio (`aawlan` v2):** optionales fünftes Feld `p`. Gleicher DSI-Aufruf `requestConnectNetwork`, aber das Netz
  wird nicht in `wlanap.last` gemerkt, also nie als altes App-Hotspot-Netz gelöscht; ein vorher gemerktes App-Netz
  wird beim ersten Mal gelöscht. PhoneServer nimmt das Netz in `WlanTrustedNws` auf und verbindet es per Autoconnect
  („Auto connect mode. Check in trusted NW“) bei jedem weiteren Start selbst, auch **ohne Tunnel und ohne MITM**.
  Hosttest 10 Prüfungen (Format mit/ohne `p`).
- **Pixel-Einstellungen:** „Kompatibilität erweitern“ an (2,4 GHz), Sicherheit WPA2 oder WPA2/WPA3 (reines WPA3
  kann das Radio nicht), „Hotspot automatisch deaktivieren“ aus.
- **Prüfplan:** App 1.0.52 + nächstes SD-Paket (HMI-Jar mit aawlan v2). Schalter setzen, Daten eintragen, AA mit Tunnel:
  wlanap.log „= fester Handy-Hotspot“, „VERBUNDEN“, „bleibt in den bekannten Netzen“; danach Radio neu starten
  **ohne** Tunnel: wlan.log muss eine 192.168.x-/10.x-Adresse im Hotspot-Netz zeigen, App „WLAN direkt aktiv … über Beacon“.
