package com.marcobackman.sports.application.service

import com.marcobackman.sports.domain.model.SportEvent
import com.marcobackman.sports.domain.notification.NotificationMessage
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Turns a batch of new events into a single human-readable [NotificationMessage].
 *
 * Formatting is a pure function of the events plus a display timezone, so it
 * lives in the application layer and is trivially unit-testable — channels never
 * format, they only transmit.
 */
class NotificationMessageFactory(
    private val zoneId: ZoneId = ZoneId.of("Asia/Seoul"),
) {
    private val timeFormat: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MM/dd(E) HH:mm", Locale.KOREAN)

    fun forNewEvents(events: List<SportEvent>): NotificationMessage {
        require(events.isNotEmpty()) { "Cannot build a message for zero events" }

        val body = events
            .sortedWith(compareBy(nullsLast<Instant>()) { it.startsAt })
            .joinToString(separator = "\n") { render(it) }

        return NotificationMessage(
            title = "🏆 새로운 경기/대회 ${events.size}건",
            body = body,
        )
    }

    private fun render(event: SportEvent): String {
        val schedule = event.startsAt
            ?.atZone(zoneId)
            ?.format(timeFormat)
            ?.let { "🗓 $it" }
            ?: "🗓 일정 미정"
        val competition = event.competition?.let { "[$it] " }.orEmpty()
        val where = event.location?.let { " · 📍$it" }.orEmpty()
        val link = event.url?.let { "\n   🔗 $it" }.orEmpty()

        return "• ${event.sport.displayName} $competition${event.title}\n   $schedule$where$link"
    }
}
