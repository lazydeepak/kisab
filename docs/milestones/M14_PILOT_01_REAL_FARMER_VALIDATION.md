# Kisab M14 — PILOT-01 Structured Real-Farmer Validation

## Status

**M14 DISPOSITION: IN PROGRESS — pilot kit complete, rehearsal PASS, facilitated sessions pending**

**Session count: 0 / 3. P01 execution is BLOCKED on a human participant**: the device (`ZA22374XPC`) carries the v0.3.0 candidate build (annotated tag on `main`; production-signed v0.2.2 was the previous baseline) with acceptance-test data from the 2026‑12‑12 device smoke — the facilitator runs the protocol §4a clean-start reset before P01, and `PILOT_01_SESSION_P01.md` is ready for facilitation — it must be conducted by a human facilitator per protocol §3 and may not be simulated. M15 is separately **PASS** (generic cash entry, PR #51); the M14 setup/re-check device pass is **PASS** (PR #52).

M14 is a field-validation milestone, not a development milestone. Released **v0.2.2 (code 5)** is the immutable baseline. This record defines the scope; execution evidence accumulates in:

- `docs/validation/PILOT_01_PROTOCOL_v0.3.0.md` — current protocol (supersedes v0.2.2, retained as history; v0.2.2 superseded the v0.2.0 draft)
- `docs/validation/PILOT_01_SESSION_TEMPLATE.md` — per-participant anonymized session record
- `docs/validation/PILOT_01_REHEARSAL_v0.2.2.md` — facilitator dry-run against the released build (PASS, with findings F1–F6)
- `docs/validation/PILOT_01_RESULTS_v0.3.0.md` — consolidated results (**to be created after ≥3 sessions**)

## 1. Why this milestone

The repository's own records state that no real user has ever participated in validation (`V0.2.0_PILOT_CHECKLIST.md`: glossary terms remain Provisional/Pending; "human comprehension remains unverified"), while engineering validation reached 486 JVM tests + a fully green 138-test connected baseline + verified production OTA. The M13 audit concluded further feature work risks designing from assumptions.

## 2. Scope

1. Protocol refresh for v0.2.2 workflows (activities in trade sheets, activity breakdown, मन/पाथी/मुरी units, backup comprehension, generic-cash probe T14/T15).
2. Session instruments: consent script, observation template, terminology evidence table with SUPPORTED / PROBLEMATIC / INCONCLUSIVE / REVISED states.
3. Facilitator rehearsal on ZA22374XPC against production-signed v0.2.2 (done — see rehearsal record).
4. ≥3 consented farmer sessions per the configuration matrix (Nepali/dark/landscape/large-text/grain-units distributed).
5. Aggregated findings, P0–P3 triage, evidence-ranked M15 candidates in the results record.

## 3. Explicit non-goals

- No feature code during observation (P0 data-safety exception per directive §12).
- No analytics/telemetry/cloud; no participant PII in the repository.
- No mass glossary conversion to Confirmed without per-term evidence.
- No new subsystem because the offline core is mature.

## 4. Completion gates

| Gate | Status |
|---|---|
| Protocol refreshed & committed | DONE |
| Session instruments committed | DONE |
| Standardized starting-state + reset procedure defined (clean-start; UI-delete preferred, reinstall fallback) | DONE |
| Facilitator runbook committed | DONE |
| Rehearsal on released build | PASS |
| ≥3 completed consented sessions | PENDING (facilitator) |
| Generic-cash gap probed every session | PENDING |
| Terminology evidence recorded | PENDING |
| Findings triaged P0–P3 | PENDING |
| M9 physical debt closed/rescheduled | PARTIAL — mechanism checks executed in rehearsal (dark mode, landscape, saved-size relaunch, Nepali render, mana workflow); human-legibility confirmation moves into sessions |
| Results record + ranked M15 candidates | PENDING |

M14 reaches final PASS only when the pending rows are satisfied by genuine sessions recorded in `PILOT_01_RESULTS_v0.3.0.md`.

## 5. Known pre-session observations carried forward

Rehearsal findings F1–F6 are facilitator briefings and M15 candidates-in-waiting, not fixes: IME covering SAVE (F1), ADD PRODUCT ↔ DELETE neutral-button swap on the production dialog (F2), silent duplicate-product rejection (F3), mandatory supplier for cash buys (F4), supplier-present cash purchases invisible in Today expenses (F5), over-production shown as "All accounted for" (F6). Each gets confirmed/refuted by observed participant behavior before any code changes.

## 6. Session readiness re-check (post-M15)

After M15 landed (`37c4099`), a device re-check confirmed the pilot environment and added one live verification: production-line build (v0.2.2/code 5 carrying M15) installed on `ZA22374XPC`; Record sheet shows all nine verbs including OTHER INCOME / OTHER EXPENSE; generic income $30 "ManureSale" with Activity=Poultry saved with no Party/Product/Supply and **Today's Received tile updated live to $30.00** (the check deferred from the M15 walkthrough); generic expense $12.50 "VanFare" updated the Expenses tile; Khata remained free of parties/trades. Device then reset to the verified clean first-run state — **ready for P01**.

## 7. Files

- `docs/milestones/M14_PILOT_01_REAL_FARMER_VALIDATION.md` (this record)
- `docs/validation/PILOT_01_PROTOCOL_v0.3.0.md` (v0.2.2 retained as history)
- `docs/validation/PILOT_01_SESSION_TEMPLATE.md`
- `docs/validation/PILOT_01_REHEARSAL_v0.2.2.md`
