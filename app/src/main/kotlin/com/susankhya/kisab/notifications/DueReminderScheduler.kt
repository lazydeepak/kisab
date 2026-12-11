package com.susankhya.kisab.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/**
 * Local scheduling for per-trade due-date reminders (offline, farmer phase 4).
 *
 * One unique work item per trade (`due-reminder-<tradeId>`): scheduling again
 * replaces the previous request, cancelling removes it. WorkManager persists
 * requests across reboots and needs no exact-alarm permission; day-level
 * timing (09:00 local on the due date, or immediately when already overdue)
 * is all a payment reminder needs.
 */
object DueReminderScheduler {

    const val KEY_FARM_ID = "due_farm_id"
    const val KEY_TRADE_ID = "due_trade_id"

    fun uniqueName(tradeId: String): String = "due-reminder-$tradeId"

    /**
     * When a reminder for [dueAt] should fire: 09:00 local on the due date,
     * or [now] when that moment has already passed (overdue — remind now;
     * the worker re-checks outstanding balance before posting).
     */
    fun triggerInstant(dueAt: OffsetDateTime, zone: ZoneId, now: Instant): Instant {
        val dueDate = dueAt.atZoneSameInstant(zone).toLocalDate()
        val nineAm = dueDate.atTime(9, 0).atZone(zone).toInstant()
        return if (nineAm > now) nineAm else now
    }

    fun schedule(context: Context, farmId: String, tradeId: String, dueAt: OffsetDateTime, zone: ZoneId) {
        val now = Instant.now()
        val delayMillis = (triggerInstant(dueAt, zone, now).toEpochMilli() - now.toEpochMilli()).coerceAtLeast(0L)
        val request = OneTimeWorkRequestBuilder<DueReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    KEY_FARM_ID to farmId,
                    KEY_TRADE_ID to tradeId,
                ),
            )
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(uniqueName(tradeId), ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(context: Context, tradeId: String) {
        WorkManager.getInstance(context).cancelUniqueWork(uniqueName(tradeId))
    }

    fun inputData(farmId: String, tradeId: String): Data =
        workDataOf(KEY_FARM_ID to farmId, KEY_TRADE_ID to tradeId)
}
