# Device Acceptance — Consolidated 0.3.0 Candidate — 2026-12-12

> **Device:** Moto Edge 60 Fusion, serial `ZA22374XPC`, Android 17 / SDK 37,
> `Asia/Kathmandu`. **App:** 0.3.0/code 6 — first the on-device build from
> 2026-10-04 (`install -r`, same debug signer, data preserved), then the
> current `main` tip build installed the same way. Farm on device:
> `AuditFarm` (existing data; schema migrated in place on launch).
> **Method:** `adb` install/launch, UIAutomator hierarchy dumps, taps by
> visible text, screenshots. Interactive flows needing a human hand, a
> camera scene, or speech are listed as **MANUAL** below — not inferred.

## Automated smoke — PASS (2026-12-12)

| Check | Result | Evidence |
|---|---|---|
| Upgrade in place over 2026-10-04 install (data preserved, schema v14→v16 decode on launch) | PASS | `install -r` Success; farm `AuditFarm` intact |
| Today screen renders (dark theme, all cards, bottom nav) | PASS | `today-screen-2026-12-12.png` |
| Khata screen renders; SEASON SUMMARY button present | PASS | hierarchy dump |
| Season dialog opens; header shows current BS year (2083 BS on 2026‑12‑12); prev/next; empty state; SHARE/CANCEL | PASS after fix¹ | `season-dialog-2026-12-12.png` |
| Record action sheet renders all actions; Back returns cleanly | PASS | hierarchy dump |
| Settings → Notifications: App updates / Backup reminders / **Payment reminders** toggles present, default On | PASS | `settings-payments-2026-12-12.png` |
| Settings → Data: EXPORT / **SHARE BACKUP** / IMPORT BACKUP present | PASS | same screenshot |
| About shows Kisab 0.3.0 | PASS | same screenshot |
| No fatal exceptions in logcat during smoke | PASS | logcat scan |

