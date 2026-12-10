# VW-Fahrzeugmenü (CAR → Einstellungen) im MIB2 Delphi und seine Bedienung aus Android Auto

Stand 09.12.2026. Firmware MST2_EU_VW_P0879D, HMI H29.319.115, `MIBHMI.jar` sha256 `fd630fee…cddf10`
(ACP `build-deps/hmi/MIBHMI.parts`). Dekompiliert mit CFR 0.152, Auszug unter
[`research/hmi-car/dekompilat/`](../../research/hmi-car/dekompilat/) (33 Dateien: Targets, Setter-Konstanten,
FunctionIds). Fahrzeug: Golf 7 GTD VFL (VCDS-Autoscan: kein Front Assist, keine Frontkamera, Einparkhilfe 10 vorhanden).

Umsetzung: ACP `features/aa-hmi-ext/src/aasetup` (HMI-Komponente, Host-Test `test/aasetup`) + App
`car/SetupScreens.kt` (AppConnect+ 1.0.48, **eigene AA-App „Fahrzeug-Einstellungen“** = dritter CarAppService).
Auftrag Daniel 09.12. 21:01: „das Settings Menü als eigene AA app“.

## 1. Aufbau im HMI

Gleiches Muster wie beim Sound-Menü ([vw-soundmenue.md](vw-soundmenue.md)):

| Teil | Klasse | Aufgabe |
|---|---|---|
| VW-Bildschirme | `generated.de.vw.mib.car.sm.CarActivity` (23 747 Zeilen) | löst bei Bedienung HMI-Events aus |
| Licht | `de.vw.mib.asl.internal.car.light.ASLCarLightHsmTarget` | Events → `DSICarLight.setExtLight*/setIntLight*`, Updates → Datapool |
| Öffnen/Schließen | `…car.comfort.HsmTargetCarOpenClose` (Target 1200014) | → `DSICarComfort.setDoorLocking*` |
| Spiegel | `…car.comfort.HsmTargetCarMirror` | → `setMirrorSyncAdjust/Folding/Lowering/Heating/Dimming` |
| Wischer | `…car.comfort.HsmTargetCarWipers` (Target 1200015) | → `setWiperRainSensorOnOff/RearWiping` |
| Einparkhilfe | `…car.parkassistence.opsvps.states.StatePopupOff` (HSM-Zustand von `OpsVpsHsmTarget`) | → `DSICarParkingSystem.setPDC*` (nur im Zustand „Popup aus“, also wenn die PDC-Anzeige nicht offen ist) |
| Assistenz | `…car.assistants.HsmTargetCarAssistants` | → `DSICarComfort.setBrakeAutoHold` u. a. |
| MFA-Inhalte | `…car.bordcomputer.ASLCarBordComputerHsmTarget` | → `DSICarKombi.setBCMenueConfig/setBCDigitalSpeed/…` |
| Vorhandensein | `…car.viewoption.HsmTargetCarViewOption` + `StateWork` | BAP-ViewOptions → `ASLCarContainer.functionExistent[]` (boolean) und `ASLCarContainer.collector[]` (`CarFunctionCollector.functionAvailable/functionReason`), Index = `FunctionIds` |

Die Targets melden sich mit `addObservers(int[])` am Dienstregister an. `GenericEvents.getServiceRegister().triggerObserver(id, ev)`
erreicht dieselben Empfänger wie der VW-Bildschirm. **Wichtig:** Für die MFA-Inhalte ist nur das Event
`TOGGLE_KOMBI_DISPLAY_CONFIGURATION__1` = 1073745192 angemeldet; die ältere ID 1073744869 hat keinen Empfänger.

TOGGLE-Events (`TOGGLE_AUTO_LOCK` usw.) haben keine Parameter; das Target setzt `!<zuletzt gemeldeter Zustand>`.
Deshalb darf man sie nur senden, wenn der angezeigte Wert vom gewünschten abweicht.

## 2. Events, Parameter, Anzeige

Event-IDs aus `generated.de.vw.mib.asl.internal.car.*.ASLCar*Setter`, Wirkung belegt in den Targets (Dekompilat).

