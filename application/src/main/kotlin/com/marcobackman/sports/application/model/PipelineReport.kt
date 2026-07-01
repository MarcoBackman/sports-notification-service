package com.marcobackman.sports.application.model

import com.marcobackman.sports.domain.model.SportEvent
import com.marcobackman.sports.domain.notification.NotificationResult

/** Summary of one pipeline run, returned to whoever triggered it. */
data class PipelineReport(
    val trigger: TriggerSource,
    val scrapedCount: Int,
    val newEvents: List<SportEvent>,
    val notifications: List<NotificationResult>,
) {
    val newCount: Int get() = newEvents.size
    val deliveredCount: Int get() = notifications.count { it.isDelivered }

    companion object {
        fun empty(trigger: TriggerSource) = PipelineReport(trigger, 0, emptyList(), emptyList())
    }
}
