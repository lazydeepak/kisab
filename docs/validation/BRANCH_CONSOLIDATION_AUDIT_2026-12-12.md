# Branch Consolidation Audit — 2026-12-12

> **Scope:** every remote branch in `lazydeepak/kisab` (80 branches excluding
> `main`) audited against `main` at `d0e14f5` (PR #65 consolidation merge).
> **Question:** does `main` already contain each branch's work, and if not,
> what is missing? **Answer:** yes for 79 branches; one docs-only section
> was missing and is imported by the change that adds this record. No branch
> sweep was performed — historical branch refs are retained.

## Method

For each `origin/<branch>`:

1. DAG containment: `git merge-base --is-ancestor <branch> origin/main`.
2. Patch equivalence: `git cherry origin/main <branch>` (`-` = patch-id
   equivalent already in `main`).
3. Tree comparison on paths changed since the merge-base
   (`git diff --name-only <merge-base> <branch>` vs `git ls-tree` of both
   tips): files identical to `main`, differing, only on the branch, or
   deleted on the branch.
4. For squash-merged work, tree identity between the branch tip and the
   squash commit on `main` (`git diff <branch> <squash-commit>`), plus the
   PR record (`gh pr view`).

Universal tree result for all 55 branches not DAG-contained in `main`:
`only_on_branch=0` and `deleted_on_branch=0` — no branch introduces a file
`main` lacks, and no branch deletes a file `main` has. Differing files are
`main`-newer versions (branch tips are ≤ 2026-08-19; `main` continued
through M9–M15, styling/account work, and the v0.3.0 consolidation).

## Classification

### A. Already ancestors of `main` (25 branches)

`docs/context-layer`, `docs/m14-state-sync`,
`docs/rc-01-release-validation-record`, `feat/email-otp-account-flow`,
`feat/nepali-units-and-24sp`, `feature/m4-01-localization-foundation`,
`feature/m4-02-nepal-presentation-rules`, `feature/m4-03-daily-entry-usability`,
`feature/m4-04-physical-pilot`, `feature/m4-field-validation-nepal-usability`,
`feature/m5-01-hisab-kitab`, `feature/m6-3-kisan-calculator-toolbox`,
`lazydeepak-m3-offline-backup-restore`,
`lazydeepak-release-readiness-hardening`, `lazydeepak-release-signing-v0.1.0`,
`m14/facilitation-prep`, `m14/p01-scaffold`, `m14/p01-staged`,
`m14/pilot-01-kit`, `m14/recheck-pass`, `m15/generic-cash-entry`,
`m4-01-status-update`, `release/v0.2.2-closeout`, `release/v0.2.2-m13`,
`release/v0.2.2-manifest`.

### B. Side-lineage checkpoints squash-merged by PR #32 (37 branches)

These branches form one chain from merge-base `6b24061` (2026-08-15) to
`validation/pilot-01-release-readiness`. PR #32 squash-merged that tip into
`main` as `d1c250c` (parent `6b24061`, 179 files); `git diff
pilot-01-tip d1c250c` is **empty** — the squash tree is identical to the
branch tip tree, and every branch below is an ancestor of that tip:
`design/competitive-farmer-ux-redesign`,
`feature/account-linking-foundation`, `feature/account-settings-ui`,
`feature/farm-import-ux`, `feature/farm-management`,
`feature/farm-management-visual-polish`, `feature/farmer-workflow-audit`,
`feature/farmer-workflow-redesign`,
`feature/farmer-workflow-usability-correction`,
`feature/local-user-identity`, `feature/m7-1-quick-sale-usability`,
`feature/m7-2-farm-supplies-stock`, `feature/m7-3-production-recording`,
`feature/m7-4-production-allocation`,
`feature/m7-5-credit-metric-hardening`, `feature/m7-5-farmer-overview`,
`feature/m7-6-supplier-khata`, `feature/m7-integrated-device-validation`,
`feature/m7-quick-sale-khata`, `feature/menu-settings-polish`,
`feature/multi-farm-persistence`, `feature/online-account-session`,
`feature/private-apk-updater`, `feature/private-release-expiry`,
`feature/push-notification-foundation`, `feature/ux-01-farmer-shell`,
`feature/ux-02-today-dashboard`, `feature/ux-03-khata`,
`feature/ux-04-farm-work`, `feature/ux-05-record-flows`,
`feature/ux-06-integrated-polish`, `feature/ux-07-secondary-surfaces`,
`feature/ux-08-hisab-reports`, `feature/ux-09-competitive-visual-refinement`,
`validation/m7-gate-b-supplier-khata`, `validation/m7-gate-c-overview-visual`,
`validation/pilot-01-release-readiness`.

### C. Patch-id equivalents already in `main` (13 branches)

Each has exactly one unique commit and `git cherry` reports `-` (equivalent
patch in `main`): `feature/m5-04-party-khata`,
`feature/m5-05-farm-financial-overview`, `feature/m6-1-app-shell-polish`,
`feature/m6-2-build-delivery-hardening`,
`feature/m6-farmer-hisab-calculators`, `fix/rc-sign-0.2.1-version-checks`,
`release/freeze-0.2.1`, `release/freeze-rc-candidate`, `release/pilot-0.2.1`,
`release/pilot-manifest-v020`, `release/pilot-manifest-v021`,
`release/pilot-update-channel`, `release/pilot-update-manifest-config`.
Differing files on those branches are frozen historical release
configurations since superseded on `main`.

### D. Squash-merged; tip tree identical to the `main` squash commit (3 branches)

- `feature/rc-signing-workflows` — PR #29, squash `0fff0b5`; tip diff empty.
- `feature/m6-4-farm-input-calculators` — PR #24, squash `185721a`; tip diff empty.
- `docs/rc-01-evidence-toolbox-battery` — PR #31, squash `6b24061`; tip diff empty.

### E. Parallel checkpoint superseded by its sibling final (1 branch)

`design/ux-00-terminology-baseline` (2 docs commits) vs
`design/competitive-farmer-ux-redesign` (1 docs commit, category B): the
tips differ in exactly one file,
`docs/design/UX_00_TERMINOLOGY_AND_WORKFLOW_BASELINE.md` (+43/−2 to the
competitive version — updated branch/status lines plus physical A–J
execution evidence sections 6.1–6.4). The competitive version is the one
in `main` (identical to the pilot tip); nothing from ux-00 is lost.

### F. Genuinely missing docs section — imported (1 branch)

`validation/m7-gate-a-production-allocation` forked at the integrated
validation commit `4eaad74` in parallel with the pilot chain (which
contains Gate B and Gate C but not Gate A). Its two unique commits
(`73689a4`, `f3a6668`) touch only
`docs/validation/M7_FARMER_WORKFLOW_AUDIT_2026-08-16.md` and record the
Gate A production-allocation device validation (`PASS`, no application code
changed). That section existed nowhere in `main`. The change adding this
audit record imports the Gate A section verbatim from the branch tip
(`f3a6668`) into that document, before the Gate B section, restoring
A→B→C order. Pure insertion: 135 lines, no existing line modified.

## Disposition

- `main` now contains the content of all 80 audited branches.
- Branch refs are retained as historical records (no sweep). Deleting them
  later is safe only for categories A–D; category E/F tips are not
  git-ancestors of `main`, so their original commits would become
  unreachable on the remote (objects remain in clones that fetched them).
- Local branch `docs/context-layer` was also checked: its tip commit is an
  ancestor of `main` (0 unique commits).
