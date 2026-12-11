# Backlog

Deferred/future work. Active styling, English/Nepali validation, account planning and QA status are maintained in [CURRENT](CURRENT.md). Human pilot availability does not block unrelated engineering.

## Pilot rehearsal findings — pending session evidence (M15 candidates-in-waiting)

These are facilitator briefings, not approved fixes. Each must be confirmed or refuted by observed participant behavior during PILOT-01 sessions before any code changes.

- **F1** — IME covers SAVE button in record sheets. (Origin: M14 §5 / `PILOT_01_REHEARSAL_v0.2.2.md`)
- **F2** — ADD PRODUCT ↔ DELETE neutral-button swap on the production dialog. (Origin: M14 §5)
- **F3** — Duplicate product rejected silently, no user feedback. (Origin: M14 §5)
- **F4** — Supplier is mandatory for cash buys; friction unverified with real users. (Origin: M14 §5)
- **F5** — Supplier-present cash purchases invisible in Today expenses tile. (Origin: M14 §5)
- **F6** — Over-production shown as "All accounted for" in allocation summary. (Origin: M14 §5)

Source of truth for scope and disposition: `docs/milestones/M14_PILOT_01_REAL_FARMER_VALIDATION.md` §5.

## Global styling audit (2026-09-12 sweep) — accepted minor items

Accepted as-is for the current release; revisit with the next styling pass.
Source: `docs/validation/STYLING_DANGER_BUTTON_WIRING_VALIDATION.md`.

- **S1** — Add Farm screen: CREATE FARM dips below the IME top while the
  farm-name field is focused. The form is a scrollable `ScrollView`, so the
  button is reachable; not fixed because it matches standard scrollable-form
  UX. Revisit if a farmer reports it.
- **S2** — A handful of icon/utility views in `activity_shell.xml` use
  hardcoded small paddings (4/6/8/9dp) instead of the `spacing_*` scale.
  Clean-up candidate for a dedicated styling pass; no functional impact.

## Account / Email OTP workstream — deferred / follow-up (post-PR #64)
- F4 Bilingual review (Nepali): APPROVED 2026-09-13 by session authority. Confirmed new email/OTP strings (`values-ne:699-712`); pre-existing warning/critical title duplication (`values-ne:810/815`) accepted as-is for this release; `presentationLocale`/`deviceZone` unverified (no date tokens in `%1$s` message); 4 benign `SetTextI18n` (`FarmActivity.kt:3244,3388,4410,5287`) remain benign. Evidence: `docs/validation/ACCOUNT_BILINGUAL_GAP_RECONCILIATION.md`.
- F5 Real backend integration: `UnavailableAccountApi` (release placeholder) → actual backend implementing same `AccountApi` contract.
- F6 Full device success-state validation: complete sign-in flow (email → OTP `123456` → CONNECTED section visible) with screenshot evidence archived (done via `/tmp/account_connected.png`; formal archive to `docs/validation/` pending).

## v0.3.0 publication — pending (consolidated candidate)

Source is consolidated on `main` at 0.3.0/code 6 with an annotated `v0.3.0` tag, but no signed artifact or GitHub Release exists yet. To publish: run the release signing flow from the annotated tag (protected `release-signing` environment), then update `site/data/releases.json` and `site/content/{en,ne}.json` with the real v0.3.0 entry (current file still lists v0.2.1 with versioncode 4 and the v0.2.1 SHA-256) and the pilot manifest via the established release branches. Do not invent checksums or dates.

## Lint warning reduction (post-consolidation)

`lintDebug` reports 0 errors but ~195 warnings under AGP 9.3 (UnusedResources remainder, ButtonStyle, Autofill, ApplySharedPref, …). Reduce opportunistically in dedicated styling/cleanup passes; do not mass-delete resources without a per-resource reference audit (some are reached dynamically or via tools attributes). Evidence: [consolidated repo audit](validation/CONSOLIDATED_REPO_AUDIT_2026-12-12.md).
