# Datenweg App ↔ Radio ohne MITM und ohne aa-proxy-Patch (07.12.2026)

Frage Daniel 07.12.2026: „Wie sieht's aus mit Tunnel von App zum Radio ohne MITM dazwischen? … lass dir eine
Alternative einfallen ohne Patch an aa-proxy.“ Ziel: Flash der SD-Pakete aus der App, Werte/Tempolimit/VZE,
Logs, ohne `mitm=true` am aa-proxy-rs-Dongle und ohne eigenen Dongle-Build (Klartext-Frame 0x4D32, Issue #75,
ist ausdrücklich nicht gewünscht).

## 1. Ausgangslage (geprüft im Code)

- **Tunnel = MITM.** Der Weg App → WebSocket Dongle → WASM-Hook `mib2link` → Kanal 0 Typ 0x4D32/0x4D34 →
  `link.c` im Radio braucht den Hook, und WASM-Hooks laufen in aa-proxy-rs nur mit `mitm=true`
  (`aa-link-app-radio.md`, Abschnitt 6a). Der erfolgreiche Flash vom 06.12. (BACKLOG Fahrten, „gelöst“) lief
  deshalb zwingend mit MITM: ohne Hook gibt es keinen Tunnel, und eine Antwort `ok … aa=1` kommt nur vom Hook.
- **Reverse-Bridge 9998** (App ≥ 1.0.29) ist nur der Weg App → Dongle-Webserver. Ab dort geht es wieder in den
  Hook, also wieder MITM.
- **WLAN direkt gibt es schon** (App 1.0.2/1.0.3, `aaappd` v3, TCP 7315, gleiches Dateiprotokoll wie der Tunnel,
  im Paket mit Schalter `WLAN_DIREKT` an). Lücke bis App 1.0.40: Die App erfuhr die Radio-Adresse **nur** aus
  `ram/aaapp/wlan.txt`, gelesen **über den Tunnel** (`DongleLink.tryDirect()`), und `LinkManager` startete den
  Versuch nur bei aktivem Tunnel (`if (_state.value.tunnel && tick % 30 == 3) tryDirect()`). Ohne MITM startete
  der Direktweg also nie, obwohl er selbst keinen Dongle braucht.
- **Radio ist schon im Handy-Hotspot:** Fahrt 05.12., `nettest.log` 17:22:17: wlan0 bekommt 10.33.143.221
  (Pixel-Hotspot, Android vergibt zufällige Tethering-Netze). Das Handy war dabei gleichzeitig WLAN-Client am
  Dongle (5 GHz) und Hotspot (2,4 GHz). Das Radio speichert das Netz und verbindet sich wieder.
- **aaappd sendet seit v2 einen Beacon:** `"AAAPP 1 7313"` alle 2 s an 255.255.255.255:7314 (`aaappd.c`
  `beacon()`, Start in `wlan.sh` mit `-b 7314`). Die App hat ihn bis 1.0.40 nie ausgewertet.

## 2. Alternativen und Bewertung

