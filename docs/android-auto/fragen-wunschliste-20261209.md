# Fragen an Daniel: Wunschliste (09.12.2026)

Antwort bitte hinter „→“ in jede Zeile. Hintergrund: `wunschliste-umsetzung-20261209.md`.

- [ ] **F1 Einträge im Telefonmenü:** „Nachrichten“ und „Playlist“ stehen jetzt als letzte zwei Einträge
  deiner Werteliste (list1 in aacar.cfg), weil das Kombi nur diese eine Liste zeigt. Du wolltest die
  Werte flach, ohne Unterlisten; diese zwei sind die einzigen Untermenüs.
  Optionen: (a) so lassen, (b) ganz nach oben, (c) nur Playlist, (d) beide raus (nur Popup).
  Empfehlung: (a). → 

- [ ] **F2 Popup-Länge in der MFA:** Wie viele Zeichen pro Zeile die analoge MFA zeigt, ist nie gemessen.
  Bitte einmal `test=1` in aacar.cfg (Lineal) oder GEM „AA Nachrichten“ → „Zeilenumbruch nach 20/24“
  probieren und sagen, was lesbar ist. Standard ist „kein Umbruch“ (Kombi schneidet ab).
  Empfehlung: nach dem Lineal den passenden Umbruch fest einstellen. → 

- [ ] **F3 Tastatur nur bei angezogener Feststellbremse?** Die volle Tastatur ist schon immer frei
  (vim=2 meldet dem Handy immer „keine Einschränkung“, auch in Fahrt). Optionen: (a) so lassen,
  (b) neue RC-Option vim=4: Tastatur/Video nur bei angezogener Feststellbremse, in Fahrt wie VW.
  Empfehlung: (a), weil (b) eine neue RC-Variante braucht und dir Funktionen wegnimmt. → 

- [ ] **F4 Koppelnavigation (Wunsch 12):** Das Radio hat Lenkwinkel und Tempo, aber keine
  Raddrehzahlen. Eine Teil-Koppelnavigation (Lenkwinkel + Tempo als Raddrehzahl) wäre eine neue RC;
  ob Android Auto im Tunnel damit besser rechnet als mit Handy-Sensoren + Radio-GPS, ist offen.
  Optionen: (a) zurückstellen, (b) als Test-RC bauen (Schalter, Standard an im Dev).
  Empfehlung: (a), außer du fährst oft durch lange Tunnel und das Navi verliert dort die Position. → 

- [ ] **F5 System-Audiokanal (Wunsch 5):** Das Handy mischt seine Systemtöne schon in Musik bzw.
  Ansage. Ein eigener Kanal bräuchte einen neuen Audioweg im Radio (kein neuer AudioManager wegen
  AP-Schutz) und bringt hörbar kaum etwas. Optionen: (a) streichen, (b) zurückstellen, (c) bauen.
  Empfehlung: (a). → 

- [ ] **F6 Klickton bei Berührung (Wunsch 6):** Im Dev-Paket an (VW-Tastenklick bei jedem Antippen in
  AA). Gefällt dir der Ton, oder lieber Ton 0 (Fehlerton, tiefer) bzw. aus? GEM „AA Touch“, erster Eintrag.
  Empfehlung: an lassen und nach der ersten Fahrt entscheiden. → 

- [ ] **F7 Benachrichtigungen filtern:** Gesendet wird alles außer System, Medien, Navigation und
  laufenden Meldungen. Sollen nur bestimmte Apps durch (z. B. WhatsApp, Signal, SMS, Telefon)?
  Optionen: (a) alle wie jetzt, (b) feste Liste, (c) Auswahl in der App.
  Empfehlung: (a) für den ersten Test, danach ggf. (c). → 
