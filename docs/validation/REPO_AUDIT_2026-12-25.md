# Repo Audit — 2026-12-25

> **Scope:** `lazydeepak/kisab` on `main` at `33aaeaa` (merge of PR #85,
> Relay Beacon progress format v1 adoption), app version 0.3.0/code 6.
> Read-only audit; normal gate only per ADR-0003 (no device campaign,
> no release signing/publication).
> **Register:** job `KISAB-REPO-AUDIT`, status `verified` (host-measured).
> Technical acceptance pending (planner_required); Owner acceptance
> pending. Nothing here is fully accepted until the Owner accepts it.
> **Verdict:** no critical findings within the scope run. Known lint
> warnings, stale dependencies, one workflow-pinning inconsistency, and
> missing-tooling gaps are recorded below for disposition as follow-ups.

## Verification measures (host-run)

| Measure | Command | Result |
| --- | --- | --- |
| Register + generated view | `python3 scripts/progress_tool.py check` | `check-progress: ok` (schema/status/graph, owner-register entries, record paths, `docs/CURRENT.md` freshness) |
| Normal gate | `./gradlew :app:verifyLocal` | BUILD SUCCESSFUL in 1m13s; evidence `passed`, commitSha `33aaeaacfa6e…` == HEAD, Gradle 9.6.1, Java 21.0.12; debug APK 7,410,112 bytes, SHA-256 `cad8ccade18320f2f78089581c87f80ce7213970e028ba1948d1a9c875cffb85` |
| Unit tests | counted from `app/build/test-results/testDebugUnitTest/*.xml` | 682 tests, 0 failures, 0 errors, 0 skipped |
| Release metadata (no signing inputs) | `./gradlew -q :app:verifyReleaseMetadata` | exit 0 |
| Workflow lint | `actionlint` | clean (exit 0) |
| Shell lint | `shellcheck scripts/release-preflight.sh` | clean (exit 0) |
| Whitespace | `git diff --check 0b79d08..33aaeaa` (PR #85 diff) | clean |
| Secrets scan | `gitleaks detect --source . --redact --no-banner` | 288 commits scanned (~10.99 MB), no leaks found |
| Tracked sensitive files | `git ls-files` filtered for `local.properties`, keystores, `.pem`/`.key`, `.env` | none tracked |
| CI on audited HEAD | `gh run list --branch main` | CI `completed/success` at `33aaeaa…`, 2026-12-25T07:58:01Z |
| APK signature (debug) | `apksigner verify --verbose --print-certs` (build-tools 36.0.0) | verifies; v2 scheme; Android Debug certificate (expected for debug builds only) |
| APK package/permissions | `aapt2 dump badging` | `com.susankhya.kisab` v0.3.0 (code 6), minSdk 26, targetSdk 36; permissions: `POST_NOTIFICATIONS`, `REQUEST_INSTALL_PACKAGES`, `INTERNET`, `WAKE_LOCK`, `ACCESS_NETWORK_STATE`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, plus `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` |

## Findings

1. **Lint warnings (known backlog, refreshed counts):** 107 warnings,
   0 errors (`lintDebug` passes). Top rules: `ButtonStyle` 31,
   `UseKtx` 28, `ApplySharedPref` 20, `SetTextI18n` 6,
   `UseCompatLoadingForDrawables` 4, `ButtonOrder` 4 — consistent with
   the proposed `KISAB-LINT-WARNINGS` job. One Kotlin deprecation
   warning: `SOFT_INPUT_ADJUST_RESIZE` in
   `app/src/main/kotlin/com/susankhya/kisab/ui/FarmActivity.kt:7394`.
2. **Stale dependencies** (per Lint `GradleDependency` /
   `NewerVersionAvailable`; versions are pinned inline in
   `app/build.gradle.kts`): `androidx.appcompat:appcompat` 1.7.0 → 1.8.0,
   `androidx.activity:activity-ktx` 1.9.0 → 1.13.1,
   `androidx.work:work-runtime-ktx` 2.10.1 → 2.12.0,
   `kotlinx-coroutines-android`/test 1.9.0 → 1.11.0, compileSdk 36 → 37
   available. No dependency-update/vulnerability tooling is wired.
3. **Workflow action pinning inconsistency:** release workflows
   (`release.yml`, `rc-sign.yml`, launchers) pin actions by SHA and scope
   `permissions:` to least privilege (write only where needed), but
   `.github/workflows/ci.yml` uses mutable tags
   (`actions/checkout@v4`, `actions/setup-java@v4`,
   `android-actions/setup-android@v3`). `actionlint` passes either way;
   this is a supply-chain hygiene point, not a syntax failure.
4. **`REQUEST_INSTALL_PACKAGES`** is present by design for the private
   pilot OTA update channel (`PrivateApkUpdate`, restored in PR #67;
   see `CONSOLIDATED_REPO_AUDIT_2026-12-12.md`). Noted for Owner
   awareness before any store submission; not treated as a defect here.

## Not covered (explicit)

- `detekt`/`ktlint` (Kotlin style/static rules): not installed, not wired.
- OWASP Dependency-Check / vulnerability-DB audit; `trufflehog` second
  secrets scanner: not available/wired.
- `zizmor` (GitHub Actions security beyond `actionlint`) and `lychee`
  (full Markdown link audit): not available; the register tool only
  validates `records` paths, not every Markdown link.
- Connected instrumentation / real-device validation: `adb devices`
  showed no attached device; per ADR-0003 this needs the approved
  validation depth, not a local gate.
- Human English/Nepali bilingual review, and signed-release APK
  verification: out of scope for this read-only run (only the debug APK
  was inspected).

## Disposition

No code changes were made by this audit. Suggested follow-ups, each as
its own job/PR with maintainer acceptance: refresh `KISAB-LINT-WARNINGS`
counts (107), dependency-update PR, SHA-pin `ci.yml` actions, and an
Owner decision on adopting `detekt`/`zizmor`/`lychee`/dependency-check.

## Fix pass — 2026-12-25 (same day, branch `docs/repo-audit-2026-12-25`)

The suggestions above were then actioned locally (commits `c11bc86`
and `8bc7164`, on top of the filing commit `1ddbfbe`; at that point
not pushed — maintainer acceptance still pending. Superseded later
the same day: the branch was subsequently pushed and published as
PR #86 under `OWNER-APR-20261225T093714Z-01`; see the Publication
authorization section below):

- **`fix(ci)` (`c11bc86`):** `ci.yml` actions SHA-pinned to the exact
  commits their tags resolve to (`checkout@v4` → `11d5960…`,
  `setup-java@v4` → `cf277c6…`, `setup-android@v3` → `9fc6c4e…`, the
  latter two matching release-workflow practice; `upload-artifact` was
  already pinned). Added `persist-credentials: false` to all six
  checkouts `zizmor` flagged (`artipacked`, medium): `ci.yml` ×1,
  `rc-sign.yml` ×2, `release.yml` ×3. Moved the seven interpolated
  `${{ … }}` values in `rc-sign.yml` `run:` blocks to `env:` passing
  (`template-injection`, informational).
- **`fix(deps)` (`8bc7164`):** bumped to the Lint-flagged versions —
  `appcompat` 1.7.0 → 1.8.0, `activity-ktx` 1.9.0 → 1.13.1,
  `work-runtime-ktx` 2.10.1 → 2.12.0, `kotlinx-coroutines` 1.9.0 →
  1.11.0 (android + test), test-only `org.json` 20240303 → 20261213.
  The compileSdk 36 → 37 notice was **not** taken (toolchain-level
  change; separate decision).
- **New audit layers run for the fix pass:** `zizmor` 1.33.1 went from
  33 findings (6 medium, 8 informational, 19 suppressed) to 1
  informational (`superfluous-actions` on
  `softprops/action-gh-release` in `release.yml` — deferred: replacing
  it with `gh release` changes release-flow behavior). `lychee` 0.24.2
  `--offline` over `docs/**/*.md`, `README.md`, `AGENTS.md`: 61 OK,
  0 errors (17 external excluded under `--offline`). `actionlint`
  re-run clean after edits.
- **Final clean-tree measures at `8bc7164`:** `./gradlew
  :app:verifyLocal :app:verifyReleaseMetadata` BUILD SUCCESSFUL
  (exit 0); 682 unit tests, 0 failures/errors/skipped; Lint 100
  warnings, 0 errors (only stale-dependency notice left is
  compileSdk 37); evidence JSON `passed` with commitSha == HEAD,
  debug APK 7,932,291 bytes, SHA-256
  `722d6bda563b117ca78e12e4f9c5a43c91ff3c22e31ef3cd16ce4b889caede56`;
  `gitleaks` re-run: no leaks. `progress_tool.py check` re-run after
  this record update.
- **Deliberately deferred:** the `SOFT_INPUT_ADJUST_RESIZE` deprecation
  (`FarmActivity.kt:7394`) — replacing legacy adjustResize with
  window-insets handling changes dialog IME behavior and needs device
  validation (none attached; ADR-0003), so it stays a visible warning,
  not a suppression. The remaining 100 Lint warnings are the tracked
  intentional/separate categories under `KISAB-LINT-WARNINGS`.
  `detekt`/`ktlint`/`dependency-check`/`trufflehog` adoption remains an
  Owner decision (not installed or wired by this pass).

## Publication authorization — 2026-12-25

Owner approval received and recorded before publication:

- **Authorization entry:** `OWNER-APR-20261225T093714Z-01`
  (`docs/governance/owner-register/entries/OWNER-APR-20261225T093714Z-01.json`,
  kind `approval`, channel `planner`, provenance `conversation` /
  `owner_quote_recorded`, via Planner relay `2a2ae45a60054a3f8df7d832`,
  2026-12-25T09:36:54Z). Scope: push `docs/repo-audit-2026-12-25` to
  `origin` (`lazydeepak/kisab`) and open a PR targeting `main` only.
  Exclusions: merge, release signing/publication/deployment, and
  implementation changes beyond the recorded fix pass.
- **Register update (same governed change):** `KISAB-REPO-AUDIT`
  `authorization.ref` set to the entry above, publication criterion
  added (remote HEAD == PR head SHA, PR open targeting `main`, not
  merged), and `next_action` updated. `docs/CURRENT.md` regenerated
  with `scripts/progress_tool.py generate` (never hand-edited);
  `python3 scripts/progress_tool.py check` must pass before push.
- **Commits in this PR** (base `main` `33aaeaa`):
  `1ddbfbe6771050a83750164b473621c8916aa43b` (audit filing),
  `c11bc863ca6d3b988fa9e7c5608439a4802d7ef5` (fix(ci)),
  `8bc71645279dce20b5c9d8d79bf0f3c282571fb1` (fix(deps)),
  `509bb54da49753f2b54ee99335900d0ff65a4780` (fix-pass evidence),
  plus this publication-record commit (docs/register only).
- **Verification bound to `509bb54`** (executable verified HEAD;
  `8bc7164..509bb54` and the publication commit are docs-only, so
  the evidence carries forward): `./gradlew :app:verifyLocal
  :app:verifyReleaseMetadata` BUILD SUCCESSFUL; evidence JSON
  `passed`, `commitSha == 509bb54…`, Gradle 9.6.1 / Java 21.0.12;
  682 unit tests, 0 failures/errors/skipped; Lint 100 warnings,
  0 errors; debug APK 7,932,291 bytes, SHA-256
  `fc4e51af52814fb2c3286e1235460e61fa09958a2ee5b4e09e18cf73bca64bc4`;
  `actionlint`/`shellcheck` clean; `zizmor` 1 informational
  (`superfluous-actions`, deferred below); `lychee --offline` 61 OK /
  0 errors; `gitleaks` no leaks; `progress_tool.py check` ok.
- **Security improvements in this PR:** SHA-pinned `ci.yml` actions;
  `persist-credentials: false` on all six flagged checkouts;
  `rc-sign.yml` template-injection values moved to `env:`; dependency
  bumps listed in the fix-pass section above.
- **Remaining 100 Lint warnings (0 errors):** ButtonStyle 31, UseKtx
  28, ApplySharedPref 20, SetTextI18n 6, UseCompatLoadingForDrawables
  4, ButtonOrder 4, plus 7 singles — tracked under
  `KISAB-LINT-WARNINGS`; no unrelated lint cleanup in this PR.
- **Deliberately deferred (separate Owner decisions):** compileSdk
  36 → 37; `SOFT_INPUT_ADJUST_RESIZE` deprecation
  (`FarmActivity.kt:7394`, needs device validation per ADR-0003);
  `superfluous-actions` on `softprops/action-gh-release`;
  `detekt`/`ktlint`/`dependency-check`/`trufflehog` adoption.
- **Acceptance gaps:** Planner technical review pending; Owner
  acceptance pending. Nothing fully accepted until the Owner accepts.
  Merge requires a separate decision (excluded above).

## Technical acceptance closeout — 2026-12-25

**Planner verdict:** Technically accepted. PR #86 publication and
GitHub CI success independently confirmed by Planner; no blocking
code issue identified in the inspected diff. Recorded in
`docs/progress.yaml` as `status: technically_accepted`,
`acceptance.technical: {mode: planner_required, state: accepted,
by: Planner}`. Owner acceptance remains `pending` (not marked here);
merge requires a separate decision.

Reconciliation of the five registered criteria (actuals measured by
the Worker; Planner independently confirmed PR #86 + CI):

| Criterion | Measure | Expected | Actual | Evidence |
| --- | --- | --- | --- | --- |
| Normal gate passes on audited HEAD | `./gradlew :app:verifyLocal` (evidence commitSha == HEAD) | BUILD SUCCESSFUL; evidence `passed` | BUILD SUCCESSFUL at `509bb54`; evidence `passed`, commitSha == HEAD, APK 7,932,291 B / `fc4e51af…`; CI validation gate passed at published HEAD | This record (Publication section); host evidence JSON; CI run 51764255482 |
| Secrets scan clean | `gitleaks detect --source . --redact --no-banner` | No leaks found | No leaks (292 commits at `509bb54`; 293 at closeout) | Closeout re-run output |
| Workflow and shell lint clean | `actionlint`; `shellcheck scripts/release-preflight.sh` | Exit 0 for both | Exit 0 both (host + closeout); CI workflow-lint step passed | CI run 51764255482 |
| Findings and non-coverage recorded | This file | Record present, matches measured results | Present (initial audit, fix pass, publication, this closeout); Owner acceptance pending | This file; PR #86 |
| Publication authorized and recorded | Owner entry + `git ls-remote` + PR head check | Entry present, check ok; remote HEAD == PR head SHA; PR open targeting `main`; not merged | `OWNER-APR-20261225T093714Z-01` present; `progress_tool.py check` ok; remote == PR head `45a3261…` at closeout start; PR #86 OPEN, base `main`, not merged | Owner-register entry; `gh pr view 86` |

This closeout commit is documentation/register-only (this record,
the `KISAB-REPO-AUDIT` register fields above, and the regenerated
`docs/CURRENT.md`); it does not change the executable evidence bound
to `509bb54`.