| VW-Menüpunkt | Event | Parameter | DSI-Aufruf im Target | Anzeige |
|---|---|---|---|---|
| Einschaltzeitpunkt Fahrlicht | 1073744880 SET_AUTO_LIGHT_SENSITIVITY | 0 früh, 1 mittel, 2 spät | `setExtLightSwitchOnSensitivity(0/1/2)` | DP 10149 (gleiche Werte) |
| Automatisches Fahrlicht bei Regen | 1073744879 TOGGLE_AUTO_RAIN_LIGHT | – | `setExtLightAutomaticLight(!s, false)` | DP 10150 |
| Tagfahrlicht | 1073744877 TOGGLE_DAY_DRIVING_LIGHT | – | `setExtLightDayLight` | DP 10147 |
| Dynamisches Kurvenlicht | 1073744878 TOGGLE_ASF | – | `setExtLightAdaptive` | DP 10148 |
| Light Assist | 1073744883 TOGGLE_MDF | – | `setExtLightMaskedHighBeam` | DP 10152 |
| Komfortblinken | 1073744873 TOGGLE_COMFORT_BLINKING | – | `setExtLightMotorwayBlinking` | DP 10144 |
| Reiselicht | 1073744874 SET_TOURIST_LIGHT | 0 Rechts-, 1 Linksverkehr | `setExtLightTourist` (abhängig von isLeftHandTraffic) | DP 10145 (1 = Reiselicht aktiv) |
| Instrumenten-/Schalterbeleuchtung | 1073744881 | 0..100 | `setIntLightBrightness` | DP 10151 |
| Fußraumbeleuchtung | 1073744888 | 0..100 | `setIntLightIlluminationSet(DP_ILLUMINATION_FOOTWELL_FRONT, v)` | DP 10155 |
| Coming / Leaving Home | 1073744871 | P0 Sekunden, P1 0 Coming / 1 Leaving | `setExtLightComingHome/LeavingHome(TimeState)` | Liste 10143, Zeile 0/1 (Integer); OEM-Grenze 0..30 s in 5er-Schritten |
| Spiegel Synchronverstellung / Absenken / Anklappen / Heizung / Abblenden | 1073744925 / 26 / 27 / 30 / 31 | – | `setMirror*` | DP 10208 / 10209 / 10210 / 10213 / 10214 |
| Regensensor / Heckwischer | 1073744928 / 29 | – | `setWiperRainSensorOnOff` / `setWiperRearWiping` | DP 10211 / 10212 |
| Komfortöffnung | 1073744917 SET_COMFORT_OPEN | 0 alle, 1 Fahrer, 2 aus | `setDoorLockingComfortOpenSettings` (Fensteranzahl, Schiebedach) | DP 10199 |
| Entriegeln | 1073744918 SET_MANUAL_UNLOCK | 0 alle, 1 Einzeltür, 2 Fahrzeugseite | `setDoorLockingUnlockingMode(3/1/2)` | DP 10200 (gleiche Indizes) |
| Automatisch verriegeln / entriegeln | 1073744919 / 20 | – | `setDoorLockingAutoLock(2/0)` / `…AutoUnlock` | DP 10202 / 10203 |
| Regenschließen | 1073744924 | – | `setDoorLockingRainClosing` | DP 10207 |
| Fenster schließen beim Verriegeln | 1073745184 | – | `setDoorLockingWindowAutoClose` | DP 10589 |
| Innenraumüberwachung | 1073745185 | – | `setDoorLockingTheftWarningSettings(interior)` | DP 10591 |
| PDC automatisch aktivieren | 1073744896 TOGGLE_PDC_ACTIVATION | – | `setPDCAutoActivation` | DP 10161 |
| PDC Lautstärke/Klang vorn/hinten | 1073744898 SET_PDC_SETTINGS | P0 Wert 1..9, P1 0 Lautst. vorn, 1 Klang vorn, 2 Lautst. hinten, 3 Klang hinten | `setPDCVolumeFront/FreqFront/VolumeRear/FreqRear` | Liste 10162, Zeile 0..3 = `int[]{wert}` |
| PDC Entertainment absenken | 1073744897 | 0..6 | `setLoweringEntertainment` | DP 10163 (noch nicht in aasetup) |
| Auto Hold | 1073744948 SET_AUTOHOLD | 0 immer, 1 nie, 2 letzter Zustand | `setBrakeAutoHold(1/0/2)` | DP 10230 (gleiche Indizes) |
| MFA-Inhalte | 1073745192 | P0 Zeile 0 akt. Verbrauch, 1 Ø-Verbrauch, 2 Nachtankmenge, 3 Komfortverbraucher, 4 Eco-Tipps, 5 Fahrzeit, 6 Strecke, 7 Ø-Geschw., 8 Digitaltacho, 9 Geschw.-Warnung, 10 Öltemp., 11 Stützlast, 12 Kühlmittel, 13 Verkehrszeichen | `setBCMenueConfig` bzw. `setBCDigitalSpeed/OilTemperature/ConsumerDisplay/LifeTipsDisplay/AstaMFA/VzaMFA` | Liste 10129 (Boolean je Zeile) |
| Bordcomputer zurücksetzen Seit Start / Langzeit | 1073744867 / 1073744868 | – | `resetBCMenue(1)` / `(2)` | – |
| Ölwechsel zurücksetzen | 1073744978 RESET_SIA_OIL | – | `resetSIAValue(3)` | bewusst **nicht** in aasetup |
| Werkseinstellungen | 1073744866 RESET_TO_FACTORY_SETTING | 0..13 Bereich | viele Targets | bewusst **nicht** in aasetup |

