package com.marcobackman.sports.domain.port

import com.marcobackman.sports.domain.model.NotificationChannel
import com.marcobackman.sports.domain.notification.NotificationMessage
import com.marcobackman.sports.domain.notification.NotificationResult

/**
 * Outbound port: delivers a [NotificationMessage] to one chat channel.
 *
 * Each channel — Telegram, Discord, … — is one implementation. The application
 * fans a message out to every *enabled* notifier without knowing the channel.
 */
interface Notifier {

    val channel: NotificationChannel

    /**
     * Whether this notifier is configured and ready. Disabled notifiers are
     * skipped by the pipeline rather than being treated as failures.
     */
    fun isEnabled(): Boolean

    fun send(message: NotificationMessage): NotificationResult
}
