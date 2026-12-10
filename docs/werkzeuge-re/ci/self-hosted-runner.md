# Eigene CI-Worker (self-hosted GitHub-Actions-Runner)

Thread „Builds auf eigene CI-Worker umstellen“, Start 10.12.2026 13:47 MEZ.
Ziel: Builds (vor allem das Dongle-Buildroot-Image) deutlich beschleunigen, indem sie auf
Daniels eigenen Runnern mit dauerhaften Caches laufen statt auf `ubuntu-latest`.

## 1. Bestandsaufnahme 10.12. 13:48 MEZ

Die REST-Liste `repos/{repo}/actions/runners` ist aus der Cloud-Sitzung gesperrt (Proxy 403).
Deshalb Prüflauf: Workflow `ci-runner-probe.yml` auf Branch `ci/runner-probe` im Repo
DelphiMIB2_AppConnectPlus, 4 Matrix-Jobs mit `runs-on: self-hosted`, Lauf 48549473763.

Ergebnis:

| Feld | Wert |
|---|---|
| Runner | `ghjit-sg1337-960`, `-961`, `-962`, `-963` (4 gleichzeitig) |
| Art | JIT-Runner (Just-in-time, je Job frisch registriert, Präfix `ghjit-`), Gruppe `Default` |
| Runner-Version | 2.339.0 |
| Labels | mindestens `self-hosted` (weitere unbekannt) |
| Annahme | alle 4 Jobs innerhalb von ~1:40 min nach Push angenommen |
| **Fehler** | `##[error]/usr/local/lib/gh-jit/job-started is not a valid path to a script. Make sure it ends in '.sh', '.ps1' or '.js'.` |

**Bedeutung des Fehlers:** Der Runner hat einen „job started hook“ konfiguriert
(Umgebungsvariable `ACTIONS_RUNNER_HOOK_JOB_STARTED`, meist in der `.env` des Runners oder in
der Vorlage, die der JIT-Starter verwendet). Der Actions-Runner führt Hook-Skripte nur aus,
wenn die Dateiendung den Interpreter festlegt (`.sh` → bash, `.ps1` → pwsh, `.js` → node).
`/usr/local/lib/gh-jit/job-started` hat keine Endung, deshalb bricht **jeder** Job vor dem
ersten Schritt ab. Damit ist derzeit kein Workflow auf den eigenen Runnern lauffähig, und
Kerne/RAM/Platte/Werkzeuge der Runner konnten noch nicht ausgelesen werden.

**Behebung (auf dem Runner-Host / in der JIT-Vorlage):**
```sh
mv /usr/local/lib/gh-jit/job-started /usr/local/lib/gh-jit/job-started.sh
chmod +x /usr/local/lib/gh-jit/job-started.sh
# und überall, wo der Pfad gesetzt wird (Runner-.env, systemd-Unit, JIT-Starter):
ACTIONS_RUNNER_HOOK_JOB_STARTED=/usr/local/lib/gh-jit/job-started.sh
```
(Gleiches gilt für einen eventuellen `ACTIONS_RUNNER_HOOK_JOB_COMPLETED`.)
Alternativ die Variable entfernen, falls der Hook nicht gebraucht wird.

Geprüft und ausgeschlossen: Der Desktop-Commander-Rechner `optolink-splitter`
(Proxmox-LXC, Debian 13, 6 Kerne, 15 GiB) ist **nicht** der Runner-Host (kein `/usr/local/lib/gh-jit`).

### Prüflauf 2 (10.12. 14:10 MEZ, Lauf 48552951920)

