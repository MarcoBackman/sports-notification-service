package com.marcobackman.sports.domain.notification

import com.marcobackman.sports.domain.model.NotificationChannel

/** Outcome of a single delivery attempt through one channel. */
sealed interface NotificationResult {
    val channel: NotificationChannel

    /** The message was accepted by the channel. */
    data class Delivered(override val channel: NotificationChannel) : NotificationResult

    /** The channel was not attempted (e.g. disabled or unconfigured). */
    data class Skipped(override val channel: NotificationChannel, val reason: String) : NotificationResult

    /** The channel was attempted but failed. */
    data class Failed(
        override val channel: NotificationChannel,
        val reason: String,
        val cause: Throwable? = null,
    ) : NotificationResult

    val isDelivered: Boolean get() = this is Delivered
}
