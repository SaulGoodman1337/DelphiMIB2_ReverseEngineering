# aa-proxy-Patch `plain_link`: Tunnel App ↔ Radio über den Dongle OHNE MITM (07.12.2026)

Auftrag Daniel 07.12. 11:53: „bau mir mal den aa-proxy patch“ (Issue #75 im alten Repo). Gilt **zusätzlich** zum
Weg WLAN direkt im Handy-Hotspot (`app-radio-ohne-mitm.md`): WLAN direkt zuerst, der Tunnel über den Dongle als
Rückfall. Ziel: aa-proxy-rs bleibt offiziell updatebar, deshalb ist der Patch eine kleine, abgeschlossene Änderung,
die als Upstream-Beitrag taugt (Schalter, Standard aus).

Status: **gebaut, Host-/Emulator-Tests grün, nicht am Auto getestet.**

| Teil | Ort | Prüfung |
|---|---|---|
| Dongle: aa-proxy-rs Commit `0b8af5a` „plain_link: clear text control channel side channel in passthrough“ auf Upstream `35a266d` | buildroot `external/package/aa-proxy-rs/0001-plain_link-*.patch` (Version auf `35a266d` gepinnt) | 13 Unit-Tests `plain_link`, End-to-End-Test der Durchreich-Schleife `mitm::tests::passthrough_plain_link_end_to_end`, alle 124 Lib-Tests grün; `cargo check` mit Standard-Features, `--no-default-features`, `wasm-scripting` |
| Dongle-Image | buildroot main b30af3c, Workflow „Build SD images“, Board `aaw1-cs317`, [Lauf 47806891341](https://github.com/SaulGoodman1337/buildroot/actions/runs/47806891341) **grün** (07.12. 12:07–14:0x MEZ; aa-proxy-rs 35a266d gepatcht und gebaut 13:04–13:19), Artefakte `aaw1-cs317-swu` (39,4 MB), `aaw1-cs317-sdcard` (56,0 MB) | GitHub Actions; Artefakte verfallen nach der Repo-Aufbewahrungsfrist. **Nachfolger mit Undervolting 800 mV + Governor performance: buildroot main, [Lauf 47852096098](https://github.com/SaulGoodman1337/buildroot/actions/runs/47852096098) grün** |
| Radio: AndroidAuto **RC59-AA7D** (Basis RC58-AA7C) | ACP `features/aa-rc/rc59-aa7d` (link.c, six.c), Kette `features/aa-rc/build.sh` | emu_rc59 37 Prüfungen (Lib v62 und v7), alte Suiten emu_rc57/43/42/41/50/54/56/26/27 grün; sha `695cebed…` |
| App | ACP `RadioFiles.java`: klare Meldung bei `pl=1 pr=0`; sonst unverändert | RadioFilesTest 41 (neu: pr=0-Fall) |

## 1. Befund: warum es ohne MITM geht und was fehlte

- **Hinweg (Dongle → Radio) braucht keine Radio-Änderung** (statisch belegt 02.12., `aa-link-app-radio.md` 6a.1):
  `ChannelManager::decodeFrame` 0x724b0 entschlüsselt nur bei Flag 0x08, `checkFragment` 0x73bc0 lässt
  unverschlüsselte Frames genau auf Kanal 0 zu, danach `routeMessage` → Controller → `six_route` → `link.c`.
- **Rückweg fehlte.** `link_reply` (RC43..RC58) schickt 0x4d33 über `MessageRouter::queueOutgoing` (lib 0x7f5d8),
  also TLS-verschlüsselt. Ohne MITM hat der Dongle keinen Schlüssel: er sieht nur den Frame-Kopf, das Handy bekäme
  eine unbekannte Steuernachricht. Mit MITM ersetzte der Hook `mib2link` sie durch einen PingRequest.
  Die Koordinator-Notiz „Radio braucht keine Änderung“ stimmt also nur für Text (limit=, nav=, ram=).
  Dateizugriff/Flash (INFO, READ, OPENW/CLOSE …) brauchen Antworten → RC59.
- **Lib bietet den Klartext-Weg:** `MessageRouter::queueOutgoingUnencrypted(u8 ch, void*, u32)` 0x7f758
  (v62 = v7, gleiche Adresse). Code identisch zu queueOutgoing bis auf das Ziel: `ldr r0,[r0,#0x4fc]`
  (ChannelManager), Aufruf über PLT 0x6933c → GOT 0x11a728 = `ChannelManager::queueOutgoingUnencrypted(int,bool,void*,unsigned)`
  0x73d6c → `ChannelManager::queueOutgoing(int,bool,void*,unsigned,bool encrypt)` mit `encrypt = 0`
  (0x73d7c `mov r12,#0`; die verschlüsselte Variante 0x73da0 `mov r12,#1`). Prolog-Wort `e52de004` wie bei 0x7f5d8,
  der Aufruf erfolgt nur nach dieser Prüfung. Der RC33-Hook auf den GOT-Slot 0x11b64c (`ChannelManager::queueOutgoing`
  4 Argumente) liegt nicht auf diesem Weg.

## 2. Frame-Format

AA-Frame-Kopf (immer Klartext): Kanal u8, Flags u8 (0x01 FIRST, 0x02 LAST, 0x04 CONTROL, 0x08 ENCRYPTED), Länge u16 BE,
bei FIRST ohne LAST zusätzlich Gesamtlänge u32 BE.

| Richtung | Kanal | Flags | Nutzlast |
|---|---|---|---|
| Dongle → Radio, Text | 0 | `0x03` | `4D 32` + `key=value` (druckbares ASCII, ≤ 200 B, key `[a-z0-9_]{1,16}`) |
| Dongle → Radio, Hello (1× je Sitzung, vor allem anderen) | 0 | `0x03` | `4D 32` + `plain=1` |
| Dongle → Radio, Binär | 0 | `0x03` | `4D 34` + op u8, seq u16 BE, Argumente (≤ 8200 B) |
| Radio → Dongle, Antwort | 0 | ohne 0x08 (vom Lib-Sender gesetzt) | `4D 33` + op u8, seq u16 BE, Status s8, Daten (≤ 4096 B) |
| Radio → Dongle, Hello-Antwort | 0 | ohne 0x08 | `4D 33 00 00 00 00` + `RC59-AA7D plain` |

## 3. Ablauf

1. App → Dongle wie bisher: WebSocket `ws://<Dongle>/ws` bzw. Reverse-Bridge 9998 → 127.0.0.1:80,
   `{"type":"script_event","topic":"mib2link","payload":…}`. Gleiches Protokoll wie der Hook 0.2: `key=value`,
   `b:<base64>`, `get`, `?`. Antwort-Status zusätzlich `pl=1 pr=<0|1> ss=<Sitzungen>`.
   In `web.rs` beantwortet `plain_link` das Topic, wenn `plain_link = true` und der Dongle im Durchreich-Modus ist
   (`!mitm || runtime_mitm_failed`); sonst bleibt alles bei den WASM-Hooks (MITM + `mib2link`).
2. Die HU-Task (`proxy()`, `ProxyType::HeadUnit`, einzige Stelle, die zum Radio schreibt) bekommt im
   Durchreich-Zweig einen dritten `select!`-Zweig (Weckruf vom WebSocket) und schreibt nach jedem Handy-Frame bzw.
   beim Weckruf die erlaubten Frames. Zwischen zwei ganzen Frames, also nie mitten in einen Frame.
3. Schutzregeln (`PlainLink::take_injections`):
   - erst nach einem verschlüsselten Handy-Frame auf einem Dienstkanal (TLS steht, Dienste offen);
   - nie während einer mehrteiligen Kanal-0-Nachricht Handy → Radio (FIRST ohne LAST bis LAST);
   - nur Einzel-Frames (FIRST|LAST);
   - Einträge verfallen nach 10 s; je Schlüssel gilt der neueste Wert; höchstens 8 Text-, 48 Binäreinträge;
     8 Binärframes je Gelegenheit (wie Hook);
   - **Binäranfragen erst nach der Hello-Antwort** (`pr=1`). Ein Radio ohne RC59 bekommt nie eine Binäranfrage,
     beantwortet also nie verschlüsselt etwas, das das Handy nicht kennt. Text geht auch an RC42..RC58
     (Hello schreibt dort harmlos `/ramdisk/sdmods/aalink/plain.txt`).
4. Radio-Frames: unverschlüsselte Kanal-0-Frames mit `4D 33` (auch mehrteilig, bis 64 KiB zusammengesetzt) werden
   verbraucht und **nicht ans Handy weitergereicht**; op 0 setzt `pr=1`, alles andere landet im Postfach (max. 256)
   für `get`. Alle anderen Frames (Versionsantwort `00 02`, TLS-Handshake `00 03`, alles Verschlüsselte) unverändert.
5. Radio RC59 (`link.c`): `plain=1` → `link_plain=1`, sofort Hello-Antwort, aalink.log `P plain=1 answers=clear`;
   danach jede Antwort über 0x7f758. `link_session` setzt bei jedem Sitzungsstart zurück (MITM-Sitzungen bleiben
   verschlüsselt). `plain=0` schaltet zurück.

## 4. Einrichten (nur auf Daniels Anweisung, nichts wurde eingespielt)

- Dongle: `.swu` aus dem Workflow-Lauf (Artefakt `aaw1-cs317-swu`) über die Web-Oberfläche einspielen, oder den Patch
  in eine offizielle Version übernehmen lassen. Danach in der Konfiguration `mitm = false`, `plain_link = true`
  (Erweitert), Topic bleibt `mib2link`. Wirkt ab der nächsten AA-Verbindung.
  Der Patch-Build enthält schon den OPP-Fix aus buildroot main 9f8e285 (CS317 DVFS); nach einem fremden Update
  das DTB wie gehabt prüfen.
- Radio: nächstes SD-Paket mit RC59-AA7D (Paket-Thread entscheidet über Default, Bau nur auf Daniels Anweisung),
  `link=1`.
- App: keine neue APK nötig (gleiches Protokoll). Die verbesserte Fehlermeldung kommt mit der nächsten APK.

## 5. Prüfplan am Auto

1. AA über Dongle ohne MITM, App offen: Dongle-Log „plain_link: clear text side channel on“; `?` liefert `aa=1`.
2. Tempolimit aus der App → aalink.log `L … plain=1`, `P plain=1 answers=clear`, `L … limit=…`, MFA zeigt Limit.
3. App-Wartungsseite „Info“ → Antwort `RC43-AA6M card=…`; Status `pr=1 brx>0`.
4. Log/Datei lesen, danach Flash eines kleinen Pakets über den Tunnel.
5. Gegenprobe Radio RC58: Text geht, Info meldet „RC59-AA7D oder neuer nötig“ (pr=0), AA läuft ungestört weiter.

## 6. Risiken und Grenzen

- **Am Gerät nicht belegt**, ob das Handy/Radio einen eingeschobenen Klartext-Frame nach dem Handshake wirklich
  klaglos nimmt (statisch ja). Schlimmster Fall laut Code: Radio verwirft den Frame bzw. `checkFragment` -3;
  AA selbst läuft weiter, weil der Dongle kein Handy-Frame verändert.
- **Durchsatz:** wie Hook (Einzel-Frames ≤ 8 KiB, 8 je Gelegenheit); im Durchreich-Modus ohne TLS-Kosten am Dongle.
- **Codegröße RC59:** aa.bin 80676 B von 81920 B (Grenze 0x14000), 1244 B frei. Die nächste RC-Erweiterung muss
  die Grenze anheben oder Code einsparen.
- **Upstream:** Version im buildroot gepinnt; beim Wechsel der aa-proxy-rs-Version Patch neu anwenden. Workflow-Eingabe
  `aa_proxy_rs_ref` überschreibt die Version, dann kann der Patch scheitern. Der Patch ist als Upstream-PR formuliert
  (Commit-Text nach den AGENTS-Regeln von aa-proxy-rs); einreichen kann ihn nur Daniel (Fork + PR, keine Zugriffsrechte
  dieser Sitzung auf aa-proxy/aa-proxy-rs).
- WASM-Hook `mib2link` und `plain_link` schließen sich aus: mit MITM antwortet der Hook, ohne MITM `plain_link`.
