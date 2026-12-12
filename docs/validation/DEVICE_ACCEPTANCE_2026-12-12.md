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

## MANUAL — maintainer device checks still required

Tick, date, and note results in the last column (or record defects as
new BACKLOG/PR items):

| # | Flow | Steps | Result |
|---|---|---|---|
| M1 | S1 IME resize (PR #70) | Open Add Farm / Record flows, focus text fields, open keyboard: field + SAVE reachable by scroll, bottom nav/dialogs sane, no double-inset jump | ☐ |
| M2 | Khata share (PR #71) | Open a party khata with entries → Share khata → send to WhatsApp/SMS: text matches screen incl. BS dates | ☐ |
| M3 | BS display (PR #72) | Khata rows show BS suffix; spot-check a known date (e.g. 2026‑04‑14 → १ बैशाख २०८३) | ☐ |
| M4 | Price hint (PR #73) | Record a quick sale, then a second for same product/customer: rate prefilled + "Last rate" hint correct | ☐ |
| M5 | Backup share (PR #73) | Settings → Share backup → send to second device/chat; Import it there; data matches | ☐ |
| M6 | Due date + interest (PR #74/#75) | Create sale/purchase with due date + interest %; khata interest estimate plausible; edit clears/changes persist | ☐ |
| M7 | Due reminder (PR #75) | Set due date tomorrow 09:00 (or overdue): notification arrives, tap opens correct party khata; settle fully → no further reminder; toggle Payment reminders Off suppresses | ☐ |
| M8 | Season summary (PR #76) | With real data in 2 BS years: dialog numbers match khata/ledger; prev/next years correct; share text readable | ☐ |
| M9 | Voice (PR #77) | Switch app language Nepali; quick-sale Speak for quantity + rate in Nepali (online and airplane mode): transcript + digit handling; no-speech-service device gives toast | ☐ |
| M10 | Photo (PR #78) | Capture bill photo in quick-sale, supplier purchase, trade editor; view/replace/remove; khata marker; delete trade removes file; backup export/import on 2nd device has no photos (by design) | ☐ |
| M11 | Nepali UI pass | Switch app language to Nepali; walk Today/Khata/Record/Settings: new strings read naturally (see review pack) | ☐ |

## Notes

- Automated smoke used the existing on-device farm data only; it created
  no records, changed no settings, and sent no shares.
- Android 17/SDK 37 on this device vs app targetSdk 36: no compatibility
  prompt or crash observed in smoke; M1/M7 are the sensitive areas.
- Companion: [Nepali review pack](NEPALI_REVIEW_PACK_2026-12-12.md) —
  45 added + 3 changed strings since `9d5df0d` for human review (M11).