¹ **Defect found & fixed in the change adding this record:** first pass
showed the season dialog header wrapping mid-word ("AuditF/arm — 2083 BS
season") squeezed between oversized prev/next buttons. Fixed by using a
short `2083 BS` year label and fixed 48dp nav buttons; re-verified on
device (screenshot above is the fixed dialog).

Screenshot SHA-256: today `fc55b461…`, season dialog (fixed)
`a7da1999…`, settings `1e80becc…` (full hashes in the smoke transcript).

## Round 2 — automated adb session (2026-12-12, same Moto)

Driven over ADB (install current tip in place — same debug signer, data
preserved; OS notification permission granted via `pm grant` for M7 and
left granted; app language switched to Nepali for M11 then restored to
English). Test data created on the disposable `AuditFarm` farm: party
**Tester**, generic sale $100.00 unpaid (due 2026-12-12, interest 12%),
quick sale Milk 5 L × $55.00 paid. All flows below were exercised for
real unless marked PARTIAL/MANUAL.

| # | Flow | Result (this session) |
|---|---|---|
| M1 | S1 IME resize | **PASS (visual)** — Amount field with keyboard open: window resized, fields stayed above keyboard, no overlap/jump distortion; SAVE reachable by scrolling with keyboard dismissed. Maintainer "feel" check still welcome. |
| M2 | Khata share | **PASS** — Share chooser preview verbatim: `Tester — Khata statement / Customer / Outstanding to receive: $ 100.00 / Sold: $ 100.00 · Today, 13:59 · 26 Mangsir 2083 / After: You should receive $ 100.00`. No message sent (Back). |
| M3 | BS display | **PASS** — Khata rows show `Today, 13:59 · 26 Mangsir 2083`; due button showed `DUE: DEC 12, 2026 · 26 MANGSIR 2083`; shared text includes BS date. |
| M4 | Price hint | **PASS** — Second quick sale (Sell again): rate prefilled `55.00` + hint `Last rate: $ 55.00 on Dec 12, 2026 · 26 Mangsir 2083`. |
| M5 | Backup share | **PARTIAL** — File written (`cache/backups/kisab-auditfarm.backup`, 967 B) and share intent launched the Motorola share UI; actual transfer + import on a second device remains MANUAL. |
| M6 | Due date + interest | **PASS (persisted)** — Due 2026-12-12 + 1200 bps verified in the on-device persisted payload (`…2026-12-12T05:00:00Z ‖ 1200 ‖ photo-blank`). Interest line correctly hidden same-day (accrual ≈ 0); aged-trade visual remains MANUAL. |
| M7 | Due reminder | **PASS** — Overdue-due sale posted `Payment due: Tester` on `kisab_reminders` within ~1 min of save (WorkManager, permission granted for the test); tapping it opened the Tester party khata directly. Toggle-Off suppression not tested (MANUAL micro-check). |
| M8 | Season summary | **PASS** — Empty state first, then with data: `Sales: $ 375.00 / Cash in: $ 275.00 / Net cash: $ 275.00`, General bucket line matches; 2083 BS header correct. |
| M9 | Voice | **PARTIAL** — Speak launches the system recognizer (`Speak now`, English (Nepal) at English UI language) and cancels cleanly back to the dialog. Nepali dictation quality + offline behavior remain MANUAL (needs a human voice; try with app language Nepali in M11 state). |
| M10 | Photo | **PASS** — Generic-editor capture cycle automated end-to-end: camera launches → shutter → confirm ✓ returned with `REPLACE/VIEW/REMOVE PHOTO` shown and `photos/<tradeId>.jpg` (2.0 MB) on disk → View opened the system resolver → Remove cleared ref + file (`photos/` empty). Quick-sale/supplier capture buttons share the same helper (launch verified in editor; capture entry in dialogs is MANUAL micro-check). |
| M11 | Nepali UI | **PASS (switch) / MANUAL (linguistics)** — Settings fully relocalized (सेटिङहरू, भाषा, Devanagari digits `२४ sp`), restored to English after. Native-speaker sign-off of the [review pack](NEPALI_REVIEW_PACK_2026-12-12.md) remains. |

### Observed anomaly — spurious discard guard (no data loss)

A "Discard changes?" dialog appeared on several navigations (first
NEW SALE after party save; Leaving Khata after quick-sale cancel;
Settings tap; Khata tab from Settings; party-row and entry taps).
Tapping DISCARD always proceeded correctly and **no data was lost**
(verified: party, both sales, due/interest payload all persisted).
Outside-tap dismissals re-armed it. Suspected stale editor-state
dirty-check lifecycle after save/cancel/recreate paths. Logged in
BACKLOG for investigation; not a blocker for the flows above, but
worth fixing before wider pilot (farmers will hit it).

**Resolution (same day, re-verified on device):** root cause was the party
editor lifecycle — `closePartyEditor()` nulls `editingPartyId` but never
cleared the form inputs or reset the role spinner, so
`isPartyEditorDirty()` kept comparing leftover values against empty
baselines and read dirty forever (its discard action also didn't clear
the form, hence re-firing). Fix: the hide path (`setPartyEditorVisible(false)`,
the single choke point for save/cancel/delete/navigation-away) now clears
name/contact/notes, resets role to CUSTOMER, and nulls `editingPartyId`;
the dirty check is extracted to a pure function with regression tests
(`PartyEditorDirtyTest`). Re-verified on this Moto: after saving a second
party ("Tester2"), NEW SALE opens the trade editor directly and More
navigation proceeds — no discard dialog in either case.

## Round 3 — automated micro-checks (2026-12-12, same Moto)

Driven over ADB against the then-current build (notification permission
granted via `pm grant` for M7 and left granted; app language switched to
Nepali for M9/M11 checks and restored to English afterwards; calendar
display left on the user's found setting, Bikram Sambat first). Test
data added on `AuditFarm`: party Tester2 (settled) plus the Round-2
Tester flows below.

| # | Result (this session) |
|---|---|
| M6 | **PASS** — Backdated generic sale $100.00 to Tester (2026‑09‑03, interest 12%, Unpaid): khata shows **"Estimated interest to receive: $ 3.29"** under the outstanding card — exactly 100 days × 12% on $100 (`khata-interest-2026-12-12.png`, SHA-256 `06bd0f4b…`). Due date + 1200 bps also verified in the persisted on-device payload. |
| M7 | **PASS (toggle cycle)** — Payment reminders OFF (pref file confirms `category_PAYMENT_REMINDERS=false`): re-saving the overdue $100 trade posted **no** notification after 60 s (0 Kisab records). Back ON + re-save: `Payment due: Tester` posted again within 60 s. Tap-through to khata was verified in Round 2. |
| M9 | **PARTIAL → launch PASS** — With app language Nepali, quick-sale Speak launches the recognizer in **Nepali (Nepal)** (prompt "अहिले बोल्नुहोस्" flow; dialog shows घाटो बिक्री… मात्रा / बोल्नुहोस्, prefilled rate `५५.००`, hint `पछिल्लो दर: $ ५५.००, २६ मंसिर २०८३ · …`). Back cancels cleanly. Actual Nepali transcription quality + airplane-mode behavior remain MANUAL (needs a human voice). |
| M10 | **PASS (quick-sale dialog)** — ADD PHOTO in quick-sale launches the Motorola camera; Back returns to the dialog intact. Supplier-purchase dialog uses the identical capture helper — its launch remains a MANUAL micro-check. |
| M11 | **PARTIAL** — Full Nepali UI walk verified again (Settings incl. Calendar section `पात्रो` with all three modes, Devanagari digits, BS-first ordering in hints). Linguistic sign-off still pending via the [review pack](NEPALI_REVIEW_PACK_2026-12-12.md). |

Note on the discard guard: it fired again on the first navigation after
the Round-2 session (Khata tab) and once more after quick-sale cancel,
each time resolving via DISCARD with no data loss; after the PR #81 fix
was installed mid-session it did not fire on the NEW SALE / More checks
in the fix verification. Round-3 flows above completed without further
guard incidents after that point.

## Remaining manual micro-checks

M5 transfer to a second device and M9 Nepali voice quality (incl. airplane
mode), plus the M11 linguistic sign-off. (M10 supplier-dialog camera
launch verified 2026-12-12 in the same session as this kit refresh:
ADD PHOTO in the supplier-purchase dialog launched the system camera
and cancelled cleanly back to the dialog.)

## Notes

- Automated smoke used the existing on-device farm data only; it created
  no records, changed no settings, and sent no shares.
- Android 17/SDK 37 on this device vs app targetSdk 36: no compatibility
  prompt or crash observed in smoke; M1/M7 are the sensitive areas.
- Companion: [Nepali review pack](NEPALI_REVIEW_PACK_2026-12-12.md) —
  45 added + 3 changed strings since `9d5df0d` for human review (M11).
