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
