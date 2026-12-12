# PILOT-01 Facilitator Runbook — v0.3.0 (one page)

Companion to `PILOT_01_PROTOCOL_v0.3.0.md`. This is operations only; the protocol owns rules.

## Before the first session (once)

1. Device `ZA22374XPC` holds the candidate build from the annotated **v0.3.0** tag — verify Settings → About shows **Kisab 0.3.0** and record the tag commit + APK SHA-256 in the session file.
2. Print or open: this runbook + protocol + one copy of `PILOT_01_SESSION_TEMPLATE.md` per participant (P01…).
3. Quiet room; device charged; screen brightness comfortable.

## Before EACH participant (~5 minutes)

1. **Reset to clean start** (protocol §4a):
   - More → Farms → open every farm listed → DELETE FARM (confirm each) until first-run "Farm name" screen returns.
   - Settings → restore defaults: language per session matrix · Calendar **Both** · text size default (**24 sp**) · appearance Follow-system.
   - If anything looks off: uninstall Kisab → reinstall the same candidate APK (facilitator-held build from the annotated v0.3.0 tag) → allow install-unknown-apps when asked.
   - **⚠ Device hazard (ZA22374XPC): Android auto-restore can resurrect deleted farms and old settings after a reinstall.** After ANY reinstall, verify the first-run screen; if old farms reappear, delete them via the UI before the session. Factory-default text size is **24 sp** — do not "correct" it to 16.
2. Verify first-run screen + About version. Record reset method in template §1.
3. Read consent script; get agreement.

## During the session

- Follow task order T1→T16 (protocol §5). State goals exactly as written; **never name buttons/screens**; never explain terms before the comprehension probe.
- Let them struggle productively; intervene only at give-up or data-danger. Log EVERY intervention.
- Keyboard now resizes the window (`adjustResize`): with the keyboard open, SAVE may need a scroll to reach — observe their recovery; press Back yourself only if they abandon.
- T14/T15 are mandatory for every participant, as are T18/T19/T20. Do not hint that anything is missing.
- Note verbatim quotes with task numbers.

## After EACH participant (~10 minutes)

1. Complete the session file same day while memory is fresh (`PILOT_01_SESSION_P0X.md`), separating Observed fact / Interpretation / Recommendation.
2. Export nothing participant-owned; the session farm is disposable by design (consent covers deletion).
3. Perform the reset procedure again and verify clean state for the next participant.

## Rehearsal findings F1–F6 — current code status (facilitator reference)

Session evidence still decides dispositions (BACKLOG); this is only what has changed in code since the v0.2.2 rehearsal:

| # | Finding | Code status at v0.3.0 | Still observe |
|---|---|---|---|
| F1 | IME covers SAVE | Mitigated — `adjustResize` shipped (PR #70); Moto visual smoke PASS | Recovery behavior (T4/T5) |
| F2 | ADD PRODUCT ↔ DELETE swap | Mitigated — production delete now targets the current session's record | Hesitation/mis-tap (T4b) |
| F3 | Duplicate product silent | Shipped — inline "already exists" error | Comprehension in session |
| F4 | Supplier mandatory for cash buys | Unchanged by design | Expectation probe (T8) |
| F5 | Supplier cash invisible in Today expenses | Unchanged by accounting design (Today expenses = cashbook; supplier payments are settlements) | Expectation probe (T8) |
| F6 | Over-production "All accounted for" | Addressed — unit-mismatch and over-allocated states are now distinct | Comprehension (T4/T13) |

## Configuration matrix (who gets what)

| | P01 | P02 | P03 | P04* |
|---|---|---|---|---|
| UI language | English | Nepali throughout | choice | choice |
| Dark-mode block | – | ✓ | – | ✓ |
| Landscape spot-check | ✓ | – | ✓ | – |
| Large-text block (end) | – | – | ✓ | ✓ |
| मन/पाथी/मुरी scenario | ✓ | ✓ | – | – |
| Calendar display | Both | BS first | choice | choice |
| Voice + photo block (T21) | – | ✓ | – | ✓ |
| Season + backup-share block (T22) | ✓ | – | ✓ | – |

\* P04/P05 optional round-outs.

## Stop conditions (protocol §14 / directive §14)

Stop the affected session immediately only for: data loss, accounting corruption, unrecoverable crash, security/privacy problem, destructive action without intended confirmation. Document and hold the baseline; do not hotfix silently.

## After the round

Deliver all completed `PILOT_01_SESSION_P0X.md` files for aggregation into `PILOT_01_RESULTS_v0.3.0.md` (task-success matrix, repeated patterns, terminology dispositions, generic-cash verdict, ranked M15 candidates). Minimum three sessions for analysis.
