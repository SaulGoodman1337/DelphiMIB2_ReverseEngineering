# VW-Soundmenü (Dynaudio) im MIB2 Delphi und seine Bedienung aus Android Auto

Stand 08.12.2026. Firmware MST2_EU_VW_P0879D, HMI H29.319.115, `MIBHMI.jar` sha256 `fd630fee…cddf10`
(ACP `build-deps/hmi/MIBHMI.parts`). Dekompiliert mit CFR 0.152, Ausgabe unter
[`research/hmi-sound/dekompilat/`](../../research/hmi-sound/dekompilat/). Fahrzeug: Golf 7 GTD mit Dynaudio
(Fotos von Daniel vom 07.12.: Sound settings, Volume settings, Sound character, Sound focus individual).

Umsetzung: ACP `features/aa-hmi-ext/src/aasound` (HMI-Komponente) + App `car/SoundScreens.kt` (AppConnect+ 1.0.43).

## 1. Aufbau im HMI

| Teil | Klasse | Target-ID | Aufgabe |
|---|---|---|---|
| VW-Bildschirme | `generated.de.vw.mib.sound.sm.SoundActivity` | – | löst bei Bedienung HMI-Events aus (`triggerObserver(eventId, ev)`) |
| Setzen | `de.vw.mib.asl.internal.sound.HsmSoundSetterHandling` | 1390002 | Events → `DSISound.set*(connection, 1, wert)` |
| Anzeige | `HsmSoundDPHandling` | 1390001 | `DSISoundListener.update*` → ASL-Datapool (`writeIntegerToDatapool`) |
| Signaltöne, Touchton | `HsmSoundWaveplayerHandling` | 1390003 | `ACOUSTIC_TOUCHSCREEN_FEEDBACK` → `SharedSystemCommonPersistence.setAcousticTouchscreenFeedback` |
| Navi-Ansagen bei Telefonat | `de.vw.mib.asl.internal.navigation.setup.StateSetupMain` | dynamisch | `TOGGLE_NAV_VOLUME_DURING_PHONE_CALL` → `GuidanceSetup.toggleAudioDuringPhone()`, DP 977/1510 |

Die HMI-Events werden über das Dienstregister verteilt: `ASLSoundDeviceImpl.registerService(eventId, 10106)`,
Empfänger melden sich als Observer an. Wer `GenericEvents.getServiceRegister().triggerObserver(id, ev)` aufruft,
erreicht dieselben Empfänger wie der VW-Bildschirm. Das ist der Weg von aasound.

`soundSettingConnection` = aktive Entertainment-Verbindung (aus `DSIAudioManagement.updateActiveEntertainmentConnection`).
Alle Ton-/Klangwerte gelten für diese Verbindung, der zweite DSI-Parameter ist immer 1.

## 2. Events (Konstanten aus `generated.de.vw.mib.asl.internal.sound.ASLSoundSetter`)

| VW-Menüpunkt | Event | Parameter | Wirkung im Setter (belegt im Dekompilat) |
|---|---|---|---|
| Lautstärke Verkehrsfunk / Navi / Sprachsteuerung / Einschalt / Telefon | `0x40000504` (SET_VOLUME) | P0 Quelle 3/1/5/4/2, P1 Wert | `setVolume(84/83/86/80/87, 1, v)` (`convertVolumeConnectASL2DSI`) |
| Höhen, Mitten, Bass, Balance, Fader, GALA, Subwoofer | `1073743107` TONE_SETTING | P0 1/2/3/4/5/6/7, P1 Wert | `setTreble/Middle/Bass/Balance/Fader/NoiseCompensation/Subwoofer` |
| AUX-Lautstärke | `1073743100` SET_AUX_VOLUME_LEVEL | 0 leise, 1 mittel, 2 laut | `setInputGainOffset(16, 1, …)` |
| Klangcharakter Authentic/Soft/Dynamic/Speech | `1073744222` DYNAUDIO_SOUNDCHARACTER_PRESET | 0/1/2/3 | `setPresetEQ(conn, 1, 1/4/2/8)` |
| Klangcharakter Voreinstellung/Individuell | `1073744459` SET_DYNAUDIO_SOUNDCHARACTER_MODE | 1/0 | nur Persistenz + DP 3420 (bei VW kein DSI-Aufruf) |
| Klangfokus Fahrer/Beifahrer/Alle/Hinten | `1073744223` DYNAUDIO_SOUND_FOCUS_PRESET | 0 FL/1 FR/2 alle/3 hinten | `setPresetPosition(conn, 1, 2/4/1/8)` |
| Klangfokus Voreinstellung/Individuell | `1073744486` SET_DYNAUDIO_SOUNDFOCUS_MODE | 1/0 | beide setzen Balance/Fader auf 0; 0 setzt zusätzlich Fokus „alle“; DP 3421 |
| Klangfokus individuell (Kreuz) | `1073744349` | P0 Balance, P1 Fader | `setBalance` + `setFader`, 200-ms-Sync-Prüfung |
| Touchscreen-Ton | `1073743082` ACOUSTIC_TOUCHSCREEN_FEEDBACK | 0 an, 1 aus | Persistenz `isAcousticTouchscreenFeedback` |
| Keine Navi-Ansagen bei Telefonaten | `1073743106` TOGGLE_NAV_VOLUME_DURING_PHONE_CALL | – (umschalten) | `toggleAudioDuringPhone()` |
| Entertainment bei Navi-Ansage absenken | `1075541836` | Wert | `setLoweringEntertainment(conn, 1, 0, v)` |

