# Consolidated Repo Audit — 2026-12-12

> **Scope:** `lazydeepak/kisab` on `main` after the Kisab2 consolidation
> (PR #65), branch audit (PR #66), and annotated `v0.3.0` tag — i.e. the
> wholesale-imported tree as merged, app version 0.3.0/code 6.
> **Method:** git state/tree analysis, source and workflow inspection,
> fresh `./gradlew :app:verifyReleaseMetadata :app:verifyLocal`, lint
> breakdown, site build in a temp copy, and comparison against
> `susankhya-app-foundation` (foundation source of truth).
> **Verdict:** buildable, tested, single source of truth — but not yet
> publishable as 0.3.0 until the P1 items below were fixed (done, PRs
> #67/#68) and the maintainer-gated signing/site steps run (BACKLOG).

## Passing at audit time

- `verifyLocal` + `verifyReleaseMetadata` BUILD SUCCESSFUL; 643 unit
  tests passed, lint 0 errors; evidence commitSha matched HEAD.
- No tracked keystore/`.env`/password files; signing secrets stay
  environment-scoped; `usesCleartextTraffic=false`; site build output
  contained no secret files and rendered en+ne with no unresolved tokens.
- No `TODO`/`FIXME` in `app/src/main`; clean tree; 448 tracked files.

## P1 — release blockers (all resolved)

1. **Tag type.** The `v0.3.0` tag created after PR #65 was lightweight;
   `release.yml` requires an annotated tag and refuses to sign otherwise.
   **Resolution:** replaced with an annotated tag at the post-fix `main`
   tip (re-pointed again by the documentation update that adds this
   record, so the tag always sits on the final candidate tip);
   `scripts/release-preflight.sh v0.3.0` passes.
2. **Session storage plaintext.** The wholesale vendored
   `AndroidKeystoreSessionStorage` stored payloads unencrypted in
   SharedPreferences (crypto imports unused), unlike the foundation
   original's AES-GCM `AndroidKeyStoreCipher`.
   **Resolution (PR #67):** vendored copy replaced byte-identically with
   the foundation 0.1.1 implementation (+ internal cipher class), restoring
   original prefs/key-alias defaults; foundation JVM test added.
3. **Installer permission missing.** `REQUEST_INSTALL_PACKAGES` removed
   wholesale broke `PrivateApkUpdate`'s `canRequestPackageInstalls()`
   flow (M13-validated OTA path).
   **Resolution (PR #67):** permission restored for the pilot channel;
   remove before any Play submission per the Play checklist.

## P2 — dead/duplicate/stale (resolved in PR #68 unless noted)

- AGP 8.7.0 downgrade on Gradle 9.6.1 → **restored 9.3.0**; explicit
  Kotlin plugin declarations removed (AGP 9.3 registers the extension;
  applying the external plugin fails).
- Removed: unwired `shared/` KMP scaffolding (already diverged in 3 files),
  orphan `GoogleDriveSyncService` (zero callers), unused `local-repo/`
  binaries, AI-Studio patches, inaccurate `metadata.json`, root
  dev-server/package files — all preserved in git history (PR #65).
- Nested `app/docs/` + `app/site/` divergent duplicates removed; the
  v0.4.0 cloud-sync plan moved to `docs/milestones/`.
- Lint-flagged unused `overview_*_empty` strings (en+ne) removed.
- CI gate: vestigial GitHub Packages token env removed (source vendored).
- README foundation/token claims and stale version sentence corrected.
- **Still pending by design:** site release metadata
  (`site/data/releases.json`, `site/content/{en,ne}.json` still claim
  v0.3.0 with versioncode 4 and the v0.2.1 SHA-256) — corrected only at
  publication time with the real signed APK's SHA/date (BACKLOG);
  inventing values would be worse than the stale ones.

## P3 — noted, not blocking

- Lint: 0 errors; warnings rose 157 → 195 under the AGP 9.3 lint model
  (UnusedResources remainder, ButtonStyle, Autofill, ApplySharedPref…).
  Reduction is backlog work; do not mass-delete resources without a
  reference audit.
- `FarmActivity.kt` (364 KB monolith) predates consolidation; no action
  in audit scope.
- Historical validation PNG evidence (~3.4 MB) is intentional repo practice.

## Verification of resolutions

Each fix landed by PR to protected `main` with the required CI `build`
check green, plus local `verifyLocal` at the time (644 unit tests after
PR #67, lint 0 errors after PR #68). Final candidate state is gated by
`scripts/release-preflight.sh v0.3.0` against the annotated tag.
Signed publication (signing run + draft release + site/pilot-manifest
updates) remains maintainer-gated future work — see BACKLOG.
