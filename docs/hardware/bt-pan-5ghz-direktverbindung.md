# Direktverbindung Handy ↔ MIB ohne Dongle: Bluetooth-PAN, 5-GHz-WLAN, Modulfirmware

Stand 2026-12-04, Thread „Bluetooth-PAN und 5-GHz-WLAN realisieren“. Rein statische Analyse plus
öffentliche Quellen. **Am Radio und am Modul wurde nichts verändert und nichts geflasht.**

Auftrag (Daniel, 04.12. 07:27): Bluetooth-PAN noch einmal intensiv prüfen, die Modulfirmware beider Stände
genau ansehen (die neuere aus dem 8xx-Paket lässt BT und WLAN verschwinden, lässt sich aber zurückflashen),
5-GHz-WLAN noch einmal prüfen. Ziel ist eine halbwegs performante Verbindung Handy ↔ MIB ohne aa-proxy-Dongle.

Baut auf PR #51 (`wireless-aa-machbarkeit.md`), PR #71 (`bt-rfcomm-freischaltung.md`) und PR #72
(`bt-wlan-modulfirmware-mods.md`, `bt-modul-flash-plan.md`) auf. Die drei PRs sind nicht gemergt; Kopien der
Texte liegen unter `/mnt/project-files/wireless-aa/` und `/mnt/project-files/bt-module-fw/`.

## 0. Ergebnis in Kürze

| Frage | Ergebnis | Sicherheit |
|---|---|---|
| 5-GHz-WLAN mit dem verbauten Modul | **nicht möglich, Hardware** (2,4-GHz-Chip, nur 2,4 GHz zugelassen und kalibriert) | hoch, drei unabhängige Belege (§2) |
| Bluetooth-PAN als Träger für Android Auto | **zu langsam**: BR/EDR schafft brutto höchstens 2,1 Mbit/s, allein der AA-Musikkanal braucht 1,5 Mbit/s | hoch, Rechnung in §3 |
| Bluetooth-PAN für die App-Verbindung (Fahrzeugwerte) | technisch möglich, Modul und Treiber können PANU, PhoneServer filtert es weg | mittel, nie am Gerät gelaufen (§3) |
| Warum die neuere Modul-FW (C300) BT und WLAN verschwinden lässt | **noch offen**, C300-Datei fehlt in diesem Thread. Arbeitshypothese: falsches Board-Profil (Takt/Chip-Revision) (§4) | Hypothese |
| Neuer Befund aus Daniels Flash-Versuch | Das Modul ist nach einem „falschen“ App-Flash **wieder flashbar**. Damit ist die bisher offene Brick-Frage aus PR #72 beantwortet (§4.3) | hoch (Daniels Beobachtung) |
| Performanter Weg ohne Dongle | **AA per TCP über den 2,4-GHz-Hotspot des Radios.** Erst messen (Baustein `nettest`), dann TCP-Transport in AndroidAuto, Auslöser am Handy über „Headunit-Server“ (§5) | Vorschlag |

## 1. Untersuchte Dateien

| Datei | Herkunft | sha1 / Größe |
|---|---|---|
| `20150522_UGZZF_X101B_D409.mot` | Daniels Upload `ALPS_BT.zip` (läuft auf dem Modul) | `55f53b00d8db1036522f6deda37a90acbf6af248`, binär 3.767.408 B ab 0x18010000 |
| `20151006_ver1211_ugzzf_fwdl.mot` | derselbe Upload | `8b494e20aead53837159b74c2cd268a27b42297f`, binär 11.600 B |
| `EXTBIN_APPS.bin` (gzip-TAR) | `mib2patch/firmware`, Git-LFS | daraus `PhoneServer`, `BTUpdate`, `ABTUpdate`, `BTReset`, `btdiag`, `iperf`, `devnp-ugzzf-dra74x.so`, `libMetainfoParser.so`, `GEM/Wifi.esd` |
| `20170328_UGZZF_X1A1A_C300.mot` | 8xx-Updatepaket auf dem Windows-PC | **in diesem Thread nicht verfügbar** (PC nicht verbunden); Kennwerte aus PR #72: sha1 `07ae0969…`, binär 3.589.080 B |

Umwandlung: `objcopy -I srec -O binary`, Strings mit `strings -n 5`. CPU des Moduls ist eine Renesas SH-2A
(big-endian), siehe PR #72.

## 2. 5-GHz-WLAN: Hardware-Grenze, kein Softwareschalter

