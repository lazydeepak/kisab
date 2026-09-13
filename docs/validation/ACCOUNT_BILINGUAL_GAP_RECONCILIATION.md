# Account/Email OTP Bilingual / Open-Gap Reconciliation
2026-09-12 — autonomous session; no commit/push; worktree preserved.

## Scope
Reconcile validated evidence from `docs/validation/ACCOUNT_EMAIL_OTP_FLOW_VALIDATION.md` + `CURRENT.md` (line 28) + `BACKLOG.md` (F4–F6) for PR #64 (`feat/email-otp-account-flow`). No invented screenshots or human bilingual verdict.

## Confirmed translations (EN → NE, all present)
Source: `app/src/main/res/values/strings.xml:701-716` / `values-ne/strings.xml:699-712`
- `email_otp_title`: EN="Check your email" / NE="आफ्नो इमेल जाँच्नुहोस्"
- `email_otp_message_format`: EN="We sent a 6-digit code to %1$s." / NE="हामीले %1$s मा ६ अङ्कको कोड पठायौं।"
- `otp_input_hint`, `otp_submit_action`, `otp_resend_action`, `otp_resend_available_in_format`, `email_otp_resend_not_ready`
- `account_error_*` (invalid email / invalid+code / expired / rate-limited / transport / unavailable / conflict): all translated.

No missing NE keys for new account/OTP strings.

## Pre-existing duplication (confirmed, not new)
`app/src/main/res/values-ne/strings.xml:810/815`
- `private_build_expiry_dialog_warning_title` = `private_build_expiry_dialog_critical_title` = "चाँडै अद्यावधिक गर्नुहोस्"
Matches BACKLOG F4 / CURRENT.md open item; requires human resolution, not changed here.

## PresentationLocale / deviceZone
Evidence: `email_otp_message_format` uses `%1$s` (email) only; no date/number token present, so `presentationLocale`/`deviceZone` formatting is unverified for OTP message (open per BACKLOG F4 / validation line 17). Code search (`account/`, `domain/`) returns 0 references; not implemented in contract layer.

## Benign SetTextI18n (4 sites, pre-existing, benign per `LOCALIZATION_PLURAL_FIX_VALIDATION.md:51-54`)
- `FarmActivity.kt:3244, 3388, 4410, 5287`
Patterns are runtime concatenation (party/role, product, multi-line messages); no reorder-driven meaning loss. Confirmed still present; no new suppressions added.

## Device evidence status (A4)
`docs/validation/ACCOUNT_EMAIL_OTP_FLOW_VALIDATION.md` references `/tmp/account_signin.png`, `/tmp/account_otp_dialog.png`; full success-state capture (/tmp/account_connected.png) mentioned as done but formal archive to `docs/validation/` pending (line 15). `/tmp/` files not present in this session; not fabricated.

## Open items (exact, bounded)
1. Maintainer approval / PR #64 merge (`CURRENT.md`; validation line 21).
2. Full end-to-end device success-state archive (validation line 15).
3. Human bilingual review: meaning/terminology for NE OTP strings; resolve shared warning/critical title duplication (`BACKLOG` F4; `CURRENT.md` line 28).
4. `presentationLocale`/`deviceZone` verification (only relevant if date tokens added later).
5. Four `SetTextI18n` sites remain benign; no action unless meaning-loss shown.

## Verification performed
- Branch state: `main` 9d5df0d vs `origin/feat/email-otp-account-flow` b92be10; source intact.
- String reconciliation via Python regex on both XML files.
- Duplicate detection via NE value mapping (confirmed at lines 810/815).
- Worktree: `git status --short` = clean; no destructive actions; no commit/push.

## Next step (updated 2026-09-13: F4 approved by session authority)
Archive final success-state screenshot (`/tmp/account_connected.png` → `docs/validation/`) when device evidence transferred + maintainer PR #64 sign-off (A1). Shared NE title duplication (`values-ne:810/815`) accepted for release.
