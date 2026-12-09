# VW-Radio: Speicherplätze (Favoriten) beliebig belegen, umbenennen, sortieren – Radio-Tab der App

Stand 10.12.2026 (Thread „Radio-Tab in der Handy-App bauen“, Daniel 10.12. 00:04 MEZ: „Radio Tab auch einbauen.
Favoriten bearbeiten, Senderliste, Sender ändern, Slider für Frequenz“; 00:07 „Anzeige wenn ein Wert erfolgreich
geschrieben wurde“).

Firmware MST2_EU_VW_P0879D, `MIBHMI.jar` (jxe2jar-Ausgabe von `/ifs1/MIBHMI.jxe`) SHA-256
`fd630fee377c19accce1fb876b920690c29fab3b9cf15e4b2b0b2adc84cddf10` (= `build-deps/hmi/MIBHMI.jar.sha256` in ACP).

## 1. Frage

Alter Befund (RC52, `aa-radio-service`): Die AA-Radio-API (Kanal Radio, 0x8020 Favoriten) kennt weder Umbenennen
noch Sortieren. Offen war, ob das VW-HMI selbst Wege bietet, Speicherplätze unabhängig vom laufenden Sender zu belegen,
umzubenennen und umzusortieren, damit die App das kann.

## 2. Methode

`javap -p -c -constants` (JDK 17) auf die Klassen in `de/vw/mib/asl/internal/radio/amfm/presets/` und
`amfm/main/StateAmFmActive`. Ein Decompiler (CFR) wurde nicht benutzt; die Bytecode-Auszüge liegen vollständig unter
`research/hmi-radio/javap/`. Aussagen unten sind aus dem Bytecode abgelesen (Aufrufketten, Konstanten), nicht auf dem
Gerät getestet.

## 3. Befunde

### 3.1 OEM-Events des Preset-Targets (`AmFmPresetTarget.gotEvent`)

Beobachtete Event-IDs (NOTIFY_TARGET_REGISTERED → addObserver): 1073742996, 1073742997, 1073743019, 1073743003,
1073743004 (ASL_RADIO_DELETE_PRESET, int0 = Band, int1 = Platz), 1073743005, 1073743040, 1073743042,
1073743071 (ASL_RADIO_STORE_CURRENT_STATION_PRESET, int0 = Platz), 1073743079, 1073743038, 1073742987, 1073742991,
1073744427, 1073744214.

1073743071 speichert **nur** den aktuellen Sender (`AmfmController.getCurrentStation()`, Feature-Flag 2) bzw. den
„eingefrorenen“ Sender (`storeFreezedStationOnPreset`). Für die App reicht das nicht (Sender aus der Liste speichern,
Reihenfolge ändern), daher der direkte Weg unten.

### 3.2 Beliebigen Sender auf beliebigen Platz: `AmFmPresetApi.storeFmStationOnPreset / storeAmStationOnPreset`

```
AmFmPresetApi.storeFmStationOnPreset(int idx, AmFmStation st, boolean, boolean)   public static
  -> AmFmPresetModel.storeFmStationOnPreset -> setStation(1 /*FM*/, idx, st, b1, b2)
AmFmPresetApi.storeAmStationOnPreset(int idx, AmFmStation st, boolean)             public static
  -> setStation(0 /*AM*/, ...)
AmFmPresetModel.setStation(wb, idx, st, b1, b2) -> getList(wb).setStation(idx, st, b1, b2)
AmFmPresetListBase.setStation(idx, st, ..)      -> mPresets[idx].setStation(st, ..), setIndex(idx, false)
AmFmPreset.setStation(st, ..)                    -> Logo übernehmen, updateDsi(), updatePresetOnChange() (GUI),
                                                    AmFmPresetApi.toPersistence(waveband)
```

