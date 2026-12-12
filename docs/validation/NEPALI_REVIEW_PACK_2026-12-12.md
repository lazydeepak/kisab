# Nepali Review Pack — Strings Added Since v0.2.2 Baseline — 2026-12-12

> **Purpose:** every English/Nepali string key added to
> `app/src/main/res/values/strings.xml` since the pre-consolidation
> `main` commit `9d5df0d` (v0.2.2-era), for human Nepali review before
> wider pilot use. Generated 2026-12-12 from `git diff 9d5df0d` against
> the working tree (includes uncommitted season-header fix).
> Automated parity (`LocalizationParityTest`) already guarantees both
> locales define every key; this pack is about *meaning*, not presence.

## Reviewer instructions

For each row: check the Nepali reads naturally for a farmer, uses
consistent terms with existing strings (खाता, बिक्री, खरिद, भुक्तानी, ब्याज,
बकाया), keeps placeholders (`%1$s` etc.) in the same positions, and uses
Devanagari digits only where the existing app does. Mark each row
OK / FIX (write the correction in the last column). Do not edit
`translatable="false"` keys (filenames) — none are listed here except
where already present in both files.

Keys in this pack: **45**

| Key | English | नेपाली (current) | Reviewer note |
|---|---|---|---|
| `share_backup_action` | Share backup | ब्याकअप पठाउनुहोस् | |
| `share_backup_failed` | Unable to share backup | ब्याकअप पठाउन सकिएन | |
| `photo_attach_action` | Add photo | फोटो थप्नुहोस् | |
| `photo_attached_label` | Photo attached | फोटो संलग्न छ | |
| `photo_replace_action` | Replace photo | फोटो बदल्नुहोस् | |
| `photo_view_action` | View photo | फोटो हेर्नुहोस् | |
| `photo_remove_action` | Remove photo | फोटो हटाउनुहोस् | |
| `photo_capture_failed` | Unable to take photo | फोटो खिच्न सकिएन | |
| `photo_open_failed` | Unable to open photo | फोटो खोल्न सकिएन | |
| `due_date_not_set` | Set due date (optional) | भुक्तानी मिति तय गर्नुहोस् (ऐच्छिक) | |
| `due_date_set_format` | Due: %1$s | भुक्तानी मिति: %1$s | |
| `interest_rate_hint` | Interest % per year (optional) | ब्याज दर %/वर्ष (ऐच्छिक) | |
| `error_interest_rate_invalid` | Enter interest between 0 and 100 | ब्याज दर ० देखि १०० बीच लेख्नुहोस् | |
| `quick_sale_last_rate_format` | Last rate: %1$s on %2$s | पछिल्लो दर: %1$s, %2$s मा | |
| `voice_input_action` | Speak | बोल्नुहोस् | |
| `voice_input_prompt` | Speak now | अहिले बोल्नुहोस् | |
| `voice_not_available` | Voice input is not available on this device | यस डिभाइसमा भ्वाइस इनपुट उपलब्ध छैन | |
| `quick_sale_product_name_exists` | A product with this name already exists. | यो नाम भएको उत्पादन पहिले नै छ। | |
| `today_receivable_label` | To receive | लिन बाँकी | |
| `today_payable_label` | To pay | तिर्न बाँकी | |
| `farm_work_over_allocated_label` | Over-allocated: %1$s | बढी आवंटन: %1$s | |
| `farm_work_unit_mismatch` | Unit mismatch in records | रेकर्डमा इकाई मिलेको छैन | |
| `parties_empty` | No parties yet | अहिलेसम्म कुनै पार्टी छैन। | |
| `khata_interest_to_receive_format` | Estimated interest to receive: %1$s | अनुमानित ब्याज (लिन बाँकी): %1$s | |
| `khata_interest_to_pay_format` | Estimated interest to pay: %1$s | अनुमानित ब्याज (तिर्न बाँकी): %1$s | |
| `share_khata_action` | Share khata | खाता पठाउनुहोस् | |
| `khata_share_title_format` | %1$s — Khata statement | %1$s — खाता विवरण | |
| `share_failed` | Unable to share khata | खाता पठाउन सकिएन | |
| `share_action` | Share | पठाउनुहोस् | |
| `season_summary_action` | Season summary | सिजन सारांश | |
| `season_share_title_format` | %1$s — %2$s BS season | %1$s — वि.सं. %2$s | |
| `season_cash_in_format` | Cash in: %1$s | नगद आम्दानी: %1$s | |
| `season_cash_out_format` | Cash out: %1$s | नगद खर्च: %1$s | |
| `season_net_cash_format` | Net cash: %1$s | खुद नगद: %1$s | |
| `season_activity_line_format` | %1$s: Sold %2$s · Bought %3$s · Net cash %4$s | %1$s: बिक्री %2$s · खरिद %3$s · खुद नगद %4$s | |
| `season_no_data` | No records in this BS year yet. | यस वि.सं. वर्षमा कुनै अभिलेख छैन। | |
| `season_year_label_format` | %1$s BS | वि.सं. %1$s | |
| `season_prev_year` | Previous BS year | अघिल्लो वि.सं. वर्ष | |
| `season_next_year` | Next BS year | अर्को वि.सं. वर्ष | |
| `select_from_contacts` | Choose from Contacts | सम्पर्क सूचीबाट छान्नुहोस् | |
| `toast_contact_picker_failed` | Unable to open contacts | सम्पर्क खोल्न सकिएन | |
| `settings_notifications_category_payments` | Payment reminders | भुक्तानी सम्झनाहरू | |
| `due_reminder_title_format` | Payment due: %1$s | भुक्तानी बाँकी: %1$s | |
| `due_reminder_body_format` | %1$s — due %2$s | %1$s — मिति: %2$s | |
| `item_library_choose_suggestion` | Choose from library (optional) | लाइब्रेरीबाट छान्नुहोस् (ऐच्छिक) | |

## Changed existing strings (review wording changes too)

| Key | English before (9d5df0d) | English now | नेपाली (current) | Reviewer note |
|---|---|---|---|---|
| `today_receivable_label` | To receive (customers) | To receive | लिन बाँकी | |
| `today_payable_label` | To pay (suppliers) | To pay | तिर्न बाँकी | |
| `parties_empty` | No parties yet. Add the people and businesses you deal with. | No parties yet | अहिलेसम्म कुनै पार्टी छैन। | |

## Sign-off

- Reviewer: ____________  Date: ____________
- Corrections applied in PR/commit: ____________
