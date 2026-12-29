# Backlog

Deferred/future work. Active styling, English/Nepali validation, account planning and QA status are maintained in [CURRENT](CURRENT.md). Human pilot availability does not block unrelated engineering.

## Pilot rehearsal findings — pending session evidence (M15 candidates-in-waiting)

These are facilitator briefings, not approved fixes. Each must be confirmed or refuted by observed participant behavior during PILOT-01 sessions before any code changes. Code status below is as of 2026‑12‑12 (v0.3.0 kit refresh); session evidence still decides dispositions.

- **F1** — IME covers SAVE button in record sheets. (Origin: M14 §5 / `PILOT_01_REHEARSAL_v0.2.2.md`) Code status: mitigated — `adjustResize` shipped (PR #70), Moto visual smoke PASS; farmer recovery observation still pending.
- **F2** — ADD PRODUCT ↔ DELETE neutral-button swap on the production dialog. (Origin: M14 §5) Code status: mitigated — production delete reworked to target the current session's record (consolidation); observe in T4b.
- **F3** — Duplicate product rejected silently, no user feedback. (Origin: M14 §5) Code status: shipped — inline "already exists" error; confirm comprehension in session.
- **F4** — Supplier is mandatory for cash buys; friction unverified with real users. (Origin: M14 §5) Code status: unchanged by design; T8 expectation probe decides.
- **F5** — Supplier-present cash purchases invisible in Today expenses tile. (Origin: M14 §5) Code status: unchanged by accounting design (Today expenses = cashbook transactions; supplier payments are settlements); T8 probe decides.
- **F6** — Over-production shown as "All accounted for" in allocation summary. (Origin: M14 §5) Code status: addressed — unit-mismatch and over-allocated states are now distinct (consolidation); comprehension via T4/T13.

Source of truth for scope and disposition: `docs/milestones/M14_PILOT_01_REAL_FARMER_VALIDATION.md` §5.

## Global styling audit (2026-09-12 sweep) — accepted minor items

Accepted as-is for the current release; revisit with the next styling pass.
Source: `docs/validation/STYLING_DANGER_BUTTON_WIRING_VALIDATION.md`.

- **S1** — Add Farm screen: CREATE FARM dips below the IME top while the
  farm-name field is focused. Addressed 2026-12-12 by setting
  `windowSoftInputMode="adjustResize"` on `FarmActivity` (the scrollable
  form now resizes instead of panning). **Pending maintainer device
  acceptance** — automated gates cannot validate IME layout; check on a
  physical device that dialogs, bottom navigation, and record flows behave
  with the keyboard open, and revert the manifest attribute if regressed.
- **S2** — Resolved 2026-12-12: small paddings (4/6/8/9dp, 27 attributes
  across six layout files) now use the `spacing_*` scale
  (`spacing_6dp`/`spacing_9dp` added; previously unused spacing tokens
  removed). Values unchanged.

## Account / Email OTP workstream — deferred / follow-up (post-PR #64)
- F4 Bilingual review (Nepali): APPROVED 2026-09-13 by session authority. Confirmed new email/OTP strings (`values-ne:699-712`); pre-existing warning/critical title duplication (`values-ne:810/815`) accepted as-is for this release; `presentationLocale`/`deviceZone` unverified (no date tokens in `%1$s` message); 4 benign `SetTextI18n` (`FarmActivity.kt:3244,3388,4410,5287`) remain benign. Evidence: `docs/validation/ACCOUNT_BILINGUAL_GAP_RECONCILIATION.md`.
- F5 Real backend integration: `UnavailableAccountApi` (release placeholder) → actual backend implementing same `AccountApi` contract.
- F6 Full device success-state validation: complete sign-in flow (email → OTP `123456` → CONNECTED section visible) with screenshot evidence archived (done via `/tmp/account_connected.png`; formal archive to `docs/validation/` pending).

## v0.3.0 publication — pending (consolidated candidate)

Source is consolidated on `main` at 0.3.0/code 6 with an annotated `v0.3.0` tag, but no signed artifact or GitHub Release exists yet. To publish: run the release signing flow from the annotated tag (protected `release-signing` environment), then update `site/data/releases.json` and `site/content/{en,ne}.json` with the real v0.3.0 entry (current file still lists v0.2.1 with versioncode 4 and the v0.2.1 SHA-256) and the pilot manifest via the established release branches. Do not invent checksums or dates. Play monetization decision 2026-12-29 (`OWNER-DEC-20261229T122637Z-01`, tracked as `KISAB-PLAY-MONETIZATION`): Play launch is free with ads; premium remove-ads is deferred because Google Play merchant registration is not supported for Nepal payments profiles — premium only when eligibility opens or a compliant payment route is explicitly decided. S1 store/private flavor separation implemented locally 2026-12-29 on feat/play-store-s1 under `OWNER-APR-20261229T122736Z-01` (verifyLocal on private variants green, play debug/lint green, store manifest without install permission); Owner acceptance recorded 2026-12-29 under `OWNER-APR-20261229T144859Z-01`, merging via pull request 91, Planner technical review pending.

## Farmer wishes — planned features (2026-12-12)

Source record and phased plan: [Farmer wishes](validation/FARMER_WISHES_2026-12-12.md).

- **Shareable khata (W2)** — implemented 2026-12-12: party khata shares as plain text via the system chooser (WhatsApp/SMS). Phase 1 of the record.
- **Bikram Sambat dates (W1)** — Phase 2 core implemented 2026-12-12: verified BS 2000–2090 converter (en/ne formatting), BS suffix in party khata rows + shared text; stored data unchanged. Remaining: BS in other transaction lists, BS date picker for edit flows. Years after 2083 are projections pending the official panchanga. Calendar display preference (Both/BS first/Gregorian only) shipped 2026-12-12. Owner decision `OWNER-DEN-20261226T020327Z-01` (decision date 2026-12-25, recorded 2026-12-26): implementation explicitly not authorized; remains proposed. Superseded in part 2026-12-29 by `OWNER-APR-20261229T120105Z-01` after feasibility/usability study: display-only Slices A+B implemented on feat/w1-bs-display; Owner acceptance recorded 2026-12-29 under `OWNER-APR-20261229T120852Z-01`, merging via pull request 89, Planner technical review pending; BS picker (Slice C) remains unauthorized.
- **Price memory (W5)** — Phase 3 implemented 2026-12-12: quick-sale prefill already existed; visible "Last rate: … on …" hint (incl. BS date) added. Remaining: rate trend (last three rates). Trend line implemented locally 2026-12-26 on feat/w5-rate-trend under OWNER-APR-20261226T021140Z-01 (customer-first last three, homogeneous-unit suppression; verifyLocal BUILD SUCCESSFUL, 689 unit tests, lint 107 warnings 0 errors on main baseline); Owner acceptance recorded 2026-12-29, merging via pull request 87, Planner technical review pending.
- **Backup-file share (W6)** — Phase 3 implemented 2026-12-12: "Share backup" in both settings surfaces sends the backup file via share sheet/FileProvider to a family phone.
- **Due-date reminders + interest in khata (W4/W8)** — Phase 4 implemented 2026-12-12: per-trade due dates + interest rates (schema v15), editor fields in quick-sale/supplier-purchase/trade editors, khata interest estimate + share line, WorkManager reminders (09:00 due-date trigger, deep-link to party khata, Payment reminders toggle). Remaining: low-stock projection reminders (usage-rate based; avoid false alarms). Qualification 2026-12-26 found entry-time timestamps too weak for defensible projections; informational last-30-days usage line in the stock dialog implemented locally 2026-12-29 on feat/w5-rate-trend under OWNER-APR-20261229T110912Z-01 (display only, no alarm); Owner acceptance recorded 2026-12-29, merging via pull request 87, Planner technical review pending.
- **Season summary share (W7)** — Phase 5 implemented 2026-12-12: BS-year dialog on the Hisab screen (overall + per-activity sold/bought/cash/net) with share-sheet text. Remaining idea: production quantities per product in the same story. Produced quantities per product implemented locally 2026-12-29 on feat/w5-rate-trend under OWNER-APR-20261229T110912Z-01 (season dialog and share text, same lines); Owner acceptance recorded 2026-12-29, merging via pull request 87, Planner technical review pending.
- **Voice entry (W3a)** — Phase 6 implemented 2026-12-12 for quick-sale quantity/rate fields (intent-based recognizer in the app language, Devanagari-digit normalization, graceful no-recognizer toast). Remaining: voice into trade-editor description/amount fields, device-quality verification across target phones.
- **Photo attach (W3b)** — Phase 6 implemented 2026-12-12: one receipt photo per trade (schema v16 reference, app-private `photos/` files, capture/view/replace/remove in editors, khata marker). Caveat by design: photos are **not** included in backupfiles — they stay on the device (embedding rejected: 256 KB backup cap). Remaining: none for v1; multi-photo/backup-embedding are future decisions.

## Spurious discard-guard prompts (device-observed 2026-12-12)

During Moto acceptance, the "Discard changes?" guard fired on several
navigations where no editor was visibly open (first NEW SALE after party
save; leaving Khata after quick-sale cancel; Settings/Khata tab taps;
party-row and khata-entry taps). DISCARD always proceeded and no data was
lost (all created records persisted correctly), but farmers will hit
this friction. Investigate editor-state lifecycle: trade/settlement/party
baselines after save/cancel and state restoration after activity
recreation (language change, external activities). Evidence:
[device acceptance record](validation/DEVICE_ACCEPTANCE_2026-12-12.md).
**Resolved 2026-12-12:** root cause was the party editor never clearing
its form on hide, leaving `isPartyEditorDirty()` permanently true after
the first party save. Hide path now clears inputs/role/id (pure-logic
regression tests added); re-verified on the Moto — no prompts after
party save or onward navigation.

## Lint warning reduction (post-consolidation)

`lintDebug` reports 0 errors but ~100 warnings under AGP 9.3 (down from ~195 after the 2026-12-12 reduction: UnusedResources, Autofill, ObsoleteSdkInt, DisableBaselineAlignment, and InlinedApi all brought to zero with per-resource reference audits). Remaining categories are intentional or separate decisions: ButtonStyle/ButtonOrder (accepted design-system buttons and dialog order), ApplySharedPref (deliberate `commit()` durability), UseKtx (style churn), SetTextI18n (needs format-string + human Nepali review), dependency/toolchain version notices (separate upgrade PRs), and structural layout notes (TooDeepLayout/TooManyViews/Overdraw/UseCompoundDrawables). Evidence: [consolidated repo audit](validation/CONSOLIDATED_REPO_AUDIT_2026-12-12.md).
