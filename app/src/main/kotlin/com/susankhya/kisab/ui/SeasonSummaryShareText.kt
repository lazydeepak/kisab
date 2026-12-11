package com.susankhya.kisab.ui

/**
 * Builds the plain-text season summary shared via the system share sheet.
 * Pure text assembly (all lines pre-formatted/localized by the caller), so
 * the statement shape is unit-testable on the JVM.
 *
 * Layout:
 * ```
 * <title>
 *
 * <sold line>
 * <bought line>
 * <cash in line>
 * <cash out line>
 * <net cash line>
 *
 * <activity line>
 * ...
 * ```
 * The activity section is omitted when [activityLines] is empty.
 */
fun buildSeasonShareText(
    title: String,
    soldLine: String,
    boughtLine: String,
    cashInLine: String,
    cashOutLine: String,
    netCashLine: String,
    activityLines: List<String>,
): String {
    val builder = StringBuilder()
    builder.append(title)
    builder.append("\n\n").append(soldLine)
    builder.append("\n").append(boughtLine)
    builder.append("\n").append(cashInLine)
    builder.append("\n").append(cashOutLine)
    builder.append("\n").append(netCashLine)
    if (activityLines.isNotEmpty()) {
        builder.append("\n\n")
        builder.append(activityLines.joinToString("\n"))
    }
    return builder.toString()
}