PR #72 hatte in D409 eine Kanaltabelle 36/40/44/48 gefunden und die Frage offen gelassen, ob der Chip 5 GHz
kann. Das ist jetzt geklärt. Drei voneinander unabhängige Belege:

1. **WLAN-Chip.** Die Board-Konfiguration in D409 benutzt durchgehend die MIB-Gruppe `unifiUF602xTxPower…`
   (Zeilen `unifiUF602xTxPowerInternalPABias.1.1.N ::= …`). UF602x ist die CSR-UniFi-3-Familie. Laut
   Chipliste (TechInfoDepot) sind CSR6026 und CSR6027 „802.11bgn (non HT40)“, also reine 2,4-GHz-Chips; nur
   der CSR6028 hätte 802.11a. Auch der Nachfolger CSR6030 ist laut Qualcomm „designed for IEEE 802.11n in
   the 2.4GHz band“.
2. **Funkzulassung.** Die FCC-Zulassung des Moduls (FCC-ID `CWTUGZZF1`, Alps Electric, „Wi-Fi and BLUETOOTH
   Combination Module“, erteilt 12.09.2013) listet genau zwei Frequenzbereiche: 2402–2480 MHz (Bluetooth)
   und 2412–2462 MHz (WLAN), beide nach Part 15C. Ein U-NII-Bereich (5150–5850 MHz) fehlt. Ein Modul mit
   bestücktem 5-GHz-Pfad wäre dafür zugelassen worden.
3. **Kalibrierung in der Firmware.** Beide in D409 eingebetteten Board-Profile setzen
   `unifiAnaIOSettingEnum.2 ::= external-pa-feedback-2g4`, die anderen Analog-IOs stehen auf `unused`,
   `unifiIODACAMode/BMode ::= iodac-disabled`. Die Sendeleistungstabellen gibt es nur für die 2,4-GHz-
   Modulationen. Es gibt keinen 5-GHz-Leistungsabgleich und keine 5-GHz-Frontend-Konfiguration.

Die Kanaltabelle 36–48 und die `…-5g`-Enums gehören zum generischen CSR-SME-Code, der für alle UniFi-Chips
derselbe ist. Sie sagen nichts über die Hardware. Dazu passt die Bedienoberfläche: `GEM/Wifi.esd` bietet
Kanal 1–13 und Raten bis 72,2 Mbit/s (802.11n, 1 Datenstrom, 20 MHz).

