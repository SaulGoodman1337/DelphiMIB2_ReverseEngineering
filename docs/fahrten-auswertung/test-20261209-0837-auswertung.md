# Test 09.12.2026 08:37 (SD-70, App 1.0.45, Dongle mit 80-MHz-Firmware)

Quelle: Daniels Logs `mib2-logs-20261209-083743.zip` (Radio + Handy), Dongle-Archiv `aa-proxy-rs-1796801841446.tar.gz`
(`aa-proxy-rs.log`, `messages`), Screenshot der Paketliste. Logs im privaten Repo
`Mib2DelphiAppconnect60fpsmod/logs/test-20261209-0837/` (ohne Persistenz-DBs, ohne btdts, Dongle-Passwort entfernt).

## 1. Ablauf

- 08:34:21 App lädt SD-70 hoch (185 Dateien), 08:34:25 eingespielt, Probelauf Start 1 (altes HMI-Jar läuft noch),
  08:34:32 `INSTALL_HMI_EXT rc=0` (neues Jar, wirkt ab nächstem Start), 08:35:15 Start 2 mit neuem Jar,
  08:36:33 Probelauf in der App bestätigt.
- 08:35:41 AA-Verbindung (Phone 6.1, Car 6.2).

## 2. Paket-Reihenfolge in der App (Screenshot: SD-68 vor SD-70)

- Die App übernahm die Reihenfolge von `GET /repos/.../releases`. GitHub sortiert dort nach `created_at`; das ist bei
  Releases der Zeitpunkt des Commits, auf den der Tag zeigt, nicht der Bauzeitpunkt. SD-68 hing an einem jüngeren
  Commit als SD-70.
- Folgefehler: `UpdateLogic.newerSd()` nimmt den ersten Eintrag als neuestes Paket. Mit Karte SD-70 (Index 1) hätte
  die Update-Prüfung SD-68 als „neuer“ angeboten.
- Fix App 1.0.46 (ACP main 44f3ab9): `Releases.fetch()` sortiert selbst, SD nach Datum im Tag und Paketnummer
  absteigend (`UpdateLogic.compareSdNewestFirst`), App nach Version. Host-Test `UpdateLogicTest` 50 ok.

## 3. SOUND-Taste

- aakeys.log nach dem neuen Jar: genau ein Druck, `KEY kbd=13 key=78` um 08:35:46 (MENU; Tasten-IDs am Golf 7
  gemessen 30.11.: 13:78 MENU, 13:86 SOUND). 13:86 kam nach SD-70 nicht, das Handy-Log (bis 08:38:07) hat keine Zeile
  „Radio: Taste fordert App-Seite“.
- Geprüft: SD-70-Zip enthält `x:86 = sound`, das Jar enthält `Config.A_SOUND`. `cfg reloaded, rules=6` um 08:34:39
  kam vom alten Jar (Start 1), das „sound“ nicht kannte, und ist kein Fehler des neuen Pakets.
- Ergebnis: Die Funktion war im Log nicht im Test. Keine Änderung. Zu beachten bei Test: Hat AppConnect+ in der
  laufenden AA-Verbindung noch keine Car-App-Sitzung, kommt nur eine Benachrichtigung in AA (CarOpen.notifyOpen).

## 4. MEDIA-Taste öffnet den Launcher statt des Hauptbildschirms

- Regel seit aakeys v4.1: `x:1 = screen+aa:3` (KEYCODE_HOME). HOME wirkt im aktuellen AA (Coolwalk) wie der
  Launcher-Knopf der Leiste und öffnet vom Hauptbildschirm aus den Launcher.
- Neu (SD-72): `x:1 = screen+aa:3+aa:4`, HOME und danach BACK (4), das den Launcher schließt. Nur Konfiguration.
  aakeys-Host-Test prüft die ausgelieferte cfg (43/43). Ungetestet; Rückfall `x:1 = screen`.

## 5. 80-MHz-WLAN am Dongle: nein, Rückfall auf 20 MHz

- `aa-proxy-rs.log`: „Wi-Fi channel width: 80 MHz (wifi_channel_width=0)“, Template erzeugt.
- `messages` 00:00:21: `hostapd-start: AP did not come up with: ht_capab=[HT40+][SHORT-GI-20][SHORT-GI-40]
  vht_capab=[SHORT-GI-80] vht_oper_chwidth=1 vht_oper_centr_freq_seg0_idx=42 -> retry at 20 MHz`, 00:00:24
  `fallback 20 MHz start rc=0`, Kanal 36 (`wl_cfg80211_set_channel ... target channel(36)`).
- Beim 80-MHz-Versuch gibt es kein `wl_cfg80211_set_channel`: hostapd bricht nach dem Hochfahren des Treibers
  (2,58–3,72 s, dhd open/stop) vor dem Kanalsetzen ab, also an seiner Kanal-/Breitenprüfung gegen die Kanalflags
  des Treibers. Auffällig: bcmdhd 1.579 setzt Land **CN/38**, die CLM-Datei wird ignoriert (`dhd_apply_default_clm:
  Ignore clm file`), es gilt die in die Firmware 7.45.100.18 eingebaute CLM 7.14.8 von 2014. Vermutung (nicht
  belegt): Für CN/38 ist dort VHT80 auf 36–48 nicht freigegeben. Der genaue hostapd-Fehler steht in
  `/var/log/hostapd`, das im Log-Download fehlt.
- Fix buildroot main 49e006e (nicht gebaut): `hostapd-start` v2 schreibt die letzten hostapd-Zeilen und die
  Kanalflags 36–48 (`iw phy`, falls vorhanden) ins Syslog und probiert zwischen 80 und 20 MHz noch 40 MHz
  (HT40+, `vht_oper_chwidth=0`). Nächster Schritt mit dem Fehlertext: Ländercode des Treibers (dhd `ccode`/`regrev`
  per config.txt) passend setzen.
- WLAN direkt (Radio im Handy-Hotspot) lief: wlan0 10.222.89.221 im AndroidShare-Netz, Daniel bestätigt.

## 6. Sonstiges

- crash.log 08:35: derselbe AndroidAuto-Absturz im AA-Radio wie 08:01 (0x801B nach Sitzungsende,
  Stack `0000801b`, „playing hz=1067…“). SD-70 hat noch RC61; behoben in RC62-AA7G (SD-71/SD-72).
