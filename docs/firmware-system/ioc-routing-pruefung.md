# Hat der „Gateway-Controller im IOC“ Routing-Funktionen? – Prüfung 04.12.2026

Frage von Daniel (04.12.2026, 08:09 MEZ): Hat der Fahrzeug-/Gateway-Controller im Radio (IOC) Routing-Funktionen,
also CAN-Weiterleitung zwischen Bussen, Filter-/Routingtabellen, frei wählbare TX-IDs, einen Diagnose-Tunnel oder
Debug-/Raw-CAN-Kanäle, die QNX nutzen könnte? Anlass war die Aussage im Projekt-Chat, ein CP-off-Patch der
`delphibin.ifs` ermögliche keine eigenen CAN-Befehle. Diese Aussage war bis dahin allgemeines MIB2-Wissen ohne Codebeleg.

Nur statische Analyse. Nichts geflasht, nichts am Radio ausgeführt, keine AP-geschützte Datei angefasst.

**Belegt** = direkt aus Disassembly, Tabelle oder String abgelesen (Adresse angegeben).
**Vermutet** = plausible Deutung ohne vollständigen Codebeweis.

## 1. Ergebnis in Kürze

| Frage | Antwort | Stufe |
|---|---|---|
| Welcher Chip ist der IOC? | Kein eigener Chip. Der IOC heißt bei Delphi **VIP** und läuft als SYS/BIOS-Firmware auf einem **Cortex-M4-Kern der IPU im selben DRA74x** wie QNX. Daneben gibt es den **HKP** (Housekeeping-/Standby-Controller, eigener µC) für Power und Watchdog. | belegt |
| Wo liegt die Firmware? | VIP: NOR `/dev/fs0`, Partitionen VIP1/VIP2 (A/B, je 2,5 MiB), im Repo `mib2patch/firmware/VIP1.bin`, `VIP2.bin`. HKP: nicht im Repo; QNX-Updater `HKPUpdate` (Modul aus dem Update-Paket). | belegt (HKP-Datei offen) |
| Leitet der VIP CAN-Frames zwischen Bussen weiter? | **Nein.** Kein Gateway-/PduR-Modul, keine Routingtabelle. Die einzige Stelle, an der ein Bus Daten des anderen bewertet, ist ein Werks-Loopbacktest. | belegt (Restunsicherheit siehe 5.4) |
| Gibt es Filter-/Routingtabellen? | Ja, aber nur als **Empfangsfilter** (DCAN-Message-Objekte + 419 logische RX-Einträge, Diagnose-RX-Tabelle mit 25 IDs). Alles **const im Code-Image**, nicht in der Persistenz, nicht von QNX änderbar. | belegt |
| Frei konfigurierbare TX-IDs von QNX aus? | **Nein.** QNX kann über HiSIP nur Diagnose- und Komponentenschutz-Antworten auf **7 festen TX-PDUs** ausgeben. Die CAN-ID steckt in der PDU-Konfiguration. | belegt |
| Diagnose-Tunnel? | **Ja**, der „CAN-MOST-Router“ (CMR). Er tunnelt **UDS-Anfragen an die eigenen Adressen des Radios** zum QNX-DiagnosticsManager und dessen Antworten zurück. Kein Tunnel zu fremden Steuergeräten. | belegt |
| Raw-CAN-Kanal VIP → QNX? | **Nein.** Der Kanal „STD_CAN_MSG“ liefert **38 fest einkompilierte Botschaften** als dekodierte Werte (Kanalnummer 1–38 + Gültigkeit + 1–13 Byte Wert), keine Frames und keine wählbaren IDs. | belegt |
| Raw-CAN-Kanal QNX → CAN? | **Nein.** Die einzige Nachricht ohne festen Zweck von QNX (AID 0x16 FID 0x08) hat **keine Nutzdaten** und fordert nur das erneute Senden der 38 Werte an. | belegt |
| Debug-Weg? | Die VIP-Shell (`VIPCmd`) hat **keinen** Befehl mit frei wählbarer CAN-ID; `can-dummies` sendet feste Dummy-Botschaften. Die Shell nimmt ohnehin nur bei offenem „Debug input“ Befehle an (PR #57/#58). | belegt |

**Damit ist die Aussage im Chat bestätigt, jetzt mit Codebeleg:** Ein Patch der QNX-Seite (auch ein
CP-off-Patch der `delphibin.ifs`) gibt keinen Zugang zu eigenen CAN-Botschaften. Der VIP ist ein
**Signal-Gateway** (er übersetzt CAN-Signale in HiSIP-Nachrichten und umgekehrt), **kein Frame-Router**.
Wer eigene Botschaften auf den Bus bringen will, braucht entweder eine geänderte VIP-Firmware (Projektregel:
tabu, außerdem AP-Schutz-relevant) oder einen externen Zugang (OBDLink MX+, siehe Thread
„VZE-Schild per Gateway und MX+“, der die **Fahrzeug-Gateway**-Regeln per UDS schreibt).

Wichtig zur Begriffsklärung: Das „Gateway“, das echte Routingtabellen hat und das wir per OBD beschreiben
können, ist das **Fahrzeug-Gateway J533** (5Q0 907 530 AJ, siehe `gateway-nachladbares-routing.md` im Thread
„VZE-Schild per Gateway und MX+“). Der VIP im Radio hat nichts Vergleichbares.

## 2. Hardware und Firmware

* **SoC:** TI DRA74x (Jacinto 6), `id_code 0x1b99002f`, GP-Gerät (Live-Lesung 01.12., PR #69).
* **VIP:** Firmware `VIP_20191212_SOP4.1`, TI SYS/BIOS 6.37.05.35, Thumb-2 ohne FPU, Ladeadresse 0x80000000.
  Dieselbe Firmware unterstützt J5eco (Cortex-M3) und J6/DRA7xx (Cortex-M4 der IPU), Strings `M4Core`/`DRA7xx`,
  `IPU1_TARG`/`IPU2_TARG` (Details: PR #57, `docs/vip/README.md` auf Branch `claude/project-thread-cua0gg`).
* **CAN-Hardware:** die beiden **DCAN-Controller des DRA74x**: DCAN2 `0x48480000`, DCAN1 `0x4AE3C000`
  (Basistabelle `0x801E6370`). Beide laufen auf Daniels Gerät mit 500 kbit/s und gehören dem VIP (Live-Lesung
  01.12., `reverse-engineering/DCAN_LIVE_READ_2026-12-01.md`).
* **Zwei logische Busse:** `MIBCAN` und `ICAN` (Strings `SysM- CAN Status=> ICAN:%d MIBCAN:%d`,
  `ApplNmhWakeUp: MIBCAN/ICAN`, Shell `mib-start`/`ican-start`). MIBCAN trägt die Fahrzeugsignale, die das Radio
  für sich braucht (`MIBCAN: change in BEM/KLS/TMode`). ICAN ist in den Strings vor allem an Audi gebunden
  (`Pending cluster request for Audi ICAN`, `sleep->repeatmsg for MIBCAN/non-AUDI`). Welcher DCAN welcher Bus
  ist und ob ICAN im Golf überhaupt beschaltet ist, ist statisch nicht feststellbar (vermutet: im VW nur MIBCAN
  am Fahrzeug).
* **HKP:** eigener Standby-µC, spricht HiSIP über serielle Leitung (`com_mgr_ser.c`, Thread `ComMgr_Ser`),
  ist Watchdog-Herr des VIP. Kein Hinweis auf eigene CAN-Botschaften des HKP im VIP-Code (Hinweis, nicht Beweis).

## 3. Schnittstelle QNX ↔ VIP

* **Protokoll HiSIP:** Rahmen `[knoten, 2, AID, FID, daten]`, 19 Kanäle (AID-Tabelle `0x80429B90`). Vollständige
  Liste in PR #57 (`docs/vip/hisip.md`).
* **Transport VIP-seitig:** `com_mgr_shm.c` („SHM Receive called, path: %d, len: %d“) zum AP, `com_mgr_ser.c` zum
  HKP, Verteilung in `com_mgr_rtr.c` (`0x800F2924(path, buf, len)`, path 0 = AP, 2 = HKP, 4 = beide).
  Der IPU-Kern teilt sich das DDR mit dem AP, daher Shared Memory statt Leitung (vermutet, durch Dateinamen gestützt).
* **Transport QNX-seitig:** Kein Ressourcenmanager unter `/dev/` für HiSIP in EXTBIN, `delphibin.ifs` oder STDF
  gefunden. Die Dienste abonnieren HiSIP-Kanäle über den XSAL-Ereignisdienst **ECD** (Prozess `ECD`, procman-Zeile
  `-f ECD -n"ecd" -p40`; MostCanRouter loggt `%s success - subscribing to ECD (VIP)...`, CarServices
  `ECD_EV_SUBSCRIBE_CFM ... Send HiSIP version request`). Wo genau der ECD die Shared-Memory-Verbindung öffnet,
  ist nicht analysiert (Binärdatei in den entpackten Images nicht gefunden).
* **Nachrichtenkatalog:** Jeder Kanal tauscht beim Start eine Version aus; der QNX-Router prüft sie
  (`Detected wrong version.revision of HISIP Catalogue. Is (%d.%d), should (%d.%d)`).
* **QNX-Gegenstelle des CAN-Kanals:** `/extbin/apps/bin/MostCanRouter` (Quellpfad
  `AP_MOSTCANRouter_MIB20`, Dateien `MCR_hisip_msg_distributor.cpp`, `VipConnection_Diag.cpp`,
  `VipConnection_Vehicle.cpp`, `Vehicle_MIB_Server*.cpp` für VW, Audi, Audi-MQB, China, Porsche).
  Andere HiSIP-Nutzer: CarServices (BAP-Car-Menüs), AudioManager, TunerManager, SWaP, DiagnosticsManager,
  PersistenceManager.

## 4. Der CAN-MOST-Router (CMR) im Detail – das einzige „Routing“ im VIP

Name aus MIB-High-Zeiten (dort hing die Diagnose am MOST). Im Delphi-Gerät ersetzt HiSIP Kanal **0x16
CAN_MOST_RTR** den MOST. Thread `CAN_MOST` (Prio 10), Quelle `can_most_rtr.c`.

### 4.1 Nachrichten auf AID 0x16 (belegt)

Empfangsdispatcher `0x80131950` (switch auf FID), Sende-Encoder in `com_mgr_encode_hisip_can_most_rtr.c`,
CMR-Ereignisverteiler `0x8008916C` (`tbb` über Ereignis-ID − 0x239). Ereignis-IDs = Index in der
Ereignisnamentabelle `0x801B35B8`.

| Richtung | FID | Bedeutung (QNX-Name aus MostCanRouter) | Weg im VIP |
|---|---|---|---|
| QNX → VIP | 0x04 | `MsgSend_Routing_Table_Req` | → `0x8008989E` → Ereignis 0x23F `CMR_EV_ROUTING_TABLE_REQUEST`, **Nutzdaten werden verworfen** (r1=r2=0) |
| VIP → QNX | 0x05 | `MsgHandler_Routing_Table_Report` | `0x8008896E`: Ergebnis von `0x80130B00` (Wert 0–3 aus Variante/Codierung) → Ereignis 0x2DF → **1 Byte** |
| QNX → VIP | 0x08 | `MsgSend_Std_CAN_Msg_Cmd_Req` | → Ereignis 0x23E → `0x8003DAF8` → CAN-Thread Ereignis 0x231 `CAN_EV_SEND_CMR_STD_MSG_REQ`, **ohne Nutzdaten** |
| VIP → QNX | 0x0A | `MsgHandler_Std_CAN_Msg_Cmd` | `0x80089760(kanal, gültig, len, daten)` → Ereignis 0x23B → `0x80088AB2` → 16-Byte-Telegramm |
| VIP → QNX | 0x0C | `MsgHandler_Diag_Msg_MOST_Req` | Encoder `0x801140D4`: `[kanal, länge, daten ≤ 4095]` – Diagnoseanfrage vom Bus |
| QNX → VIP | 0x0D | `MsgSend_Diag_Msg_MOST_Report` | `0x800E9000` → `0x800896FE` → Ereignis 0x239 → `CMR_Tx_Diag_Msg` – Diagnoseantwort, max. 4095 Byte |
| VIP → QNX | 0x10 | `MsgHandler_KS_Msg_MOST_Req` | Komponentenschutz-Anfrage vom Bus |
| QNX → VIP | 0x11 | `MsgSend_KS_Msg_MOST_Report` | `0x800E8D80` → `0x8008969C` → Ereignis 0x23A → `CMR_Tx_KS_Msg`, max. 100 Byte |
| QNX → VIP | 0x15 | (Stopp der Kommunikation) | → Ereignis 0x23D |
| beide | 0x00/0x01 | HiSIP-Version | – |

### 4.2 „Routing Table“ ist nur eine Variantennummer (belegt)

Der Name klingt nach einer ladbaren Tabelle, ist aber keine:

* Die Anfrage von QNX trägt keine Daten in den VIP (Nutzdaten werden in `0x8008989E` nicht weitergegeben).
* Die Antwort ist **ein Byte** (`0x800E911C` schickt 1 Byte, Wert 0–3 aus `0x80130B00`).
* QNX prüft nur, ob sie passt: `Detected wrong Routing Matrix. Is (%d), should (%d)` (MostCanRouter).

Gemeint ist die **Routing-Matrix-Variante**: welche der festen Zuordnungen „Diagnosekanal → TX-PDU“ gilt. Die
Tabelle `0x801EB184` enthält genau zwei feste Zeilen mit 7 TX-PDU-Nummern:
`0F 10 11 01 12 13 14` und `0F 10 11 01 16 17 18` (vermutet: Auswahl über diese Variante).

### 4.3 Diagnose-Tunnel (belegt)

1. Ein Tester schickt eine UDS-Anfrage an eine **Adresse des Radios**. Die Diagnose-Empfangstabelle
   `0x801E1688` (25 × `{ID, cfg, flags}`) kennt nur diese IDs:
   * 11 bit: `0x773`, `0x700` (funktional), `0x76F`, `0x76D`, `0x770`, 4 × `0x280` (mit Extended Addressing,
     Zieladressen `0x4D`, `0x53`, `0x57`, `0x58` in den cfg-Blöcken `0x801E9308…`)
   * 29 bit: `0x17FC0173/016F/016D/0170`, `0x17F8F073/F173/F273`, `0x17FAF073/F173/F273`,
     `0x17FE05F0/05F1/05F2`, `0x17FE060E/0647/0636`.
2. Der VIP-Diagnose-Router (`diag_gem_router.c`, `diag_manuf_router.c`, „routing record not found for key“)
   entscheidet je **Diagnoseschlüssel**, ob der VIP selbst, der AP oder der HKP antwortet. Die AP-Seite hat
   dieselbe Liste als `DiagnosticsManagerConfig.xml` (452 `VIPKey`-Einträge: diese Schlüssel beantwortet der VIP).
   Das ist **internes** Routing zwischen den drei Prozessoren des Radios, kein Bus-Routing.
3. Was zum AP soll, geht als FID 0x0C hoch. MostCanRouter verteilt es auf vier Diagnose-Threads `Diag0`–`Diag3`
   und prüft den DAP-Kopf (`DAP Source Address not match`, `DAP Type Of Service not match`).
4. Die Antwort (FID 0x0D) geht über `CMR_Tx_Diag_Msg` mit **Kanalindex 0–6** auf die feste TX-PDU aus 4.2.

**Konsequenz:** Über diesen Tunnel kann QNX ISO-TP nur **auf den Antwort-IDs des Radios** senden. Ein fremdes
Steuergerät hört dort nicht zu, und dessen Antworten (z. B. `0x77E` vom Kombi) stehen nicht in der RX-Tabelle.
Eine Tester-Rolle („QNX fragt Kombi/Gateway per UDS“) ist ohne VIP-Änderung nicht möglich.

### 4.4 „STD_CAN_MSG“: 38 feste Botschaften als Werte (belegt)

* `0x80089760` wird an **105 Stellen** im Bereich `0x80001EF4…0x80009026` gerufen. Das sind die
  Empfangs-Callbacks des generierten Interaction-Layers (`can_il_rx.c`). Jede Stelle übergibt eine feste
  **Kanalnummer** (Konstante im Code, Werte zwischen 1 und 38; 101 der 105 Stellen direkt ablesbar), ein Gültigkeitsflag (Timeout) und 1–2 Byte bereits
  **dekodierten** Signalwert. Beispiel `0x80001ED0`: Kanal 0x26, 1 Byte; `0x80004DDC`: Kanal 0x21, Bit 15 eines
  Signalworts.
* MostCanRouter kennt dazu genau **38 Namen** (über die Markentabellen VW/Audi/Porsche/MLB verteilt):
  Dimmung_01, VIN_01, Diagnose_01, Klima_02, Klima_12, BEM_02, Systeminfo_01 (+Audi_HS, +Porsche), Gateway_71/72/73,
  Klemmen_Status_01 (+Porsche), Motor_03/12/14 (+Audi_HS)/18/25_MLB/28/K_02, ESP_01/02/10/21, SAD_01, ZV_02,
  Parkhilfe_01, Verdeck_01, TSG_BT_01/FT_01/HBFS_01/HFS_01/HL_01_MLB/HR_01_MLB, VSG_01, BCM2_02_MLB.
* Telegramm `[kanal, länge, gültig, daten ≤ 13]`. Es gibt keinen Parameter für eine CAN-ID, keinen für ein
  vollständiges Frame und keinen Weg, die Liste zur Laufzeit zu erweitern.

## 5. Weitere geprüfte Wege

### 5.1 CAN-Gateway zwischen MIBCAN und ICAN

* Unter 118 Modul-IDs gibt es **kein** Gateway-/PduR-/Routing-Modul (Liste: `CAN_MODULE_ID`, `CAN_MOST_RTR`,
  `BAP_*`, `COM_MGR_*`, …). Strings wie `PduR`, `CanIf`, `Gw_`, `CanGw` kommen nicht vor.
* Empfangspfad (PR #61 Phase 4): RX → Prüfung Mindest-DLC → optionaler Validator → Kopie in einen
  **Zielpuffer pro Botschaft** → Benachrichtigung. Senden läuft über `can_il_tx.c` für die eigenen
  Botschaften des Radios (z. B. `NAV_DATA_01…03`, `NAV_POS_01`, `TLO_01/02`, `PSD_*`). Pro Controller gibt es
  **ein** TX-Message-Objekt (Objekt 1, Phase 3).
* Die einzige Stelle, an der der eine Bus Daten des anderen auswertet: `0x8000893C` im RX-Callback, String
  `Mdiag req ea--> MIB CAN data received on ICAN`. Sie ist nur aktiv, wenn die Werksdiagnose läuft
  (`0x8003DC3E`), und gehört zu den Werksdiagnose-Befehlen 0xEA/0xEB (`MDiag Set1/Set2`, `0xEB stop ICAN`).
  Das ist ein **Bandende-Loopbacktest** (Kabel verbindet beide Busse), kein Routing im Betrieb.

### 5.2 BAP

Der VIP setzt BAP-Funktionseinheiten (Klima, Licht, Sitze, RDK, VZE-Anzeige `SIGN_DISP` …) in die HiSIP-Kanäle
0x50 BAP_CM und 0x55 BAP_KOMBI um. Die LSG-Liste ist einkompiliert; Codierung schaltet nur, welche Einheiten
aktiv sind. Das ist Protokollübersetzung für feste Funktionen, kein frei nutzbarer BAP-Tunnel
(vermutet für die Vollständigkeit; die Kodierungsabhängigkeit ist in PR #57 belegt).

### 5.3 GW_C_List

`ID_ADPT_04A3` „GW_C_List“ (Persistenz-Eintrag `0x801D3810`) und in MostCanRouter
`ITEM_DIAG_04A3_GW_C_LIST`/`EVP_MOST_APP_DIAG_GET_VERBAU_LIST_RESP`: Das Radio speichert eine Kopie der
**Verbauliste des Fahrzeug-Gateways** (welche Steuergeräte verbaut sind). Reine Datenhaltung für Diagnose und
Car-Menüs, keine Routingfunktion.

### 5.4 Restunsicherheit

Statisch nicht vollständig ausgeschlossen ist, dass ein einzelner handgeschriebener Callback ein Signal von
einem Bus auf eine Sende-Botschaft des anderen Busses spiegelt (z. B. Klemmenstatus). Selbst wenn, wäre auch das
im Code fest verdrahtet und nicht von QNX steuerbar. Ein Beweis wäre eine Messung mit CAN-Sniffer an beiden
Radio-Bussen; für die Frage „können wir eigene Botschaften senden?“ ändert das nichts.

## 6. Was das für das Projekt heißt

* Eigene CAN-/BAP-Botschaften (z. B. VZE-Schild an das Kombi) **nicht über das Radio**. Der richtige Weg bleibt
  der laufende über **OBDLink MX+ und die nachladbaren Routingregeln des Fahrzeug-Gateways J533**.
* Werte, die der VIP schon kennt, bekommt QNX fertig dekodiert: über DSI (BAP_CM/VEHICLE_IF, genutzt von
  aacar/hmi-ext) und über die 38 STD_CAN_MSG-Kanäle (in MostCanRouter → `Vehicle_MIB_Server`). Neue Signale
  gehen nur über eine VIP-Änderung (tabu) oder OBD.
* Ein CP-off-Patch der `delphibin.ifs` ändert an alldem nichts: die Sperre sitzt nicht dort, wo CAN entsteht.

## 7. Methode und Reproduzierbarkeit

* `VIP1.bin` sha256 `e1892b72…1716` (Repo mib2patch, Git LFS). Thumb-2-Disassembly mit capstone, Querverweise über
  LDR/ADR-Literale und BL-Ziele: [`tools/vip/vip_xref.py`](../../tools/vip/vip_xref.py)
  (Container-Entpacker `tools/vip/vip_unpack.py` liegt auf Branch `claude/project-thread-cua0gg`, PR #57).
* QNX-Seite: `EXTBIN_APPS.bin` (gzip-TAR) entpackt, `strings` auf `MostCanRouter`, `CarServices`,
  `DiagnosticsManager`; `delphibin.ifs` mit LZO entpackt (Blöcke ab 0x104, 2-Byte-Längen big endian), enthält
  nur HMI/Java-Laufzeit und Dienste (CarServices, AudioManager, SWaP …), keinen HiSIP-Treiber. STDF nur per
  `strings` (procman-Konfiguration mit `ECD`).
* Keine Originalcode-Exporte eingecheckt. Kein Gerätetest.

## 8. Offen

* Physische Zuordnung DCAN1/DCAN2 ↔ MIBCAN/ICAN und ob ICAN im Golf beschaltet ist (nur mit Sniffer am Radio-Stecker).
* Datei der HKP-Firmware im Update-Paket auf Daniels PC (`C:\Users\israz\Documents\Delphi MIB2 Software Upgrade`) –
  beim nächsten Zugriff auf den PC nachsehen. Für die Routing-Frage nicht entscheidend.
* Wo im ECD die Shared-Memory-Verbindung zum VIP aufgebaut wird (nur relevant, falls jemand HiSIP direkt nutzen will).
