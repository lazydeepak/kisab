package com.susankhya.kisab.ui

/**
 * Normalizes speech-recognition output before it fills a numeric field:
 * Devanagari digits (०–९, as typically returned for Nepali speech) become
 * ASCII digits so quantity/amount parsers accept them. All other
 * characters pass through unchanged — the farmer can always edit the
 * filled text before saving.
 */
fun normalizeSpokenNumberText(text: String): String =
    text.map { c ->
        if (c in '\u0966'..'\u096F') '0' + (c - '\u0966') else c
    }.joinToString("")
