package com.susankhya.kisab.ui

/**
 * Pure text assembly for the quick-sale recent-rates trend line. All
 * localization/formatting happens in the caller (same resources and
 * formatters as the existing last-rate hint); this holder only joins
 * pre-formatted rate/date pairs, newest first. Returns empty when fewer
 * than two entries are supplied, so a single sale shows the existing hint
 * alone. Unit-comparability suppression is decided by the domain query,
 * not here.
 */
fun buildRecentRatesText(label: String, entries: List<Pair<String, String>>): String {
    if (entries.size < 2) return ""
    return label + " " + entries.joinToString(" · ") { (rate, date) -> "$rate · $date" }
}