Serviceintervall (nur Anzeige): Listen 10267 (Inspektion) und 10268 (Öl), Zeile 0 = `CarServiceSIAServiceCollector`/`…OilCollector`
mit `*_time_status/_time_value/_distance_status/_distance_value/_distance_unit`; Status laut `DSICarKombi`:
0 undefiniert, 1 noch nicht berechnet, 2 Service in, 3 Service seit. Einheit 0/1 vermutlich km/Meilen (nicht belegt).

## 3. Vorhandensein (was das Auto hat)

`ASLCarContainer.functionExistent[FunctionIds.*]` ist `public static boolean[]`; `HsmTargetCarViewOption.parentChildRelation`
und `StateWork.evaluateViewOptions(state, id, reason)` füllen es aus den ViewOptions der Steuergeräte (BAP). Das VW-Menü blendet
Punkte mit `false` aus. `collector[id].functionAvailable=false` = ausgegraut (Grund `functionReason`, z. B. 3/7 = Zündung/Geschwindigkeit).
Verwendete Funktions-IDs: Licht 49–61, Spiegel/Wischer 62–66/145/146, Öffnen/Schließen 68–72/209/210, PDC 39–43, Auto Hold 38,
MFA 87–99/215, Bordcomputer-Reset 100/101.

## 4. Datapool lesen

Wie bei aasound: `ServiceManager.aslPropertyManager` (ASLDatapoolManager) hat ein privates Feld vom Typ
`de.vw.mib.datapool.ASLDatapool`; `getBoolean(id)` / `getInteger(id, default)` liefern den angezeigten Wert. Die Targets schreiben
über `AbstractASLTarget.writeBooleanToDatapool/writeIntegerToDatapool` bzw. `aslPropertyManager.valueChanged*` in denselben Pool.
Listen: `generated.de.vw.mib.asl.internal.ListManager.getGenericASLList(id).getRowItem(n)`.

## 5. Grenzen und offene Punkte

- Nicht am Radio getestet. Ob ein Befehl im Auto wirkt, hängt vom Steuergerät ab (BCM 09, Türsteuergeräte, PDC 10, Kombi 17);
  es ist derselbe Weg wie das VW-Menü, also wirkt nur, was im VW-Menü auch geht.
- Die Sound-Schreibstrecke (aasound) ist bis heute nicht am Radio belegt: In den Logs vom 09.12. (08:09, 08:37) kam nur
  `snd get` an, nie ein Setzbefehl, das heißt in der App wurde kein Regler bewegt. Die Strecke App → cmd.txt → aaapp ist
  für `get` und Setzbefehle identisch; aasetup nutzt sie ebenso.
- Weiterhin ausgelassen: Ambientebeleuchtung/Farben (Golf 7 VFL ohne), Fahrerassistenz (Front Assist/Lane Assist nicht
  verbaut), ESC-Modus, Menüsprache, Bluetooth/WLAN-Einstellungen. Werkseinstellungen, Ölwechsel-Reset, Datum/Uhrzeit,
  Einheiten, Radio-SETUP-Anzeige und CAR-Taste sind seit dem Nachtrag 09.12. abends drin (Abschnitt 6).

## 6. Nachtrag 09.12. abends: Daniels Antworten (F1 B, F2 Kachel, F3 CAR-Taste, F4 Resets, F5 Uhrzeit/Einheiten)

Dekompilat: `research/hmi-setup/dekompilat/` (ASLSystemSetter, ASLSystemPropertyManager, AslTargetSystemDate/Units/General,
ASLSystemAPIImpl, ASLDisplayManagementTarget, SystemServicesImpl, ProximityEnablementManager, ASLCarServiceSetter,
keypanel Constants).

**Empfang.** Die Radio-SETUP-Events sind in `ASLSystemAPIImpl` als PreRegisteredIds für die System-Targets 5602 (General),
5603 (Uhr/Anzeige), 5604 (Annäherung) und in `ASLDisplaymanagementAPIImpl` für 0x111700 (Helligkeit) eingetragen;
Uhrzeit/Datum empfängt `AslTargetSystemDate`, Einheiten `AslTargetSystemUnits`. `triggerObserver(id, ev)` erreicht sie
genauso wie die CAR-Events, aasetup v2 nutzt denselben Weg.