Anders als `storeStationOnPreset(idx, st)` (prüft `st.getAslWaveband() == RadioCurrentWaveband.get()`) hängen die
Fm/Am-Varianten nicht vom aktuellen Band ab. Das OEM ruft intern dieselbe Kette mit `(true, true)` auf.
→ **Sender aus der Liste speichern und Sortieren gehen** (Sortieren = Plätze neu belegen; Kopien der Sender per
öffentlichem Copy-Konstruktor `AmFmStation(AmFmStation)`, damit PI/Name/Logo erhalten bleiben).

### 3.3 Umbenennen: `AmFmPreset.setName(String, boolean)` (package-private)

```
setName(name, persist):
  if (!StringUtil.equalsIgnoreCase(mPresetStation.getName(), name)) {
      mPresetStation.setName(name); updateDsi();
      if (persist) updatePresetOnChange();
      AmFmPresetApi.toPersistence(mWaveband);
  }
```

Aufrufer im OEM: `AmFmPresetListBase.changeName(AmFmStation)` (nach „Sendername fixieren“ in `StateAmFmActive`:
`AmFmFixedStationListPersistable.add()` → `updatePsFixed(true)` → `AmFmPresetApi.changeName(band)`) und
`syncName` (RDS). `syncName` setzt den Namen **nur, wenn der Platz noch keinen Namen hat**
(`getName() == null || length == 0`). Ein eigener Name bleibt also, bis der Platz neu belegt wird oder im VW-Menü für
diesen Sender „Sendername fixieren“ benutzt wird (dann gilt der eingefrorene RDS-Name).
→ **Umbenennen geht**, per Reflection (`getDeclaredMethod("setName", String, boolean)`, `setAccessible(true)`).

### 3.4 Löschen

OEM-Event 1073743004 an `AmFmPresetApi.getTarget()` (int0 Band, int1 Platz) → `AmFmPresetModel.deletePreset`, läuft im
Radio-Thread des Targets (wie schon in aaradio v3).

## 4. Umsetzung

- **aaradio v4** (`features/aa-hmi-ext/src/aaradio/App.java`) + **aaapp v7** (leitet `rad …` weiter):
  `tune`, `play`, `pause`, `fav`, `pset <band> <platz> <kHz>`, `pdel`, `pname <band> <platz> <name>`,
  `pmove <band> <von> <nach>`. Jede Schreibaktion liest bis 4 s zurück (Sender aktuell bzw. Platz-Frequenz/Name/
  Reihenfolge) und antwortet `OK …` (bestätigt) oder `OK? …` (gesendet, noch nicht gesehen). Werte für die App in
  `/ramdisk/sdmods/aaapp/radio.txt` (`rad.*`), nur solange die App in den letzten 30 s gefragt hat.
  Tune/Play/Pause laufen über den bestehenden aaradio-Weg (Quellwechsel requestContext(1), direktes selectStation,
  ViewGuard), also ohne Sprung ins VW-Radiomenü.
- **App 1.0.50** Seite „Radio“ (`ui/RadioTab.kt`, `data/RadioCtl.kt`, `data/RadioModel.kt`), Rückmeldung über das
  gemeinsame `data/WriteCheck.kt` (Erfolg erst, wenn radio.txt den Zielwert zeigt).

## 5. Risiken / offen

- Die Preset-Methoden laufen im aaapp-Thread, nicht im Radio-Target-Thread (wie schon `AmFmDsiApi.selectStation` in
  aaradio v3.5). Gleichzeitige Bedienung im VW-Menü während einer App-Aktion ist theoretisch ein Wettlauf auf
  `mPresets`. Folge wäre ein falsch belegter Platz, kein Absturz erwartet (Ausnahmen fängt die OEM-Kette selbst über
  `ServiceManager.errorHandler`).
- Nicht auf dem Gerät getestet: Persistenz über Neustart (toPersistence wird aufgerufen), Anzeige im VW-Menü
  (updatePresetOnChange), Verhalten mit Senderlogos.
- AA-Radio-App: sieht die geänderten Plätze über `aa_radio.fav` (aaradio publishFav alle 2 s) automatisch.
