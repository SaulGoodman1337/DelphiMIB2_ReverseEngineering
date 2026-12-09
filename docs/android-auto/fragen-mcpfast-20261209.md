# Rückfragen mcpfast v2 (09.12.2026)

Befund: Das erste Bild jeder Sitzung lief mit v1 in den Timeout der DMA-Abfrage (262.144 Abfragen × 0,29 µs = 75 ms, bei beiden Ebenen 146 ms). v2 fragt in Runden zu ca. 2,3 ms ab und gibt dazwischen die CPU frei (höchstens ca. 26 ms). Der Fix liegt auf main (5386e35), gebaut ist noch nichts.

- [ ] **v2 bauen:** jetzt ein Dev-Paket mit mcpfast v2 bauen? Antwort: ja/nein
- [ ] **MCP_LOG Standard aus:** Der MCP-Logger schreibt wegen Blockpufferung nur die ersten 2 KB und kann das erste Bild zusätzlich bremsen. Soll er im Paket standardmäßig aus sein? Antwort: ja/nein
- [ ] **Vergleichslauf:** Falls das erste Bild mit v2 weiter langsam ist, eine Sitzung mit MCP_LOG aus fahren? Antwort: ja/nein