**Folgerung:** 5 GHz ist mit diesem Modul weder per Regdomain noch per Treiber noch per Modul-Flash
erreichbar. Auch die A1A-Variante (C-Firmware) ist ein UGZZF mit derselben Zulassung. Das Thema ist damit
abgeschlossen. Ein anderes WLAN-Modul scheidet aus, weil der Treiber `devnp-ugzzf-dra74x.so` nur dieses
Modul bedient und der ganze BT-Stack im Modul sitzt (PR #72, #67).

Erreichbar ist auf 2,4 GHz: 802.11n, 20 MHz, 1 Datenstrom, brutto 65–72 Mbit/s, netto typisch 20–35 Mbit/s,
abzüglich Koexistenz mit Bluetooth im selben Chipverbund (`unifiCoexPTABTActivePIO`, Unity-3e+).

## 3. Bluetooth-PAN

### 3.1 Was vorhanden ist

- **Modul (D409):** BlueDragon-Stack mit `layer\profile\pan.c` und `layer\bnep\bnep.c`; Konfig-Schlüssel
  `auto_connect_timeout_pan`, `link_recovery_timeout_pan`, `connect_priority_pan`, `pan_set_connect_config`.
  ALPS-Funktionsbit 19 (0x80000) = PANU.
- **Treiber (`devnp-ugzzf-dra74x.so`):** Netzwerkschnittstelle `pan0` („UGZZF Bluetooth PAN“), Nachrichten
  `BT_APPL_PAN_SEND_DATA`, `BT_APPL_PAN_DATA`, `BT_APPL_PAN_FLOW_CTRL`, `BT_APPL_PAN_FILTER_NETTYPE`,
  `BT_APPL_PAN_FILTER_MULADDR`. `pan0` existiert am Radio (ifconfig vom 02.12.: MAC 00:c0:0f:53:04:34,
  ohne Adresse).
- **PhoneServer:** kennt nur den String `PANU` und „Mounting pf library for tethering“. Er meldet der HMI
  PAN nicht (`updateSupportedBTProfiles = 65538` = HFP + A2DP) und setzt den DSI-Dienst PAN nicht in die
  ALPS-Funktion um. Das war der Ansatz von `pspatch` (features/aa-carapp/radio/pspatch.c): P1 Datentabelle,
  P2 Code, P3 BSS.
- **Stand der früheren Versuche:** P1/P3 (Daten) lassen sich schreiben, P2 (Code) scheitert, weil der
  Textbereich des PhoneServer schreibgeschützt ist (EFAULT bzw. „Server fault on msg pass“). Eine zweite
  Fassung mit Debug-Haltepunkt statt Code-Patch wurde am 01.12. gebaut, aber nie am Radio eingeschaltet;
  `pan_patch` ist seit 02./03.12. aus dem Image entfernt. **PAN ist also am Gerät nie zustande gekommen.**

Rolle: Das Radio wäre PANU, das Handy NAP (Android „Bluetooth-Tethering“). Das Handy vergibt per DHCP eine
Adresse (typisch 192.168.44.x), danach ist TCP/IP zwischen Handy und Radio möglich.

### 3.2 Warum PAN Android Auto nicht tragen kann

Bluetooth BR/EDR überträgt im besten Fall mit 3-DH5-Paketen 2178 kbit/s in eine Richtung (asymmetrisch,
ohne jede Störung). Realistisch bleiben über BNEP/L2CAP 1,0 bis 1,5 Mbit/s, und das nur, solange nicht
gleichzeitig A2DP, Freisprechen oder WLAN im selben Funkteil laufen.

Android Auto braucht mit dem Empfänger des Radios (GAL 1.3):
- Musik als unkomprimiertes PCM 48 kHz, 16 Bit, Stereo = **1536 kbit/s**. Das allein belegt 70 % des
  theoretischen Maximums.
- Video H.264 800×480 mit 60 Bildern/s, mehrere Mbit/s, mit Spitzen bei Schlüsselbildern.

Die Summe liegt um ein Mehrfaches über dem, was BR/EDR hergibt. Android Auto drosselt die Bitrate nicht
passend herunter (im Protokoll gibt es kein Bitratenfeld, Befund #31). Über PAN wäre AA daher nicht
ruckelnd, sondern unbenutzbar.

Das Modul kann „Bluetooth 3.0 + HS“ (`hci_amp.c`, `a2mp.c`, `enable_highspeed`, `auto_change_to_hs`,
`CSR_WIFI_AMP`). Dabei würde der Datenstrom auf das WLAN-Funkteil umziehen (bis 24 Mbit/s). Android
unterstützt AMP/HS aber nicht, das Pixel schon gar nicht. Dieser Weg ist tot.

**Folgerung:** PAN ist für Android Auto keine Lösung, egal mit welchem Treiber oder welcher Modulfirmware.
Sinnvoll ist PAN höchstens für die schmale App-Verbindung (Fahrzeugwerte, Menü), wenn das Handy-WLAN
anderweitig belegt ist. Dafür gibt es inzwischen den AA-Tunnel und WLAN-Direkt; PAN bringt dort keinen
Gewinn mehr und bleibt zurückgestellt.

„Neue Bluetooth-Treiber“ gibt es für dieses Radio nicht: Der Host spricht nicht HCI mit dem CSR8311,
sondern nur 66 feste `BT_APPL`-Nachrichten mit dem ALPS-Stack auf der SH-2A im Modul. Ein anderer Host-Stack
hätte nichts, womit er reden könnte.

## 4. Die zwei Modul-Firmwarestände

### 4.1 Was D409 über die Hardware-Varianten verrät

D409 (HW-Index-String `UGZZF_X101B`) enthält **zwei komplette Board-Profile** und wählt zur Laufzeit eines:

| | Profil 1 | Profil 2 |
|---|---|---|
| CSR8311-Patchpaket | `pb-101-csr8311-uart.psr`, „CSR8311 **A06 QFN** Packages“ | `pb-109-csr8311-uart.psr`, „CSR8311 **A08 CSP** Packages“ |
| `unifiExternalFastClock.0` | `false` | `true` |
| `unifiExternalFastClockRequest.0` | `no-clock-request` | `open-source` |
| `unifiExternalFastClockRequestPIO.0` | 2 | 5 |
| Koexistenz-PIOs | – | `unifiCoexPTABTActivePIO 1`, `unifiCoexPTABTStatusPIO 3` |
| `TxPowerCalSigGenAmplitude` | 8 | 5 |
| `unifiClockFrequency.0` | 26000 (26 MHz) | 26000 |

Es gibt also mindestens zwei Bestückungen des Moduls, die sich im Bluetooth-Chip (Revision A06 im
QFN-Gehäuse gegen A08 im CSP-Gehäuse), in der Taktversorgung des WLAN-Chips und in der
Koexistenz-Verdrahtung unterscheiden. Das passt zu den Community-Bezeichnungen 01A/01B (D-Firmware) und
A1A (C-Firmware) aus PR #72.

### 4.2 Warum C300 auf dem 01B-Modul BT und WLAN verschwinden lässt (Hypothese)

Daniels Beobachtung: Nach dem Flash der neueren Firmware aus dem 8xx-Paket (C300, HW-Index `X1A1A`) sind
Bluetooth und WLAN weg, nach dem Rückflash von D409 wieder da.

Arbeitshypothese, **noch nicht am Image belegt**: C300 bringt nur das Board-Profil der A1A-Bestückung mit
(oder wählt es anders aus). Auf dem 01B-Board bekommt dann der WLAN-Chip keinen bzw. den falschen
Referenztakt angefordert, und der CSR8311 bekommt ein Patchpaket für die falsche Chip-Revision. Beide
Funkchips antworten nicht, der ALPS-Stack meldet dem Host kein Bluetooth und kein WLAN. Die SH-2A selbst
läuft dabei weiter, deshalb bleibt das Modul für BTUpdate erreichbar und lässt sich zurückflashen.

Dagegen spricht nichts in den vorliegenden Daten, belegt ist es aber erst mit dem Vergleich beider Images:
1. Wie viele `pb-…-csr8311`-Pakete und wie viele UniFi-MIB-Sätze enthält C300, und für welche Revision?
2. Wo fragt die Firmware die Bestückung ab (HW-Index, Chip-ID „CSR8311 A06/A08“), und wie unterscheidet
   sich diese Stelle zwischen D409 und C300?
3. Unterscheidet sich das Host-Protokoll (Anzahl/Format der `BT_APPL`-Nachrichten)? Der Treiber im 8xx-Radio
   ist derselbe für beide, das spricht dagegen.

**Dafür wird die Datei `20170328_UGZZF_X1A1A_C300.mot` gebraucht** (Ordner `Firmware/ALPS_BT` des
8xx-Pakets auf dem Windows-PC). Sobald sie vorliegt, ist der Vergleich Schreibtischarbeit.

Zusätzliches Diagnosewerkzeug für einen späteren Versuch: `/extbin/apps/bin/btdiag` schaltet das
ALPS-Debug ein (`-d 2` alles, `-t 1` HCI/ACL-Trace, `-f 1` HIF-Trace). Damit ließe sich bei geflashtem C300
im `sloginfo` ablesen, an welcher Stelle die Initialisierung hängen bleibt.

### 4.3 Was Daniels Flash-Versuch für die Rettbarkeit bedeutet

In PR #72 war die entscheidende offene Frage: Erreicht man den Lade-Modus des Moduls auch dann, wenn die
geflashte Anwendung nicht funktioniert? Daniels Versuch beantwortet sie praktisch: Mit C300 waren BT und
WLAN tot, trotzdem ließ sich D409 wieder aufspielen. Der Flash-Weg (ctrl.sub und fwdl.mot ins RAM,
Anwendung in den Flash ab 0x18010000) hängt also nicht von einer funktionierenden Funk-Initialisierung ab.

Einschränkung: Belegt ist das für ein Image, dessen SH-2A-Teil sauber startet. Ein Image, das die SH-2A
selbst zum Absturz bringt, bevor sie den Update-Befehl annimmt, ist damit nicht abgedeckt. Für kleine,
gezielte Patches an D409 (Daten, einzelne Funktionen) ist das Risiko deutlich kleiner als bisher
angenommen, aber nicht null.

Die Signaturfrage bleibt wie in PR #72: `BTUpdate` prüft `metainfo2.txt` per RSA. Ein verändertes Image
braucht entweder einen eigenen Flasher (UART-Protokoll noch nicht zerlegt) oder einen Weg, den Daniel beim
C300-Flash schon benutzt hat. **Offen: Mit welchem Werkzeug hat Daniel geflasht?**

## 5. Was stattdessen performant gehen kann: AA per TCP über den Radio-Hotspot

Der Datenweg selbst ist der einfache Teil (PR #51): Der Transport in `AndroidAuto` ist eine Klasse mit drei
Methoden (stop/read/write, Vtable 0x175f30). Ein TCP-Transport ist per Vtable-Tausch im bestehenden
RC-Schema baubar, ohne AP-geschützte Dateien.

Der schwierige Teil war immer der Auslöser am Handy. Stand heute (open-headunit-Wiki, Dezember 2026):

| Auslöser | Funktioniert mit aktuellem Android Auto? | Braucht |
|---|---|---|
| Bluetooth-RFCOMM-Handshake (echtes Wireless AA) | ja | RFCOMM-Dienst mit AA-UUID. Im Radio nicht vorhanden; ginge nur per Modul-Patch oder Zusatzgerät (ESP32, aa-proxy) |
| „Wireless Helper“/Intent, Handy verbindet sich zum Radio | nur bis AA 17.3, ab 17.4 gesperrt (Ausnahme: Root) | – |
| **„Headunit-Server“ in den AA-Entwicklereinstellungen** | **ja, auch ab 17.4, ohne Root** | Handy lauscht auf TCP 5277, das **Radio verbindet sich als Client zum Handy**. Muss am Handy gestartet werden |

Der dritte Weg braucht kein Bluetooth-Handshake und kein Zusatzgerät. Er passt zum Radio: Handy im
Radio-Hotspot (Adresse aus `dhcpd.leases`), AndroidAuto baut eine TCP-Verbindung zu `<Handy>:5277` auf und
fährt darüber dasselbe Protokoll wie über USB. Nachteil: Der Headunit-Server muss am Handy gestartet
werden (AA-Einstellungen → Entwicklereinstellungen → Drei-Punkte-Menü). Ob AppConnect+ das automatisieren
kann, ist offen.

Für später, wenn der TCP-Weg trägt: Der RFCOMM-Handshake besteht aus zwei festen Nachrichten des Radios
(Adresse/Port, dann SSID/Passwort/BSSID). Bei festem Hotspot sind beide konstant. Ein Modul-Patch könnte sie
also direkt im Modul beantworten, ohne neuen Datenkanal zum Host. Das war in PR #72 wegen des Brick-Risikos
ausgeschlossen und ist mit §4.3 wieder denkbar. Aufwand hoch (SH-2A-Patch an SPP/SDP), deshalb erst nach
dem Durchsatz- und TCP-Beweis.

### Vorgeschlagene Reihenfolge

1. **Messen** (Baustein `features/nettest`, in dieser PR): iperf-Server des Radios, Handy im Radio-Hotspot,
   30 s Handy → Radio, mit und ohne Bluetooth-Musik. Ziel: gleichmäßig ≥ 10 Mbit/s. Kostet Daniel fünf
   Minuten und entscheidet, ob sich alles Weitere lohnt.
2. **TCP-Beweis:** RC-Variante mit TCP-Transport (`tcp=1`, Radio verbindet sich zu `<Handy>:5277`), Test
   mit Headunit-Server, `jitter.log` gegen Dongle und Kabel vergleichen.
3. **Komfort:** Start des Headunit-Servers automatisieren (App) oder Handshake ins Modul (Flash).

## 6. Quellen

- FCC-ID CWTUGZZF1: https://fccid.io/CWTUGZZF1
- CSR-Chipliste: https://en.techinfodepot.shoutwiki.com/wiki/CSR , https://techinfodepot.shoutwiki.com/wiki/CSR_CSR6030
- Qualcomm CSR6030: https://www.qualcomm.com/products/catalog/csr6030
- open-headunit, Wireless und Automation: https://github.com/andreknieriem/open-headunit/wiki/Wireless
- Firmware-Dateien siehe §1; frühere Analysen PR #51, #71, #72

## Anhang: Fundstellen in D409 (Zeilen der Stringliste, `strings -n 5`)

| Inhalt | Zeile |
|---|---|
| `UGZZF_X101B` | 6093 |
| Konfig-Schlüssel `…_pan`, `enable_highspeed`, `auto_change_to_hs`, `pan_set_connect_config` | 5933–5976 |
| `hci_amp.c`, `pan.c`, `a2mp.c`, `bnep.c` | 7540, 7558, 7605, 7616 |
| `psrfiles/pb-101-csr8311-uart.psr`, `pb-109-…` | 8822, 8823; Texte ab 9163 und 9327 |
| Board-Profil 1 (MIB) | ab 10082; `TxPowerCalSigGenAmplitude=8` 10229 |
| Board-Profil 2 (MIB) | ab 10136; `TxPowerCalSigGenAmplitude=5` 10284 |
| `CSR_WIFI_AMP`, `CSR_WIFI_PAL_DATA` | 27041, 27042 |