Daniel hat den Hook umbenannt; `job-started.sh` wird jetzt ausgeführt. Er lehnt aber jeden
Job ab: `gh-runner-dispatch: Job abgelehnt: keine Regeln (/etc/gh-jit/policy fehlt)`.
Der Hook (Daniels eigener Dispatcher) erwartet eine Regeldatei `/etc/gh-jit/policy` auf den
JIT-Maschinen bzw. in deren Vorlage, die festlegt, welche Repos/Workflows/Ereignisse laufen
dürfen. Ohne sie läuft weiterhin kein Job. Benötigt für dieses Projekt: Repo
`SaulGoodman1337/DelphiMIB2_AppConnectPlus` (Ereignisse `push`, `workflow_dispatch`, kein
`pull_request` aus Forks), Branches `main` und eigene Arbeitsbranches; später ggf. `buildroot`.

## 2. Ausgangswerte auf ubuntu-latest (vorher)

Erfolgreiche Läufe im ACP-Repo bis 10.12. 12:00 UTC, Dauer = `updated_at − run_started_at`:

| Workflow | Läufe | Median | Min | Max |
|---|---|---|---|---|
| build-dongle | 3 | 64,7 min | 64,2 | 65,7 |
| build-dongle-mainline | 2 | 53,6 min | 44,9 | 53,6 |
| App APK (AppConnect+) | 69 | 3,2 min | 2,1 | 4,1 |
| fw-vze-weact | 4 | 3,1 min | 2,6 | 3,2 |
| gst-qnx | 1 | 3,0 min | – | – |
| build-sd | 19 | 1,4 min | 1,1 | 4,5 |
| build-blobs | 8 | 1,1 min | 0,6 | 1,4 |

Folgerung: Nennenswerten Gewinn gibt es nur bei den beiden Dongle-Builds (Buildroot baut bei
jedem Lauf Toolchain, Kernel, Rust/aa-proxy-rs und alle Pakete neu). Alle anderen Workflows
dauern 1–4 min, davon ist ein großer Teil Checkout/Setup; dort bringt ein eigener Runner
höchstens Sekunden bis eine Minute.

## 3. Plan Umstellung (sobald der Hook behoben ist)

1. Prüflauf wiederholen → Kerne, RAM, Platte, Werkzeuge, persistente Pfade dokumentieren.
2. **JIT = flüchtig:** Jeder Job bekommt eine frische Maschine. Ein dauerhafter
   Buildroot-`dl/`-Ordner, ccache und cargo-Cache helfen nur, wenn die JIT-Vorlage ein
   **persistentes Verzeichnis** einhängt (z. B. Bind-Mount/NFS `/srv/ci-cache`). Ohne das bleibt
   nur `actions/cache` (10-GB-Grenze pro Repo, Hoch-/Runterladen über Daniels Leitung).
3. Dongle-Workflows: `BR2_DL_DIR=/srv/ci-cache/br-dl`, `BR2_CCACHE=y` mit
   `BR2_CCACHE_DIR=/srv/ci-cache/ccache`, `CARGO_HOME=/srv/ci-cache/cargo`; optional
   persistentes `output/` je Variante (inkrementell, mit `make <pkg>-dirclean` bei Paketänderung).
4. Runner-Wahl per Repo-Variable `CI_RUNNER` (JSON, z. B. `["self-hosted","linux"]`), Vorgabe
   `ubuntu-latest`: `runs-on: ${{ fromJSON(vars.CI_RUNNER || '"ubuntu-latest"') }}`. Ein
   automatischer Rückfall bei Offline-Runnern ist mit dem GITHUB_TOKEN nicht möglich (die
   Runner-Liste braucht einen PAT mit Admin-Recht); die Variable ist der Schalter.
5. Sicherheit (ACP ist öffentlich): Kein Workflow mit `pull_request`-Auslöser auf self-hosted
   (`fw-vze-weact.yml` bleibt für PRs auf ubuntu-latest), zusätzlich Job-Bedingung
   `github.event.pull_request.head.repo.full_name == github.repository`; Repo-Einstellung
   „Require approval for all outside collaborators“ aktivieren.
6. Messung vorher/nachher (Kaltstart mit leerem Cache und Warmstart) in Abschnitt 4.

## 4. Messung nachher

offen (wartet auf Hook-Fix).
