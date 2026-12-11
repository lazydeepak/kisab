package com.susankhya.kisab.notifications

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId

class DueReminderSchedulerTest {

    private val zone: ZoneId = ZoneId.of("Asia/Kathmandu")

    @Test
    fun `future due date fires at 9am local on the due date`() {
        val dueAt = OffsetDateTime.parse("2026-01-10T00:00:00Z")
        val now = Instant.parse("2026-01-01T00:00:00Z")
        assertEquals(
            Instant.parse("2026-01-10T03:15:00Z"),
            DueReminderScheduler.triggerInstant(dueAt, zone, now),
        )
    }

    @Test
    fun `due today before 9am local fires today at 9am`() {
        val dueAt = OffsetDateTime.parse("2026-01-10T00:00:00Z")
        val now = Instant.parse("2026-01-10T02:00:00Z") // 07:45 local
        assertEquals(
            Instant.parse("2026-01-10T03:15:00Z"),
            DueReminderScheduler.triggerInstant(dueAt, zone, now),
        )
    }

    @Test
    fun `overdue fires immediately`() {
        val dueAt = OffsetDateTime.parse("2026-01-01T00:00:00Z")
        val now = Instant.parse("2026-01-10T04:00:00Z")
        assertEquals(now, DueReminderScheduler.triggerInstant(dueAt, zone, now))
    }
}
