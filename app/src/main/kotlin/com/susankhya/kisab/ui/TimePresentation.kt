package com.susankhya.kisab.ui

import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Presents stored UTC instants in the device timezone.
 *
 * Stored data stays in UTC; only presentation converts to the device zone.
 * The edit field carries an ISO-8601 offset date-time of the device-local
 * instant, so saving an unchanged value preserves the exact stored instant.
 * The "today" helpers let the UI render a compact label for the current local
 * day and the full localized date/time otherwise.
 */
class TimePresentation {

    fun displayDateTime(locale: Locale, zoneId: ZoneId, stored: OffsetDateTime): String =
        stored.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM).withLocale(locale).withZone(zoneId))

    fun displayDate(locale: Locale, zoneId: ZoneId, stored: OffsetDateTime): String =
        stored.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale).withZone(zoneId))

    /**
     * Bikram Sambat calendar suffix for display (e.g. " · १ बैशाख २०८३"),
     * or empty when the date is outside the supported BS range — callers
     * fall back to Gregorian-only display. Stored data is never converted.
     */
    fun bsDateSuffix(locale: Locale, zoneId: ZoneId, stored: OffsetDateTime): String {
        val bsLabel = BikramSambatCalendar.formatGregorian(
            stored.atZoneSameInstant(zoneId).toLocalDate(),
            locale,
        ) ?: return ""
        return " · $bsLabel"
    }

    /**
     * Combines a Gregorian-formatted [baseFormatted] date with its Bikram
     * Sambat equivalent according to [mode]:
     * - [DateCalendarDisplay.BOTH]: `"<base> · <BS>"` (null BS → base)
     * - [DateCalendarDisplay.BS_PRIMARY]: `"<BS> · <base>"` (null BS → base)
     * - [DateCalendarDisplay.GREGORIAN_ONLY]: [baseFormatted] unchanged
     */
    fun formatWithCalendar(
        locale: Locale,
        zoneId: ZoneId,
        stored: OffsetDateTime,
        mode: DateCalendarDisplay,
        baseFormatted: String,
    ): String {
        if (mode == DateCalendarDisplay.GREGORIAN_ONLY) return baseFormatted
        val bsLabel = BikramSambatCalendar.formatGregorian(
            stored.atZoneSameInstant(zoneId).toLocalDate(),
            locale,
        ) ?: return baseFormatted
        return when (mode) {
            DateCalendarDisplay.BOTH -> "$baseFormatted · $bsLabel"
            DateCalendarDisplay.BS_PRIMARY -> "$bsLabel · $baseFormatted"
            DateCalendarDisplay.GREGORIAN_ONLY -> baseFormatted
        }
    }

    /**
     * Full localized date-time combined with its Bikram Sambat equivalent
     * according to [mode] (see [formatWithCalendar]). Convenience for list
     * rows and editor labels that previously showed the Gregorian
     * date-time alone.
     */
    fun displayDateTimeWithCalendar(
        locale: Locale,
        zoneId: ZoneId,
        stored: OffsetDateTime,
        mode: DateCalendarDisplay,
    ): String = formatWithCalendar(locale, zoneId, stored, mode, displayDateTime(locale, zoneId, stored))

    fun shortTime(locale: Locale, zoneId: ZoneId, stored: OffsetDateTime): String =
        stored.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale).withZone(zoneId))

    fun isToday(zoneId: ZoneId, stored: OffsetDateTime, now: OffsetDateTime): Boolean =
        stored.atZoneSameInstant(zoneId).toLocalDate() == now.atZoneSameInstant(zoneId).toLocalDate()

    fun toEditFieldValue(zoneId: ZoneId, stored: OffsetDateTime): String =
        stored.atZoneSameInstant(zoneId).toOffsetDateTime().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
}
