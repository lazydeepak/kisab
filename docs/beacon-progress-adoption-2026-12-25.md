# Beacon Progress Format v1 Adoption — Kisab (2026-12-25)

Documentation correction adopting Relay Beacon progress format v1
(`docs/progress.yaml`, generated `docs/CURRENT.md`), following the Bot
pilot. Submitted on branch `docs/beacon-progress-v1` for maintainer
acceptance per this repository's PR practice and ADR-0003; nothing here
self-accepts work. Adapter map: `.relay-beacon/manifest.yaml`.

## Seed inventory

- Milestones (3): `M13-RELEASE-OTA` (technically_accepted), `M14-PILOT-01`
  (blocked on participant availability, 0/3 sessions), `M16-CROSS-PLATFORM`
  (proposed).
- Jobs (19): M13 signed OTA and styling-audit cycle complete →
  `technically_accepted`; discarded-guard resolution and S2 padding →
  `technically_accepted`; farmer-wish shipped set (W1–W8 phases) →
  `technically_accepted` with remaining wishes as separate `proposed`
  jobs; account email OTP → `claimed` (PR #64 merge pending maintainer
  acceptance); bilingual human validation, S1 IME device acceptance,
  F1–F6 pilot findings → `claimed`; v0.3.0 signed publication and M14
  sessions → `blocked`; backend integration, M16 KMP, lint follow-through
  → `proposed`. Every job: Owner/maintainer acceptance `pending`
  (0 fully accepted at adoption).
- Native `docs/CURRENT.md` archived verbatim at
  `docs/native-current-2026-12-25.md` (same directory, links preserved);
  generated CURRENT replaces the working file. README documentation index
  gained the register row; AGENTS routing updated.
- Tooling: `scripts/progress_tool.py` (check/generate; requires PyYAML).
  Conversation archive seeded empty (bodies gitignored).
- Normal engineering gate unchanged: `./gradlew :app:verifyLocal` per
  ADR-0003 proportional validation. This docs-only change was validated
  with documentation checks (below), not a gradle rerun.

## Verification

| Criterion | Measure | Actual |
|---|---|---|
| Register valid + CURRENT fresh | `python3 scripts/progress_tool.py check` | `check-progress: ok` |
| Counts | register census | 19 jobs: 5 technically_accepted, 4 claimed, 2 blocked, 8 proposed; 3 milestones |

## Known gaps

- M0–M12 milestone history remains in `docs/milestones/` records and is
  intentionally not re-registered as jobs (historical evidence, per
  AGENTS.md routing discipline); M13/M14/M16 carried forward above.
- Pilot findings F1–F6 dispositions still require live session evidence;
  register records that blocker explicitly.
- Runtime enforcement (host prompting/promotion, conversation recording)
  is Relay Beacon product work; adoption here is documentation + validation.


## Owner register (2026-12-25, later, PR branch)

Created `docs/governance/owner-register/` (schema `relay-owner-register-entry/v1`) with 4 entries imported from accepted ADRs ADR-0001..0004 in `docs/decisions/` (provenance `repository_decision`; dates from each ADR file's first commit). ADR-0003 maintainer-acceptance/validation-depth policy still governs execution. Validation via `scripts/progress_tool.py check`.
