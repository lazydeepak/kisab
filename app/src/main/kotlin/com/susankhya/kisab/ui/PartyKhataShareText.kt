package com.susankhya.kisab.ui

/**
 * One pre-formatted ledger line for a shared khata statement.
 * All localization/formatting happens in the caller (same resources and
 * formatters as the on-screen khata); this holder only carries text.
 */
data class KhataShareEntryLine(
    val actionText: String,
    val dateText: String,
    val balanceText: String,
    val description: String = "",
)

/**
 * Builds the plain-text party khata statement sent via the system share
 * sheet (WhatsApp/SMS/etc.). Pure text assembly — no Android types — so the
 * statement shape is unit-testable on the JVM.
 *
 * Layout:
 * ```
 * <title>
 * <subtitle, if any>
 * <balance line>
 *
 * <action> · <date>
 * Balance: <balance>
 * <description, if any>
 * ...
 * ```
 * Entries are expected oldest → newest (the ledger projection order), so
 * the statement reads like a paper khata. When there are no entries, only
 * the header lines are produced.
 */
fun buildPartyKhataShareText(
    title: String,
    subtitle: String,
    balanceLine: String,
    entries: List<KhataShareEntryLine>,
    interestLines: List<String> = emptyList(),
): String {
    val builder = StringBuilder()
    builder.append(title)
    if (subtitle.isNotBlank()) builder.append("\n").append(subtitle)
    builder.append("\n").append(balanceLine)
    for (line in interestLines) builder.append("\n").append(line)
    for (entry in entries) {
        builder.append("\n\n")
        builder.append(entry.actionText)
        builder.append("  ·  ").append(entry.dateText)
        builder.append("\n").append(entry.balanceText)
        if (entry.description.isNotBlank()) builder.append("\n").append(entry.description)
    }
    return builder.toString()
}
