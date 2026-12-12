package com.susankhya.kisab.persistence

import android.content.Context
import com.susankhya.kisab.ui.DateCalendarDisplay
import com.susankhya.kisab.ui.DateCalendarPreferences

class SharedPreferencesDateCalendarPreferences(context: Context) : DateCalendarPreferences {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): DateCalendarDisplay =
        DateCalendarDisplay.fromValue(prefs.getString(KEY_CALENDAR_DISPLAY, null))

    override fun save(display: DateCalendarDisplay) {
        prefs.edit().putString(KEY_CALENDAR_DISPLAY, display.storageValue).commit()
    }

    companion object {
        private const val PREFS_NAME = "kisab_date_calendar"
        private const val KEY_CALENDAR_DISPLAY = "calendar_display"
    }
}
