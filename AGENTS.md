# Kisab Agent Contract

Kisab is a standalone offline-first Android farm ledger app (`com.susankhya.kisab`) built on the shared Susankhya foundation for technical concerns only. Farm semantics live in this repository.

## Ground truth and routing

- Code, tests, schema, and Git history are implementation ground truth. Documentation may lag; verify against it before substantive work.
- Check Git state first: current branch, dirty files, recent log. Do not assume state from summaries.
- Current work is routed through `docs/progress.yaml` (canonical execution register) and its generated view `docs/CURRENT.md` — start there. The pre-v1 native router is archived at `docs/native-current-2026-12-25.md`. If registers conflict with Git reality, fix the router or report the discrepancy — do not silently pick one.
- Old milestone and validation records under `docs/milestones/` and `docs/validation/` describe completed or scoped work, not current requirements. Treat them as evidence and context only.
- Archives and project history are investigation-only. Do not mine them for active tasks.

## Workflow and validation

- Detailed agent workflow, review order, and validation-depth policy live in `docs/decisions/ADR-0003-agent-workflow-and-validation-depth.md`. Follow it: implementation → maintainer acceptance → approved validation depth. Do not launch broad validation campaigns without explicit approval.
- Normal validation gate: `./gradlew :app:verifyLocal`.
- UI/UX changes require real-device validation where applicable; record evidence under `docs/validation/`.

## Loading discipline

Load architecture, design, decision, and localization documents only when relevant to the task at hand. Do not sweep `docs/` wholesale into context.

## Multi-agent rules

- One writer per worktree. Read-only reviewers may operate anywhere.
- Durable project-state changes (milestone dispositions, router updates, backlog moves) must be committed and reconciled before handoff to another agent or session.

## Planner–Worker agreement and authority

Planner and Worker must discuss the goal, implementation, risks and
acceptance criteria until they reach sufficient technical agreement.
Within the Owner's delegated scope (the Owner-stated goal and permission
scope for the assignment), that agreement authorizes implementation,
testing, corrections and documentation without repeated Owner permission.

Escalate to the Owner only decisions that exceed delegated authority,
materially change project direction, introduce significant risk, or
require authorization for external actions. Ordinary technical issues
inside the agreed scope are resolved by Planner and Worker within the
same assignment, not bounced to the Owner.

Before requesting Owner acceptance, verify the complete user goal
through real backend wiring, usable UI/UX, end-to-end behavior and
failure handling. A worker-level (technical) acceptance claim without
that verification is not valid; record the verification evidence in
`docs/progress.yaml`.

## Pointers

- Current work: `docs/CURRENT.md`
- Deferred/future work: `docs/BACKLOG.md`
- Product charter: `docs/charter/Kisab-Product-Charter.md`
- Build, signing, and release operations: `README.md` and `docs/release/`

## Relay Beacon managed development

Execution state is managed in `docs/progress.yaml` (Relay Beacon progress
format v1; adapter map: `.relay-beacon/manifest.yaml`). `docs/CURRENT.md`
is generated — never hand-edit it; regenerate with
`python3 scripts/progress_tool.py generate` and validate with
`python3 scripts/progress_tool.py check` (requires PyYAML) after register
edits. ADR-0003 validation-depth policy still governs how much validation
a change needs (documentation changes need documentation checks); this
register does not replace maintainer acceptance, device/human validation,
or release gates. Nothing is fully accepted until the maintainer accepts
it. Technical acceptance recorded in the register is not maintainer
acceptance: keep `acceptance.owner.state` pending until explicit
maintainer acceptance is recorded, report the job as technically
accepted with maintainer acceptance pending separately, and never
record or imply `fully_accepted` without it. Agents fill roles (Planner/Worker/Reviewer) as assignments — never
inferred from agent type. Raw conversation archive:
`.relay-beacon/conversations/` (gitignored bodies, committed index).
Durable state changes follow the multi-agent rule above: committed (this
adoption traveled as a PR branch for maintainer acceptance) and reconciled
before handoff.

No change without its documentation update: every change lands with its
register/history/decision-record update in the same change — at minimum
the active job's verification evidence in `docs/progress.yaml`. If no
documentation update can be identified for a change, the write is not
allowed: stop for an explicit recorded maintainer/Owner waiver first.
Never report an undocumented change complete; a self-declared "no
documentation applies" is not a waiver. (Adopted from Relay Beacon
DDD-DEC-06.)
