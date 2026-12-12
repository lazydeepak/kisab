package com.susankhya.kisab.ui

/**
 * How dates are presented: Gregorian primary with Bikram Sambat alongside
 * ([BOTH], the default since BS dates shipped), Bikram Sambat first
 * ([BS_PRIMARY]), or Gregorian only ([GREGORIAN_ONLY]). Presentation-only
 * preference — stored instants never change.
 */
enum class DateCalendarDisplay(val storageValue: String) {
    BOTH("both"),
    BS_PRIMARY("bs_primary"),
    GREGORIAN_ONLY("gregorian_only");

    companion object {
        fun fromValue(value: String?): DateCalendarDisplay =
            entries.firstOrNull { it.storageValue == value } ?: BOTH
    }
}

interface DateCalendarPreferences {
    fun load(): DateCalendarDisplay
    fun save(display: DateCalendarDisplay)
}
