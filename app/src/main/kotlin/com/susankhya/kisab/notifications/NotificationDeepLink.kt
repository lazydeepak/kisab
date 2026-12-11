package com.susankhya.kisab.notifications

/**
 * Conservative in-app destinations for notification taps.
 * No destructive actions.
 */
enum class NotificationDeepLink {
    /** About / private-build update information surface. */
    UPDATE_INFO,
    /** Settings → Data (backup/export). */
    BACKUP_DATA,
    /** Settings → Notifications. */
    NOTIFICATION_SETTINGS,
    /** Party khata for the party in `EXTRA_PARTY_ID` (due-date reminders). */
    KHATA_PARTY
}

fun NotificationType.deepLink(): NotificationDeepLink = when (this) {
    NotificationType.APP_UPDATE -> NotificationDeepLink.UPDATE_INFO
    NotificationType.BACKUP_REMINDER -> NotificationDeepLink.BACKUP_DATA
    NotificationType.DUE_REMINDER -> NotificationDeepLink.KHATA_PARTY
    NotificationType.GENERAL_OPERATIONAL_NOTICE -> NotificationDeepLink.NOTIFICATION_SETTINGS
}
