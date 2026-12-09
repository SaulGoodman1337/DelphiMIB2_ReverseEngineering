# Fragen an Daniel: VW-Einstellungsmenü als AA-App (09.12.2026)

Bitte hinter „→“ antworten. Gebaut ist die Empfehlung jeweils schon (Quellen auf main, nicht gebaut).

1. **Welches „Settings-Menü“ meinst du?**
   Kontext: Gebaut ist das Fahrzeugmenü (CAR-Taste → Einstellungen: Licht, Spiegel/Wischer, Öffnen/Schließen, Einparkhilfe, Auto Hold, MFA-Inhalte, Service, Reifen).
   Das Radio-Menü der SETUP-Taste (Anzeige, Helligkeit, Uhrzeit, Sprache, Bluetooth …) ist ein anderer Teil des HMI.
   Optionen: A nur Fahrzeugmenü · B zusätzlich Radio-SETUP · C nur Radio-SETUP.
   Empfehlung: A jetzt testen, B als zweiter Schritt.
   →

2. **Eigene AA-App oder Kachel in AppConnect+?**
   Kontext: Umgesetzt als eigener Eintrag „Fahrzeug-Einstellungen“ im AA-Startbildschirm (dritter CarAppService, wie „AC+ Dashboard“). Die Kachelseite von AppConnect+ ist mit 6 Kacheln voll.
   Optionen: A eigene App (so gebaut) · B zusätzlich Kachel in AppConnect+.
   Empfehlung: A.
   →

3. **Soll die CAR-Taste am Radio die AA-App öffnen (wie die SOUND-Taste die Sound-Seite)?**
   Kontext: Geht über aakeys + open.txt. Der Tastencode der CAR-Taste ist noch nicht gemessen (Tasten-Log beim nächsten Test: CAR einmal kurz drücken).
   Optionen: A ja, kurz = AA-App, lang = VW-Menü · B nein.
   Empfehlung: A, sobald der Code im Log steht.
   →

4. **Werkseinstellungen und Ölwechsel-Reset aus der App?**
   Kontext: Beides geht technisch über dieselben VW-Events (RESET_TO_FACTORY_SETTING, RESET_SIA_OIL). Ich habe sie bewusst weggelassen, weil ein Fehlgriff im Auto nicht rückgängig zu machen ist. Bordcomputer-Reset „Seit Start“/„Langzeit“ ist drin, mit Rückfrage.
   Optionen: A weglassen · B mit doppelter Rückfrage aufnehmen.
   Empfehlung: A.
   →

5. **Datum/Uhrzeit und Einheiten aufnehmen?**
   Kontext: Liegen im VW-Menü unter CAR → Einstellungen, laufen aber über einen eigenen Dienst (DSICarTimeUnitsLanguage). Noch nicht dekompiliert.
   Optionen: A ja, nächster Schritt · B nicht nötig (Handy/AA haben die Uhrzeit).
   Empfehlung: B.
   →

6. **Sound-Menü: Schreibweg ist noch nie getestet worden. Bitte beim nächsten Test bewusst einen Regler bewegen.**
   Kontext: In den Logs vom 09.12. (08:09 und 08:37) kam nur „snd get“ an, nie ein Setzbefehl. Die App hat also nie einen Wert geschickt; der Weg ist derselbe wie für „get“, das funktioniert. Kein Fehler im Code gefunden.
   Optionen: A beim nächsten Test machen · B später.
   Empfehlung: A, zusammen mit einem Schalter in „Fahrzeug-Einstellungen“ (z. B. Spiegel anklappen) und danach Logs schicken.
   →

7. **Wann bauen?**
   Kontext: Feste Regel, kein Bau ohne deine Anweisung. Fertig für den nächsten Dev-Bau: SD (HMI-Jar mit aasetup + GEM-Seite) und App 1.0.48.
   Optionen: A mit dem nächsten Dev-Sammelbau · B sofort eigener Dev-Bau.
   Empfehlung: A.
   →
