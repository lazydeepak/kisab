package com.susankhya.kisab.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceInputTextTest {

    @Test
    fun devanagariDigitsBecomeAscii() {
        assertEquals("10", normalizeSpokenNumberText("१०"))
        assertEquals("12.5", normalizeSpokenNumberText("१२.५"))
        assertEquals("2083", normalizeSpokenNumberText("२०८३"))
    }

    @Test
    fun nonDigitTextPassesThroughUnchanged() {
        assertEquals("abc 123", normalizeSpokenNumberText("abc 123"))
        assertEquals("दूध 10 लिटर", normalizeSpokenNumberText("दूध १० लिटर"))
        assertEquals("", normalizeSpokenNumberText(""))
    }
}
