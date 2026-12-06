# nettest – Durchsatz Handy <-> Radio über das Radio-Funkmodul messen

Stand 2026-12-04, Thread „Bluetooth-PAN und 5-GHz-WLAN realisieren“. Ungetestet am Radio.

Zweck: Bevor Android Auto direkt über das WLAN des Radios (ohne aa-proxy-Dongle) gebaut wird, soll eine
Messung zeigen, was das ALPS-UGZZF-Modul wirklich durchlässt. Die Firmware bringt dafür selbst
`/extbin/apps/bin/iperf` (iperf 2) mit. `nettest.sh` startet ihn als Server auf dem WLAN/BT-Stack
`/dev/d_ugzzf` (dort liegen `wlan0` und `pan0`) und öffnet Port 5001 in der RAM-Firewall.

## Dateien
- `sd/mods/bin/nettest/nettest.sh` – `--boot | start | stop | status`
- Schalter `mods/config/schalter/NET_TEST` (Standard im gesamttest: an)
- Log `mods/log/nettest.log` (iperf-Zeilen alle 30 s gesammelt auf die Karte)

## boot.sh-Block (nach dem WLAN-Block)
```sh
if [ -f $SDM/config/schalter/NET_TEST ] && [ -f $SDM/bin/nettest/nettest.sh ]; then
    sh $SDM/bin/nettest/nettest.sh --boot &
fi
```

## GEM (Seite „AA Bluetooth / WLAN“)
- Schalter `NET_TEST` „Durchsatz-Messung (iperf-Server, nettest.log)“
- Aktion „Durchsatz-Messung: Zustand/Adresse anzeigen“ → `sh mods/bin/nettest/nettest.sh status`

## Messen (Schritt für Schritt, Pixel)
1. **Einmalig:** Im Play Store „Magic iPerf including iPerf3“ installieren. In der App oben von iperf3 auf
   **iperf2** umstellen (das Radio hat iperf 2, iperf3 passt nicht dazu).
2. Zündung an, Radio läuft mit der SD-Karte. Android Auto darf über den Dongle weiterlaufen.
3. **Hotspot am Radio einschalten:** MENU → Setup → WLAN → Mobiler Hotspot an. Netzname und Schlüssel stehen
   dort unter den Hotspot-Einstellungen.
4. **Pixel mit diesem WLAN verbinden** (Einstellungen → Netzwerk & Internet → Internet). Die Meldung „kein
   Internet“ mit „Trotzdem verbunden bleiben“ bestätigen.
5. **Radio-Adresse ablesen:** am Pixel das verbundene WLAN antippen → Zahnrad → „Gateway“. Das ist die
   Adresse des Radios (erwartet 192.168.1.x). Dieselbe Adresse zeigt das GEM unter „Durchsatz-Messung:
   Zustand“ als `wlan0=…`.
6. In Magic iPerf eingeben: `-c <Gateway-Adresse> -p 5001 -t 30 -i 1` und starten. Jede Sekunde erscheint
   eine Zeile mit Mbit/s. Das ist die Richtung Handy → Radio, also die des AA-Videos.
7. Zweiter Lauf mit laufender Bluetooth-Musik oder laufendem Android Auto (Funk-Koexistenz).
8. Karte ziehen und `mods/log/nettest.log` schicken, oder Screenshots der beiden Läufe.

Auswertung: gleichmäßig ≥ 10 Mbit/s reicht für AA 800×480. Einzelne Sekunden mit starkem Einbruch bedeuten Ruckler.

Kommt keine Verbindung zustande: Steht in `nettest.log` „Adressen: keine …“, hatte das Radio kein WLAN
(Hotspot aus). Alternative ohne Radio-Hotspot: Hotspot am Pixel auf **2,4 GHz** stellen, das Radio unter
Setup → WLAN dort anmelden, dann ist das Ziel die Adresse aus `nettest.log` („Adressen jetzt: wlan0=…“).

## AP-Schutz
Es wird nur das vorhandene OEM-Programm gestartet. Firewall-Regel nur per `pfctl -R` im RAM. Keine Datei
der AP-Schutzliste wird gelesen-geschrieben oder ersetzt.

## Stand im gesamttest
Seit 04.12.2026 im gesamttest (zip sha 01cd40a2). Abweichung vom Vorschlag oben: boot.sh startet
`ksh $XBIN/nettest/nettest.sh --boot`, die GEM-Aktion läuft über `menu.sh nettest status`. Die GEM-Seite
„AA Bluetooth / WLAN“ ist mit 10 Einträgen voll; weitere Einträge brauchen eine eigene Seite.
