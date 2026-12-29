# Readiness Packet — 2026-12-29

Prepared by the Worker on the Owner's direct instruction ("do that for
me being like me", 2026-12-29) covering the three recommended next
steps. This packet **recommends**; it does not mark Planner technical
acceptance, pilot completion, or Play submission. No pilot evidence is
fabricated and no external upload was performed.

Authorization: `OWNER-APR-20261229T145745Z-01` (publish + merge of the
acceptance-review branch containing this packet).

## 1. Technical-review packet (for Planner decision)

Owner acceptance is already recorded for all six jobs below. The
Planner is asked to record technical acceptance (or send items back
with exact gaps); on that decision each job can move to
`fully_accepted` in a follow-up register update.

| Job | Criteria (actuals) | Evidence | Recommendation |
| --- | --- | --- | --- |
| KISAB-ACCOUNT-EMAIL-OTP (`verified`) | PR #64 merged 2026-09-12 by maintainer (merge `9d5df0d…`); contract suites re-run green on current main 2026-12-29 | `docs/validation/ACCOUNT_EMAIL_OTP_FLOW_VALIDATION.md`; PR #64; PR #90 CI run 52517993082 | Accept technical (verified → technically_accepted → fully_accepted) |
| KISAB-W5-RATE-TREND (`claimed`, owner accepted) | Last-3 comparable rates, customer-first, homogeneous-unit suppression; hint/prefill unchanged — 691 tests, lint 100w/0e integrated | PR #87 merged `2943405…`; CI runs 52508987794, 52512063060 | Accept technical |
| KISAB-W4-LOW-STOCK (`claimed`, owner accepted) | Informational last-30-days usage line only; no projection/alarm (evidence deemed insufficient for rates) | PR #87; `FarmSupplyTest` window case | Accept technical |
| KISAB-W7-PRODUCTION-QTY (`claimed`, owner accepted) | Produced quantities per product in season dialog + share, same lines; money sections unchanged | PR #87; `SeasonSummaryTest` production cases | Accept technical |
| KISAB-W1-BS-REMAINING A+B (`claimed`, owner accepted) | BS in trades/payments/recent lists + editor/dialog labels; store instants unchanged; 692 tests | PR #89 merged `daab7b5…`; CI runs 52516821033, 52517411340 | Accept technical (Slice C remains denied/deferred, outside this job's accepted scope) |
| KISAB-PLAY-MONETIZATION S1 (`claimed`, owner accepted) | Private/play flavors; store manifest without install permission (verified); expiry defaults per flavor; private gate green | PR #91 merged `c715685…`; CI runs 52544361863, 52545252024; `assemblePlayDebug`/`lintPlayDebug` green | Accept technical for S1 only (S2/S3/S4 unchanged) |

## 2. Pilot execution readiness (human steps only — kit complete)

Kit on `main` is complete: protocol (`PILOT_01_PROTOCOL_v0.3.0.md`),
facilitator runsheet (`PILOT_01_FACILITATOR_RUNSHEET.md`), staged
session script (`PILOT_01_SESSION_P01.md`), session template,
rehearsal PASS record. Session count remains **0/3**; the protocol
requires a human facilitator and may not be simulated.

Owner/facilitator steps:

1. Recruit at least 3 consented participants; schedule sessions.
2. Use device `ZA22374XPC` (v0.3.0 candidate); facilitator runs the
   protocol clean-start reset before P01.
3. Run each session per runsheet; observe F1–F6 behaviors
   (confirm/refute only from observed behavior).
4. Capture evidence with the session template; write observations
   only from live sessions (no fabricated observations).
5. Disposition F1–F6 and M14 findings from that evidence as separate
   follow-ups if fixes are warranted.

## 3. Play internal-track readiness (Owner-account steps only)

Local verification 2026-12-29: `./gradlew :app:bundlePlayRelease`
**fails closed by design** — `verifyReleaseSigningInputs` requires
`KISAB_KEYSTORE_PATH`, `KISAB_KEYSTORE_PASSWORD`, `KISAB_KEY_ALIAS`,
`KISAB_KEY_PASSWORD` (local env or CI secrets). No bundle was produced
and nothing was uploaded.

Owner steps, in order:

1. Create/verify Play Developer account ($25 one-time); opt into Play
   App Signing; back up the production keystore securely.
2. Provide signing inputs via environment/CI secrets (never commit).
3. Build: `./gradlew :app:bundlePlayRelease` (play flavor: expiry off,
   no install permission, self-update gated off).
4. Complete S4 console pack per
   `docs/release/GOOGLE_PLAY_SUBMISSION_CHECKLIST.md` (listing assets,
   privacy policy URL from `/site/`, content rating, Data Safety,
   target audience). Merchant account is **not** available for Nepal
   payments profiles today — launch is free; ads (S2) additionally
   need an AdMob account/app ID and ads declarations.
5. Upload to Internal Testing track, add license testers, verify
   install + core workflows on device, then decide on production
   promotion in a separate authorization.

## 4. Limits of this packet

- Planner technical acceptance: **pending** (Planner decision).
- Pilot sessions: **0/3** — no session was conducted by the Worker.
- Play submission: **not performed** — blocked on Owner signing
  inputs and Play Console account steps above.
- Release/deployment: none performed.
