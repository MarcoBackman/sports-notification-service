package com.marcobackman.sports.domain.model

/** A delivery channel a [com.marcobackman.sports.domain.port.Notifier] targets. */
enum class NotificationChannel(val displayName: String) {
    TELEGRAM("Telegram"),
    DISCORD("Discord"),
}
