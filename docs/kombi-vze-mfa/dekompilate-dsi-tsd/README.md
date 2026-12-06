# DSI-TSD und VZE-Handling: Dekompilate und Befunde (MIBHMI.jar H29.319.115)

Stand 06.12.2026. Quelle: `/mnt/project-files/hmi-jars/MIBHMI.jar` (OEM-Jar des Radios, Stand 30.11.2026).
Die Dateien hier sind `javap -p -constants -c`-Ausgaben der Klassen, nichts davon ist Quelltext.
Ziel: Belegen, welche Daten die Frontkamera (VZE) über die DSI-Schnittstelle an das Radio gibt,
und welches Vokabular ein Kamera-Ersatz (Emulator) senden müsste.

## Dateien

| Datei | Inhalt |
|---|---|
| `org_dsi_ifc_cardriverassistance_TSDSignInfo.javap.txt` | Schild-Metadaten (Bits) |
| `org_dsi_ifc_cardriverassistance_TSDSignFct.javap.txt` | Schild-Funktion: sign, signDynamicValue, addSign, signInfo |
| `org_dsi_ifc_cardriverassistance_TSDViewOptions.javap.txt` | Anzeigeoptionen |
| `org_dsi_ifc_cardriverassistance_TSDSystemMessages.javap.txt` | Systemmeldungen (Kamera blind, Navigationsdaten fehlen, ...) |
| `org_dsi_ifc_cardriverassistance_TSDRoadSignFilter.javap.txt` | Schildfilter |
| `org_dsi_ifc_cardriverassistance_TSDConfiguration.javap.txt` | Konfiguration |
| `de_vw_mib_asl_internal_navigation_guidance_vza_handling_VZEHandling.javap.txt` | VZE-Verarbeitung im Radio (3 Schildplätze, Mapping, Icons) |
| `de_vw_mib_asl_internal_navigation_guidance_transformer_VZAIconsCollector.javap.txt` | Icon-Sammler für VZA/VZE |

## Befunde

1. **Typ-Konstanten.** `DSICarDriverAssistance`: `TSDTYPE_NONE=0`, `TSDTYPE_VZA=1`, `TSDTYPE_VZE=2`.
   VZA ist die Navi-Schildquelle (Kartendaten), VZE die Kamera. Das Radio unterscheidet beide.
2. **Schildcodes.** Der Typ `TSDSIGN_*` ist ein Code-Vokabular mit 93 Konstanten, nach Ländern
   gruppiert. Für EU: `1 SPEEDLIMITEU`, `2 CANCELSPEEDLIMITEU`, `3 SPEEDLIMITVAREU` (variables
   Limit), `4 CANCELSPEEDLIMITVAREU`, `13 CANCELALLLIMITSEU`, `15 RECOMMENDEDSPEED`. Das Limit selbst
   steht nicht im Code, sondern in `signDynamicValue` (`TSDSignFct.getSignDynamicValue()`).
   Das heißt: Ein Emulator müsste `sign=1` und `signDynamicValue=70` senden, um ein 70er-Schild zu
   erzeugen. Mit `sign=3` wäre es ein variables Limit.
   Der Code-Wert ist nur das Vokabular. Wie er auf CAN oder BAP verpackt wird, ist hier nicht belegt.
3. **Schildmetadaten** (`TSDSignInfo`): `mph`, `sourceIsCamera`, `sourceIsDatabase`,
   `sourceIsFusion`, `signEffective`, `signWarning`, `acousticWarning`, `roadWorkSign`,
   `startUrbanArea`/`endUrbanArea`, `startTrafficCalmedArea`/`endTrafficCalmedArea`.
   Ein Emulator sollte `sourceIsCamera` setzen, wenn er die Kamera nachbildet, und niemals
   `acousticWarning` oder `signWarning` ohne Grund.
4. **Attribute** (`ATTR_*` in `DSICarDriverAssistance`): `ATTR_TSDSIGN1=38`, `TSDSIGN2=39`,
   `TSDSIGN3=40`, `TSDSIGN4=77`, `TSDSIGN5=78`, `TSDVIEWOPTIONS=35`, `TSDSYSTEMONOFF=36`,
   `TSDTRAILERDETECTION=37`, `TSDROADSIGNFILTER=43`, `TSDSYSTEMMESSAGES=64`,
   `TSDSPEEDWARNINGTHRESHOLD=52`, `TSDTRAILERSPEEDLIMIT=53`, `TSDSPEEDWARNINGACOUSTICS=76`.
   Die Attribute sind Nummern eines DSI-Attributraums. Welche Botschaft die Kamera für sie
   verwendet, ist damit noch nicht belegt.
5. **Setter.** Nur die `setTSD*`-Einstellungen sind schreibbar (Systemschalter, Filter, Schwellen,
   Anhängerlimit, Warnton, Werkseinstellung). Ein Setter für ein Schild existiert nicht.
   Das bestätigt den Vorgänger-Befund `mfa-tempolimit-schild-befund.md`.
6. **VZEHandling** (`vza/handling/VZEHandling`): hält `signs[3]` (drei Schildplätze), übernimmt
   `getSign`, `getAddSign`, `getSignDynamicValue` und schreibt das Ergebnis in
   `ASLGuidanceVZAVZEIcons` (MainIcon, SpeedIcon, AdditionalIcon). Es wird über
   `GuidanceInternalAPINotifier.sendEvVZAVZEUpdate` an die Navigation gemeldet.
   Die Icon-Ausgabe läuft also ins Radio-Display, nicht ins Kombi. Das ist der Grund, warum die
   Schilder im Radio sichtbar sind und im Kombi nicht.
7. **Mapping.** `VZEHandling` holt das Schildmapping über
   `ConfigurationManagerDiag.getVzeMappingDescription()`. Die Zuordnung Code zu Bild steht in
   einer Konfigurationstabelle, nicht im Code. Diese Tabelle ist in MIBHMI.jar nicht enthalten.

## Was nicht belegt ist

- Die CAN-ID oder BAP-Kennung, mit der die Kamera diese Werte sendet (opendbc enthält keine
  VZE-Botschaft: geprüft `vw_mqb.dbc`, `vw_mqbevo.dbc`, `vw_mlb.dbc`, `vw_pq.dbc` am 02.12.2026).
- Ob das Kombi die Werte über dieselbe Schnittstelle bekommt wie das Radio.
- Die Mapping-Tabelle (`getVzeMappingDescription`), also Bilder und Zuordnung.

Konsequenz für den Stufenplan (`../mfa-vze-schild-wege-stufenplan.md`): Die Code-Liste oben ist die
Vorlage für den Emulator, aber erst der Mitschnitt (Stufe 2) bestimmt die Verpackung.

## Verwandt

- `../mfa-tempolimit-schild-befund.md`: Befund, warum das Radio das Schild nicht auslösen kann.
- `../mfa-vze-schild-wege-stufenplan.md`: Wege, Stufenplan, Teileliste, Kosten.
- `../../android-auto/aa-link-app-radio.md`: Tempolimit aus der Handy-App zum Radio (`{limapp}`).
