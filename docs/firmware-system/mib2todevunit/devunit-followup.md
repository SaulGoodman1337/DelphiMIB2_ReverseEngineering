# Development Unit: Gegenprüfung

Stand: 28. November 2026. Ausschließlich lesende Analyse der lokalen Datei fs0.bin (SHA-256 siehe originals/SHA256SUMS.txt).

## IPL und UART

Der IPL umfasst 131072 Bytes. SHA-256: 701e726b4aee45bad8bbd873ebd53102ed1388aa0b46de79c9a715aa762d3904.

Eine Suche nach direkt codierten ARM B/BL-Sprüngen auf 4-Byte-Grenzen bestätigt einen direkten Aufruf der UART-Initialisierung. Die Empfangsstatus-Routine wird aus der Empfangsroutine direkt aufgerufen. Für die Empfangsroutine selbst wurde kein direkter B/BL-Aufruf im IPL-Abbild gefunden. Dies ist keine vollständige Kontrollflussanalyse: indirekte Aufrufe, Funktionszeiger, Thumb-Code und alternative Startpfade sind nicht ausgeschlossen. Ein interaktiver IPL oder eine OTP-abhängige Aktivierung des Empfangs ist damit nicht belegt.

Im IPL sind Meldungen zu Board-Variante, Boot Mode, BOOT1/BOOT2 und Recovery-SD vorhanden. Die Suche nach lesbaren OTP-, Development- oder Production-Meldungen im IPL ergab keinen Treffer. Das ist kein Beweis, dass der IPL keine OTP-Register abfragt.

## Geräteklassifizierung außerhalb des IPL

Die Meldungen von OTP_readRadioUnitType zur Unterscheidung nach OTP-Lockstatus finden sich in STDB und STDF, nicht im IPL. Die Security-FSM-Meldungen in VIP1 und VIP2 unterscheiden Development und Production sowie den Zustand der AP-Integritätsprüfung. Die beiden VIP-Abbilder unterscheiden sich insgesamt an sieben Bytes.

Schlussfolgerung: IPL-UART, AP-seitige Geräteklassifikation und VIP-Security-FSM sind getrennt zu untersuchen. Es ist nicht belegt, dass ein einzelner DevUnit-Schalter alle drei beeinflusst.

## Öffentliche Quellen

- QNX IPL-Architektur: https://qnx.com/developers/docs/7.1/com.qnx.doc.neutrino.building/topic/intro/intro_ipl.html
- QNX Entwicklungsprozess: https://qnx.com/developers/docs/8.0/com.qnx.doc.neutrino.custom_bsp/topic/dev_process.html
- MIB2std Forschungsnotizen zu Herstellervarianten und Development Mode: https://github.com/mattcabb/mib2std-toolbox/blob/master/Research/README.md

Die QNX-Unterlagen beschreiben allgemeine Entwicklungs- und Bootloaderfunktionen, keine Delphi-spezifische Production-to-Development-Konvertierung. Die Community-Notizen zum Developer-Menü belegen keine echte Umklassifizierung der Hardware. Bei der öffentlichen Suche wurde kein verifizierter, herstellerunterstützter Rückweg für diese Delphi 0879D gefunden.

## Nächster belastbarer Vergleich

Ein nachweislich echtes Delphi-J6-Development-Gerät gleicher Hardwarevariante und möglichst gleicher Firmware wäre die geeignete Vergleichsreferenz. Zuerst lesend die IPL-Hashes, Bootlogs und dokumentierte Diagnose-Geräteklasse vergleichen. Wenn die IPL-Abbilder identisch sind, kann die unterschiedliche Startkonfiguration weiter untersucht werden; wenn sie abweichen, darf der Unterschied nicht ohne weitere Prüfung als Ursache interpretiert werden. Keine OTP- oder Security-Daten kopieren und keine Seriengeräte mit fremden Bootloadern überschreiben.

## Originaldateien

Das Originalmanifest und das lesende Diagnose-Skript liegen unter originals/. SHA256SUMS.txt dokumentiert zusätzlich den NOR-Dump und beide ZIP-Dateien. Der Connector kann lokale Binärdateien nicht direkt übertragen; sie sind als lokales, geprüftes ZIP-Paket für den manuellen Upload bereitgestellt. Dieses Repository bleibt privat; vor einer Veröffentlichung Eigentumsrechte und potenziell geräteindividuelle Daten prüfen.

Keine Geräteänderung durchgeführt, kein DevUnit-Umbau oder AP-OFF-Patch verifiziert.