| # | Weg | Machbarkeit (Beleg) | Bandbreite | Aufwand | Risiko AP-Schutz | Urteil |
|---|---|---|---|---|---|---|
| A | **Radio im Handy-Hotspot, Fund per UDP-Beacon + Netzscan, dann TCP 7315** | Radio war 05.12. im Hotspot (10.33.143.221); aaappd 3 + Firewall-Öffnung laufen (`wlan.log` 03.12.); Beacon im Code; App-Weg „ungebunden ins Hotspot-Netz“ seit 1.0.3 | 2,4-GHz-11n 1×1 im Radio: erwartet einige Mbit/s (iperf-Messung steht aus), Tunnel heute ≈ 100 KB/s | nur App (1.0.41), Radio-Teil optional | keiner: aaappd liegt in `/ramdisk`, pf-Regeln nur im RAM, keine Schutzdatei | **empfohlen, gebaut** |
| B | Dongle-WLAN auf 2,4 GHz, Radio als Client | belegt 03.12. (`ip=10.0.0.18`) | wie A | keiner (App-Code aus A deckt es mit ab) | keiner | geht, kostet aber AA-Video-Durchsatz und BT-Koexistenz; Daniel ist seit 04.12. wieder auf 5 GHz. Bleibt automatisch nutzbar |
| C | Radio-Hotspot (Radio = AP 192.168.1.x), Handy zusätzlich Client | Handy müsste zwei WLAN-Clients gleichzeitig halten (Dongle + Radio). STA+STA geht unter Android nur für „local-only“-Netze per `WifiNetworkSpecifier` mit Nutzerdialog und nicht auf allen Geräten | wie A | mittel | keiner | schlechter als A: Dialog je Verbindung, unsicher, ob Pixel STA+STA parallel zum AA-Netz zulässt |
| D | Vorhandene AA-Kanäle im Passthrough (Media-Metadaten, Navigationsstatus, Sensoren) | Der AA-Strom ist Ende-zu-Ende TLS zwischen Google-App und Radio, die App kann nichts einspeisen. Indirekt: eigene MediaSession (Titel/Interpret landen per Media-Status im Radio) oder Navigations-App (Turn-Text). Beides nur, solange **unsere** App die aktive Medien- bzw. Navi-Quelle ist, verdrängt Spotify/Maps | Bytes pro Sekunde, nur eine Richtung | mittel | keiner | verworfen: kein Flash, keine Logs, stört Medien/Navi |
| E | Bluetooth außer PAN | RFCOMM nicht freischaltbar (PR #71), kein GATT/BLE im QNX-Stack nutzbar, AVRCP braucht A2DP (unter AA nicht verbunden), HFP nur AT-Befehle des Radios | – | hoch | Modul-Firmware | verworfen |
| F | Dongle-Weboberfläche / Companion ohne Patch | Der Dongle spricht mit dem Radio nur über das USB-AA-Gadget; ohne Hook/Patch gibt es dort keinen eigenen Datenweg | – | – | – | verworfen (ist genau der Patch-Weg #75) |
| G | Zweiter USB-Port am Radio (Handy per Kabel, USB-Netz) | Radio hat 2 externe Ports (PR #88), aber das widerspricht kabellosem AA | hoch | mittel | offen | verworfen |

## 3. Gebaute Lösung (A, deckt B mit ab)

**App (ab nächster APK, Code auf main, nicht gebaut):**

- `RadioFinder.java` (neu, reines Java, Hosttest `RadioFinderTest` 19 Prüfungen, auch gegen das echte aaappd):
  - UDP-Listener auf 0.0.0.0:7314. Beacon `AAAPP <v> <http>[ r=<rport>]`; ohne `r=` gilt 7315, damit funktionieren
    **heutige Karten (SD-64) ohne neuen SD-Bau**.
  - Netzscan: TCP-Connect auf Port 7315 an `.1`–`.254` jedes lokalen IPv4-/24-Netzes (Präfix ≥ /16, also kein
    Mobilfunk-/8), 32 parallel, 400 ms; eigene Adressen ausgelassen. Ein /24 dauert etwa 3 s.
- `DongleLink.tryDirect()` sammelt Kandidaten in dieser Reihenfolge: Beacon (≤ 10 s alt) → zuletzt erfolgreiche
  Radio-Adresse (`Prefs.lastRadio`) → `wlan.txt` über den Tunnel (nur wenn der Tunnel gerade läuft) → Netzscan
  (höchstens 1× pro 60 s). Jeder Kandidat muss den Ping mit `aaappd 3` beantworten (fremde Geräte mit offenem
  7315 sind harmlos). Adressen im Dongle-WLAN werden an dieses Netz gebunden, alle anderen ungebunden (Hotspot-
  Clients routet Android über `local_network`).
- `LinkManager`: alle 5 s zuerst Direktweg (ohne Tunnel-Bedingung), danach die Statusfrage. Ist der Direktweg offen,
  beantwortet aaappd `?` mit `ok aa=1 direct …`, damit gelten Werte, Tempolimit, Dateien, Logs und Flash als
  verbunden; der Dongle wird dann gar nicht gebraucht.
- `CHANGE_WIFI_MULTICAST_STATE` + `MulticastLock`, nur solange AA verbunden ist: im Dongle-WLAN (Variante B) filtert
  der WLAN-Chip sonst Broadcasts im Stromsparmodus. Im Hotspot (Handy = AP) nicht nötig.
- Oberfläche: Werkzeuge > Verbindung zeigt „Radio-Suche“ (Beacon-Status, letzter Scan); Startseite zeigt den Hinweis
  „WLAN direkt nicht aktiv … Hotspot einschalten“ jetzt auch ohne Tunnel.

**Radio (gesammelt für den nächsten SD-Bau, nicht nötig für den Start):** `aaappd.c` sendet den Beacon zusätzlich an
die gerichtete Broadcast-Adresse jeder Schnittstelle (z. B. 10.33.143.255) und mit `r=<rport>`. Grund: manche Stacks
schicken 255.255.255.255 nur über die Schnittstelle der Default-Route. QNX-Bau mit `ntoarmv7-gcc` 4.4.2 `-marm`
geprüft (ohne Warnung). Berührte Pfade: nur `app/radio/aaappd/aaappd.c` (läuft aus `/ramdisk/sdmods/aaapp`);
keine Datei der AP-Schutzliste betroffen.

## 4. Was Daniel einmalig einstellt

1. Pixel: Hotspot mit festem Namen/Passwort, „Kompatibilität erweitern“ an (2,4 GHz), „Hotspot automatisch
   deaktivieren“ aus. Normale Apps dürfen den Hotspot nicht selbst einschalten (Tethering braucht System-Rechte);
   die App öffnet die Einstellung per Knopf. Voll automatisch nur über Shizuku/Tasker (offen).
2. Radio: einmal mit dem Hotspot verbinden (ist laut Log vom 05.12. schon geschehen).
3. aa-proxy: `mitm` darf aus bleiben. Schalter `WLAN_DIREKT` auf der Karte an (im Paket Standard).

## 5. Prüfplan

- AA ohne MITM verbinden, Hotspot an. Erwartung debug.log: `WLAN direkt aktiv: 10.x.y.z:7315 über Beacon (aaappd 3 …)`,
  Startseite „WLAN“. Falls „über Scan“: Beacon kommt nicht an (Radio-Teil mit gerichtetem Broadcast hilft).
- Flash eines SD-Pakets über WLAN direkt, Dauer notieren (Tunnel ≈ 100 KB/s).
- `nettest`/iperf im Hotspot für den echten Durchsatz.

## 6. Grenzen

- Ohne Hotspot (bzw. Radio nicht im selben WLAN) gibt es ohne MITM weiterhin keinen Weg; dann bleibt nur der
  Tunnel mit MITM.
- Handy-Hotspot verbraucht etwas Akku; Mobilfunk-Daten fließen nur, wenn das Radio ins Internet will (tut es nicht).
- 2,4-GHz-Hotspot und Bluetooth teilen sich das Band (Koexistenz im Pixel); beim Test auf Audio-Aussetzer achten.
