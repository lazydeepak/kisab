# CI push control — 2026-12-30

Owner decision (2026-12-30, mirroring Bot `BOT-CI-PUSH-CONTROL-01`,
OdareHub `OH-CI-PUSH-CONTROL-01`, Faminity `FAMINITY-CI-PUSH-CONTROL-01`):
apply CI run controls to Kisab too.

## Diagnosis

Kisab is public (standard runners unmetered) and its CI was already
green with concurrency cancel-in-progress enabled. The remaining
uncontrolled case: `ci.yml` ran the full Android build on **every**
main push including docs-only pushes, with no manual limited-run
option. Release/signing workflows are dispatch/repository_dispatch
only and were left untouched.

## Change (`.github/workflows/ci.yml` only)

- Push trigger gains `paths-ignore: ['**.md', 'docs/**']` — docs-only
  pushes skip the build; mixed pushes and all pull_requests still run.
- Manual `workflow_dispatch` with `scope` choice (`quick`|`full`,
  default `full`): quick skips only the debug-APK/evidence artifact
  upload; build and `:app:verifyLocal` always run (they are the gate).

## Evidence

- YAML parses locally for all workflows.
- Hosted: manual dispatch parse probe + push run on this commit —
  results recorded in the follow-up docs commit if different from
  expectation.
