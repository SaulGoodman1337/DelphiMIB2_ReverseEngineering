# Rückfragen mcpfast v3 (09.12.2026 abends)

Befund: Das erste Bild jeder AA-Sitzung braucht mit mcpfast 75–146 ms, weil eine OEM-Interruptroutine (0x85e2c7a0) das
DMA-Fertig-Bit löscht, bevor die mcpfast-Abfrage es sieht. Die Abfrage wartet dann bis zum Timeout. v3 schaltet den
Interrupt für die beiden Decoder-Kanäle vor dem Warten ab und behebt damit die Ursache (Details:
`decoder-latenz-iva-hd.md` §12). v3 liegt auf ACP main, gebaut ist noch nichts. Die Fragen in
`fragen-mcpfast-20261209.md` zu v2 sind damit überholt.

- [x] **1. Dev-Paket mit v3 bauen?** Kontext: SD-73 enthält noch v1 (erstes Bild weiter 75 ms). Optionen: (a) jetzt ein
  Dev-Paket SD-74 mit v3 bauen, (b) warten, bis weitere Bausteine dazukommen. Empfehlung: (a), wenn du ohnehin bald
  fährst, denn die erste Sekunde im profile.log zeigt sofort, ob es wirkt. Antwort: → Daniel 20:24: heute alles sammeln, anschließend gesammelt bauen.
- [x] **2. MCP_LOG im Dev-Paket standardmäßig aus?** Kontext: Der MCP-Logger schreibt wegen Blockpufferung nur die ersten
  2 KB (Kopfzeilen) und bringt für diese Messung nichts; profile.log reicht. Optionen: (a) aus (im GEM weiter
  einschaltbar), (b) an lassen. Empfehlung: (a). Antwort: → Daniel 20:24: abschalten (ACP 9bc3740).
