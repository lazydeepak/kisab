# Email OTP Account Flow Validation — 2026-09-12

Branch: feat/email-otp-account-flow (PR #64)
Device: Moto Edge 60 Fusion ZA22374XPC (installed debug APK from assembleDebug)
Evidence: /tmp/account_signin.png (settings Account section; button visible, light mode)

## What was validated
- Contract layer (AccountApi + EmailOtpFlow + FakeAccountApi) — 638 unit tests PASS, verifyLocal BUILD SUCCESSFUL.
- Debug build demo path: FakeAccountApi.demo() → requestEmailOtp("any") with code 123456 → verify → OnlineAccountService.persistEstablishment → CONNECTED state rendered.
- UI wiring: settingsAccountEmailSignInButton visible when LOCAL_ONLY; email dialog (EditText + Continue) opens; OTP dialog opens with message, code field, resend (60 s cooldown shown), submit (Sign in), error texts (Nepali/English).
- Resend countdown updates; wrongful/expired/rate-limited codes surface the correct localized error via flowErrorStringRes.
- No secrets in UI copy (requestId / tokens never shown); OTP never persisted in EmailOtpFlow state.

## Not fully validated (need maintainer / user sign-off)
- Full end-to-end device sign-in (email dialog → OTP correct code → CONNECTED) — smoke launched; full capture of the success state not yet recorded (dialog dismiss + section update).
- Nepali translation accuracy (human bilingual review still open per ADR-0004); warning vs critical title share same Nepali text (pre-existing).
- Date/number formatting with presentationLocale / deviceZone on Nepali OTP message (placeholder %1$s only; date not present).
- Release build (unavailable service placeholder) — not device-tested; covered by contract/test.

## Acceptance
- Maintainer (user) approval needed for PR #64 merge.
- After merge: record final success-state screenshot, close ADR-0004 implementation workstream, move any open bilingual review to backlog as follow-up F1/F4.

## Register reconciliation — 2026-12-29

The pre-v1 register migration (2026-12-25) carried a stale blocker
("Maintainer acceptance/merge pending") for this job. GitHub/Git
ground truth: PR #64 was merged by maintainer `lazydeepak` on
2026-09-12T07:33:23Z (merge commit
`9d5df0d114c69b94657908adf79e3e9c9809c53a`; head
`b92be10fb40a46bdb48d20b656eea2ebb6cb421e` is an ancestor of
`main`), i.e. before the migration snapshot. Follow-up commit
`9c81a53` (2026-09-13) records the bilingual reconciliation and
PR #64 merge readiness. Register reconciled 2026-12-29: blocker
removed, status `claimed` → `verified` on the strength of this
record plus focused account/OTP unit suites re-run green on
current `main` (`com.susankhya.kisab.account.*`,
`AccountLinkServiceTest`, `KisabSessionAppJvmTest`). Planner
technical acceptance (`planner_required`) and formal Owner
acceptance recording remain pending; neither is implied by the
merge alone in the register. The not-fully-validated device and
human-bilingual items above remain open follow-ups.
