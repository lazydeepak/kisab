# Farmer Wishes — Product Record and Plan — 2026-12-12

> **Origin:** maintainer exercise ("imagine being a farmer, what would you
> want on the app?"), checked against the codebase at `495c8a3`.
> **Persona used:** hill smallholder — bari land, a buffalo, goats,
> vegetables for the haat; sells milk/vegetables partly on khata, buys
> feed/fertilizer on udhar from the same shopkeeper; son abroad sends
> remittance; phone shared in the family, intermittent connectivity,
> battery usually low.
> **Routing:** deferred items live in [BACKLOG](../BACKLOG.md); this record
> is the evidence/plan behind them. Validation depth follows ADR-0003:
> targeted checks per slice, maintainer acceptance before any broader
> device/human campaign.

## Wishes vs today

| # | Wish (farmer's words) | Today in Kisab | Status |
|---|---|---|---|
| W1 | "Dates in my calendar" — Bikram Sambat dates | Gregorian only; no BS conversion anywhere in `app/src` | **Phase 2 — core implemented** (converter + khata/share display; picker deferred) |
| W2 | "A khata I can show" — send party statement via WhatsApp/SMS | Khata screen exists; no share intent at all | **Phase 1 — implemented with this record** |
| W3 | "Speak, don't type" + photo of bill | No speech recognition, no camera/attach anywhere | **Phase 6 — implemented** (voice in quick-sale; photo attach schema v16) |
| W4 | "Who owes me, and when do I ask?" — due-date reminders | Notification foundation exists for backup reminders only; no due dates, no scheduling | **Phase 4** |
| W5 | "Remember my last price" — per product/party rate memory + trend | Quick-sale rate prefill from last sale already existed (`ProductSaleHistory`); no visible hint/trend | **Phase 3 — implemented** (last-rate hint added; prefill pre-existed) |
| W6 | "Backup I can't lose" — send backup to family phone today | File export/import exists; no send-to-device flow | **Phase 3 — implemented** (backup-file share via Phase 1 chooser pattern) |
| W7 | "Season finished — tell me in farmer words" — one-tap season story | Hisab reports exist (M8); no single season summary | **Phase 5 — implemented** (BS-year dialog + share text) |
| W8 | "Interest without an argument" — sawa/byaj inside khata | Toolbox calculators exist; khata shows principal balances only | **Phase 4 (with due dates)** |

Already right for this farmer (keep): offline-first, muri/pathi/mana grain
units, big-text options, quick-sale flow, predefined item library, contact
picker for parties, backup/restore files, backup-reminder channel.

## Phased plan

### Phase 1 — Shareable khata (implemented with this record)

- Pure text builder `PartyKhataShareText` (JVM-tested): title, party
  subtitle, balance headline, entries oldest→newest with action, date,
  running balance, and description/product detail — reusing the exact
  strings/formatters of the on-screen khata.
- Share button on the party khata screen → `ACTION_SEND` text chooser
  (WhatsApp/SMS/etc. installed on device). No permission, no schema
  change, no network in-app.
- Acceptance: shared text matches on-screen entries/balances; empty khata
  shares header only; unit tests for builder; `verifyLocal` + CI green.
  Nepali strings are new translations pending human review (standing item).

### Phase 2 — Bikram Sambat dates (presentation only)

**Status: core implemented 2026-12-12.** `BikramSambatCalendar` (BS 2000–2090
month-length table, anchor BS 2000-01-01 = AD 1943-04-14; data: ToolWix
nepali-calendar-dataset, CC BY 4.0, derived from MIT nepali-date-converter;
cross-checked against independently published 2079–2083 tables and
new-year anchors at import) with JVM tests (anchors, Constitution Day
2072-06-03 = 2015-09-20, month boundaries, full-range round trip,
en/ne formatting with Devanagari digits). BS suffix is shown in party
khata rows and in shared khata text (Gregorian date retained alongside;
stored data unchanged). Years after 2083 are dataset projections and may
shift by a day when the official panchanga is published. Remaining:
BS in other transaction lists and a BS date picker (edit flows still
Gregorian — deliberate, to avoid silent date-entry errors). A Settings →
Calendar preference (Both / BS first / Gregorian only, default Both) now
controls khata/share/due/hint/today-header/reminder presentation
(2026-12-12).

- Pure Kotlin BS↔AD converter over a **verified** month-length table.
  Verification gate before any UI: unit tests against known reference
  dates (e.g. BS new-year dates) sourced and cross-checked — a wrong
  conversion is worse than none.
- Stored instants/schema unchanged (UTC ISO as today); BS shown alongside
  Gregorian in transaction/khata lists first, date picker last.
- Acceptance: converter tests pass on reference dates; lists render BS
  labels in en+ne; no stored-data migration.

### Phase 3 — Price memory + backup-file share

**Status: implemented 2026-12-12.** Price memory: the quick-sale rate
prefill (`ProductSaleHistory.latestRateForCustomerAndProduct` /
`latestRateForProduct`) already existed; this phase adds the visible
"Last rate: … on …" hint (with BS date) under the rate field, backed by
new `LatestSaleRate` detail (rate + date + party) with domain tests.
Backup share: "Share backup" buttons beside Export in both settings
surfaces write the same `FarmBackupCodec` envelope to cache and send it
via `ACTION_SEND`/`FileProvider` (application/json) to a family phone.
Remaining: rate *trend* (last three rates) — hint shows the latest only.

- Quick-sale: prefill/suggest the last rate for the chosen product+party
  from existing trade facts (no new storage).
- Backup share: reuse Phase 1 chooser pattern with the existing backup
  file via FileProvider (`ACTION_SEND` stream) for WhatsApp/Bluetooth to
  a family phone; restore flow unchanged.
- Acceptance: suggestion correctness tests over seeded trades; share
  intent smoke on device (maintainer acceptance).

### Phase 4 — Due dates, reminders, interest in khata

**Status: implemented 2026-12-12 (schema v15 + UI + WorkManager).**
Maintainer decisions: per-trade due dates, **per-trade** interest rates
(not party-level), WorkManager scheduling. Schema 15 adds optional
`dueAt` + `interestAnnualRateBps` (0 = interest-free) to each trade;
v14 data and backups decode with null/0 defaults, backup envelope
unchanged. `partyInterestProjection` computes simple interest per trade
over its outstanding-principal timeline (settlements stop accrual on the
paid portion) — informational only, never mutates balances. Editors
(quick sale, supplier purchase, generic trade editor) accept optional
due date (picker, long-press to clear) and interest %; khata shows the
interest estimate and shared statements include it. Due reminders fire
at 09:00 local on the due date via unique WorkManager work per trade
(replace on edit, cancel on settle/delete, re-checked at fire time),
posted through the existing notification coordinator/deep-link to the
party khata, gated by the new Payment reminders category (default on).
Deferred within this phase: low-stock projection reminders (needs usage-rate
analysis to avoid false alarms) — see BACKLOG.

- **Decision needed first:** where due dates live (optional due date on
  Trade/Settlement vs party-level terms) and the interest model (flat
  rate per party? per trade?) — schema v15 + backup envelope impact must
  be designed and migrated deliberately, not appended ad hoc.
- Local notifications only (offline): schedule from due dates + low-stock
  projection from existing supplies records, reusing the reminders channel.
- Acceptance: migration round-trip tests (v14→v15), backup compat,
  notification scheduling tests fakes; device check for notification timing.

### Phase 5 — Season summary

**Status: implemented 2026-12-12.** Hisab screen gains a Season summary
dialog (BS year with prev/next navigation): overall sold/bought/cash-in/
cash-out/net-cash plus per-activity lines, reusing
`farmActivityBreakdown` on BS-window-filtered facts (settlements count in
the season they were paid, attributed to their trade's activity). The
same builder produces the share text. Production quantities per product
are a possible follow-up, not in this slice.

- One-tap season story (per activity/crop: spent, earned, net) reusing
  Phase 1 share text; season boundary definition depends on Phase 2
  (BS year starts Baisakh) with Gregorian fallback.

### Phase 6 — Voice entry spike, then photo attach

**Status: voice implemented 2026-12-12 (quick-sale fields); photo attach
is the next slice.** Spike findings: the intent-based recognizer
(`ACTION_RECOGNIZE_SPEECH`, app presentation language) needs no
RECORD_AUDIO permission and degrades gracefully where no speech service
exists — chosen over the direct SpeechRecognizer API (permission +
device-dependent on-device packs). Caveat: recognition quality/offline
behavior depends on the device's speech service (some devices use a
network recognizer); dictation is always user-initiated and the farmer
edits before saving. Devanagari digits in transcripts are normalized to
ASCII for numeric fields (pure helper + tests).

**Photo attach implemented 2026-12-12 (schema v16):** one receipt photo
per trade — camera capture (delegated intent + FileProvider, no CAMERA
permission) in quick-sale, supplier-purchase, and the generic trade
editor; view/replace/remove for existing trades; khata rows mark entries
with photos. References are plain `.jpg` filenames under app-private
`photos/`; image files stay on the device and are **not** included in
backup envelopes (256 KB backup cap) — this caveat is shown in release
notes. Trade deletion removes the photo file. Remaining ideas (future
decisions, not started): multiple photos per trade, embedding thumbnails
in backups, voice in trade-editor fields.

- **Spike first:** `ne-NP` speech recognition availability/offline
  behavior on target devices (on-device recognizer API 31+ vs
  network recognizer — charter is offline-first; a network-only path
  must be an explicit maintainer decision). No production code until
  spike evidence exists.
- Photo attach needs schema v15 (photo references per transaction) and a
  backup decision (embed thumbnails vs reference-only with export caveat).
  Reuse existing FileProvider; camera capture via intent, no CAMERA
  permission for delegated capture.

## Priority rationale

W2/W1/W3 first because they are daily trust (khata disputes), daily
money (udhar/loan dates), and daily friction (typing with dirty hands).
W4–W8 build on the same foundations (share infra, BS calendar, schema
decisions) and are sequenced by dependency, not by demand alone.
