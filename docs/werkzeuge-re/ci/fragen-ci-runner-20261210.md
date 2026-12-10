# Fragen an Daniel: eigene CI-Worker (10.12.2026)

- [ ] **F1 Hook-Fehler beheben (Aufgabe, keine Wahl).** Jeder Job auf `ghjit-sg1337-96x` bricht ab:
  `/usr/local/lib/gh-jit/job-started is not a valid path to a script. Make sure it ends in '.sh', '.ps1' or '.js'.`
  Datei in `job-started.sh` umbenennen und `ACTIONS_RUNNER_HOOK_JOB_STARTED` anpassen (oder Variable entfernen).
  → Antwort:
- [ ] **F2 Persistenter Cache-Ordner in den JIT-Maschinen?** JIT-Runner sind flüchtig.
  Optionen: (a) Host-Verzeichnis per Bind-Mount/NFS als `/srv/ci-cache` in jede JIT-Maschine (empfohlen: Buildroot-dl, ccache, cargo, Gradle bleiben erhalten, Dongle-Warmbau geschätzt 10–20 min statt 64);
  (b) nur `actions/cache` über GitHub (10 GB, Up-/Download über deine Leitung, Gewinn kleiner);
  (c) zusätzlich ein dauerhafter, nicht-JIT-Runner nur für Dongle-Builds mit eigenem Label.
  Empfehlung: (a). → Antwort:
- [ ] **F3 Rückfall auf ubuntu-latest:** Schalter per Repo-Variable `CI_RUNNER` (leer = GitHub, gesetzt = eigene Runner), weil ein automatischer Offline-Rückfall mit dem Workflow-Token nicht geht.
  Empfehlung: so machen. → Antwort:
- [ ] **F4 Werte der Runner:** Kerne/RAM/Platte pro JIT-Maschine und eigene Labels? (Liest der Prüflauf nach dem Hook-Fix selbst aus; nur nötig, wenn du andere Labels als `self-hosted` vergeben hast.) → Antwort:
