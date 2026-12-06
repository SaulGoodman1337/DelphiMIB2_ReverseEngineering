# Abendtest 04.12.2026: nettest und wlanhold

Logs: `logs/fahrt-20261204-2209/` (nettest.log, wlanign.log, NET.TXT, wlan.log), vollständig unter
`/mnt/project-files/logs/fahrt-20261204-2209/`. Bewertung im Thread „Bluetooth-PAN und 5-GHz-WLAN realisieren“.

## 1. nettest: Skript in Ordnung, es gab kein WLAN

- `nettest.log`: iperf-Server gestartet (zwei Starts), Port 5001 in der RAM-Firewall offen
  (in `NET.TXT` als `pass in quick proto tcp/udp … port = 5001` sichtbar), „Server listening on TCP port 5001“.
- „Adressen:“ war leer. Das ist **kein Fehler der Erkennung**: `NET.TXT` zeigt im selben Stack `wlan0` und
  `pan0` ohne `inet`-Zeile („wlan0 hat noch keine IPv4-Adresse“), `wlan.log` meldet ebenfalls `ip=`, und es
  gibt keine `dhcpd.leases`. Der Hotspot des Radios war aus und das Radio in keinem WLAN angemeldet. Deshalb
  konnte sich auch kein Client verbinden. Die awk-Erkennung liefert mit einer `inet`-Zeile unter `wlan0`
  korrekt `wlan0=<Adresse>` (Mock-Test mit der echten ifconfig-Ausgabe).
- Schwäche des Skripts: Die leere Angabe sah wie ein Fehler aus, und weil sich die Adresse nie änderte,
  kam später keine Zeile mehr. Behoben in `features/nettest`: Ohne Adresse steht jetzt „keine (wlan0 ohne
  IPv4: Hotspot am Radio aus und in keinem WLAN angemeldet)“, jede spätere Änderung wird als „Adressen
  jetzt: …“ geloggt. Übergabe an den Paket-Thread, nicht selbst gebaut.

Die Messung steht damit weiter aus. Anleitung fürs Pixel: `features/nettest/README.md`, Abschnitt „Messen“.

## 2. wlanhold: Gate-Sprünge sind kein Fehler

Beobachtung in `wlanign.log`: `klemmeS=1` wird gehalten, `gate` springt 18-mal von 1 auf 0.

Erklärung aus dem Code (PhoneServer P0879D, `wlanhold.c`):
- `CheckStartWlan` (0x3a2728) rechnet `gate = (alpsState == 2) && Klemme S` und vergleicht mit dem
  gespeicherten Wert in 0x503046. Bei Unterschied speichert es den neuen Wert und schickt ein Ereignis an PS_WLAN.
- wlanhold setzt den gespeicherten Wert absichtlich auf 0 zurück, sobald er 1 ist. Nur so ergibt das
  spätere „Zündung aus“ (gate 0 gegen gespeichert 0) **kein** Aus-Ereignis.
- Jeder der 18 Sprünge ist also: PhoneServer hat `CheckStartWlan` aufgerufen (Klemmen-Meldung vom VIP oder
  ALPS-Zustand), 1 gespeichert, ein „an“-Ereignis geschickt, wlanhold hat innerhalb von 250 ms auf 0
  zurückgesetzt. Die Zahl der Sprünge ist die Zahl der Klemmen-Meldungen, nicht die Zahl von WLAN-Schaltvorgängen.
- Die zusätzlichen „an“-Ereignisse sind wirkungslos. `PS_WLAN_On_Clamp_Change` (0x3f2e0c) vergleicht bei
  0x3f2e98–0x3f2ea4 den neuen Wert mit dem eigenen Zustand `this+4` und kehrt bei Gleichheit sofort zurück
  (`beq 0x3f2f6c`), ohne `PS_WLAN_On_Startup` aufzurufen. WLAN wird dadurch nicht neu gestartet.

Im Log steht doch ein „Klemme S aus“: 07:32:01 `klemmeS=0 gate=0`, danach „Klemme S war 0, auf 1 gesetzt“.
Der Ablauf dort ist genau der geplante: Vorher stand gate auf 0, PhoneServer bekam Klemme S = 0, rechnete
gate 0, fand 0 gespeichert und schickte kein Aus-Ereignis. 20 s später (07:32:21, `watch.log`) beginnt eine
neue AA-Sitzung, das passt zu Zündung aus/an oder Motorstart.

Was der Test **nicht** zeigt: ob das WLAN dabei an blieb. `wlan0` hatte die ganze Zeit keine Adresse, es gab
also kein WLAN, das hätte ausgehen können. Offen bleibt außerdem, dass `PWR_SetClamps` bei Klemme S aus
weiterhin Bluetooth stoppt (`PWR_StopBt`); das verhindert wlanhold nicht.

Bewertung: **kein Bug, Mechanik arbeitet wie entworfen, Wirkung unbelegt.** Aussagekräftiger Test: Radio mit
WLAN verbunden (Hotspot an, Handy drin), Zündung aus und Schlüssel ab bei laufendem Radio, danach muss das
Handy im Hotspot bleiben und `NET.TXT` weiter eine Adresse für `wlan0` zeigen.
