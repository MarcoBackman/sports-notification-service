package com.marcobackman.sports.application.service

import com.marcobackman.sports.domain.notification.NotificationMessage
import com.marcobackman.sports.domain.notification.NotificationResult
import com.marcobackman.sports.domain.port.Notifier
import org.slf4j.LoggerFactory

/**
 * Fans a message out to every enabled [Notifier], collecting a per-channel
 * result. A single channel failing never prevents the others from being tried.
 */
class NotificationDispatchService(
    private val notifiers: List<Notifier>,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    fun dispatch(message: NotificationMessage): List<NotificationResult> {
        if (notifiers.isEmpty()) {
            log.warn("No notifiers registered; message will not be delivered")
            return emptyList()
        }

        return notifiers.map { notifier -> deliver(notifier, message).also(::logResult) }
    }

    private fun deliver(notifier: Notifier, message: NotificationMessage): NotificationResult {
        if (!notifier.isEnabled()) {
            return NotificationResult.Skipped(notifier.channel, "notifier disabled")
        }
        return runCatching { notifier.send(message) }.getOrElse { error ->
            log.warn("Notifier '{}' threw", notifier.channel, error)
            NotificationResult.Failed(notifier.channel, error.message ?: "unknown error", error)
        }
    }

    private fun logResult(result: NotificationResult) {
        when (result) {
            is NotificationResult.Delivered -> log.info("Delivered via {}", result.channel)
            is NotificationResult.Skipped -> log.debug("Skipped {}: {}", result.channel, result.reason)
            is NotificationResult.Failed -> log.warn("Failed {}: {}", result.channel, result.reason)
        }
    }
}
