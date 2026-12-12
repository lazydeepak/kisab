# Kisab v0.3.0 — Release Notes

> **Status: consolidation candidate, not yet a published signed release.** This record was added by the 2026-12-12 consolidation of the divergent `Kisab2` tree (`bbb3e07`) into this repository on branch `consolidate/kisab2`, to satisfy the version-matched release-notes requirement in `app/build.gradle.kts` (`verifyReleaseMetadata`). No signed artifact, GitHub Release, or OTA publication evidence exists for 0.3.0 yet; the published pilot baseline remains v0.2.2/code 5 per the [M13 validation record](../validation/M13_PILOT_RELEASE_OTA_VALIDATION.md).

## User-visible changes since v0.2.2

- **Contact picker for parties**: the party editor gains a "Choose from Contacts" action that opens the system contact picker and fills the phone number (and the name, when the name field is blank). No contacts permission is requested; the picker returns one contact at a time.
- **Predefined item library**: farms created now, and activities newly enabled on an existing farm, are automatically provisioned with that activity's predefined products and supplies. Existing farms receive any missing predefined items when the Khata view is opened. Provisioning is idempotent — items are matched case-insensitively by name and never duplicated or overwritten. The product and supply creation dialogs offer these library items as optional suggestions.
- **Duplicate product name**: adding a product whose name already exists now shows an inline "A product with this name already exists" validation message instead of a generic unexpected-error toast.
- **Production reconciliation states**: Farm Work now distinguishes a unit mismatch in the underlying records and an over-allocated (negative unexplained) balance, in addition to the existing unexplained/explained states.
- **Production delete fix**: the production dialog's Delete action now appears only when a record exists for the selected product and current session, and deletes that record, rather than always targeting the first record.
- **Khata / overview layout**: the overview no longer shows separate empty-state lines for cash, trade, and position when a period has no activity; the trades section label is hidden while there are no trades; Home labels are shortened ("To receive" / "To pay"); dialogs resize for the keyboard (IME) when scaled for text size.
- **Shareable khata, BS dates, price memory**: a party khata can be shared as text via the system share sheet (WhatsApp/SMS); dates show the Bikram Sambat equivalent alongside Gregorian; quick sale pre-fills and labels the last rate for the product/customer. A Settings → Calendar preference chooses both calendars, Bikram Sambat first, or Gregorian only.
- **Due dates, interest estimates, payment reminders**: sales/purchases can carry an optional due date and an optional per-year interest rate. The khata shows an estimated interest-to-today line (informational only — balances never change), shared statements include it, and a local notification fires at 9am on the due date (WorkManager, offline; toggleable in Settings → Notifications → Payment reminders).
- **Season summary**: the Hisab screen can show the current Bikram Sambat year's story — sold, bought, cash in/out and net cash overall and per farm activity — and share it as text to the family group.

## Build and delivery changes

- versionCode bumped to `6`, versionName to `0.3.0` (strictly increasing from code 5 / v0.2.2).
- The consolidation imports the `Kisab2` tree, with audit corrections applied before publication: Android Gradle Plugin 9.3.0 (restored; the wholesale import's 8.7.0 downgrade and explicit Kotlin plugin declarations were reverted), CI workflows using `setup-android` package installation, a `local-dev` fallback when no git HEAD is available, and the encrypted foundation session storage implementation vendored verbatim under `com.susankhya.foundation.session` (AES-GCM via AndroidKeyStore) instead of the GitHub Packages `foundation-session-android` dependency.
- Post-consolidation audit follow-ups completed before publication: session storage restored to the encrypted foundation implementation (AES-GCM via AndroidKeyStore, vendored verbatim), `REQUEST_INSTALL_PACKAGES` restored for the pilot OTA installer (remove before any Play submission), Android Gradle Plugin restored to 9.3.0, and the unwired `shared/` KMP scaffolding, orphan `GoogleDriveSyncService`, `local-repo/` binaries, and AI-Studio patch/root dev-server artifacts removed from the tree (preserved in git history). The v0.4.0 cloud-sync plan now lives at `docs/milestones/MILESTONE-v0.4.0-cloud-sync.md` and remains a plan only.
- Site: the EN/NE language-switch link is corrected in `site/build.js`, pilot version text moves to v0.3.0, and release download URLs remain under `lazydeepak/kisab`.

## Data compatibility

- Farm persistence schema: v16 (additive: optional per-trade due date, interest rate, and receipt-photo filename; v14/v15 data and v1 backup envelopes decode with null/0 defaults — backups written by older builds cannot read v16 payloads). Backup envelope format unchanged; photo image files stay on the device and are not included in backups.
- **Receipt photos**: sales/purchases can carry one bill/slip photo (camera capture in the editors, view/retake/remove from the trade editor; khata rows mark entries with photos). Voice dictation can fill quick-sale quantity/rate fields where the device offers a speech recognizer.
- Auto-provisioning only adds missing predefined products/supplies to a farm; it does not modify or remove existing records, parties, trades, settlements, or production.

## Verification

- Normal local gate: `./gradlew :app:verifyLocal` (JVM tests, lintDebug, debug APK assembly, Android-test Kotlin compilation), plus `:app:verifyReleaseMetadata` for this file. This does not include connected instrumentation, human bilingual review, or a signed-release/device campaign; see [current status](../CURRENT.md) for validation depth and open items.