Die VW-Oberfläche schickt beim Wählen eines Presets nur das Preset-Event; „Zurücksetzen“ (SoundActivity case 127)
setzt Höhen/Mitten/Bass/Subwoofer auf 0 und danach Modus 1. Ein Slider-Ereignis schickt nur TONE_SETTING.

## 3. Anzeige: Datapool-IDs (geschrieben von `HsmSoundDPHandling`)

| Wert | DP | Wert | DP |
|---|---|---|---|
| Entertainment-Lautstärke | 1493 | Bass | 1486 |
| Navi-Ansagen | 1496 | Mitten | 1489 |
| Verkehrsfunk | 1503 | Höhen | 1492 |
| Sprachsteuerung | 1502 | Subwoofer | 1491 |
| Telefon | 1500 | Balance | 1485 |
| Max. Einschaltlautstärke (`updateOnVolumeLimit`) | 1499 | Fader | 1487 |
| GALA (`updateNoiseCompensation`) | 1488 | Klangcharakter-Preset (0 Authentic, 1 Soft, 2 Dynamic, 3 Speech) | 3423 |
| AUX-Stufe (ASL 0–2) | 1471 | Klangcharakter-Modus (0 individuell, 1 Preset) | 3420 |
| Navi: Entertainment absenken | 1810037 | Klangfokus-Preset (ASL-Index wie Event) | 3422 |
| | | Klangfokus-Modus | 3421 |

Lesen: `ServiceManager.aslPropertyManager` ist ein `ASLDatapoolManager` mit privatem Feld vom Typ
`de.vw.mib.datapool.ASLDatapool`; dessen `getInteger(id, default)` liefert genau den angezeigten Wert (Reflexion).

Wertebereiche: Listen-Collector Zeile 0 von `ListManager.getGenericASLList(id)`, öffentliche Felder `*_min`/`*_max`:
Balance 1514, Bass 1516, Fader 1517, GALA 1518, Mitten 1519, Subwoofer 1520, Höhen 1521, Entertainment 1522,
Navi 1524, Einschalt 1526, Telefon 1527, Sprachsteuerung 1530, Verkehrsfunk 1532, AUX 1534, Navi-Absenkung 1810035.
Auf Daniels Foto: Ton −9 … +9 (Subwoofer 9, Bass 1, Mitten 0, Höhen 2 bei „Dynamic“).

## 4. Verstärker und Grenzen

- Der Dynaudio-Verstärker ist extern (`AmplifierCapabilities.amplifier`, DP 1507/1508 intern/extern); welche Funktionen er kann,
  meldet er über `updatePresetEQList`/`updatePresetPositionList` (Bitmasken) und `updateEqualizerRange`.
  `dynaudioPresetEQAvailable` = Bits 1, 2, 4, 8 gesetzt.
- DSISound kennt zusätzlich einen 7-Band-EQ (`setEqualizer`, Events FREQUENCE_BAND 1073743094), Surround/3D und Profile.
  Beim Dynaudio-Verstärker zeigt VW nur Höhen/Mitten/Bass (`isTMBAvailable`). Ob der Verstärker echte EQ-Bänder annimmt,
  ist **nicht geprüft**; das wäre der Ansatz für „mehr EQ-Bänder“ (eigenes Thema, Werte in `snd.*` loggen).
