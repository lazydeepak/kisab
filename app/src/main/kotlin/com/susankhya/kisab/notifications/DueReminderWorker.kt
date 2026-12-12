package com.susankhya.kisab.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.susankhya.kisab.R
import com.susankhya.kisab.domain.FarmSliceService
import com.susankhya.kisab.persistence.SharedPreferencesDateCalendarPreferences
import com.susankhya.kisab.persistence.SharedPreferencesFarmStore
import com.susankhya.kisab.persistence.SharedPreferencesNotificationPreferences
import com.susankhya.kisab.ui.MoneyFormatter
import com.susankhya.kisab.ui.PresentationLocale
import com.susankhya.kisab.ui.TimePresentation
import java.time.Instant
import java.time.ZoneId

/**
 * Posts the local due-date reminder for one trade. Re-checks everything at
 * fire time (trade still exists, still has a due date, money still
 * outstanding) so stale work from edits/settlements/deletes is a no-op.
 * Posting respects the OS notification permission and the payment-reminders
 * category toggle via [NotificationCoordinator].
 */
class DueReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val farmId = inputData.getString(DueReminderScheduler.KEY_FARM_ID) ?: return Result.failure()
        val tradeId = inputData.getString(DueReminderScheduler.KEY_TRADE_ID) ?: return Result.failure()
        val service = FarmSliceService(SharedPreferencesFarmStore(applicationContext))
        val farm = service.loadFarm(farmId) ?: return Result.success()
        val trade = farm.trades.firstOrNull { it.id == tradeId } ?: return Result.success()
        val dueAt = trade.dueAt ?: return Result.success()
        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        if (DueReminderScheduler.triggerInstant(dueAt, zone, now) > now) {
            // Fired early (e.g. replaced schedule raced): re-enqueue for the real time.
            DueReminderScheduler.schedule(applicationContext, farmId, tradeId, dueAt, zone)
            return Result.success()
        }
        val outstanding = service.tradePaymentSummary(farmId, trade).outstandingMinor
        if (outstanding <= 0L) return Result.success()
        val party = trade.partyId?.let { id -> farm.parties.firstOrNull { it.id == id } }
            ?: return Result.success()

        val locale = PresentationLocale.presentationLocale(
            applicationContext.resources.configuration.locales.get(0),
        )
        val timePresentation = TimePresentation()
        val dueLabel = timePresentation.formatWithCalendar(
            locale, zone, dueAt,
            SharedPreferencesDateCalendarPreferences(applicationContext).load(),
            timePresentation.displayDate(locale, zone, dueAt),
        )
        val amountLabel = MoneyFormatter().format(locale, farm.currencyCode, outstanding)
        val posted = NotificationCoordinator(
            applicationContext,
            SharedPreferencesNotificationPreferences(applicationContext),
        ).present(
            IncomingPushMessage(
                type = NotificationType.DUE_REMINDER,
                title = applicationContext.getString(R.string.due_reminder_title_format, party.name),
                body = applicationContext.getString(R.string.due_reminder_body_format, amountLabel, dueLabel),
                collapseKey = "due-$tradeId",
                partyId = party.id,
            ),
        )
        return if (posted) Result.success() else Result.success()
    }
}