| Schlüssel | Event (ASLSystemSetter) | Parameter | Wert lesen (Datapool) | vorhanden / bedienbar |
|---|---|---|---|---|
| disp.bright | DISPLAY_BRIGHTNESS 1073743164 | P0 0 (hell) .. 4 | 1605 | immer |
| disp.daynight | DAY_NIGHT_MODE 1073743156 | 0 Tag, 1 Nacht, 2 Auto | 1602 | immer |
| disp.prox | TOGGLE_PROXIMITY_ON_OFF 1073743194 | Toggle | 1684 bool | immer |
| disp.clock | TOGGLE_SHOW_CLOCK 1073743198 | Toggle (ClockManager) | 1693 bool | immer |
| time.h / time.m | INCREASE/DECREASE_TIME_HOUR/MINUTE | ohne | 1640 / 1641 | 1705 / 1706 |
| date.d / date.mo / date.y | INCREASE/DECREASE_DATE_DAY/MONTH/YEAR | ohne | 1598 / 1599 / 1600 | 1653 / 1655 |
| time.src | TIME_MASTER 1073743195 | 0 manuell, 2 GPS (1 lehnt der Empfänger ab) | 1593 | 1703 / 1704 |
| time.zone | TIME_ZONE 1073743196 | Index 0..34 | 1594 | 1707 / 1708 |
| time.dst / time.autodst | TOGGLE_SUMMERTIME / TOGGLE_AUTO_SUMMERTIME | Toggle | 1631 / 1648 | 1696 bzw. 1649 / 1697 |
| time.fmt | TOGGLE_TIME_FORMAT 1073743204 | Toggle | 1643 (0 = 12 h, 1 = 24 h) | 1657 / 1659 |
| date.fmt | DATE_FORMAT 1073743155 | 0 TMJ, 1 JMT, 2 MTJ | 1601 | 1656 / 1658 |
| unit.dist / unit.speed / unit.temp | TOGGLE_DISTANCE/SPEED/TEMPERATURE_UNIT | Toggle | 1584 / 1590 / 1592 (0/1) | 1662/1663, 1694/1695, 1699/1700 |
| unit.vol | VOLUME_UNIT 1073743210 | 0 l, 1 gal US, 2 gal UK | 1596 | 1716 / 1717 |
| unit.press | PRESSURE_UNIT 1073743182 | 0 kPa, 1 bar, 2 psi | 1588 | 1682 / 1683 |
| unit.cons | PETROL_CONSUMPTION_UNIT 1073743181 | 0 l/100km, 1 km/l, 2 mpg US, 3 mpg UK | 1587 | 1679 / 1668 |
| reset.oil | ASLCarServiceSetter.RESET_SIA_OIL 1073744978 | ohne → `dsiCarKombi.resetSIAValue(3)` | – | FunctionIds 80 |
| reset.factory | ASLCarSetter.RESET_TO_FACTORY_SETTING 1073744866 | P0 0 → `FactoryResetService.reset(CAR)` | – | FunctionIds 112 |

Uhrzeit/Datum: Die Pfeil-Events ändern nur den Zwischenwert im Target und starten einen 1-s-Timer
(`EV_TIME_SETUP_TIMER`), danach geht die Zeit per DSICarTimeUnitsLanguage an Kombi/Radio, wie bei den Pfeilen im VW-Menü.
Die Toggle-Events für Einheiten und Uhrzeitformat lesen den eigenen Ist-Zustand (`systemData.isDistanceUnitKm()` …) und
setzen das Gegenteil; aasetup sendet sie daher nur, wenn der Datapool-Wert vom Wunsch abweicht.
Die Werkseinstellungen betreffen nur die Fahrzeugeinstellungen (P0 0 = `FactoryResetComponents.CAR`), nicht das Radio.

**CAR-Taste.** `org.dsi.ifc.keypanel.Constants.KEY_CAR = 6` (KEY_MED 1, KEY_TEL 3, KEY_TUN 15, KEY_MENU 78, KEY_TONE 86
stimmen mit den am Auto gemessenen Codes überein, daher ist 13:6 sehr wahrscheinlich). aakeys v4.3: Aktion `setup`,
Regel `x:6 = setup`; kurz = AA + open.txt „setup“ → App startet per `CarContext.startCarApp` den eigenen
`SetupCarService`; lang = VW-Fahrzeugmenü (long=1). Muss beim Test im aakeys.log bestätigt werden.

**SETUP-Taste (10.12.).** `KEY_SET = 7` (keypanel Constants). aakeys v4.4: Aktion `radiosetup`, Regel `x:7 = radiosetup`;
kurz = AA + open.txt „setupradio“ → App startet `SetupCarService` mit Extra `acp_page=setupradio` → Seite
„Radio-Einstellungen“ (Gruppen Anzeige, Uhrzeit und Datum, Einheiten); lang = VW-Systemeinstellungen. Code am Auto im
aakeys.log bestätigen.

**Kachel.** AppConnect+ hat jetzt die Kachel „Fahrzeug“ (ersetzt „Reifen“, damit das Gitter bei 6 Kacheln bleibt;
Reifen ist eine Zeile in „Fahrzeug“).