- aasound ruft keine DSISound-Methode direkt auf; es nutzt nur die Events, die das VW-Menü auch nutzt. Dadurch bleiben
  Persistenz (SoundPersistence/Profile), Sync-Prüfung (Balance/Fader) und Anzeige im VW-Menü konsistent.
- Nicht übernommen: Audio-Rückmeldung beim Verstellen (`ACTIVATE_AUDIO_FEEDBACK`, spielt im VW-Menü eine Probe ab)
  und Entertainment-Lautstärke selbst (die regelt AA über den Lautstärkeregler).

## 5. Datenweg App ↔ Radio

App (`SoundCtl.send`) → `LinkManager.command("snd <key> <werte>")` → Tunnel schreibt `ram/aaapp/cmd.txt` →
HMI-Komponente aaapp (v5) gibt `snd …` an `aasound.Component.command` → `triggerObserver` → VW-ASL.
Rückweg: aasound schreibt jede Sekunde `ram/aaapp/sound.txt` (`snd.<key>=<wert>`, `snd.<key>.r=<min> <max>`,
`snd.touch`, `snd.navcall`, `snd.set`), solange die App in den letzten 30 s etwas geschickt hat (`snd get` alle 10 s).
Die App liest die Datei mit den übrigen Werten alle 2 s.

## 6. Status

Gebaut als Quelle auf ACP-Branch `app/sound-menue` (HMI-Host-Test 34/34, App-Prüfbau app-dev 1.0.43).
Nicht am Radio getestet. Offene Punkte für den Test: kommen die Datapool-Werte (Reflexion auf `ASLDatapoolManager`)?
nimmt `triggerObserver` aus einem eigenen Thread die Events an (aaradio sendet bereits so)? Laufen die Werte im VW-Menü mit?

## 7. Version 2 (09.12.2026): SOUND-Taste, neue AA-Seiten, Handy-Tab

Wunsch Daniel 09.12.: Sound auch in der Handy-App, AA-Seiten moderner, SOUND-Taste am Radio öffnet bei
AA-Verbindung die Sound-Seite.

**SOUND-Taste.** Taste 13:86 (`KEY_TONE = 86`, `org.dsi.ifc.keypanel.Constants`). aakeys v4.2 bekommt die Aktion
`sound` (Regel `x:86 = sound`): AA nach vorne (`performVideoFocusRequestNotification(1)`), dann Anfrage
`/ramdisk/sdmods/aaapp/open.txt` = `<ms> sound`. Die App liest die Datei jede Sekunde über den Link, löscht sie und
ruft `CarContext.startCarApp(Intent)` mit der eigenen CarAppService-Komponente auf. androidx-Quelle
(`car/app/app/src/main/java/androidx/car/app/CarContext.java`, Javadoc von `startCarApp`): erlaubt sind Navigation,
Anruf und „An Intent to start this app in the car“ mit der Komponente des eigenen CarAppService, sonst
`SecurityException`; Aufruf erst ab Session-Lifecycle CREATED. Ohne Sitzung: Benachrichtigung mit `CarAppExtender`
und `CarPendingIntent.getCarApp`. Grund für den Umweg: AA nimmt vom Radio nur feste Tastencodes
(`keycodes_supported`), keinen zum Öffnen einer bestimmten Fremd-App. Langer Druck bleibt VW (aakeys `long=1`).
Details: ACP `features/aa-hmi-ext/README-aakeys-DE.md` (Abschnitt v4.2).

**AA-Seiten v2.** Vorlagen der Car App Library haben keine Schieberegler. Statt Text: gezeichnete Bitmaps
(`car/SoundArt.kt`): Klangkurve (4 Säulen + Kurve), Draufsicht Innenraum mit Hörposition, Wert als 270°-Bogen
(Pane-Bild, braucht Car-API 4, darunter Textanzeige). Klangcharakter/-fokus als `GridTemplate`. Die Kurven der
Presets Authentic/Soft/Dynamic/Speech sind symbolisch; der echte Frequenzgang liegt im Dynaudio-Verstärker und ist
aus dem HMI nicht lesbar.

**Handy-Tab „Sound“.** Compose-Tab mit Schiebereglern, Presets als Chips, Hörposition als Fläche (Ziehen/Tippen
-> `balfad`). Gleicher Weg wie AA (`data/SoundCtl.kt`, pro Schlüssel nur der neueste Wert in der Warteschlange),
also nur mit Verbindung zum Radio.

Stand: App 1.0.45 + SD-70 (Kanal dev), nicht am Radio getestet.
